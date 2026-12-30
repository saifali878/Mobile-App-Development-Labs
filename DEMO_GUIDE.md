# IT-603 Instructor Demonstration Guide (`DEMO_GUIDE.md`)

**Student:** Saif ur Rehman  
**Course:** IT-603: Mobile Application Development (BS Data Science, Sem VII — MNSUAM Multan)  
**Workspace:** `D:\Lab Manual of Mobile App`

> **Quick Tip:** Every lab keeps its own standalone Android Studio project inside `<Lab Folder>\Android_Project\`. An optional **Lab Demo Hub** (`Lab Demo Hub\Android_Project\`, package `pk.edu.mnsuam.kissan.hub`) is also provided so you can launch any installed lab APK from one screen without replacing any original project.

## Environment Check Before Demo

```powershell
$env:ANDROID_HOME = "E:\studio_data"
$env:ANDROID_USER_HOME = "D:\AndroidData\.android"
$env:ANDROID_AVD_HOME = "D:\AndroidData\.android\avd"
$env:JAVA_HOME = "E:\A studio\jbr"
```

- **Device / Emulator:** Connect a physical Android phone (USB debugging ON — best for **Lab 10 camera/GPS/light sensor** and smooth demos) **OR** start `Pixel_7` (API 35) inside Android Studio.
- **Fast Install Any Built APK (all 16 pre-built APKs are collected in `03 - Final Submission\Installable_APKs\`):**
  ```powershell
  & "E:\studio_data\platform-tools\adb.exe" install -r "D:\Lab Manual of Mobile App\03 - Final Submission\Installable_APKs\00_Lab_Demo_Hub_v1.0.apk"
  ```
  (Or install any individual lab APK from `03 - Final Submission\Installable_APKs\` or `<Lab Folder>\Android_Project\app\build\outputs\apk\debug\app-debug.apk`.)

---

## Priority Live Demonstrations

### 1. Lab 10 — Sensors, CameraX, GPS & On-Device ML
- **Project Folder:** `Lab 10 - Sensors, Camera, Location and On-device ML\Android_Project`
- **Package / App:** `pk.edu.mnsuam.kissan.lab10` (*Kissan Field Capture*)
- **Buttons to Click:**
  1. **Request Camera & Location Permissions** → Grant runtime permissions.
  2. Look at **CameraX Live Preview & Capture** → live camera viewfinder appears.
  3. Tap **Capture Photo & Run ML Kit** → saves real JPEG to app storage (`files/captures/leaf_*.jpg`), displays captured photo, and runs real **on-device ML Kit Image Labeling** (no fake sample labels).
  4. Toggle **Coarse privacy rounding (~1.1 km)** ON/OFF and tap **Get Actual GPS Location** → queries real `FusedLocationProviderClient` (with `LocationManager` fallback, zero hard-coded coordinates).
  5. Observe **Live Ambient Light Sensor (`TYPE_LIGHT`)** reading in lux.
- **Hardware / Permission Needs:** Requires `CAMERA` and `ACCESS_FINE_LOCATION`/`ACCESS_COARSE_LOCATION`. Best demonstrated on a **physical phone** (or emulator with Extended Controls → Location set + virtual camera enabled). First Gradle sync needs internet to cache CameraX, ML Kit, and Play Services Location libraries.

### 2. CCP — Kissan Scout Pro (Integrated Semester Project)
- **Project Folder:** `CCP - Offline-First Field Extension Mobile App for Pest Scouting and Advisory\Android_Project`
- **Package / App:** `pk.edu.mnsuam.kissan.ccp` (*Kissan Scout Pro*)
- **Bottom Tabs & Buttons to Click:**
  1. **Home (Dashboard):** Shows live SQLite counts (*Total Visits*, *Pending Sync*, *Synced*, *High Alerts ≥7*) and quick action buttons.
  2. **Scout (New Record):** Enter Farmer/Plot name, pick Crop & District chips, adjust Pest Severity slider (`0–10`), type notes, optionally tap **Camera Photo** / **Gallery** and **Attach Real GPS Location**, then tap **Save Record Offline (SQLite)**.
  3. **Records:** Filter *All / Pending / Synced*, view attached photo thumbnail, GPS coordinates, retry count & last error, delete records, or tap **Retry**.
  4. **Advisory:** Toggle **اردو / EN** (top-right), tap **Play Audio Advisory** (plays bundled local `.wav` cue with proper cleanup), or tap **Call Kissan Helpline (0800-17000)**.
  5. **Settings:** Change default district/language (persisted locally), configure FastAPI server URL (`http://10.0.2.2:8000` for emulator), and tap **Sync Pending Records Now**.
- **Honest Sync Behavior:** Records **stay `PENDING`** until a real FastAPI server responds with `HTTP 2xx`. There is **no fake success**.
- **Hardware / Internet Needs:** Optional local FastAPI server (`Lab 07\Backend_FastAPI\server.py`) for live sync; `CAMERA` / `LOCATION` permissions optional when attaching photos/GPS.

### 3. OEL — Offline Pesticide-Dose Calculator & Unit Converter
- **Project Folder:** `OEL - Open-Ended Mobile Feature for an Unseen Field Requirement\Android_Project`
- **Package / App:** `pk.edu.mnsuam.kissan.oel` (*Offline Dose Calc*)
- **Buttons to Click:**
  1. Enter **Field Area** (try `4.0`, `0` to show validation error, `1.1` to show partial tank rounding).
  2. Tap unit chips: **Acre / Hectare / Kanal / Marla** → instant conversion across all 4 units.
  3. Adjust **Tank Capacity (L)** or optional **Custom mL/acre**.
  4. Select any **Registered Active Ingredient** card (Imidacloprid, Emamectin, Lambda-Cyhalothrin, Azoxystrobin).
  5. Toggle **اردو / EN** (top-right) and tap **Reset**.
- **Hardware / Internet Needs:** **100% offline**, zero permissions required, works on Android 10+ (2 GB RAM).

---

## Weekly Labs 01–12 Quick Demo Table

| Lab | Project Folder (`Android_Project`) | Package | Key Buttons / Flow | Expected Output | Special Notes |
|---|---|---|---|---|---|
| **Lab 01** | `Lab 01 - Android Development Environment...` | `pk.edu.mnsuam.kissan` | **Next Crop Tip**; switch system Dark Mode / Urdu locale | Cycles Wheat → Cotton → Mango tips; preserves index on rotation; Urdu RTL mirrors | Offline |
| **Lab 02** | `Lab 02 - Activities, Lifecycle...` | `pk.edu.mnsuam.kissan.lab02` | **Browse Crops** → tap crop → **Back**; **Call Helpline**; **Share Tip**; rotate phone | Live lifecycle log updates (`onCreate`/`onStart`/`onResume`/`onPause`/`onStop`/`onDestroy`); opens dialer `080017000` & share sheet | Offline |
| **Lab 03** | `Lab 03 - Form Design with Material 3...` | `pk.edu.mnsuam.kissan.lab03` | Type short CNIC (`12345`), valid CNIC (13 digits), phone (`03001234567`), District dropdown, Crop chips, **Register Farmer** | Inline validation errors; button disabled until all fields valid; `48dp` targets + heading semantics | Offline |
| **Lab 04** | `Lab 04 - App Architecture, MVVM...` | `pk.edu.mnsuam.kissan.lab04` | Tap season chips (**All / Rabi / Kharif / Perennial / Annual**) | `StateFlow<CropUiState>` updates Loading → Ready filtered cards. Matching Flutter code in `Flutter_Comparison/` | Offline |
| **Lab 05** | `Lab 05 - Lists, Resources, Media...` | `pk.edu.mnsuam.kissan.lab05` | **Toggle Dark / Light**; **Play Audio Advisory** / **Stop Audio**; Urdu locale | `LazyColumn` with stable keys plays local `.wav` audio assets & cleans up in `onDispose` | Offline |
| **Lab 06** | `Lab 06 - Local Data Storage...` | `pk.edu.mnsuam.kissan.lab06` | District/Lang chips (DataStore), Field chips, Pest Slider, **Save Visit Locally**, **Mark Synced Flag / Delete** | Persists to normalized SQLite v2 (`Farmer → FieldPlot → Visit` + `photoUri` migration) & DataStore across app restarts | Offline |
| **Lab 07** | `Lab 07 - Front-End–Back-End...` | `pk.edu.mnsuam.kissan.lab07` | District chips, **Refresh API**, **Upload Visit** | Offline: honest `CACHE` fallback. Online (run `uvicorn server:app --host 0.0.0.0 --port 8000` in `Backend_FastAPI\`): loads live JSON & returns `201 Created` | Optional local FastAPI server (`10.0.2.2:8000` allowed via `network_security_config.xml`) |
| **Lab 08** | `Lab 08 - Cloud Back End with Firebase...` | `pk.edu.mnsuam.kissan.lab08` | **Sign In (Auth Demo)**, **Add Visit**, **Subscribe FCM**, **Sign Out** | Demonstrates `users/{uid}/visits` rule (`ALLOW` owner / `DENY` others/unauth) | Local Rules simulator — no real `google-services.json` committed for security |
| **Lab 09** | `Lab 09 - Processes, Threads...` | `pk.edu.mnsuam.kissan.lab09` | **Run IO Sync** while tapping **Tap UI (+1)**; **Grant POST_NOTIFICATIONS**; **Run SyncWorker Now**; **Schedule 6h Periodic** | UI stays smooth during IO work; real `WorkManager` `CoroutineWorker` runs, updates `WorkInfo.State`, and posts notification | `POST_NOTIFICATIONS` on Android 13+ |
| **Lab 10** | `Lab 10 - Sensors, Camera...` | `pk.edu.mnsuam.kissan.lab10` | See Priority Demo #1 above | Real CameraX capture, ML Kit labels, real GPS, live `TYPE_LIGHT` sensor | Permissions + hardware recommended |
| **Lab 11** | `Lab 11 - Security, Performance...` | `pk.edu.mnsuam.kissan.lab11` | **Encrypt & Decrypt Demo Token**; review MASVS cards | Live `AndroidKeyStore` AES-256-GCM round-trip match (`true`). Debug APK `26.26 MB` → R8 Release `1.54 MB` (`94.1%` smaller) | Offline |
| **Lab 12** | `Lab 12 - Testing, Release...` | `pk.edu.mnsuam.kissan.lab12` | Inspect release metadata, CI workflow summary & staged rollout plan | Verified `Lab12ReleaseTest`, `CI_Workflow\android.yml`, `RELEASE_AND_ROLLOUT_PLAN.md` | No `.jks` keystore committed |

---

## Starting the Optional FastAPI Backend (for Lab 07 & CCP Live Sync)

```powershell
cd "D:\Lab Manual of Mobile App\Lab 07 - Front-End–Back-End Connectivity, REST APIs with Retrofit and FastAPI\Backend_FastAPI"
pip install -r requirements.txt
uvicorn server:app --host 0.0.0.0 --port 8000 --reload
```
Open `http://127.0.0.1:8000/docs` in a browser to show Swagger/OpenAPI docs to the instructor.
