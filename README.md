# IT-603: Mobile Application Development — Lab Portfolio

**Institution:** Department of Artificial Intelligence & Data Science, Faculty of Computing, MNS University of Agriculture, Multan  
**Program:** BS Data Science — Semester VII (Session 2023)  
**Credit Hours:** 3(2-1)  
**Lab Manual Version:** v2.0 (24 October 2026)  
**Student:** Saif ur Rehman  
**Base Package:** `pk.edu.mnsuam.kissan`

## Environment Versions

| Component | Version / Path |
|---|---|
| Operating System | Windows (WHPX hardware acceleration enabled) |
| Android Studio | `2026.2.2` (`AI-262.10968.63.2622.16730706`, `E:\A studio`) |
| JDK (`JAVA_HOME`) | OpenJDK `25.0.4` (`E:\A studio\jbr`) |
| Android SDK | `E:\studio_data` (Platforms: API 34, 35, 36, 37.0; Build-Tools 36.0.0) |
| Emulator AVD | `Pixel_7` (Android 15 / API 35, `x86_64`, 2048 MB RAM) |
| Gradle / AGP | Gradle `9.3.1` / Android Gradle Plugin `9.1.0` |
| Kotlin / Compose | Kotlin `2.2.10` / Compose BOM `2026.02.01` / Material 3 `1.4.0` |
| Python | `3.10.8` |
| Flutter (Lab 04 comparison) | `3.47.9` (Dart `3.13.7`) |
| Git | `2.56.1.windows.2` |

## Folder Structure

- `00 - Official Lab Manual/` — Official DOCX manual (read-only reference)
- `01 - Shared Resources/` — Shared agricultural crop datasets, images, audio advisories, API notes
- `02 - Git and Version Control/` — Commit history records and repository documentation
- `03 - Final Submission/` — Consolidated PDF reports, selected screenshots, and final ZIP archive
- `Lab 01` – `Lab 12` — Weekly Kotlin/Jetpack Compose Android projects, tests, screenshots, and PDF reports
- `OEL - Open-Ended Mobile Feature for an Unseen Field Requirement/` — Offline pesticide-dose calculator with unit conversion
- `CCP - Offline-First Field Extension Mobile App for Pest Scouting and Advisory/` — Integrated semester project & milestone reports
- `Final Lab Exam - Practical Examination and Viva/` — Comprehensive practical exam & viva preparation guide

## How to Run Any Android Lab Project

Open the `Android_Project/` folder inside the lab directory in Android Studio, or build via command line:

```powershell
$env:ANDROID_HOME = "E:\studio_data"
$env:JAVA_HOME = "E:\A studio\jbr"
.\gradlew.bat testDebugUnitTest assembleDebug
```

See each lab folder's `README.md` for lab-specific instructions.
