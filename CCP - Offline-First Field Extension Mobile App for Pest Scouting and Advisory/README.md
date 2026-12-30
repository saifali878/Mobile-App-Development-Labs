# CCP — Kissan Scout Pro (Offline-First Pest Scouting & Advisory App)

**Course:** IT-603 Mobile Application Development — Complex Computing Problem (Weeks 3–15, 30% of Lab Grade)  
**Mapped CLOs / GAs:** CLO-1, CLO-2, CLO-3 / GA-2, GA-4, GA-5  
**Target Region:** South Punjab (Multan, Khanewal, Lodhran, Vehari, Bahawalpur, Muzaffargarh, Shujabad)

## Upgraded Production-Ready Features (`Android_Project/`)
1. **5-Tab Navigation:**
   - **Home (Dashboard):** Live SQLite summary cards (*Total Visits*, *Pending Sync*, *Synced*, *High Alerts ≥7*), quick actions, and honest sync status.
   - **Scout (New Record):** Farmer/Plot input, Crop & District `FilterChip` selectors, Pest Severity slider (`0–10`), notes validation, **real Camera capture (`FileProvider`)**, **Gallery photo import**, **real GPS tagging** (with runtime permissions), and offline SQLite persistence.
   - **Records (Saved Visits):** Filterable (`All / Pending / Synced`), displays attached photo thumbnails, GPS coordinates, retry counts & last sync error, delete action, and Retry Sync.
   - **Advisory:** Bilingual **English / Urdu (`اردو`)** stage-wise advisories, bundled local `.wav` audio advisory playback with `onDispose` cleanup, and **Kissan Helpline (`0800-17000`)** dialer intent.
   - **Settings & Sync:** Persisted default district, Urdu toggle, configurable FastAPI server URL (`http://10.0.2.2:8000` default for emulator), and manual real HTTP sync trigger.
2. **Honest Offline-First Sync (`ScoutSyncClient`):** Sends real HTTP `POST {serverUrl}/visits` JSON payloads and tracks `retryCount` + `lastSyncError`. **Never fakes success** — records stay `PENDING` until an actual `HTTP 2xx` response is received.
3. **Automated Tests (`Tests/`):** `ScoutValidationTest.kt` — **3/3 passed**.

## NCEAC Complex Computing Problem Attributes Addressed
- **CP-1 through CP-9** documented in `Reports/CCP_Technical_Report_IEEE.pdf` (conflicting offline/low-RAM/privacy constraints, custom South Punjab scouting schema, interdependent UI/DB/media/sync layers).
