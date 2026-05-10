# 🌌 DEVORADOR CÓSMICO

Juego Idle/Gacha para Android (iOS en roadmap). Un láser orbital destruye capas planetarias generando Monedas Cósmicas, con sistema de Prestigio e integración Firebase.

---

## 🗂️ Estructura del Proyecto

```
app/src/main/java/com/cosmicdevour/thegame/
│
├── CosmicApp.kt                   # Application class (Firebase init)
│
├── core/                          # 🎮 LÓGICA DE NEGOCIO — sin Android
│   ├── GameEngine.kt              # Orquestador + game loop (coroutine)
│   ├── LaserSystem.kt             # DPS, sobrecarga, mejoras de lente
│   ├── PlanetSystem.kt            # Daño por capa, generación de planeta
│   ├── PrestigeSystem.kt          # Reinicio, multiplicador x100
│   ├── CurrencyManager.kt         # Monedas cósmicas (NO gemas)
│   └── model/
│       ├── PlayerData.kt          # Datos del jugador (fuente de verdad)
│       ├── Planet.kt              # Estado del planeta activo
│       ├── Laser.kt               # Estado del láser
│       ├── Geode.kt               # Geoda con tiempo servidor
│       └── InventoryItem.kt       # Ítem del inventario
│
├── gacha/
│   └── GachaManager.kt            # Geodas, timers servidor, drop RNG
│
├── backend/                       # ☁️ FIREBASE
│   ├── AuthManager.kt             # Login anónimo + Google
│   ├── SaveDataManager.kt         # Firestore read/write (gemas: read-only)
│   ├── ServerTimeManager.kt       # Hora NTP via Cloud Function
│   └── CloudFunctionManager.kt    # Anti-cheat: abrir geoda, prestigio, IAP
│
├── security/
│   └── AntiCheatValidator.kt      # Validaciones pre-backend en cliente
│
├── monetization/
│   ├── IAPManager.kt              # Google Play Billing v6
│   └── AdsManager.kt             # AdMob recompensado
│
└── ui/
    ├── MainActivity.kt            # Single-Activity host
    ├── GameFragment.kt            # Pantalla principal + tap hold
    ├── InventoryFragment.kt       # Geodas (TODO Fase 5)
    ├── ShopFragment.kt            # IAP (TODO Fase 6)
    └── viewmodel/
        └── GameViewModel.kt       # Puente Engine ↔ UI + sync periódico
```

---

## 🚀 Hoja de Ruta

| Fase | Estado      | Descripción                          |
|------|-------------|--------------------------------------|
| 1    | ✅ COMPLETA  | Estructura de carpetas y esqueleto   |
| 2    | 🔜 Pendiente | Core Idle Mechanics (láser + daño)   |
| 3    | 🔜 Pendiente | Sistema de Prestigio                 |
| 4    | 🔜 Pendiente | Backend, Auth y Save Data            |
| 5    | 🔜 Pendiente | Sistema Gacha y Tiempo Real          |
| 6    | 🔜 Pendiente | Monetización e IAP                   |

---

## 🔐 Reglas de Seguridad

1. **Las gemas NUNCA se modifican en el cliente.** Solo Cloud Functions.
2. **El tiempo de apertura de geodas se valida contra el servidor NTP.**
3. **Las compras IAP se verifican server-side** antes de otorgar gemas.
4. **El cliente envía acciones; el backend valida si son lógicas.**

---

## ⚙️ Setup

1. Crear proyecto en [Firebase Console](https://console.firebase.google.com)
2. Descargar `google-services.json` y colocarlo en `/app/`
3. Habilitar Firebase Auth (anónimo + Google), Firestore y Functions
4. Reemplazar el `APPLICATION_ID` de AdMob en `AndroidManifest.xml`
5. Ejecutar: `./gradlew assembleDebug`

---

## 🧪 Tests

```bash
./gradlew test          # Tests unitarios (sin Android)
./gradlew connectedTest # Tests de integración (requiere emulador)
```

