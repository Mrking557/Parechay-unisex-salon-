# Deployment & Operations Guide — Polite Unisex Salon

## 1. First-Time Salon Owner Setup (Raj Thakur)

1. Install the APK on your Android phone (`polite-unisex-salon-debug.apk` or signed release APK).
2. Tap **Sign in with Google** and select `rajt76212@gmail.com` (bootstrapped as Super Admin in `firestore.rules`).
3. Complete your owner profile (Full Name: **Raj Thakur**, official mobile number).
4. In the **Admin Command Center**, tap **Initialize Team & Services** once to seed:
   - The 5 management/service team records (`Raj Thakur`, `Thomas Bhantawa`, `Sara Lamichhane`, `Surya Gurung`, `Anish Subedi`).
   - Default unisex salon services priced in **NPR**.
5. Tap **Salon Settings** and enter your official **Owner Phone** and **WhatsApp Number (`+977...`)**, salon address, visits required for a free haircut, and loyalty points per visit.

---

## 2. Assigning Staff Roles

After **Thomas Bhantawa**, **Sara Lamichhane**, **Surya Gurung**, and **Anish Subedi** install the app and sign in with Google:
1. Raj Thakur opens **Customers** tab in the Admin panel.
2. Tap **Approve** if pending, then tap **Role**.
3. Assign the matching role (`Assistant Hairstylist`, `Assistant Beautician`, `Manager`, or `CEO`).
4. Each member's app immediately switches to their role-specific dashboard in real time.

---

## 3. Deploying Firestore Security Rules Manually

If you update `firestore.rules` locally:
```bash
npm install -g firebase-tools
firebase login
firebase deploy --only firestore:rules --project gen-lang-client-0393057582
```
Verify rules before deploying:
```bash
firebase emulators:exec --only firestore --project demo-no-project "node --test firestore.test.js"
```

---

## 4. Generating a Play Store Release Keystore & Signed Build

1. Create an upload keystore (keep it safe & **never commit it** to GitHub):
   ```bash
   keytool -genkeypair -v -keystore my-upload-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
   ```
2. Base64-encode the keystore and save as GitHub Secret `RELEASE_KEYSTORE_BASE64`:
   ```bash
   base64 -w 0 my-upload-key.jks
   ```
3. Add `STORE_PASSWORD` and `KEY_PASSWORD` in GitHub **Settings → Secrets and variables → Actions**.
4. Register the **release SHA-1 & SHA-256** fingerprints in the **Firebase Console → Project Settings → Android App** so Google Sign-In works in Play Store builds.
5. Push a release tag (`git tag v1.0.0 && git push origin v1.0.0`) to automatically publish the APK under **GitHub Releases**.
6. For Google Play Store `.aab` bundles, run:
   ```bash
   export KEYSTORE_PATH=/path/to/my-upload-key.jks
   export STORE_PASSWORD=...
   export KEY_PASSWORD=...
   ./gradlew :app:bundleRelease
   ```

---

## 5. Enabling Optional External Services

These features require external provider setup in the Firebase Console:

- **SMS Mobile OTP**: Enable **Phone Authentication** under Firebase Auth → Sign-in method (and optionally integrate a verified Nepal SMS gateway such as Sparrow SMS or Twilio via Cloud Functions).
- **Background Push Notifications (FCM)**: Enable **Firebase Cloud Messaging** in the Firebase Console, add `firebase-messaging` dependency, and trigger notifications on `notifications` document creation via Cloud Functions.
- **Cloud Profile Photo Storage**: Enable **Firebase Storage** in the Firebase Console to persist customer-selected photos across devices (currently the app saves Google profile photos in Firestore and uses the zero-permission Android Photo Picker for local preview).
- **Companion Web / iOS App**: Connect any React/Next.js web app or Capacitor/iOS client to the same Firebase project (`gen-lang-client-0393057582`) and named Firestore database (`ai-studio-android-politeun-7c17b2aa-e3c1-46f8-91e4-49fce1f435c6`). All collections, permissions, and double-booking `/slot_locks` work identically across platforms.

---

## 6. Customer Android APK Installation Instructions

1. Download `polite-unisex-salon-release.apk` (or `debug.apk`) from **GitHub Releases**.
2. Open the downloaded `.apk` file on your Android phone.
3. If prompted, allow **Install unknown apps** for your browser/file manager.
4. Open **Polite Unisex Salon**, tap **Sign in with Google**, enter your full name and `+977` mobile number, and wait for approval from Raj Thakur.
