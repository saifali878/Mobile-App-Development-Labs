# Lab 07 — Front-End–Back-End Connectivity: REST APIs with Retrofit and FastAPI

**App:** Kissan API Sync (`pk.edu.mnsuam.kissan.lab07`)  
**Course:** IT-603 Mobile Application Development (Week 7)  
**Mapped CLOs / GAs:** CLO-2, CLO-3 / GA-4, GA-5

## Components
- `Backend_FastAPI/server.py` — FastAPI REST service exposing `GET /health`, `GET /advisories?district=`, `POST /visits`, and `GET /visits`.
- `Android_Project/` — Kotlin/Compose offline-first REST client consuming the backend on `Dispatchers.IO` with graceful `IOException` fallback to cached local advisories.

## Run Backend Locally
```powershell
cd Backend_FastAPI
pip install -r requirements.txt
uvicorn server:app --host 0.0.0.0 --port 8000 --reload
```
Note: On the Android emulator, `10.0.2.2:8000` maps to the host machine's `localhost:8000`.
