# Lab 12 — Testing, Release and Managing App Evolution

**App:** Kissan Release Lab (`pk.edu.mnsuam.kissan.lab12`)  
**Course:** IT-603 Mobile Application Development (Week 12)  
**Mapped CLOs / GAs:** CLO-2, CLO-3 / GA-4, GA-5

## Components
- `CI_Workflow/android.yml` — GitHub Actions CI workflow running unit tests, lint, and debug build.
- `Release_Builds/RELEASE_AND_ROLLOUT_PLAN.md` — Semantic versioning policy, signing-key hygiene checklist, staged rollout schedule, and rollback triggers.
- `Lab12ReleaseTest.kt` — Unit tests validating `versionCode` and SemVer `versionName`.
