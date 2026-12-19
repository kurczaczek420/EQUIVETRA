from fastapi.testclient import TestClient
from main import app

client = TestClient(app)

def test_health_endpoint():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["status"] == "ok"

def test_pair_context_preview_requires_review_and_does_not_claim_diagnosis():
    payload = {
        "rider": {"experience_level": "średniozaawansowany", "goals": ["poprawa równowagi"]},
        "horse": {"name": "Luna", "age_years": 9, "workload_notes": "lekki trening"},
        "recent_session_notes": "spokojna praca"
    }
    response = client.post("/pair-context/preview", json=payload)
    assert response.status_code == 200
    data = response.json()
    assert data["status"] == "received"
    assert data["review_required"] is True
    assert data["context"]["horse"] == "Luna"
    assert "nie jest diagnozą" in data["safety_note"]
