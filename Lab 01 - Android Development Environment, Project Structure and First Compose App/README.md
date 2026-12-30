# Lab 01 — Android Development Environment, Project Structure and First Compose App

**App:** Kissan Mausam (`pk.edu.mnsuam.kissan`)  
**Course:** IT-603 Mobile Application Development (Week 1)  
**Mapped CLOs / GAs:** CLO-2, CLO-1 / GA-2, GA-4

## Objectives
1. Configure Android Studio, SDK, and the `Pixel_7` (API 35) emulator.
2. Examine the structure of a Kotlin / Jetpack Compose project (`AndroidManifest.xml`, `libs.versions.toml`, `res/`, `MainActivity.kt`).
3. Build and run the first Compose app ("Kissan Mausam") displaying a title, crop illustration, and wheat irrigation tip.

## Environment Versions
- Android Studio: `2026.2.2` (`AI-262.10968.63.2622.16730706`)
- JDK: OpenJDK `25.0.4` (`E:\A studio\jbr`)
- Android SDK: `E:\studio_data` (`compileSdk = 36`, `targetSdk = 35`, `minSdk = 29`)
- Gradle: `9.3.1` / AGP: `9.1.0` / Kotlin: `2.2.10`
- Compose BOM: `2026.02.01` (`material3:1.4.0`, `ui:1.10.4`)
- Emulator: `Pixel_7` (Android 15 / API 35, `x86_64`, WHPX accelerated)

## Features Implemented
- Material 3 `KissanTheme` supporting Light & Dark mode
- `TipScreen` composable with header, weather context badge, wheat SVG vector illustration (`ic_wheat_hero.xml`), tip counter, crop advisory card, and interactive **Next Crop Tip** button
- State persistence across rotation via `rememberSaveable`
- Full localization in **English** (`values/strings.xml`) and **Urdu** (`values-ur/strings.xml`) with RTL support
- `@Preview` functions for Light and Dark themes
- Unit tests (`CropTipTest.kt`) and Compose UI test (`TipScreenTest.kt`)

## How to Run
```powershell
$env:ANDROID_HOME = "E:\studio_data"
$env:JAVA_HOME = "E:\A studio\jbr"
cd Android_Project
.\gradlew.bat testDebugUnitTest assembleDebug
```

Install on running emulator:
```powershell
& "E:\studio_data\platform-tools\adb.exe" install -r app\build\outputs\apk\debug\app-debug.apk
& "E:\studio_data\platform-tools\adb.exe" shell am start -n pk.edu.mnsuam.kissan/.MainActivity
```

## Notes
- Physical-phone USB debugging screenshot requires connecting an actual Android device with Developer Options and USB debugging enabled.
