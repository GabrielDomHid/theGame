import * as admin from "firebase-admin";
import * as functions from "firebase-functions";

admin.initializeApp();
const db = admin.firestore();

// ────────────────────────────────────────────────────────────────────────────
// getServerTime — devuelve la hora UTC del servidor (anti time-skipping)
// ────────────────────────────────────────────────────────────────────────────
export const getServerTime = functions.https.onCall(async (_data, context) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Login required");
  return { timestampMs: Date.now() };
});

// ────────────────────────────────────────────────────────────────────────────
// confirmPrestige — valida que el nucleo fue destruido y aplica el prestigio
// ────────────────────────────────────────────────────────────────────────────
export const confirmPrestige = functions.https.onCall(async (_data, context) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Login required");
  const uid = context.auth.uid;

  const saveRef = db.collection("SaveData").doc(uid);
  const snap    = await saveRef.get();
  if (!snap.exists) throw new functions.https.HttpsError("not-found", "SaveData no encontrado");

  const data = snap.data()!;

  // El servidor confía en el timestamp de lastSyncTimestamp + currentHealth guardado
  // En una implementación completa se validaría el currentHealth del planeta
  // Por ahora, registramos el prestigio incrementando el multiplicador
  const currentMult   = BigInt(data.prestigeMultiplier ?? "1");
  const newMult       = currentMult * BigInt(100);
  const newPlanetLevel = (data.currentPlanetLevel ?? 1) + 1;

  await saveRef.update({
    cosmicCoins:        "0",
    prestigeMultiplier: newMult.toString(),
    currentPlanetLevel: newPlanetLevel,
    totalPrestigeCount: admin.firestore.FieldValue.increment(1),
  });

  return { success: true, newMultiplier: newMult.toString() };
});

// ────────────────────────────────────────────────────────────────────────────
// openGeode — valida el tiempo del servidor y otorga el ítem
// ────────────────────────────────────────────────────────────────────────────
export const openGeode = functions.https.onCall(async (data, context) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Login required");
  const uid     = context.auth.uid;
  const geodeId = data.geodeId as string;
  if (!geodeId) throw new functions.https.HttpsError("invalid-argument", "geodeId requerido");

  const geodeRef = db.collection("Inventory").doc(uid)
    .collection("items").doc(geodeId);
  const snap = await geodeRef.get();
  if (!snap.exists) throw new functions.https.HttpsError("not-found", "Geoda no encontrada");

  const geodeData = snap.data()!;
  const unlockTimeMs = geodeData.unlockTimeMs as number;
  const now = Date.now();

  if (now < unlockTimeMs) {
    throw new functions.https.HttpsError(
      "failed-precondition",
      `Geoda no lista. Faltan ${Math.ceil((unlockTimeMs - now) / 1000)} sg`
    );
  }

  // Generar ítem aleatorio según rareza
  const rarity = geodeData.rarity as string;
  const item = generateItem(rarity);

  // Guardar ítem obtenido y marcar geoda como abierta
  await db.runTransaction(async (t) => {
    t.update(geodeRef, { isOpen: true });
    t.set(
      db.collection("Inventory").doc(uid).collection("items").doc(item.itemId as string),
      item
    );
  });

  return item;
});

// ────────────────────────────────────────────────────────────────────────────
// skipGeodeTimer — deduce gemas y actualiza el unlockTimeMs a ahora
// ────────────────────────────────────────────────────────────────────────────
export const skipGeodeTimer = functions.https.onCall(async (data, context) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Login required");
  const uid     = context.auth.uid;
  const geodeId = data.geodeId as string;
  const COST    = 10; // gemas

  const saveRef  = db.collection("SaveData").doc(uid);
  const geodeRef = db.collection("Inventory").doc(uid).collection("items").doc(geodeId);

  await db.runTransaction(async (t) => {
    const saveSnap  = await t.get(saveRef);
    const geodeSnap = await t.get(geodeRef);

    if (!saveSnap.exists || !geodeSnap.exists) {
      throw new functions.https.HttpsError("not-found", "Datos no encontrados");
    }

    const gems = (saveSnap.data()!.premiumGems ?? 0) as number;
    if (gems < COST) {
      throw new functions.https.HttpsError("resource-exhausted", "Gemas insuficientes");
    }

    t.update(saveRef, { premiumGems: admin.firestore.FieldValue.increment(-COST) });
    t.update(geodeRef, { unlockTimeMs: Date.now() }); // lista inmediatamente
  });

  return { success: true };
});

// ────────────────────────────────────────────────────────────────────────────
// verifyPurchase — verifica recibo de Google Play y otorga gemas
// ────────────────────────────────────────────────────────────────────────────
export const verifyPurchase = functions.https.onCall(async (data, context) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Login required");
  const uid           = context.auth.uid;
  const purchaseToken = data.purchaseToken as string;
  const sku           = data.sku as string;

  const gemsMap: Record<string, number> = {
    "gems_100":  100,
    "gems_500":  500,
    "gems_2000": 2000,
  };

  const gems = gemsMap[sku];
  if (!gems) throw new functions.https.HttpsError("invalid-argument", "SKU desconocido");

  // TODO: Verificar purchaseToken con Google Play Developer API
  // Por ahora: simular verificación exitosa
  // En producción: llamar a googleapis.com/androidpublisher/v3/...

  const saveRef = db.collection("SaveData").doc(uid);
  await saveRef.update({
    premiumGems: admin.firestore.FieldValue.increment(gems),
  });

  // Registrar la transacción para auditoría
  await db.collection("Transactions").add({
    uid,
    purchaseToken,
    sku,
    gemsGranted: gems,
    timestamp:   admin.firestore.FieldValue.serverTimestamp(),
  });

  return { gemsGranted: gems };
});

// ── Helpers ────────────────────────────────────────────────────────────────

function generateItem(rarity: string): Record<string, unknown> {
  const itemTypes = ["LENS", "DRONE", "MULTIPLIER", "COINS_BONUS"];
  const itemType  = itemTypes[Math.floor(Math.random() * itemTypes.length)];
  const itemId    = `item_${Date.now()}_${Math.random().toString(36).slice(2)}`;

  const valueMap: Record<string, number> = {
    COMMON: 1.1, UNCOMMON: 1.3, RARE: 1.6, EPIC: 2.0, LEGENDARY: 5.0
  };

  return {
    itemId,
    itemType,
    rarity,
    quantity:    1,
    displayName: `${rarity} ${itemType}`,
    value:       valueMap[rarity] ?? 1.1,
  };
}

