from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
from knowledge import get_topics, list_categories

app = FastAPI(title="EQUIVETRA API", version="0.3.0", description="Bezpieczny fundament usług dla pary jeździec–koń.")

class RiderProfile(BaseModel):
    experience_level: str | None = None
    goals: list[str] = Field(default_factory=list)

class HorseProfile(BaseModel):
    name: str
    age_years: float | None = None
    workload_notes: str | None = None
    recovery_notes: str | None = None

class PairAssessmentRequest(BaseModel):
    rider: RiderProfile
    horse: HorseProfile
    recent_session_notes: str | None = None

@app.get("/health")
def health():
    return {"status": "ok", "service": "equivetra-api", "version": "0.3.0"}

@app.get("/knowledge/categories")
def knowledge_categories():
    return {"categories": list_categories(), "count": len(list_categories())}

@app.get("/knowledge/topics")
def knowledge_topics(category: str | None = None):
    topics = get_topics(category)
    if category is not None and not topics:
        raise HTTPException(status_code=404, detail="Nie znaleziono kategorii bazy wiedzy.")
    return {"items": topics, "count": len(topics), "educational_only": True}

@app.post("/pair-context/preview")
def pair_context_preview(payload: PairAssessmentRequest):
    return {"status": "received", "review_required": True,
            "message": "Dane pary zostały połączone w kontekst do dalszej analizy.",
            "context": {"rider_experience": payload.rider.experience_level,
                        "rider_goals": payload.rider.goals, "horse": payload.horse.name,
                        "session_notes_provided": bool(payload.recent_session_notes)},
            "safety_note": "To nie jest diagnozą ani indywidualną poradą weterynaryjną lub trenerską."}
