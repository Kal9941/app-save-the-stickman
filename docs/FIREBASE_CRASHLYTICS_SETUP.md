# Firebase Crashlytics setup

Crashlytics sends crash reports from any device to the Firebase console (project `salve-o-boneco`).
The app builds without it: the two Firebase Gradle plugins are applied only when
`androidApp/google-services.json` exists. Without that file, Crashlytics stays inactive and the local
crash recorder still writes `files/last_crash.txt` (and `files/forca.log` on `dev`).

## One-time setup (Firebase console)
1. Open the project at console.firebase.google.com → gear → **Project settings** → **General** → **Your apps** → **Add app** → Android.
2. Register `com.kal9941.forca.dev` (nickname "Salve o Boneco dev"; debug SHA-1 optional) and `com.kal9941.forca` ("Salve o Boneco").
3. Download **google-services.json** (after both apps are registered) to `androidApp/google-services.json`.
   It is git-ignored: never commit it. Skip the console's "Add the SDK" steps: the build already has them.
4. **Run → Crashlytics** → pick the app → **Enable Crashlytics**.

## Check it works
```bash
./gradlew.bat :androidApp:assembleDevDebug        # runs processDevDebugGoogleServices
adb -s <device> install -r -d androidApp/build/outputs/apk/dev/debug/androidApp-dev-debug.apk
adb -s <device> shell am start -n com.kal9941.forca.dev/com.kal9941.forca.MainActivity
adb -s <device> shell am crash com.kal9941.forca.dev  # test crash (CrashedByAdbException)
adb -s <device> shell am start -n com.kal9941.forca.dev/com.kal9941.forca.MainActivity  # report is sent on this start
adb -s <device> logcat -d | grep -E "FirebaseCrashlytics|CctTransportBackend"   # expect "Status Code: 200"
```
The crash appears in the console within a few minutes.

## Versions (gradle/libs.versions.toml)
`firebaseBom` 35.3.0 (Crashlytics 21.1.1) · `googleServices` 4.6.0 · `crashlyticsPlugin` 3.0.8.

## Privacy
Crashlytics uploads the stack trace, the exception message and device data. The app's own log never
carries messages; a crash message from the server libraries could, in rare cases, include response text.
