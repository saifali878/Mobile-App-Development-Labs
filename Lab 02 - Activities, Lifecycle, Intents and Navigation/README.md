# Lab 02 — Activities, Lifecycle, Intents and Navigation

**App:** Kissan Mausam (`pk.edu.mnsuam.kissan`)  
**Course:** IT-603 Mobile Application Development (Week 2)  
**Mapped CLOs / GAs:** CLO-2, CLO-1 / GA-2, GA-4

## Objectives
1. Observe and log Activity lifecycle callbacks during launch, rotation, and backgrounding.
2. Trigger implicit intents (`Intent.ACTION_DIAL` for the Kissan Helpline `080017000`, and `Intent.ACTION_SEND` to share a crop tip).
3. Implement multi-screen navigation (`Home`, `CropList`, `CropDetail`) using Navigation Compose with crop ID arguments and correct back-stack handling.

## Key Files
- `MainActivity.kt` — Logs lifecycle callbacks (`onCreate`, `onStart`, `onResume`, `onPause`, `onStop`, `onRestart`, `onDestroy`) via `Log.d("KissanLifecycle", ...)` and records them in `LifecycleLogRepository`.
- `data/CropCatalog.kt` — South Punjab crop dataset (Wheat, Cotton, Mango, Rice, Sugarcane).
- `ui/AppNav.kt` — Multi-screen navigation graph (`Home` → `CropList` → `CropDetail/{cropId}`).
- `ui/IntentsHelper.kt` — Helper builders for helpline dialer and share-sheet intents.
