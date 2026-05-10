# 🌌 DEVORADOR CÓSMICO

Juego Idle/Gacha para Android (iOS en roadmap). Un láser orbital destruye capas planetarias generando Monedas Cósmicas, con sistema de Prestigio e integración Firebase.

> **Estado:** ✅ Todas las fases completadas — listo para conectar Firebase y compilar.

---

## 🗂️ Estructura del Proyecto

```
theGame/
├── app/                               # Módulo Android
│   └── src/main/java/com/cosmicdevour/thegame/
│       ├── CosmicApp.kt               # Application entry point
│       ├── core/                      # 🎮 Lógica de negocio pura (sin Android)
│       │   ├── GameEngine.kt          # Game loop coroutine (10 ticks/seg)
│       │   ├── LaserSystem.kt         # DPS, sobrecarga, adBoost, mejoras
│       │   ├── PlanetSystem.kt        # Daño por capa, progreso offline (cap 12h)
│       │   ├── PrestigeSystem.kt      # Reinicio, multiplicador ×100 acumulado
│       │   ├── CurrencyManager.kt     # Monedas cósmicas (NUNCA gemas)
│       │   └── model/                 # PlayerData, Planet, Laser, Geode, InventoryItem
│       ├── gacha/
│       │   └── GachaManager.kt        # Drop RNG rareza + apertura vía servidor
│       ├── backend/
│       │   ├── AuthManager.kt         # Login anónimo + Google (vincular cuenta)
│       │   ├── SaveDataManager.kt     # Firestore (gemas: read-only en cliente)
│       │   ├── ServerTimeManager.kt   # NTP vía Cloud Function (caché 30s)
│       │   ├── CloudFunctionManager.kt# Anti-cheat: geoda, prestigio, IAP
│       │   └── dto/SaveDataDto.kt     # DTO sin premiumGems
│       ├── security/
│       │   └── AntiCheatValidator.kt  # Validaciones pre-backend
│       ├── monetization/
│       │   ├── IAPManager.kt          # Google Play Billing v6
│       │   └── AdsManager.kt          # AdMob rewarded (precarga automática)
│       └── ui/
│           ├── MainActivity.kt        # Single-Activity host
│           ├── GameFragment.kt        # Tap-hold, barra por capa, mejora láser
│           ├── InventoryFragment.kt   # RecyclerView geodas + timers servidor
│           ├── ShopFragment.kt        # IAP + anuncio recompensado
│           ├── dialog/PrestigeDialogFragment.kt  # Diálogo con proyección
│           ├── adapter/GeodeAdapter.kt           # RecyclerView adapter
│           └── viewmodel/             # GameViewModel, InventoryViewModel, ShopViewModel
├── firebase/                          # ☁️ Backend
│   ├── firestore.rules                # Reglas de seguridad (premiumGems protegido)
│   ├── firebase.json                  # Config emuladores
│   └── functions/src/index.ts        # Cloud Functions: getServerTime, confirmPrestige,
│                                      #   openGeode, skipGeodeTimer, verifyPurchase
└── app/src/test/                      # 18 Tests unitarios (sin Android)
```

---

## ✅ Hoja de Ruta — Estado Final

| Fase | Estado       | Descripción                          | Commits |
|------|--------------|--------------------------------------|---------|
| 1    | ✅ COMPLETA   | Estructura y esqueleto               | 2       |
| 2    | ✅ COMPLETA   | Core Idle Mechanics + progreso offline | 1     |
| 3    | ✅ COMPLETA   | Sistema de Prestigio                 | 1       |
| 4    | ✅ COMPLETA   | Backend, Auth y Save Data            | 1       |
| 5    | ✅ COMPLETA   | Sistema Gacha y Tiempo Real          | 1       |
| 6    | ✅ COMPLETA   | Monetización e IAP                   | 1       |

---

## 🔐 Reglas de Seguridad (Anti-Cheat)

| Regla | Implementación |
|---|---|
| **Gemas solo en servidor** | `CurrencyManager` no toca `premiumGems`. `SaveDataDto` no incluye el campo. Firestore rules bloquean escritura del cliente. |
| **Tiempo anti-trampa** | `ServerTimeManager` obtiene hora vía Cloud Function `getServerTime`. Caché de 30s. Fallback controlado. |
| **IAP verificado server-side** | `verifyPurchase` en Cloud Functions valida el `purchaseToken` con Google Play antes de sumar gemas. |
| **Prestigio validado** | `confirmPrestige` en Cloud Functions verifica el estado antes de aplicar el multiplicador. |
| **Validaciones pre-envío** | `AntiCheatValidator` detecta valores imposibles antes de enviar a Firestore. |

---

## ⚙️ Setup Paso a Paso

### 1. Firebase
```bash
# Ir a https://console.firebase.google.com
# Crear proyecto → Añadir app Android (package: com.cosmicdevour.thegame)
# Descargar google-services.json → colocar en /app/
# Activar: Authentication (Anónimo + Google), Firestore, Functions
```

### 2. Desplegar Cloud Functions
```bash
cd firebase/functions
npm install
npm run build
cd ..
firebase deploy --only functions,firestore:rules
```

### 3. AdMob
```
# En AndroidManifest.xml reemplazar:
# ca-app-pub-XXXXXXXXXXXXXXXX~XXXXXXXXXX
# con tu Application ID real de AdMob
```

### 4. Compilar
```bash
# En Android Studio: Build > Make Project
# O desde terminal (requiere JAVA_HOME configurado):
./gradlew assembleDebug
```

---

## 🧪 Ejecutar Tests

```bash
./gradlew test        # 18 tests unitarios (sin emulador)
./gradlew connectedAndroidTest  # tests de integración (requiere emulador)
```

---

## 🌿 Ramas Git

```
main                          ← rama principal (producción)
fase/1-estructura-proyecto    ← Fase 1
fase/2-core-idle-mechanics    ← Fase 2
fase/3-sistema-prestigio      ← Fase 3
fase/4-backend-auth-savedata  ← Fase 4
fase/5-gacha-tiempo-real      ← Fase 5
fase/6-monetizacion-iap       ← Fase 6
```

---

## 📌 Para subir a GitHub

> El push requiere autenticación. Usa un **Personal Access Token** de GitHub:

```powershell
# 1. Crear token en: GitHub → Settings → Developer settings → Personal access tokens
# 2. Ejecutar en PowerShell:
git remote set-url origin https://TU_USUARIO:TU_TOKEN@github.com/GabrielDomHid/theGame.git
git push origin main
git push origin --all    # empuja todas las ramas de fase
git push origin --tags   # empuja los tags
```
