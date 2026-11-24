# Sport Interval Timer (Android)

A simple repeating interval timer for sports / training.

## Features
- Select interval from **10 to 120 seconds**
- Plays a **selectable system notification sound** (beep) every time the interval expires
- Keeps running until you press **Stop** or exit the app
- Built with Kotlin + Jetpack Compose + Coroutines

## How to build the APK

### Option A – Android Studio (recommended)
1. Install [Android Studio](https://developer.android.com/studio) (latest stable).
2. Open the project folder `SportAndroidTimer` in Android Studio.
3. When prompted, let it download the Gradle wrapper and missing SDKs.
4. Click **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. The APK will appear in `app/build/outputs/apk/debug/app-debug.apk`.
6. Copy that file to your phone and install it (enable “Install from unknown sources” if needed).

### Option B – Command line
```bash
cd SportAndroidTimer
./gradlew assembleDebug
```
(The first time you will need the Android SDK and a `local.properties` file pointing to it.)

## Project structure
- `IntervalTimerViewModel.kt` – Coroutine-based repeating timer + system sound loading
- `MainActivity.kt` – Compose UI (slider, sound picker, Start/Stop)

## Notes
- Minimum Android version: API 26 (Android 8.0)
- The timer uses `viewModelScope` so it is automatically cleaned up when the app is destroyed.
- Sound list comes from the device’s notification ringtones.
