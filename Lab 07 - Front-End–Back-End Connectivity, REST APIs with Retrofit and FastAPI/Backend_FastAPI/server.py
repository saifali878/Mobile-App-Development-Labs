# FastAPI Reference Backend for Lab 07 (Kissan Mausam REST API)
from datetime import datetime
from typing import List, Optional
from pydantic import BaseModel, Field

ADVISORIES_DB = [
    {"id": 1, "district": "Multan", "crop": "Wheat", "stage": "CRI", "title": "First Irrigation", "message": "Irrigate wheat 20-25 DAS.", "updated_at": "2026-12-28T08:00:00Z"},
    {"id": 2, "district": "Multan", "crop": "Mango", "stage": "Hygiene", "title": "Orchard Cleanup", "message": "Remove fallen fruit weekly to control fruit fly.", "updated_at": "2026-12-28T08:00:00Z"},
    {"id": 3, "district": "Khanewal", "crop": "Cotton", "stage": "Vegetative", "title": "Whitefly Alert", "message": "Scout 20 plants/acre early morning before spraying.", "updated_at": "2026-12-28T08:00:00Z"},
    {"id": 4, "district": "Bahawalpur", "crop": "Rice", "stage": "Tillering", "title": "Water Depth", "message": "Maintain 2-3 inches standing water.", "updated_at": "2026-12-28T08:00:00Z"},
]
VISITS_DB: List[dict] = []

class AdvisoryDto(BaseModel):
    id: int
    district: str
    crop: str
    stage: str
    title: str
    message: str
    updated_at: str

class VisitDto(BaseModel):
    client_id: str = Field(..., min_length=1)
    field_name: str
    district: str
    pest_score: int = Field(..., ge=0, le=10)
    notes: str = ""
    recorded_at: Optional[str] = None

def create_app():
    from fastapi import FastAPI, Query
    app = FastAPI(title="Kissan Mausam Agri API", version="1.0.0")

    @app.get("/health")
    def health():
        return {"status": "ok", "visits_count": len(VISITS_DB)}

    @app.get("/advisories", response_model=List[AdvisoryDto])
    def advisories(district: str = Query(..., description="South Punjab district name")):
        d = district.strip().lower()
        matches = [a for a in ADVISORIES_DB if a["district"].lower() == d]
        return matches if matches else ADVISORIES_DB

    @app.post("/visits", status_code=201)
    def upload_visit(visit: VisitDto):
        record = visit.model_dump()
        record["recorded_at"] = record["recorded_at"] or datetime.utcnow().isoformat() + "Z"
        VISITS_DB.append(record)
        return {"status": "synced", "client_id": visit.client_id, "server_total": len(VISITS_DB)}

    @app.get("/visits")
    def list_visits():
        return VISITS_DB

    return app

# Launch with: uvicorn server:app --host 0.0.0.0 --port 8000 --reload
try:
    app = create_app()
except ImportError:
    app = None
