# 🦇 MoonBats

**A world turned upside down.**

Navigate storm-lit caverns as a fearless bat, collect blood drops and coins, rescue trapped bat friends, survive cave dragons and lightning storms, and compete on weekly leaderboards and 1v1 Blood Arena duels.

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20%2B%20M3-4285F4?logo=jetpackcompose&logoColor=white)
![Backend](https://img.shields.io/badge/Backend-Firebase%20Firestore%20%26%20Auth-FFCA28?logo=firebase&logoColor=black)
![Languages](https://img.shields.io/badge/Languages-5%20(EN%20%7C%20AR%20%7C%20FR%20%7C%20ES%20%7C%20ZH)-6750A4)

---

## Highlights

- **Fast-Paced Cavern Arcade Gameplay**
  - Responsive tap-to-fly physics with smooth 60 FPS custom `Canvas` rendering.
  - Dynamic **gravity inversions** (upside-down flight), shifting darkness, and escalating cave surprises.
  - Multiple hazards including cave spiders, piranha plants, falling spikes, lightning storms, bat swarms, and the **Cave Dragon**.
  - Rescue trapped bat friends (`+1 RESCUED`), build streaks, and collect blood drops and coins.
- **Atmospheric Soundscape**
  - Layered cave ambience (dripping water, bat colony echo, intermittent dark horror ambience) paired with dynamic SFX for obstacles, lightning, swarms, and dragon roars.
  - Independent music and sound effects volume controls.
- **Store, Skins & Power-Ups**
  - **14 unlockable Bat Skins**, each with a distinct visual style and passive gameplay perk.
  - **4 stackable Power-Ups** (up to 3 per boost): Extra Heart, Moon Shield, Coin Magnet, and Double Points (`2x`).
  - Daily **Roulette** wheel, daily quests, and XP/level progression.
- **Leaderboards & Weekly Prizes**
  - Live global rankings across **Points**, **Blood**, and **Bat Friends**.
  - **Players of the Week** automatic rewards issued once per week after Monday `00:00 UTC` rollover:
    - **#1:** 100 Coins • 10 Blood • +1 of all 4 power-ups
    - **#2:** 50 Coins • 5 Blood • +1 Heart, Shield & Magnet
    - **#3:** 20 Coins • 2 Blood • +1 Heart & Shield
- **Blood Arena (1v1 Duels)**
  - Create or accept wagered score duels backed by atomic Firestore transactions and strict server-side rules.
- **100 Trophies & Achievements**
  - Bronze, Silver, Gold, and Crystal badges spanning flights, scores, resilience, collections, and special challenges.
- **Flexible Accounts & Offline Resilience**
  - Play instantly in **Guest Mode** (stored locally on device) or sign in with **Google Sign-In** (Credential Manager) for cloud sync, global ranks, and Arena duels.
  - Automatic offline run queue syncs pending flights once connectivity returns.
- **Full Multi-Language Support**
  - Built-in localization for **English**, **Arabic** (with automatic RTL layout), **French**, **Spanish**, and **Chinese**.
- **In-App Support & Score Sharing**
  - Submit bug reports/feedback directly inside the app via Firestore-backed support tickets.
  - Generate and share styled run score cards.

---

## Tech Stack

| Layer | Technology |
| --- | --- |
| **Language** | Kotlin |
| **UI & Design** | Jetpack Compose, Material Design 3, Edge-to-Edge, Adaptive layouts |
| **Architecture** | MVVM (`ViewModel`, `StateFlow`, `collectAsStateWithLifecycle`) |
| **Concurrency** | Kotlin Coroutines & Flow |
| **Auth** | Firebase Authentication + Jetpack Credential Manager (Google Sign-In) |
| **Database** | Cloud Firestore with strict owner-isolated security rules |
| **Local Storage** | SharedPreferences-backed Guest Store, Activity History & Offline Sync Queue |
| **Audio** | Android `MediaPlayer` / `SoundPool` + synthesized procedural SFX |
| **Build System** | Gradle Kotlin DSL (`9.3.1`), Version Catalog (`libs.versions.toml`), AGP `9.1.1` |
| **CI/CD** | GitHub Actions (`build-apk.yml`) |

---

## Requirements

- **Android:** `minSdk 24` (Android 7.0+) • `targetSdk 37` • `compileSdk 37`
- **JDK:** 17
- **Firebase Project:** Authentication (Google provider enabled) + Cloud Firestore

---

## Project Structure

```text
.
├── .github/workflows/
│   ├── build-apk.yml              # Automated debug APK build & GitHub Release publishing
│   └── generate-signing-key.yml   # One-time manual signing keystore generator
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/
│       │   ├── MainActivity.kt    # Entry point, auth gating & navigation shell
│       │   ├── data/              # Models, Firestore repository, offline sync, quests & trophies
│       │   ├── game/              # Game loop, physics engine, Canvas renderer & SoundEngine
│       │   └── ui/                # Compose screens, HUD, localization & Material 3 theme
│       └── res/                   # Drawables, raw audio assets, fonts & strings
├── gradle/
│   └── libs.versions.toml         # Centralized dependency versions
├── firebase-blueprint.json        # Firestore schema reference
├── firestore.rules                # Zero-trust Firestore security rules
└── firestore.test.js              # Security rules unit tests (emulator)
```

---

## Getting Started

### Local Build

1. Clone this repository.
2. Place your Firebase **`google-services.json`** in `app/google-services.json`.
3. Ensure your debug keystore (`debug.keystore`) is present at the project root (matching your SHA-1 registered in Firebase for Google Sign-In).
4. Build the debug APK:
   ```bash
   ./gradlew :app:assembleDebug
   ```
   Output APK: `app/build/outputs/apk/debug/app-debug.apk`

### GitHub Actions Automated APK Builds

This repository includes two workflows under `.github/workflows/`:

1. **`build-apk.yml` — Build Moonbats APK**
   - Triggers automatically on pushes to `main`/`master` or manually via **Actions → Run workflow**.
   - Builds `Moonbats-test.apk`, uploads it as an Actions artifact (`Moonbats-test-apk`), and publishes it to the rolling **`latest-test`** GitHub Release.
2. **`generate-signing-key.yml` — Generate Signing Key (One-Time)**
   - Manual helper workflow to create a permanent debug signing keystore and print its `SHA-1` / `SHA-256` fingerprints for Firebase.

#### Required Repository Secrets

Configure these under **Settings → Secrets and variables → Actions**:

| Secret | Purpose |
| --- | --- |
| `GOOGLE_SERVICES_JSON` | Full contents of `app/google-services.json` so Google Sign-In and Firestore work in CI builds |
| `DEBUG_KEYSTORE_BASE64` | Base64-encoded `debug.keystore` matching the SHA-1 registered in Firebase Console |

---

## Firestore Security Rules Testing

Security rules enforce owner-only profile/run/ticket writes, strict Blood Arena state transitions (`OPEN → ACCEPTED → COMPLETED → claimed`), bounded field validation, and filtered public leaderboard reads.

Run the rule tests locally against the Firestore emulator:

```bash
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
```

---

## Security & Privacy Notes

- Sensitive files (`app/google-services.json`, `debug.keystore`, `.env`) are kept out of public source control and injected securely at build time via GitHub Actions secrets.
- Contact Us submissions are stored securely as owner-scoped support tickets without exposing support email addresses in the app UI.
- Cloud data is strictly isolated per authenticated user ID in `firestore.rules`.

---

## License

© 2026 MoonBats. All rights reserved.
