# ⚡ PowerVault — Virtual Power Token System

> **Disclaimer:** This is a fully virtual simulation for learning/demo purposes.
> It is **not affiliated** with KPLC, Kenya Power, or any real utility company.

---

## 📐 Architecture Overview

```
com.powervault/
├── data/
│   ├── AuthRepository.kt        — Firebase Auth + Firestore user CRUD
│   └── PaymentRepository.kt     — Payment sim, token gen, device locking
├── di/
│   └── FirebaseModule.kt        — Hilt DI: FirebaseAuth, Firestore
├── domain/
│   └── Models.kt                — PVUser, PowerPlan, Payment, PowerToken, Result<T>
├── ui/
│   ├── auth/
│   │   ├── AuthViewModel.kt     — Sign in / sign up / auth state
│   │   └── AuthScreen.kt        — Login + register UI
│   ├── dashboard/
│   │   └── DashboardScreen.kt   — Home: active token, stats, quick actions
│   ├── payment/
│   │   ├── PaymentViewModel.kt  — Payment + token orchestration
│   │   └── PaymentScreen.kt     — Plan picker, checkout, processing, success
│   ├── token/
│   │   └── TokensScreen.kt      — Full token history with details
│   ├── components/
│   │   └── Components.kt        — PVButton, PVTextField, GlowCard, StatusBadge…
│   └── theme/
│       ├── Color.kt             — PVColors design system
│       ├── Typography.kt        — Typography scale
│       └── Theme.kt             — MaterialTheme setup
├── Navigation.kt                — NavHost, screen routes
├── MainActivity.kt
└── PowerVaultApplication.kt    — @HiltAndroidApp
```

---

## 🔐 Token Security Model

### Single-Device Lock
Each token is **cryptographically bound** to the device that generated it:
1. `android.provider.Settings.Secure.ANDROID_ID` is used as device fingerprint
2. Before generating a token, **two checks** are run:
   - Is there an active token already on **this device** for this user?
   - Does this user have an active token on **any other device**?
3. Both checks fail hard — only one active token per user, per device, at a time
4. The `deviceId` is stored in Firestore and enforced in security rules too

### Token Format
```
Secure random (java.security.SecureRandom) → 16 digits → formatted as XXXX-XXXX-XXXX-XXXX
```

### Firestore Security Rules
- Users can only access their own documents
- Tokens can only be **created** with `status = ACTIVE`
- Tokens can only be **updated** to `status = REVOKED` — no other fields can change
- Payments are immutable after creation

---

## 🚀 Setup Instructions

### 1. Firebase Project
1. Go to [console.firebase.google.com](https://console.firebase.google.com)
2. Create a new project called **PowerVault**
3. Enable **Authentication → Email/Password**
4. Enable **Firestore Database** (start in production mode)
5. Add an **Android app** with package name `com.powervault`
6. Download `google-services.json` → place in `app/`

### 2. Deploy Firestore Rules
```bash
firebase login
firebase init firestore   # select your project
# Copy firestore.rules and firestore.indexes.json (already in repo root)
firebase deploy --only firestore
```

### 3. Build in Android Studio
1. Open the project root in Android Studio Hedgehog or later
2. Sync Gradle
3. Run on a device or emulator (API 26+)

---

## 🎨 Design System

| Token | Value |
|-------|-------|
| Background | `#0A0C10` |
| Surface | `#111318` |
| Primary (Cyan) | `#00D4FF` |
| Secondary (Amber) | `#FFB020` |
| Success (Green) | `#00E676` |
| Error (Red) | `#FF4F5E` |
| Typography | System SansSerif (replace with **Space Grotesk** + **IBM Plex Mono** in production) |

---

## 💡 Plans

| Plan | Units | Price (KSh) | Validity |
|------|-------|-------------|----------|
| Starter | 50 kWh | 500 | 7 days |
| Home | 200 kWh | 1,800 | 30 days |
| Premium | 500 kWh | 4,000 | 30 days |
| Business | 1,500 kWh | 10,000 | 30 days |

---

## 📦 Key Dependencies

| Library | Purpose |
|---------|---------|
| Jetpack Compose BOM 2024.08 | UI framework |
| Firebase Auth + Firestore | Auth & real-time database |
| Hilt 2.51 | Dependency injection |
| Navigation Compose | Screen routing |
| Kotlin Coroutines + Flow | Async + reactive state |

---

## ⚠️ Production Checklist

- [ ] Replace payment simulation with real M-Pesa STK Push (Daraja API)
- [ ] Add server-side token generation (Cloud Function) to prevent client bypass
- [ ] Replace `ANDROID_ID` fingerprint with a more robust device attestation (SafetyNet / Play Integrity)
- [ ] Add biometric confirmation before token display
- [ ] Enable Firestore offline persistence
- [ ] Add Firebase Crashlytics + Analytics
- [ ] Replace system fonts with custom font files (Space Grotesk, IBM Plex Mono)
