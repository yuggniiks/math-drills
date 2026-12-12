# math-drills

Kids' 1-minute math fact drills for Android (Kotlin + Jetpack Compose, local SQLite). Target: Galaxy S9 (Android 10).

## Features
- Player profiles (add / delete / switch).
- Modules: Addition, Subtraction, Multiplication. Every fact 0–10 (121 each; subtraction is the reverse of addition, so no negatives). Change `MAX_NUM` in `Facts.kt`.
- 3-2-1 countdown, then a 60 s time trial. One question at a time, on-screen keypad, instant right/wrong feedback.
- Results: correct, attempted, % correct, seconds per question, personal best, list of missed facts.
- Progress per player and module: best score, last-5 accuracy, bar chart of recent drills, colour-coded fact map, recent drill list.
- Every answer is saved (fact, answer given, right/wrong, time taken).

## Build and install over USB
1. On the S9: Settings > About phone > Software information, tap **Build number** 7 times. Then Settings > Developer options > turn on **USB debugging**.
2. Plug in the phone and accept the "Allow USB debugging" prompt. `adb devices` should list it.
3. Android Studio: File > Open this folder, pick the phone in the device list, press Run.
   Or command line (needs Android SDK; set `sdk.dir` in `local.properties` or `ANDROID_HOME`):
   ```
   ./gradlew installDebug
   ```
   The APK is at `app/build/outputs/apk/debug/app-debug.apk` (`adb install -r` it to reinstall).

## Download the APK from GitHub
Every push to `main` builds the app on GitHub Actions and attaches `math-drills.apk` to the **Latest build** release (Releases page of the repo).
On the S9: download it, open it, and allow "Install unknown apps" for the browser or Files app when asked.
If it's already installed from Android Studio, it updates in place (same debug signing only if built on the same machine; otherwise uninstall first).
