# Motion Graphics — Vehicle Engineering Learning Studio

**Motion Graphics** is an Android learning studio built with Kotlin, Jetpack Compose, Material 3, and Firebase cloud sync for exploring vehicle systems, guided repair workflows, part design concepts, learning modules, and student engineering projects.

> **Educational prototype:** This app does not replace supervised workshop training, manufacturer service manuals, CAD/CAE tools, or safety procedures.

---

## App Overview

| Setting | Value |
| --- | --- |
| App Name | Motion Graphics |
| Package / Application ID | `com.aistudio.crumbandcup.kvtrmx` |
| Minimum Android Version | Android 7.0 (`minSdk = 24`) |
| Target SDK | `37` |
| Version | `1.0` |
| Tech Stack | Kotlin, Jetpack Compose, Material 3, Firebase Auth (Google Sign-In), Cloud Firestore |

### Included Tabs
- **Home** — Overview studio dashboard and quick navigation.
- **Vehicle Lab** — Explore Motorcycle, Car, Aeroplane, Electric vehicle, and Other vehicle systems and components.
- **Repair** — Step-by-step inspection and repair checklist that can be copied into project notes.
- **Design** — Draft and save vehicle part design concepts with notes.
- **Learn** — Core engineering lessons with synced progress tracking.
- **Projects** — Manage, open, edit, share, and delete cloud-synced student projects.
- **Plans** — Workspace plan and cloud sync status.

---

## Option 1: Install Directly on Your Android Phone (Fastest)

You do **not** need Android Studio to install the app on your phone:

1. Open this project in **Google AI Studio**.
2. Open the **Settings** menu and generate/download the **APK** file.
3. Transfer or download the `.apk` file onto your Android phone (Android 7.0 or newer).
4. Tap the `.apk` file to install it (allow **Install unknown apps** if Android prompts you).
5. Launch **Motion Graphics** from your home screen and sign in with Google to sync your projects.

---

## Option 2: Install from GitHub Using Android Studio

### Requirements
- [Android Studio](https://developer.android.com/studio) (latest stable version)
- Android phone with **USB debugging** enabled (or an Android Emulator)
- Git installed on your computer

### Steps
1. **Clone the repository** from GitHub:
   ```bash
   git clone https://github.com/<your-username>/<your-repo-name>.git
   cd <your-repo-name>
   ```
2. **Open in Android Studio**:
   - Click **Open** and select the cloned project folder.
   - Wait for Gradle to sync dependencies.
3. **Configure Firebase (required if using your own Firebase project)**:
   - Make sure `app/google-services.json` is present in the `app/` folder.
   - If you replace `app/google-services.json` with your own Firebase project config, enable **Google Sign-In** in Firebase Authentication, enable **Cloud Firestore**, register your debug/release **SHA-1** fingerprint in Firebase Console, and deploy `firestore.rules`.
4. **Build and install**:
   - Connect your Android phone via USB (or start an emulator).
   - Click **Run ▶** in Android Studio to install **Motion Graphics** directly onto the device.

---

## Option 3: Build an APK from the Command Line

From the project root:

```bash
# Build debug APK
./gradlew assembleDebug
```

The generated APK will be located at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Copy `app-debug.apk` to your Android phone and open it to install.

To run local unit tests:

```bash
./gradlew :app:testDebugUnitTest
```

> **Note:** Never commit private secrets, `.env` files, or release signing keystores (`.jks`) to a public GitHub repository.

---

## Repository Structure

```text
.
├── app/
│   ├── build.gradle.kts              # App module config & dependencies
│   ├── google-services.json          # Firebase configuration (do not leak private keys)
│   └── src/main/
│       ├── java/com/example/
│       │   ├── MainActivity.kt       # App entry point
│       │   ├── auth/                 # Google Sign-In via Credential Manager
│       │   ├── data/                 # Models, engineering data & Firestore repository
│       │   └── ui/                   # Compose screens, ViewModel & Material 3 theme
│       └── res/                      # Strings, fonts, drawables & launcher icons
├── firestore.rules                   # Cloud Firestore security rules
├── firebase.json                     # Firebase configuration
├── build.gradle.kts                  # Root Gradle build file
├── settings.gradle.kts               # Gradle settings (project name: Motion Graphics)
└── README.md                         # This installation guide
```
