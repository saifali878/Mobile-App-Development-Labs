# Final Lab Exam — Practical Examination & Viva Preparation Pack

**Course:** IT-603 Mobile Application Development (Week 16 — 20% of Lab Grade)  
**Mapped CLO / GA:** CLO-2 / GA-4

## Quick-Review Cheat Sheet Across All 12 Labs

| Lab | Key Concept | Most Likely Practical / Viva Question | Concise Answer |
|---|---|---|---|
| 01 | Manifest, Gradle, Compose | Role of `libs.versions.toml`? | Centralized single source of truth for plugin/dependency versions. |
| 02 | Lifecycle, Intents, Navigation | Activity sequence on rotation? | `onPause → onStop → onDestroy → onCreate → onStart → onResume`. |
| 03 | Forms, Validation, Accessibility | Minimum touch target size? | `48dp × 48dp` (`Modifier.heightIn(min = 48.dp)`). |
| 04 | MVVM, UDF, Flutter vs Native | Why does `ViewModel` survive rotation? | Scoped to `ViewModelStore`, retained across configuration changes. |
| 05 | LazyColumn, Media, Urdu RTL | Why stable `key` in `LazyColumn`? | Preserves item state/animations and avoids unnecessary recompositions. |
| 06 | Room / SQLite & DataStore | DataStore vs `SharedPreferences`? | Async Flow-based, type-safe, transactional, main-thread safe. |
| 07 | REST, FastAPI & Offline-First | Why `suspend` for network calls? | Suspends coroutine off the main thread without blocking UI frames. |
| 08 | Firebase Auth, Firestore, FCM | Why are security rules mandatory? | Client apps are untrusted; server-side rules enforce `auth.uid == uid`. |
| 09 | Coroutines, ANR, WorkManager | Why WorkManager over a raw Thread? | Survives app kill/reboot, respects network/battery constraints & backoff. |
| 10 | Permissions, CameraX, GPS, ML | Fine vs coarse location? | Fine uses GPS/Wi-Fi (~meters); coarse uses cell/IP (~km) with better privacy. |
| 11 | Profiler, R8, Keystore, MASVS | What does disabling cleartext do? | Blocks unencrypted `http://` traffic to prevent MITM eavesdropping. |
| 12 | Unit/UI Tests, CI, Staged Rollout | `versionCode` vs `versionName`? | `versionCode` = monotonic int for store; `versionName` = human SemVer string. |

## Core Kotlin Patterns to Practice Live
1. `rememberSaveable` vs `remember` vs `StateFlow` in `ViewModel`
2. Explicit `Intent(this, Target::class.java)` vs Implicit `Intent(Intent.ACTION_DIAL, Uri.parse("tel:..."))`
3. Validation regexes: CNIC `^\d{13}$`, Pakistani mobile `^03\d{9}$`
4. `LazyColumn(items(list, key = { it.id }))`
5. `DisposableEffect(Unit) { onDispose { player.release() } }`
6. `SQLite` / Room `Migration(1, 2)` with `ALTER TABLE Visit ADD COLUMN photoUri TEXT`
7. `withContext(Dispatchers.IO)` for I/O work
8. `AndroidKeyStore` AES-256-GCM token encryption
