# Lab 09 — Processes, Threads, Services and Background Work

**App:** Kissan Background Work (`pk.edu.mnsuam.kissan.lab09`)  
**Course:** IT-603 Mobile Application Development (Week 9)  
**Mapped CLOs / GAs:** CLO-2, CLO-3 / GA-4, GA-5

## Components
- Interactive **UI Responsiveness Probe** contrasting blocking main-thread ANRs with non-blocking `withContext(Dispatchers.IO)` execution.
- Documented `WorkManager` periodic sync policy (`kissan_visit_sync`, 6-hour interval, `NetworkType.CONNECTED`, `BatteryNotLow`, exponential 15-min backoff).
