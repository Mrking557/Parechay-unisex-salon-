# PARECHAY Unisex Salon — Smart Salon App (Android)

**Your Style, Our Priority** — A production-ready **Android (Kotlin + Jetpack Compose + Material 3)** salon booking, digital loyalty, and management ecosystem powered by **Firebase Authentication (Google Sign-In)** and **Cloud Firestore** real-time synchronization.

- **Theme**: Premium Obsidian Black & Champagne Gold
- **Currency**: Nepalese Rupees (`NPR`)
- **Time Zone**: `Asia/Kathmandu`
- **Languages**: Live bilingual **English** & **Nepali (नेपाली)**
- **Package / Application ID**: `com.aistudio.politesalon.krtsvx`

---

## Team Roles & Permissions

| Member | Role Key | Title | Access Level |
| :--- | :--- | :--- | :--- |
| **Raj Thakur** | `admin` | Owner / Super Admin (`rajt76212@gmail.com`) | Full control: approvals, roles, customers, bookings, vouchers, services, loyalty points, finance, settings |
| **Anish Subedi** | `ceo` | CEO | Executive overview, revenue vs expense analytics, P&L chart, CSV report export |
| **Surya Gurung** | `manager` | Manager | Daily operations, staff attendance, appointment monitoring, income & expense recording |
| **Thomas Bhantawa** | `stylist` | Assistant Hairstylist | Assigned hair appointments, customer notes, work schedule |
| **Sara Lamichhane** | `beautician` | Assistant Beautician | Assigned beauty appointments, service records, work schedule |
| Customers | `customer` | Registered Member | Account approval gate, online booking, VIP loyalty card, vouchers, notifications, WhatsApp contact |

---

## Core Features

### Customer App
- **Google Sign-In** via Jetpack Credential Manager (`GetSignInWithGoogleOption`).
- **Registration & Admin Approval Gate**: New accounts submit full name, Nepal mobile number (`+977`), and optional birth date; status starts `pending` and immediately pushes an `approval_request` alert to Raj Thakur. The screen auto-unlocks in real time once approved.
- **5-Step Online Appointment Booking**: Service → Specialist → Date (`Asia/Kathmandu`) → Live Available Time Slot → Voucher & Price Summary. Uses an atomic Firestore transaction on `/slot_locks/{lockKey}` to prevent double bookings across all devices.
- **My Appointments & Feedback**: Live status updates, cancellation (releases slot lock), and 1–5 star visit rating & feedback.
- **Digital VIP Loyalty Card**: Unique ID (`PUS-XXXXXX`), Bronze/Silver/Gold/Platinum tiers, free haircut visit progress bar, birthday bonus status, and immutable points history ledger.
- **Vouchers & Monthly Offers**: Active promo codes with one-tap copy and instant checkout discount calculation.
- **Profile & Communication**: Zero-permission Android Photo Picker preview, EN/NE toggle, and direct WhatsApp support launcher.

### Admin, Manager, CEO & Staff Panels
- **Admin Command Center (Raj Thakur)**: One-tap initial team & NPR service menu seeding, Salon Config (owner phone, WhatsApp number, loyalty rules), approve/reject/suspend/remove accounts, assign staff roles, manual loyalty adjustments, free haircut & birthday rewards, voucher creator with promo broadcast to all customers.
- **Operations & Finance (Surya Gurung & Anish Subedi)**: Daily/monthly income & expense ledger (`cash`, `eSewa`, `Khalti`, `Fonepay`, `card`), staff-wise sales breakdown, native Compose `Canvas` Income vs Expense chart, downloadable/shareable CSV reports, and daily staff attendance tracking.
- **Staff Workspace (Thomas Bhantawa & Sara Lamichhane)**: Live assigned appointments queue, work schedule, notes, and completion controls.

---

## Project Structure

```text
.
├── .github/workflows/
│   ├── build-apk.yml          # Automated APK build, unit tests & GitHub Releases
│   └── firestore-rules.yml    # Automated Firestore security rules verification
├── app/
│   ├── build.gradle.kts       # Android app module config (AGP 9.1.1, Compose, Firebase)
│   ├── google-services.json   # Firebase Android app configuration
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/
│       │   │   ├── MainActivity.kt
│       │   │   ├── auth/GoogleAuthHelper.kt
│       │   │   ├── data/
│       │   │   │   ├── FirestoreErrorHandler.kt
│       │   │   │   ├── SalonModels.kt
│       │   │   │   ├── SalonRepository.kt
│       │   │   │   └── SalonSeedData.kt
│       │   │   ├── ui/
│       │   │   │   ├── components/LuxuryComponents.kt
│       │   │   │   ├── screens/
│       │   │   │   │   ├── AdminDashboardScreens.kt
│       │   │   │   │   ├── AuthAndOnboardingScreens.kt
│       │   │   │   │   ├── CustomerHomeAndBookingScreens.kt
│       │   │   │   │   ├── CustomerLoyaltyAndProfileScreens.kt
│       │   │   │   │   └── ManagementAndStaffScreens.kt
│       │   │   │   └── theme/{Color,Theme,Type}.kt
│       │   │   ├── util/SalonFormatters.kt
│       │   │   └── viewmodel/SalonViewModel.kt
│       │   └── res/
│       │       ├── drawable/  # Custom app icon emblem, hero & loyalty artwork
│       │       ├── font/      # Playfair Display & Plus Jakarta Sans (.ttf)
│       │       └── values/    # strings.xml, themes.xml, firebase_applet_config.xml
│       └── test/              # JUnit & Robolectric unit tests
├── firebase-blueprint.json    # Firestore schema intermediate representation
├── firebase.json              # Single-database Firestore emulator config
├── firestore.rules            # Zero-trust role-based Firestore security rules
├── firestore.test.js          # Node @firebase/rules-unit-testing suite
├── DEPLOYMENT.md              # APK install, Play Store, SMS OTP & FCM setup guide
└── settings.gradle.kts
```

---

## Automated APK Build & GitHub Releases

Every push to `main` runs `.github/workflows/build-apk.yml`:
1. Compiles the project with **JDK 21** and runs `:app:testDebugUnitTest`.
2. Builds `polite-unisex-salon-debug.apk` (and `polite-unisex-salon-release.apk` when signing secrets are set).
3. Uploads APK artifacts to the workflow run under **Actions → Artifacts**.
4. Automatically creates a **GitHub Release** with downloadable APKs when you push a version tag:
   ```bash
   git tag v1.0.0
   git push origin v1.0.0
   ```
   Or trigger **Actions → Build & Release Android APK → Run workflow** with `create_release = true`.

### Optional GitHub Repository Secrets
Add under **Settings → Secrets and variables → Actions** for signed release APKs:
- `RELEASE_KEYSTORE_BASE64`: Base64-encoded `.jks` upload keystore
- `STORE_PASSWORD`: Keystore password
- `KEY_PASSWORD`: Upload key password
- `GOOGLE_SERVICES_JSON_BASE64`: Optional if you choose not to commit `app/google-services.json`

---

## Local Build & Testing

### Prerequisites
- Android Studio (latest) or JDK 21 + Android SDK (API 37)
- Node.js 20+ & Firebase CLI (only for Firestore rules testing)

### Commands
```bash
# Run unit tests
./gradlew :app:testDebugUnitTest

# Build Debug APK locally
./gradlew :app:assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk

# Verify Firestore security rules against emulator
firebase emulators:exec --only firestore --project demo-no-project "node --test firestore.test.js"
```

---

## Download as ZIP or Clone

- **ZIP Download**: On GitHub, click **Code → Download ZIP**, extract, and open the root folder in Android Studio.
- **Clone**:
  ```bash
  git clone https://github.com/<your-username>/<your-repo>.git
  cd <your-repo>
  ```

---

## External Integrations & Companion Web App Notes

This repository contains the complete native **Android app** and **Cloud Firestore backend schema/rules**. See [`DEPLOYMENT.md`](./DEPLOYMENT.md) for configuring:
1. Official owner phone / WhatsApp number (**Raj Thakur**) inside **Admin → Salon Settings**.
2. **SMS OTP / Firebase Phone Auth** (via Firebase Console + local SMS gateway such as Sparrow SMS / Twilio).
3. **Firebase Cloud Messaging (FCM)** for background push notifications when the app is closed.
4. **Firebase Storage** for cloud-synced customer profile photos.
5. **Companion Web / iOS Client**: Any React/Next.js or Flutter web client can connect directly to the exact same Firestore database ID (`app/src/main/res/values/firebase_applet_config.xml`) and inherit all role-based security rules automatically.
