from fastapi.testclient import TestClient
from app.main import app

client = TestClient(app)


def test_health():
    response = client.get("/api/health")
    assert response.status_code == 200
    assert response.json()["status"] == "ok"


def test_capabilities_are_truthful_without_key(monkeypatch):
    import app.main as main
    monkeypatch.setattr(main, "LTX_API_KEY", "")
    response = client.get("/api/v1/capabilities")
    assert response.status_code == 200
    assert response.json()["provider_status"] == "awaiting_api_key"
    assert response.json()["text_to_video"] is False


def test_generation_rejects_missing_image():
    response = client.post("/api/v1/generations", json={
        "type": "image_to_video",
        "prompt": "Animate this still image with gentle camera motion",
    })
    assert response.status_code == 422


def test_generation_requires_provider_key(monkeypatch):
    import app.main as main
    monkeypatch.setattr(main, "LTX_API_KEY", "")
    response = client.post("/api/v1/generations", json={
        "type": "text_to_video",
        "prompt": "A cinematic mountain landscape at sunrise with a slow dolly shot",
    })
    assert response.status_code == 503
    assert response.json()["detail"]["code"] == "VIDEO_PROVIDER_NOT_CONFIGURED"
