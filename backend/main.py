from fastapi import FastAPI, HTTPException, Header
from pydantic import BaseModel, Field
import os
import hmac
import httpx
from agent_team import TASK_TYPES, public_agent_catalog, run_agent_team, select_specialists

app = FastAPI(title="EQUIVETRA API", version="0.5.1", description="Bezpieczny fundament usług dla pary jeździec–koń.")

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

class AgentConsultRequest(BaseModel):
    objective: str = Field(min_length=8, max_length=1200)
    task_type: str = Field(default="general", pattern="^(general|training|health|nutrition|sport|research|breeding)$")
    context: str | None = Field(default=None, max_length=6000)
    specialists: list[str] | None = Field(default=None, max_length=4)
    allow_external_processing: bool = False

@app.get("/health")
def health():
    return {"status": "ok", "service": "equivetra-api", "version": "0.5.1"}

@app.get("/agents/catalog")
def agents_catalog():
    return {"agents": public_agent_catalog(), "task_types": list(TASK_TYPES),
            "execution": "bounded_multi_agent", "requires_server_configuration": True}

@app.post("/agents/consult")
async def agents_consult(payload: AgentConsultRequest, x_equivetra_api_key: str | None = Header(default=None)):
    expected_key = os.getenv("EQUIVETRA_API_KEY", "").strip()
    if not expected_key:
        raise HTTPException(status_code=503, detail="Usługa agentów nie jest skonfigurowana.")
    if not x_equivetra_api_key or not hmac.compare_digest(x_equivetra_api_key, expected_key):
        raise HTTPException(status_code=401, detail="Brak prawidłowego klucza API.")
    if not payload.allow_external_processing:
        raise HTTPException(status_code=403, detail="Wymagana jest świadoma zgoda na przetwarzanie treści przez zewnętrzny model AI.")
    try:
        select_specialists(payload.task_type, payload.specialists)
        if not os.getenv("OPENAI_API_KEY", "").strip():
            raise HTTPException(status_code=503, detail="Dostawca modeli AI nie jest skonfigurowany.")
        return await run_agent_team(payload.objective, payload.task_type, payload.context, payload.specialists)
    except ValueError as exc:
        raise HTTPException(status_code=422, detail=str(exc)) from exc
    except httpx.HTTPStatusError as exc:
        raise HTTPException(status_code=502, detail="Dostawca modelu AI zwrócił błąd.") from exc
    except (httpx.HTTPError, RuntimeError) as exc:
        raise HTTPException(status_code=502, detail="Nie udało się ukończyć analizy zespołowej AI.") from exc

@app.post("/pair-context/preview")
def pair_context_preview(payload: PairAssessmentRequest):
    return {"status": "received", "review_required": True,
            "message": "Dane pary zostały połączone w kontekst do dalszej analizy.",
            "context": {"rider_experience": payload.rider.experience_level,
                        "rider_goals": payload.rider.goals, "horse": payload.horse.name,
                        "session_notes_provided": bool(payload.recent_session_notes)},
            "safety_note": "To nie jest diagnozą ani indywidualną poradą weterynaryjną lub trenerską."}

@app.post("/knowledge/search")
async def knowledge_search(payload: KnowledgeSearchRequest, x_equivetra_api_key: str | None = Header(default=None)):
    """Search public web sources; private user records are never sent to the provider."""
    expected_key = os.getenv("EQUIVETRA_API_KEY", "").strip()
    if not expected_key:
        raise HTTPException(status_code=503, detail="Usługa wyszukiwania nie jest skonfigurowana.")
    if not x_equivetra_api_key or not hmac.compare_digest(x_equivetra_api_key, expected_key):
        raise HTTPException(status_code=401, detail="Brak prawidłowego klucza API.")
    api_key = os.getenv("TAVILY_API_KEY")
    if not api_key:
        raise HTTPException(status_code=503, detail="Wyszukiwanie internetowe nie jest skonfigurowane.")
    query = f"{payload.topic}: {payload.query}" if payload.topic else payload.query
    try:
        async with httpx.AsyncClient(timeout=20.0) as client:
            response = await client.post("https://api.tavily.com/search",
                headers={"Authorization": f"Bearer {api_key}", "Content-Type": "application/json"},
                json={"query": query, "topic": "general", "search_depth": "advanced",
                      "max_results": payload.max_results, "include_answer": False})
            response.raise_for_status()
            data = response.json()
    except httpx.HTTPStatusError as exc:
        raise HTTPException(status_code=502, detail="Dostawca wyszukiwania zwrócił błąd.") from exc
    except (httpx.HTTPError, ValueError) as exc:
        raise HTTPException(status_code=502, detail="Nie udało się pobrać wyników z internetu.") from exc
    results = [{"title": item.get("title"), "url": item.get("url"), "snippet": item.get("content"),
                "score": item.get("score"), "published_date": item.get("published_date")} for item in data.get("results", [])]
    return {"query": query, "provider": "Tavily", "results": results,
            "disclaimer": "Wyniki wymagają oceny jakości i aktualności. Nie stanowią diagnozy weterynaryjnej."}
