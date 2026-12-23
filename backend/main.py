from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
import os
import httpx

app = FastAPI(title="EQUIVETRA API", version="0.4.0", description="Bezpieczny fundament usług dla pary jeździec–koń.")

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

class KnowledgeSearchRequest(BaseModel):
    query: str = Field(min_length=3, max_length=300)
    topic: str | None = Field(default=None, max_length=80)
    max_results: int = Field(default=5, ge=1, le=10)

@app.get("/health")
def health():
    return {"status": "ok", "service": "equivetra-api", "version": "0.4.0"}

@app.post("/pair-context/preview")
def pair_context_preview(payload: PairAssessmentRequest):
    return {"status": "received", "review_required": True,
            "message": "Dane pary zostały połączone w kontekst do dalszej analizy.",
            "context": {"rider_experience": payload.rider.experience_level,
                        "rider_goals": payload.rider.goals, "horse": payload.horse.name,
                        "session_notes_provided": bool(payload.recent_session_notes)},
            "safety_note": "To nie jest diagnozą ani indywidualną poradą weterynaryjną lub trenerską."}

@app.post("/knowledge/search")
async def knowledge_search(payload: KnowledgeSearchRequest):
    """Search public web sources; private user records are never sent to the provider."""
    api_key = os.getenv("TAVILY_API_KEY")
    if not api_key:
        raise HTTPException(status_code=503, detail="Wyszukiwanie internetowe nie jest skonfigurowane.")
    query = f"{payload.topic}: {payload.query}" if payload.topic else payload.query
    try:
        async with httpx.AsyncClient(timeout=20.0) as client:
            response = await client.post(
                "https://api.tavily.com/search",
                headers={"Authorization": f"Bearer {api_key}", "Content-Type": "application/json"},
                json={"query": query, "topic": "general", "search_depth": "advanced",
                      "max_results": payload.max_results, "include_answer": False}
            )
            response.raise_for_status()
            data = response.json()
    except httpx.HTTPStatusError as exc:
        raise HTTPException(status_code=502, detail="Dostawca wyszukiwania zwrócił błąd.") from exc
    except (httpx.HTTPError, ValueError) as exc:
        raise HTTPException(status_code=502, detail="Nie udało się pobrać wyników z internetu.") from exc
    results = [{"title": item.get("title"), "url": item.get("url"),
                "snippet": item.get("content"), "score": item.get("score"),
                "published_date": item.get("published_date")}
               for item in data.get("results", [])]
    return {"query": query, "provider": "Tavily", "results": results,
            "disclaimer": "Wyniki wymagają oceny jakości i aktualności. Nie stanowią diagnozy weterynaryjnej."}
