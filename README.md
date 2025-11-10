Notifix (NotifyGuard) — Android Notification Spam Blocker

Overview
- Jetpack Compose + Material 3 app that monitors notifications using `NotificationListenerService`, filters spam by keywords and blocked apps, and shows stats.

Requirements
- Android Studio Giraffe+ with Kotlin
- Min SDK 26 (Android 8.0)

Build & Run
- Open the project in Android Studio
- Sync Gradle, then Run on a device (recommended) or emulator

Required Permissions
- Enable the app in System Settings > Notification Access (opens from Settings screen)
- On Android 13+, grant POST_NOTIFICATIONS when prompted

Release Build (Signed APK)
1) In Android Studio: Build > Generate Signed Bundle / APK
2) Create/choose keystore and set release signing config
3) Select `APK` and `app` module, build Release
4) Output is under `app/release/` (uploadable APK)

Notes
- For best results, test on a physical device with real notifications
- Export/Import in Settings allows copying filters via clipboard
