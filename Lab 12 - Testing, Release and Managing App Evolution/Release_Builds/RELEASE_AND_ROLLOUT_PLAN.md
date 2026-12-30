# Staged Rollout & Release Evolution Plan — Kissan Mausam

**Application ID:** `pk.edu.mnsuam.kissan`  
**Version Strategy:** `versionCode` (strictly monotonic integer, e.g. `1 -> 2 -> 3`) and semantic `versionName` (`MAJOR.MINOR.PATCH`, e.g. `1.0.0 -> 1.1.0`)

## Release Checklist (Signed AAB)
1. Run full unit tests (`./gradlew testDebugUnitTest`), Compose UI tests, and Android Lint (`./gradlew lint`).
2. Verify `isMinifyEnabled = true` and `isShrinkResources = true` with R8 keep rules tested on a low-end device.
3. Confirm `network_security_config.xml` disallows cleartext HTTP in release builds.
4. Load upload keystore path/passwords from environment variables or `local.properties` — **NEVER commit `.jks` or `.keystore` files to Git**.
5. Build signed Android App Bundle (`./gradlew bundleRelease`).

## Staged Rollout Schedule (Google Play Console)
| Stage | Traffic % | Duration | Exit Criteria |
|---|---|---|---|
| Internal Testing | Field QA Team (5–10 testers) | 48 hrs | Zero P0/P1 crashes, offline sync verified |
| Closed Beta | 10% Multan Extension Officers | 5 days | Crash-free sessions ≥ 99.5%, ANR rate < 0.47% |
| Staged Production | 20% → 50% → 100% | 7 days | Stable metrics & positive Urdu usability feedback |

## Rollback Plan
- Halt rollout immediately inside Play Console if crash-free sessions drop below `99.0%` or ANR rate exceeds `0.47%`.
- Issue a hotfix increment (`versionCode + 1`, patch `versionName`, e.g. `1.0.1`) rather than reusing an old `versionCode`.
- Preserve Room database forward migration safety so hotfixes never corrupt unsynced field scouting visits.
