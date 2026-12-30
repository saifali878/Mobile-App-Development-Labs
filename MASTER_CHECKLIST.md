# Master Checklist — IT-603 Mobile Application Development

**Updated:** 31 December 2026 (Post-Audit Practical Upgrade Pass)  
**Totals:** **15/15 Debug APKs + 1 R8 Release APK built (`exit=0`)** · **33/33 JUnit tests passed (`0 failures, 0 errors`)** · **15 PDF reports** · **10/14 apps with visually verified `Pixel_7` screenshots** · **Installable APKs:** `03 - Final Submission/Installable_APKs/`

| Item | Title | APK Built | JUnit Tests (`Tests/`) | Genuine Emulator Shots | PDF Report | Status |
|---|---|---|---|---|---|---|
| **Hub** | IT-603 Lab Demo Hub (launches standalone APKs) | [x] `26.26 MB` | N/A (launcher) | [ ] Low RAM deferred | See `DEMO_GUIDE.md` | Ready to Install |
| **Lab 01** | Android Dev Environment, Project Structure & First Compose App | [x] `28.28 MB` | [x] 4/4 Passed | [x] Light + Dark (physical phone pending) | [x] `Lab01_Report.pdf` | Verified |
| **Lab 02** | Activities, Lifecycle, Intents and Navigation | [x] `29.18 MB` | [x] 3/3 Passed | [x] Home + Lifecycle Log | [x] `Lab02_Report.pdf` | Verified |
| **Lab 03** | Form Design with Material 3: Input, Validation & Accessibility | [x] `28.34 MB` | [x] 4/4 Passed | [x] Registration Form | [x] `Lab03_Report.pdf` | Verified |
| **Lab 04** | App Architecture: MVVM, State & Framework Comparison | [x] `26.33 MB` | [x] 2/2 Passed | [x] MVVM Crop List (+ Flutter app) | [x] `Lab04_Report.pdf` | Verified |
| **Lab 05** | Lists, Resources, Media and Localization | [x] `26.39 MB` | [x] 1/1 Passed | [x] Light (+ 5 WAV assets) | [x] `Lab05_Report.pdf` | Verified |
| **Lab 06** | Local Data Storage with Room/SQLite v2 and DataStore | [x] `28.15 MB` | [x] 2/2 Passed | [ ] Deferred (low RAM)* | [x] `Lab06_Report.pdf` (v2) | Upgraded & Built |
| **Lab 07** | REST APIs with Retrofit and FastAPI (`server.py`) | [x] `26.75 MB` | [ ] En-dash JUnit path quirk† | [x] Offline-First API UI | [x] `Lab07_Report.pdf` | Upgraded & Built |
| **Lab 08** | Cloud Back End with Firebase: Auth & Firestore | [x] `26.28 MB` | [x] 1/1 Passed | [x] Auth + Firestore Rules (`DENY`) | [x] `Lab08_Report.pdf` | Verified (Local sim)‡ |
| **Lab 09** | Processes, Threads, Services & Real `WorkManager` | [x] `27.30 MB` | [x] 1/1 Passed | [x] v1 UI Probe (v2 shot pending)* | [x] `Lab09_Report.pdf` (v2) | Upgraded & Built |
| **Lab 10** | Real CameraX, GPS, Light Sensor & On-Device ML Kit | [x] `76.16 MB` | [x] 3/3 Passed | [x] v1 UI (v2 shot pending)* | [x] `Lab10_Report.pdf` (v2) | Upgraded & Built§ |
| **Lab 11** | Security, Performance and Battery Trade-offs | [x] `26.26 MB` / **R8 `1.54 MB`** | N/A (live Keystore test) | [x] Live AES-GCM + MASVS | [x] `Lab11_Report.pdf` | Verified |
| **Lab 12** | Testing, Release and Managing App Evolution | [x] `26.25 MB` | [x] 1/1 Passed | [ ] Deferred (low RAM)* | [x] `Lab12_Report.pdf` | Built & Tested |
| **OEL** | Offline Pesticide-Dose Calculator & Unit Converter | [x] `26.38 MB` | [x] 8/8 Passed | [ ] Deferred (low RAM)* | [x] `OEL_Report.pdf` (v2) | Upgraded & Tested |
| **CCP** | Kissan Scout Pro (5-tab SQLite, Camera, GPS, Audio, Sync) | [x] `26.76 MB` | [x] 3/3 Passed | [ ] Deferred (low RAM)* | [x] `CCP_Technical_Report_IEEE.pdf` (v2) | Upgraded & Tested |
| **Final Exam** | Practical Examination & Viva Prep Pack | N/A | N/A | N/A | [x] `Final_Lab_Exam_Guide.pdf` | Complete |

### Honest Limitations / External Requirements
- **\*Pending Screenshots:** This host has `7.89 GB` total RAM (`~1.1 GB` free), causing Android 15 emulator ANRs/timeouts during the final capture pass. Blank/ANR frames were removed cleanly. All APKs are built and ready in `03 - Final Submission/Installable_APKs/` for instant install on a physical phone or Android Studio emulator.
- **†Lab 07 JUnit / FastAPI:** Gradle's forked JUnit runner on Windows fails on the non-ASCII en-dash (`–`) in the folder name `Front-End–Back-End`. The APK built cleanly with `android.overridePathCheck=true`, and `Backend_FastAPI/server.py` syntax + Pydantic DTO validation passed (`fastapi` pip package needs `pip install -r requirements.txt` to run live server).
- **‡Lab 08 & Lab 12:** No real `google-services.json`, Firebase API keys, or release keystore (`.jks`) are committed to Git (per security hygiene).
- **§Lab 10:** Live camera optics, outdoor GPS fix, and hardware light sensor changes are best demonstrated on a physical Android phone. All hard-coded demo coordinates and fabricated sample ML labels were removed and replaced with real **CameraX `1.4.2`**, **ML Kit `17.0.9`**, and **Fused Location Provider `21.3.0`**.
