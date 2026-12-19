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
