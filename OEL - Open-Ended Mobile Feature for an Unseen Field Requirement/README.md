# OEL — Offline Pesticide-Dose Calculator with Unit Conversion

**Course:** IT-603 Mobile Application Development (Week 13)  
**Mapped CLOs / GAs:** CLO-2, CLO-3 / GA-4, GA-5  
**App:** Offline Dose Calc (`pk.edu.mnsuam.kissan.oel`)

## Features Implemented (100% Offline, Android 10+ / 2 GB RAM)
- Full decimal sanitization & live input validation for **Field Area**, **Tank Capacity (L)**, and optional **Custom Dose Rate (mL/acre)**.
- Instant conversion across all 4 agricultural area units (**Acre ↔ Hectare ↔ Kanal ↔ Marla**).
- 4 registered pesticide reference presets (Imidacloprid 20% SL, Emamectin Benzoate 1.9% EC, Lambda-Cyhalothrin 2.5% EC, Azoxystrobin 23% SC) with Pre-Harvest Interval (PHI) safety reminders.
- Calculates total product (mL & L), spray water volume (L), rounded-up knapsack tank count, and exact product mix per tank.
- State preserved across rotation (`rememberSaveable`), **Urdu / English** label toggle, and **Reset** action.
- **Automated Tests (`Tests/`):** `PesticideCalculatorTest.kt` — **8/8 passed**.

## Alternatives Trade-off Summary
| Criterion | Pure Kotlin Offline (Chosen) | WebView / PWA | REST API Backend |
|---|---|---|---|
| Offline reliability | 100% deterministic | Cache eviction risk | Fails offline |
| Memory footprint (2 GB RAM) | Minimal (Compose only) | +80–150 MB Chromium | Low (+HTTP client) |
| APK size growth | **< 0.1 MB** (well under 5 MB cap) | ~0.2 MB + cache | ~1–2 MB |
| Security surface | Zero network permissions | XSS / JS surface | TLS / auth uptime |

> **Safety Note:** Educational reference presets only. Always verify official registered Punjab Agriculture Department labels, wear PPE, and observe listed PHI periods.
