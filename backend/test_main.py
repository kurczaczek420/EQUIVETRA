from fastapi.testclient import TestClient
from main import app
from agent_team import classify_safety_review, extract_output_text, select_specialists

client = TestClient(app)

def test_health_endpoint():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["status"] == "ok"

def test_pair_preview_requires_user_supplied_payload():
    response = client.post("/pair-context/preview", json={})
    assert response.status_code == 422

def test_knowledge_search_requires_authentication(monkeypatch):
    monkeypatch.setenv("EQUIVETRA_API_KEY", "server-secret")
    response = client.post("/knowledge/search", json={"query": "koń regeneracja"})
    assert response.status_code == 401

def test_knowledge_search_requires_configured_provider(monkeypatch):
    monkeypatch.setenv("EQUIVETRA_API_KEY", "server-secret")
    monkeypatch.delenv("TAVILY_API_KEY", raising=False)
    response = client.post("/knowledge/search", headers={"X-Equivetra-API-Key": "server-secret"},
        json={"query": "koń regeneracja"})
    assert response.status_code == 503

def test_knowledge_search_validates_query():
    response = client.post("/knowledge/search", json={"query": "x"})
    assert response.status_code == 422

def test_agent_catalog_contains_specialist_teams():
    response = client.get("/agents/catalog")
    assert response.status_code == 200
    ids = {agent["id"] for agent in response.json()["agents"]}
    assert {"EquiRider", "EquiHorse", "EquiHealth", "EquiNutrition", "EquiKnowledge", "EquiAnalytics"} <= ids

def test_agent_team_requires_server_api_key(monkeypatch):
    monkeypatch.delenv("EQUIVETRA_API_KEY", raising=False)
    response = client.post("/agents/consult", json={"objective": "Przeanalizuj plan treningowy"})
    assert response.status_code == 503

def test_agent_team_requires_valid_api_key(monkeypatch):
    monkeypatch.setenv("EQUIVETRA_API_KEY", "server-secret")
    response = client.post("/agents/consult", headers={"X-Equivetra-API-Key": "wrong"},
        json={"objective": "Przeanalizuj plan treningowy", "allow_external_processing": True})
    assert response.status_code == 401

def test_agent_team_requires_explicit_external_processing_consent(monkeypatch):
    monkeypatch.setenv("EQUIVETRA_API_KEY", "server-secret")
    response = client.post("/agents/consult", headers={"X-Equivetra-API-Key": "server-secret"},
        json={"objective": "Przeanalizuj plan treningowy"})
    assert response.status_code == 403

def test_agent_team_rejects_specialist_outside_task_domain(monkeypatch):
    monkeypatch.setenv("EQUIVETRA_API_KEY", "server-secret")
    response = client.post("/agents/consult", headers={"X-Equivetra-API-Key": "server-secret"},
        json={"objective": "Przeanalizuj trening konia", "task_type": "training",
              "specialists": ["EquiBreeding"], "allow_external_processing": True})
    assert response.status_code == 422

def test_agent_specialist_selection_is_bounded():
    selected = select_specialists("training")
    assert 1 <= len(selected) <= 4
    assert all("training" in a.task_types for a in selected)

def test_agent_specialist_selection_rejects_unknown_ids():
    try:
        select_specialists("general", ["UnknownAgent"])
        assert False, "Expected ValueError"
    except ValueError:
        pass

def test_agent_specialist_selection_rejects_duplicates():
    try:
        select_specialists("training", ["EquiRider", "EquiRider"])
        assert False, "Expected ValueError"
    except ValueError:
        pass

def test_agent_specialist_selection_rejects_incompatible_domain():
    try:
        select_specialists("training", ["EquiBreeding"])
        assert False, "Expected ValueError"
    except ValueError:
        pass

def test_safety_review_fails_closed():
    assert classify_safety_review("WYMAGA KOREKTY\nRyzyko przeciążenia.") == "requires_human_review"
    assert classify_safety_review("") == "requires_human_review"
    assert classify_safety_review("OK\nBrak wykrytych ryzyk.") == "reviewed_not_certified"

def test_responses_api_output_text_extraction():
    payload = {"output": [{"type": "message", "content": [{"type": "output_text", "text": "Analiza"}]}]}
    assert extract_output_text(payload) == "Analiza"
