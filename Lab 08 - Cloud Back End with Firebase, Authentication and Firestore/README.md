# Lab 08 — Cloud Back End with Firebase: Authentication and Firestore

**App:** Kissan Cloud Sync (`pk.edu.mnsuam.kissan.lab08`)  
**Course:** IT-603 Mobile Application Development (Week 8)  
**Mapped CLOs / GAs:** CLO-2, CLO-1 / GA-2, GA-4

## Components
- `Firebase_Config/firestore.rules` — Least-privilege Firestore rules restricting `users/{uid}/visits/{visitId}` to authenticated owners (`request.auth.uid == uid`).
- `Android_Project/` — Demonstrates Authentication state, user-scoped `users/{uid}/visits` rule evaluation (`ALLOW`/`DENY`), and FCM district topic subscription (`alerts_multan`).
- **Secret Hygiene:** No real `google-services.json` or Firebase API keys are committed to Git. Add your own Firebase Spark config locally to connect to live cloud services.
