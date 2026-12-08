# FlipClock Open

A clean, 100% open-source, ad-free, offline **Fliqlo-style Flip Clock, Countdown/Pomodoro Timer, Exact Alarm & Stopwatch** for Android — built with Kotlin & Jetpack Compose.

## Why FlipClock Open? (Drawbacks Eliminated)
- **Zero Ads, Zero Paywalls, Zero Trackers:** Does not even request `android.permission.INTERNET`.
- **OLED Burn-in Protection:** Subtle periodic pixel-shift in desk/screensaver mode + pure `#000000` AMOLED black theme.
- **Reliable Alarms:** Uses `AlarmManager.setAlarmClock` + `RECEIVE_BOOT_COMPLETED` so alarms survive Doze mode and device reboots.
- **Adaptive Layout:** Works cleanly in landscape, portrait, and tablets with 60fps 3D split-flap animations.
- **Gesture Controls:** Tap anywhere in Clock mode to show/hide the HUD; swipe vertically to adjust screen brightness.

## Download APK
Every push to `main` automatically runs unit tests and publishes `FlipClock-release.apk` and `FlipClock-debug.apk` to the **Releases** tab via GitHub Actions.

## Build Locally
Requires JDK 17 and Android SDK (API 35):
```bash
gradle testDebugUnitTest
gradle assembleRelease
```

## License
[MIT](LICENSE)
