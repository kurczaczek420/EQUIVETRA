from fastapi.testclient import TestClient
from main import app

client = TestClient(app)

def test_health_endpoint():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["status"] == "ok"

def test_pair_preview_requires_user_supplied_payload():
    response = client.post("/pair-context/preview", json={})
    assert response.status_code == 422

def test_knowledge_search_requires_configured_provider(monkeypatch):
    monkeypatch.delenv("TAVILY_API_KEY", raising=False)
    response = client.post("/knowledge/search", json={"query": "koń regeneracja"})
    assert response.status_code == 503

def test_knowledge_search_validates_query():
    response = client.post("/knowledge/search", json={"query": "x"})
    assert response.status_code == 422
