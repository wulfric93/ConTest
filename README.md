# Connectivity Test — Android
Android WebView edition of Connectivity Test v11. All 56 service targets, filters, logs, IP/country detection, DNS results, icons and both report formats are retained. Reports open in a separate in-app preview with Android's native Print / Save as PDF dialog. Log export opens the Android share sheet.

## Build
1. Install Android Studio, Android SDK Platform 35, and JDK 17 (Android Studio's bundled JDK is suitable).
2. Extract this ZIP and open the `android-project` folder in Android Studio. Allow Gradle sync and required downloads. This source distribution does not include a Gradle wrapper; use Android Studio's Gradle distribution configuration or locally installed Gradle 8.9 (`gradle wrapper --gradle-version 8.9`).
3. Choose Build > Build App Bundle(s) / APK(s) > Build APK(s), or execute `gradle assembleDebug` with Gradle 8.9.
4. Install `app/build/outputs/apk/debug/app-debug.apk` on an Android device. For distribution, create a signed release APK in Android Studio.

Android 6+ (API 23). Internet required for testing, icons and geolocation. The app does not create a VPN; connect your existing VPN first and ensure this app is included in its routing. No location permission required. Public IP geolocation uses external services as in v11. DNS IPs are not actual connected socket IPs. Browser reachability does not prove account access or streaming availability. Native WebView may behave differently from Chrome due to service policies. No APK was built or device-tested in the authoring environment.
