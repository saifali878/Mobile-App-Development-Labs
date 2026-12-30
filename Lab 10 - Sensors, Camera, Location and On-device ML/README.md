# Lab 10 — Sensors, Camera, Location and On-device ML

**App:** Kissan Field Capture (`pk.edu.mnsuam.kissan.lab10`)  
**Course:** IT-603 Mobile Application Development (Week 10)  
**Mapped CLOs / GAs:** CLO-2, CLO-3 / GA-4, GA-5

## Real Features Implemented (v2.0.0)
- **Runtime Permissions:** `ActivityResultContracts.RequestMultiplePermissions()` for `CAMERA`, `ACCESS_FINE_LOCATION`, and `ACCESS_COARSE_LOCATION` with clear denial handling.
- **CameraX Live Preview & Capture:** `androidx.camera` (`1.4.2`) `PreviewView` + `ImageCapture` bound to `LifecycleOwner`; saves captured JPEGs into app storage (`files/captures/leaf_*.jpg`) and displays the captured bitmap in the UI.
- **On-Device ML Kit Image Labeling:** `com.google.mlkit:image-labeling:17.0.9` processes the **actual captured photo** via `InputImage.fromFilePath(...)` and lists detected labels with confidence percentages (no fabricated sample labels).
- **Real Device/Emulator GPS:** `com.google.android.gms:play-services-location:21.3.0` `FusedLocationProviderClient` with `LocationManager` last-known fallback (no hard-coded coordinates) and optional coarse privacy rounding (~1.1 km).
- **Live Ambient Light Sensor:** Real `Sensor.TYPE_LIGHT` listener with lifecycle-safe registration/unregistration inside `DisposableEffect` and lighting-quality classification.

## Automated Tests (`Tests/`)
- `Lab10SensorTest.kt`: 3/3 passed (`lightAdvisory_classifiesAllRanges`, `formatCoordinates_appliesCoarsePrivacyRounding`, `formatConfidence_clampsPercentageBounds`).

## Hardware Notes
- Best demonstrated on a **physical Android phone** for live camera optics, real outdoor GPS fix, and hardware light sensor changes. On an emulator, configure a virtual camera scene and set coordinates under Extended Controls → Location.
