## BioShield – Personal Safety System

BioShield is a **mobile-based personal safety system** that lets users:

- **Send instant distress (SOS) alerts**
- **Share live locations** with trusted contacts
- **Find nearby safe zones & police help**
- **Reach trusted community volunteers**
- **Run health checks with automatic SOS escalation**

All of this is backed by a **Node.js + MongoDB** backend and a **Compose Multiplatform** (Kotlin) app, with **Firebase Auth** and **Firebase Cloud Messaging (FCM)** for secure login and real-time alerts.

---

## Problem statement

> Build a mobile-based personal safety system that empowers users to send instant distress alerts, share live locations, and access nearby safe zones, police help, and trusted volunteers using real-time community-driven data.

BioShield is a complete implementation of this problem, with extra health-based safety and strong observability (deep logging on app and API).

---

## Feature overview

### 1. Core safety flows

- **Manual SOS (big red button)**
  - From the **Dashboard**, the user taps a large red **SOS** button.
  - A **confirmation screen** appears to avoid accidental taps.
  - After confirmation, a **5-second countdown** starts:
    - UI shows “SOS will be sent in X seconds…” with a **Cancel SOS** button.
    - If the user cancels during the countdown → **no alert is sent**.
    - If they do nothing → the app:
      - Fetches **current GPS location**.
      - Calls the backend `/trigger-sos` API with the coordinates.
      - Shows feedback: “Alert sent to N contact(s).”

- **FCM emergency notification**
  - Backend looks up all **emergency members** of the user and gathers their FCM tokens.
  - Sends a **high-priority FCM notification**:
    - Title: `🚨 Emergency Alert`
    - Body: `<User Name> triggered SOS. Tap to view location.`
    - Data: `mapsUrl`, `lat`, `lng`, `timestamp`, and type `sos`.
  - On Android, `BioShieldMessagingService`:
    - Builds a system notification with high priority.
    - Clicking it opens Google Maps to the provided location.

- **Alert history**
  - Every SOS is stored in `AlertHistory` (MongoDB) with:
    - `userId`, `location { lat, lng }`, `timestamp`, `status` (`triggered` or `resolved`).
  - In the app, **Alert History** shows:
    - Status icon (`🚨 triggered` / `resolved`)
    - Time
    - A link **“Open location in Maps”** (taps out to maps via `platformOpenUrl`).

- **“I’m safe” check-in**
  - Backend exposes `POST /alerts/:id/resolve` to mark an alert as **resolved**.
  - In **Alert History**:
    - If the latest alert has status `triggered`, the user sees:
      - A message that the latest alert is still active.
      - A button **“I’m safe – mark latest alert as resolved”**.
    - Tapping it:
      - Calls `/alerts/:id/resolve`.
      - Reloads the alert list and updates the status to `resolved`.

### 2. Health-based safety (manual for now, device-ready later)

- **Health check screen**
  - A dedicated **Health check** screen from the Dashboard where the user can manually enter:
    - **Heart rate** (bpm) – required.
    - **Systolic BP** (optional).
    - **Diastolic BP** (optional).

- **Simple interpretation rules**
  - Heart rate **normal** if: `50 ≤ bpm ≤ 110`.
  - Blood pressure **normal** (if both provided) if:
    - `90 ≤ systolic ≤ 140`
    - `60 ≤ diastolic ≤ 90`
  - If readings are normal → user gets a friendly “within normal range” message.

- **Abnormal reading → “Are you OK?” flow**
  - If any reading looks abnormal:
    - The screen explains that:
      - A **notification will ask “Are you OK?”**.
      - If the user does **not** answer **within 10 seconds**, the system will auto-trigger SOS.
    - The app calls `triggerHealthAlertFlow()` (multiplatform `expect/actual`):
      - On Android:
        - Shows a **local notification**:
          - Title: `Health alert`
          - Text: `Your heart reading looks abnormal. Are you OK?`
          - Action button: **“I’m OK”**.
        - Marks a flag in SharedPreferences that a health alert is active.
        - Starts a **10-second background timer**:
          - If the user taps **“I’m OK”** in time:
            - `HealthAlertReceiver` clears the flag and cancels the notification.
            - **No SOS is sent.**
          - If there is **no response** in 10 seconds:
            - Reads JWT token from `SessionStore`.
            - Reads current GPS location via `LocationHelper`.
            - Calls `/trigger-sos` exactly like the manual SOS button.
            - Logs success/failure with `AppLogger`.

This health system is deliberately **manual-input for now**, but the same flow can later be triggered from wearables (bands, rings, watches) by feeding in heart rate/BP automatically.

### 3. Nearby & help

- **Nearby safe zones**
  - Backend has a `SafeZone` model with location, type (`hospital`, `police`, `community`, etc.), address, and phone.
  - `/safe-zones` endpoint:
    - Public (no auth).
    - Can filter by `lat`, `lng`.
  - In the app:
    - **Safe Zones** screen requests current location (when allowed) and calls `getSafeZones(lat, lng)`.
    - Lists safe zones with appropriate emoji:
      - `🏥` for hospital.
      - `🚔` for police.
      - `🏠` for community.
      - `📍` otherwise.
    - Tapping a card:
      - Opens Google/Apple Maps at that location via `platformOpenUrl("https://www.google.com/maps?q=lat,lng")`.

- **Police & emergency numbers (one-tap call)**
  - Backend seeds **emergency contacts** (police, ambulance, fire, women helpline, child helpline, disaster, etc.).
  - `/emergency-contacts` endpoint:
    - Public (no auth).
    - Returns name, number, type, description.
  - In the app:
    - **Police & Emergency** screen:
      - Lists all contacts with name + description.
      - Shows number and a **📞 button**.
      - Tapping 📞 calls `platformDialNumber`, which:
        - On Android: opens the dialer with that number.

- **Trusted volunteers**
  - Backend `Volunteer` model:
    - Fields for `userId`, `name`, `phone`, location, and `isAvailable`.
  - APIs:
    - `POST /volunteers/register` (JWT):
      - Registers the user as a volunteer.
      - Returns `409 Already registered as volunteer` if they’re already registered (handled gracefully in UI).
    - `GET /volunteers/nearby` (JWT, optionally with `lat`, `lng`):
      - Returns nearby volunteers (with optional `distanceKm`).
  - In the app:
    - **Volunteers** screen:
      - “Register as volunteer” button; duplicates are treated as **non-error** (UI shows a friendly message).
      - Lists nearby volunteers with name, phone, availability, and distance when provided.

### 4. Account & session management

- **Authentication**
  - **Firebase Authentication (Email & password)** on Android:
    - Sign up with email, password, name, phone.
    - Sign in with email + password.
  - Deep logging for errors, especially `CONFIGURATION_NOT_FOUND`, using:
    - `FirebaseAuth` helper on Android.
    - A dedicated troubleshooting doc: `docs/FIREBASE_AUTH_SETUP.md`.

- **Session management**
  - On successful backend `register`/`login`:
    - App saves:
      - `token` (JWT).
      - `user` (id, name, email, phone).
  - `SessionStore` implementations:
    - **Android**: `SharedPreferences` (persistent across app restarts).
    - JVM/iOS: in-memory (for demo / shared logic; can be swapped for persistent storage).
  - Convenience function `hasValidSession()`:
    - Returns `true` only if both a non-blank token and a stored user exist.
  - **Splash screen** logic:
    - If `hasValidSession()` → navigate directly to **Dashboard**.
    - Otherwise → navigate to **Login**.
  - **Dashboard** guard:
    - On load, if `!hasValidSession()` → redirect back to **Login**.
  - **Logout**:
    - Clears Firebase auth session.
    - Clears `SessionStore`.

### 5. Observability & logging

- **Backend logging**
  - Uses a custom structured `logger` plus `morgan`:
    - Logs method, path, status, duration, and (when available) user id.
    - Additional fields for key events:
      - Registration, login.
      - SOS trigger (userId, lat, lng, members count, FCM result).
      - Volunteer registration and nearby lookups.
  - Public routes (`/safe-zones`, `/emergency-contacts`) are mounted before auth-protected routers to avoid accidental 401s.

- **App logging**
  - `AppLogger` multiplatform abstraction:
    - On Android, logs to Logcat.
  - `BioShieldApi` wrapper:
    - For every API call:
      - Logs `[name] -> METHOD URL` before request.
      - Logs `[name] SUCCESS` or `[name] FAILED: message` with stack traces.
  - Firebase Auth helper:
    - Logs detailed failure class, code, and stack when sign-in/sign-up fails.
  - Health alerts:
    - Logs when:
      - User acknowledges “I’m OK” from notification.
      - Auto-SOS is triggered due to no response.

---

## Tech stack

| Layer          | Stack |
|---------------|-------|
| Mobile app    | Kotlin, Compose Multiplatform, Voyager navigation, Ktor Client, kotlinx.serialization |
| Android-only  | Firebase Auth, Firebase Cloud Messaging, Google Play Services Location, Notification APIs |
| Backend       | Node.js, Express, MongoDB (Mongoose), Firebase Admin SDK, JWT, morgan, custom logger |
| Communication | REST (JSON over HTTP/HTTPS) |
| Maps          | Google Maps links (no native SDK required) |

---

## Project structure

```text
WITHack/
├── backend/                 # Node.js API
│   ├── src/
│   │   ├── config/          # DB, Firebase Admin
│   │   ├── middleware/      # Auth (JWT), request logger
│   │   ├── models/          # User, EmergencyMember, AlertHistory, SafeZone, EmergencyContact, Volunteer
│   │   ├── routes/          # auth, members, sos, safeZones, emergency, volunteers
│   │   ├── scripts/         # seed (emergency contacts + sample safe zones)
│   │   └── utils/           # logger
│   ├── .env.example
│   └── package.json
├── composeApp/              # Kotlin Compose Multiplatform app
│   └── src/
│       ├── commonMain/      # UI screens, navigation, API client, models, expect platform APIs
│       ├── androidMain/     # Android actuals: Firebase Auth, FCM, Location, notifications, SessionStore
│       ├── jvmMain/         # Desktop stubs (SessionStore, Location, FCM)
│       └── iosMain/         # iOS stubs (SessionStore, Location, FCM, openUrl)
└── docs/
    └── FIREBASE_AUTH_SETUP.md
```

---

## Backend setup

### 1. Install and configure environment

```bash
cd backend
npm install
cp .env.example .env
```

Edit `.env`:

- `MONGODB_URI` – e.g. `mongodb://localhost:27017/bioshield`
- `JWT_SECRET` – strong random secret for production
- `FIREBASE_SERVICE_ACCOUNT_PATH` – absolute path to your Firebase service account JSON (for FCM)

### 2. Seed initial data (recommended)

```bash
npm run seed
```

This seeds:

- **Emergency contacts** (Police, Ambulance, Fire, Women Helpline, Child Helpline, Disaster, etc.)
- **Sample safe zones** (hospital, police station, community center)

### 3. Run the API

```bash
npm run dev
```

The API runs at `http://localhost:3000` (or `PORT` from `.env`).  
You’ll see structured logs in the console for incoming requests and SOS events.

---

## API overview (with logging)

All authenticated routes use header: `Authorization: Bearer <token>`.

| Method | Path                        | Auth | Description |
|--------|-----------------------------|------|-------------|
| POST   | `/register`                 | No   | Register (name, email, phone, firebaseUID) – **logged** |
| POST   | `/login`                    | No   | Login (firebaseUID) – **logged** |
| POST   | `/add-member`               | JWT  | Add emergency member |
| GET    | `/members`                  | JWT  | List my emergency members |
| DELETE | `/remove-member`            | JWT  | Remove member (body: memberId) |
| POST   | `/trigger-sos`              | JWT  | Trigger SOS (body: lat, lng), send FCM + store AlertHistory – **logged** |
| GET    | `/alerts`                   | JWT  | My alert history |
| POST   | `/alerts/:id/resolve`       | JWT  | Mark a specific alert as `resolved` (“I’m safe” check-in) |
| GET    | `/safe-zones`               | No   | Nearby safe zones (query: lat, lng, optional filters) |
| GET    | `/emergency-contacts`       | No   | Police & emergency numbers |
| POST   | `/volunteers/register`      | JWT  | Register as volunteer (409 if already registered) |
| GET    | `/volunteers/nearby`        | JWT  | Nearby volunteers (query: lat, lng) |

Each request is logged with method, path, status, duration, and (when available) user id and extra metadata (e.g. lat/lng and member count for SOS).

---

## Android / Compose app setup

### 1. Firebase configuration

1. In Firebase Console, create a project and add an **Android app**:
   - Package name: `dev.ansh.withack`.
2. Enable:
   - **Email/Password Authentication**.
   - **Cloud Messaging (FCM)**.
3. Download `google-services.json` and place it in the `composeApp/` Android module root.
4. If you see `CONFIGURATION_NOT_FOUND` or other reCAPTCHA / Firebase Auth errors:
   - Add your app’s **SHA-1** and **SHA-256** fingerprints in:  
     Project settings → Your Android app → Add fingerprint.
   - See **`docs/FIREBASE_AUTH_SETUP.md`** for detailed, step-by-step fixes with Logcat examples.

### 2. Backend URL

In `composeApp/src/commonMain/kotlin/dev/ansh/withack/BioShieldConfig.kt` set `baseUrl` appropriately:

- Android **emulator** talking to backend on your machine:
  - `http://10.0.2.2:3000`
- **Physical device** on same Wi‑Fi:
  - `http://<your-machine-LAN-ip>:3000`
- **Production / deployed**:
  - `https://your-domain.com`

### 3. Run the Android app

1. Open project in Android Studio (or IntelliJ with KMP support).
2. Let Gradle sync.
3. Select the `composeApp` **Android** run configuration.
4. Run on emulator or physical device.

---

## Suggested testing flow

1. **Backend & DB**
   - Start MongoDB and run:
     ```bash
     cd backend
     npm run dev
     ```
   - Optionally seed with `npm run seed`.

2. **On the app**
   - Launch app (with correct `google-services.json` and `baseUrl`).
   - **Register** with email, password, name, phone.
   - Confirm that you are taken directly to **Dashboard** after registration.
   - Close and reopen the app:
     - Splash should detect your session and go straight to **Dashboard**.

3. **Emergency members**
   - From Dashboard, add 1–2 emergency members.
   - Confirm they appear in the “My emergency contacts” list.

4. **Manual SOS + countdown**
   - Tap the big red **SOS**.
   - On the confirm screen, tap **Send SOS**.
   - During the 5-second countdown:
     - Try **Cancel SOS** → verify no SOS is sent and Alert History stays unchanged.
   - Trigger SOS again, this time **don’t cancel**:
     - Check backend logs for `/trigger-sos`.
     - Check **Alert History** screen: a new entry with `triggered` and a map link.
     - If you have another device logged in as a member (with valid FCM token), verify the push notification is received.

5. **Health-based SOS**
   - Open **Health check** from Dashboard.
   - Enter a clearly abnormal heart rate (e.g. `150`) and tap **Check health**.
   - Verify:
     - You see UI text that a “Are you OK?” notification will appear and SOS will auto-send in 10 seconds if you don’t answer.
     - On Android, a notification appears:
       - Tap **“I’m OK”** within 10 seconds → Alert **should NOT** be created.
     - Repeat but **do not tap** the notification:
       - After ~10 seconds, backend `/trigger-sos` should be hit and a new alert should appear in Alert History.

6. **“I’m safe” check-in**
   - After an SOS is sent, go to **Alert History**.
   - You should see a banner + button **“I’m safe – mark latest alert as resolved”**.
   - Tap it:
     - Check backend `/alerts/:id/resolve` logs.
     - Confirm the latest alert shows as `resolved`.

7. **Nearby & help**
   - Open **Police & Emergency**:
     - Tap a contact’s 📞 icon and verify the dialer opens.
   - Open **Safe Zones**:
     - See seeded safe zones (after `npm run seed`) or your own data.
     - Tap a card → verify Maps opens at that location.

8. **Volunteers**
   - Open **Volunteers**:
     - Register as volunteer.
     - Second attempt should not show a hard error (409 is handled gracefully).
     - If multiple users/devices register in the same area, verify **Nearby volunteers** lists them.

---

## Security notes

- **Secrets and credentials**
  - Do **not** commit:
    - `.env`
    - `firebase-service-account.json`
    - `google-services.json`
- **Transport security**
  - Use **HTTPS** in production.
  - Restrict cleartext traffic; current `network_security_config.xml` is for local development.
- **Auth & authorization**
  - All write operations and user-specific data (`/add-member`, `/members`, `/trigger-sos`, `/alerts`, `/volunteers/*`) are JWT-protected.
  - Public endpoints (`/safe-zones`, `/emergency-contacts`) do not require auth by design.
- **Rate limiting & abuse**
  - For real production use, add:
    - API rate limiting (per IP and per user).
    - Abuse detection for repeated false SOS.
    - Stronger validation on all inputs.

---

## License / usage

This project is designed for **hackathon and educational** use.  
You are encouraged to adapt and harden it for production (more validation, monitoring, rate limiting, SLOs, better UX, and stronger privacy/data retention policies).  

# BioShield – Personal Safety System

A **mobile-based personal safety system** that lets users send instant distress alerts, share live location, and access **nearby safe zones**, **police/emergency help**, and **trusted volunteers** using real-time community-driven data.

---

## Problem Statement

> Build a mobile-based personal safety system that empowers users to send instant distress alerts, share live locations, and access nearby safe zones, police help, and trusted volunteers using real-time community-driven data.

---

## Features

### Core safety
- **Instant SOS** – One-tap distress button; sends your live location to all emergency contacts via push notification with a Google Maps link.
- **Live location sharing** – Every SOS includes current GPS coordinates and a direct “Open in Maps” link for responders.
- **Emergency contacts** – Add multiple trusted contacts (name, email, phone); they receive FCM notifications when you trigger SOS.
- **Alert history** – View past SOS events with timestamp and location link.

### Nearby & help
- **Nearby safe zones** – List of safe places (hospitals, police stations, community centers, shelters) near you; optional filter by location.
- **Police & emergency** – Quick-access list of emergency numbers (Police 100, Ambulance 102, Fire 101, Women Helpline 1091, Child Helpline 1098, Disaster 108) with **tap-to-call**.
- **Trusted volunteers** – Community volunteers who can respond; see nearby available volunteers and **register yourself as a volunteer**; tap to call.

### Account & app
- **Firebase Authentication** – Email/password sign up and login.
- **Session** – Stay logged in; redirect to dashboard after login; logout.
- **Modern UI** – Red emergency theme, Material 3, Voyager navigation (Compose Multiplatform).
- **Multiplatform** – Android, JVM desktop, iOS (shared logic; Android has full Firebase/FCM/location).

### Backend & ops
- **Request logging** – Every API request logged with method, path, status, duration, and (when authenticated) user id.
- **Structured logs** – JSON logs with level, message, and metadata for easier debugging and monitoring.
- **REST API** – JWT-protected routes; MongoDB; Firebase Admin for FCM.

---

## Tech Stack

| Layer        | Stack |
|-------------|-------|
| Mobile      | Kotlin, Compose Multiplatform, Voyager, Ktor Client |
| Backend     | Node.js, Express, MongoDB, Firebase Admin, JWT |
| Auth        | Firebase Authentication |
| Push        | Firebase Cloud Messaging (FCM) |
| Maps        | Google Maps links (no SDK required) |

---

## Project structure

```
WITHack/
├── backend/                 # Node.js API
│   ├── src/
│   │   ├── config/          # DB, Firebase
│   │   ├── middleware/      # Auth, request logger
│   │   ├── models/          # User, EmergencyMember, AlertHistory, SafeZone, EmergencyContact, Volunteer
│   │   ├── routes/          # auth, members, sos, safeZones, emergency, volunteers
│   │   ├── scripts/         # seed (emergency contacts + sample safe zones)
│   │   └── utils/           # logger
│   ├── .env.example
│   └── package.json
├── composeApp/              # Kotlin Compose Multiplatform
│   └── src/
│       ├── commonMain/      # UI (Voyager screens), data (API, models), platform (expect)
│       ├── androidMain/     # Firebase Auth, FCM, Location, actuals
│       ├── jvmMain/
│       └── iosMain/
└── README.md
```

---

## Backend setup

### 1. Install and env

```bash
cd backend
npm install
cp .env.example .env
```

Edit `.env`:

- `MONGODB_URI` – e.g. `mongodb://localhost:27017/bioshield`
- `JWT_SECRET` – strong secret for production
- `FIREBASE_SERVICE_ACCOUNT_PATH` – path to Firebase service account JSON (for FCM)

### 2. Seed data (optional)

```bash
npm run seed
```

Seeds:

- Emergency contacts (Police, Ambulance, Fire, Women Helpline, Child Helpline, Disaster)
- Sample safe zones (hospital, police, community center)

### 3. Run API

```bash
npm run dev
```

Server runs at `http://localhost:3000`. Logs appear in the console (method, path, status, duration, userId).

---

## API overview (with logging)

All authenticated routes use header: `Authorization: Bearer <token>`.

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/register` | No | Register (name, email, phone, firebaseUID) – **logged** |
| POST | `/login` | No | Login (firebaseUID) – **logged** |
| POST | `/add-member` | JWT | Add emergency member |
| GET | `/members` | JWT | List my members |
| DELETE | `/remove-member` | JWT | Remove member (body: memberId) |
| POST | `/trigger-sos` | JWT | Trigger SOS (body: lat, lng) – **logged** |
| GET | `/alerts` | JWT | My alert history |
| GET | `/safe-zones` | No | Safe zones (query: lat, lng, limit, type) |
| GET | `/emergency-contacts` | No | Police & emergency numbers |
| POST | `/volunteers/register` | JWT | Register as volunteer |
| GET | `/volunteers/nearby` | JWT | Nearby volunteers (query: lat, lng) |

Logs: each request is logged (method, path, status, duration, userId when available). Auth and SOS events have extra info (e.g. userId, lat/lng, member count).

---

## Android / Compose app setup

1. **Firebase**  
   Add Android app in Firebase Console (package `dev.ansh.withack`), enable Email/Password auth and FCM.  
   Download `google-services.json` and place it in `composeApp/` (root of the Android app).  
   **If you see `CONFIGURATION_NOT_FOUND` or reCAPTCHA errors on login/signup:** add your app’s **SHA-1** and **SHA-256** in Firebase Console (Project settings → Your Android app → Add fingerprint). See **[docs/FIREBASE_AUTH_SETUP.md](docs/FIREBASE_AUTH_SETUP.md)** for step-by-step instructions.

2. **Backend URL**  
   In `composeApp/src/commonMain/.../BioShieldConfig.kt` set `baseUrl`:
   - Emulator: `http://10.0.2.2:3000`
   - Physical device: `http://<your-machine-ip>:3000` or your deployed API URL

3. **Run**  
   Open project in Android Studio, sync Gradle, run the `composeApp` Android configuration.

---

## Testing flow

1. Start MongoDB and backend (`npm run dev`), optionally run `npm run seed`.
2. Run the Android app (with `google-services.json` in place).
3. Register → Add 1–2 emergency contacts → From dashboard tap **SOS** → Confirm; check logs and FCM to contacts.
4. Open **Police & help** → tap a number to call.
5. Open **Safe zones** → see list (after seed or your own data).
6. Open **Alert history** → see past SOS entries.
7. Open **Volunteers** → register as volunteer; see nearby volunteers (after others register).

---

## Security notes

- Do not commit `google-services.json`, `firebase-service-account.json`, or `.env`.
- Use HTTPS and a strong `JWT_SECRET` in production.
- Firebase server key is only used on the backend; the app uses only the Firebase client SDK.

---

## License

Use for hackathon/education; adapt as needed for production (auth, validation, rate limits, etc.).
