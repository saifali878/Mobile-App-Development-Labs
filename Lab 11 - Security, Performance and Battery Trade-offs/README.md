# Lab 11 — Security, Performance and Battery Trade-offs

**App:** Kissan Security Lab (`pk.edu.mnsuam.kissan.lab11`)  
**Course:** IT-603 Mobile Application Development (Week 11)  
**Mapped CLOs / GAs:** CLO-3, CLO-2 / GA-4, GA-5

## Components
- `res/xml/network_security_config.xml` — Disables cleartext HTTP (`cleartextTrafficPermitted="false"`).
- `security/KeystoreTokenVault.kt` — Hardware/AndroidKeyStore AES-256-GCM encryption for sensitive auth tokens.
- R8 release minification & resource shrinking verified live:
  - Debug APK: `26.26 MB` (`27,539,792 bytes`)
  - R8 Release APK: `1.54 MB` (`1,618,519 bytes`) — **`94.1%` size reduction**
- OWASP MASVS checklist rendered directly inside the app and report.
