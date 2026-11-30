# Ghost Peek (Android)

A simple, friendly ghost overlay that appears for 4 seconds every 10 minutes while the screen is on. The overlay does not accept touches, record the screen, or collect data. A foreground notification remains visible while enabled.

## Build and install

1. Open this folder in Android Studio (JDK 17 and Android SDK 35).
2. Let Gradle sync and choose **Build > Build APK(s)**.
3. Transfer `app/build/outputs/apk/debug/app-debug.apk` to the Android phone and install it.
4. Open Ghost Peek, tap **Start ghost**, and allow **Display over other apps**. Return to the app and tap **Start ghost** again.
5. Tap **Stop ghost** in the app to turn it off.

Android may stop the service under aggressive battery saving. If needed, allow unrestricted battery use for Ghost Peek in phone settings. The app does not restart automatically after reboot.

## Build online with GitHub Actions (Windows 7 friendly)

Upload the **contents** of the `GhostPeek` folder to a new GitHub repository, including the hidden `.github/workflows/build-apk.yml` file. GitHub Actions will build the debug APK on `main`. Open the **Actions** tab, select **Build Ghost Peek APK**, open the successful run, and download the **GhostPeek-APK** artifact. Extract its zip to get `app-debug.apk`.
