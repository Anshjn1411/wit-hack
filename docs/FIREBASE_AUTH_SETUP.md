# Fix Firebase Auth: CONFIGURATION_NOT_FOUND / reCAPTCHA

If you see in Logcat:

- `CONFIGURATION_NOT_FOUND`
- `RecaptchaAction(action=signInWithPassword) with exception - An internal error has occurred`
- `Logging in with empty reCAPTCHA token`

Firebase Auth cannot verify your app because **your app’s SHA-1 and SHA-256 are not registered** in the Firebase project. Fix it as below.

---

## 1. Get your debug SHA-1 and SHA-256

In a terminal (macOS/Linux), run:

```bash
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
```

Or on Windows:

```bash
keytool -list -v -keystore %USERPROFILE%\.android\debug.keystore -alias androiddebugkey -storepass android -keypass android
```

In the output, copy:

- **SHA1:** line (e.g. `AA:BB:CC:...`)
- **SHA-256:** line (e.g. `AA:BB:CC:...`)

---

## 2. Add fingerprints in Firebase Console

1. Open [Firebase Console](https://console.firebase.google.com) → your project.
2. Go to **Project settings** (gear icon).
3. Under **Your apps**, select your **Android app** (package `dev.ansh.withack`).
4. Click **Add fingerprint**.
5. Add **SHA-1**: paste the SHA1 value → Save.
6. Click **Add fingerprint** again.
7. Add **SHA-256**: paste the SHA-256 value → Save.

---

## 3. (Optional) Re-download google-services.json

- In the same **Project settings** → **Your apps** → Android app, click **Download google-services.json**.
- Replace the file in your project:  
  `composeApp/google-services.json`

---

## 4. Rebuild and run

- Clean and rebuild the app, then run again.
- Wait 1–2 minutes after adding fingerprints if it still fails (Firebase can take a moment to apply changes).

After this, email/password sign-in and sign-up should work without `CONFIGURATION_NOT_FOUND`.

---

## Still getting CONFIGURATION_NOT_FOUND after adding SHA?

If you already added SHA-1 and SHA-256 and still see the error, try the following.

### 1. Confirm project and app identity

- **Package name:** In Firebase Console → Project settings → Your apps, the Android app **package name** must be exactly `dev.ansh.withack` (same as in your app’s `build.gradle`).
- **Same project:** The `google-services.json` in `composeApp/` must be the one downloaded from **this** Firebase project (the same where you added the SHA). If you have multiple projects, re-download from the correct project and replace the file.
- **Rebuild:** After changing `google-services.json`, do **Build → Clean Project**, then **Build → Rebuild Project**, and run again.

### 2. Enable APIs in Google Cloud Console

Firebase uses Google Cloud under the hood. The reCAPTCHA / app verification flow can fail with `CONFIGURATION_NOT_FOUND` if the right APIs are not enabled.

1. Open [Google Cloud Console](https://console.cloud.google.com).
2. Select the **same project** as your Firebase project (Firebase project name = Google Cloud project name).
3. Go to **APIs & Services → Library**.
4. Search and **enable** (if not already):
   - **Identity Toolkit API** (used by Firebase Auth)
   - **reCAPTCHA Enterprise API** (used for app verification)
5. Wait a few minutes and try sign-in again.

### 3. Use the deep logs to see the exact error

The app now logs detailed auth errors to Logcat under the tag **`FirebaseAuth`**.

In Android Studio Logcat:

1. Filter by tag: `FirebaseAuth`.
2. Reproduce the issue (try sign-in or sign-up).
3. Check for lines like:
   - `[signInWithEmail] FAILED: ...` – top-level exception message.
   - `exceptionClass=...` – the Java/Kotlin exception class.
   - `firebaseErrorCode=...` – if it’s a `FirebaseAuthException`, the Firebase error code.
   - `cause[0]=...`, `cause[1]=...` – chained causes (often where the real error is).

Use these to see whether the failure is:

- **CONFIGURATION_NOT_FOUND** – still app verification / reCAPTCHA config (project, SHA, or APIs as above).
- **invalid-api-key** or **api-not-enabled** – wrong project or API not enabled in Google Cloud.
- **network** – connectivity or backend issue.

### 4. Emulator vs physical device

- On **emulator**, app verification can be flaky. If possible, test on a **physical device** with the same debug build (same SHA added in Firebase).
- Make sure the device/emulator has a working internet connection and can reach Google (no strict firewall blocking `googleapis.com` or Firebase).

### 5. Wait and retry

- After adding SHA or enabling APIs, changes can take **5–10 minutes** to apply. Try again after a short wait.
- If you use **App Check** or **reCAPTCHA Enterprise** in the same project, ensure they are set up for the same Android app (same package and SHA).

---

## Release builds

For release (e.g. Play Store), add the **release** keystore’s SHA-1 and SHA-256 the same way:

```bash
keytool -list -v -keystore /path/to/your/release.keystore -alias your-alias
```

Add those two fingerprints to the same Android app in Firebase.
