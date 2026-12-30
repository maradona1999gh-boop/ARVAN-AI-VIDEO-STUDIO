import os
import uuid
from typing import Literal, Optional

import httpx
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field, HttpUrl, model_validator

LTX_BASE_URL = "https://api.ltx.io"
LTX_API_KEY = os.getenv("LTXV_API_KEY", "").strip()
DEFAULT_MODEL = os.getenv("LTX_DEFAULT_MODEL", "ltx-2-5-fast")
ALLOWED_MODELS = {"ltx-2-5-fast", "ltx-2-5-pro"}
ALLOWED_RESOLUTIONS = {"720x1280", "1280x720", "1080x1920", "1920x1080"}

app = FastAPI(title="ARVAN AI VIDEO STUDIO API", version="0.2.0")
app.add_middleware(
    CORSMiddleware,
    allow_origins=os.getenv("CORS_ORIGINS", "*").split(","),
    allow_credentials=False,
    allow_methods=["GET", "POST"],
    allow_headers=["*"],
)


class GenerationRequest(BaseModel):
    type: Literal["text_to_video", "image_to_video"] = "text_to_video"
    prompt: str = Field(min_length=8, max_length=5000)
    image_uri: Optional[HttpUrl] = None
    model: Literal["ltx-2-5-fast", "ltx-2-5-pro"] = DEFAULT_MODEL
    duration: int = Field(default=8, ge=2, le=20)
    resolution: Literal["720x1280", "1280x720", "1080x1920", "1920x1080"] = "720x1280"
    generate_audio: bool = True

    @model_validator(mode="after")
    def image_required_for_image_mode(self):
        if self.type == "image_to_video" and self.image_uri is None:
            raise ValueError("image_uri is required for image_to_video")
        return self


def estimate_cost(model: str, resolution: str, duration: int) -> float:
    # Current official LTX API rates: 720p Fast $0.09/s, Pro $0.12/s;
    # 1080p Fast $0.13/s, Pro $0.17/s.
    is_1080 = resolution.startswith("1080") or resolution.endswith("1080")
    rate = (0.13 if is_1080 else 0.09) if model.endswith("fast") else (0.17 if is_1080 else 0.12)
    return round(rate * duration, 2)


def require_provider():
    if not LTX_API_KEY:
        raise HTTPException(
            status_code=503,
            detail={
                "code": "VIDEO_PROVIDER_NOT_CONFIGURED",
                "message": "LTX API key is missing. Set LTXV_API_KEY on the backend host.",
            },
        )


@app.get("/api/health")
def health():
    return {"status": "ok", "service": "arvan-ai-video-studio", "version": "0.2.0"}


@app.get("/api/v1/capabilities")
def capabilities():
    configured = bool(LTX_API_KEY)
    return {
        "text_to_video": configured,
        "image_to_video": configured,
        "storyboard": True,
        "provider": "LTX",
        "provider_status": "configured" if configured else "awaiting_api_key",
        "default_model": DEFAULT_MODEL,
        "supported_models": sorted(ALLOWED_MODELS),
        "supported_resolutions": sorted(ALLOWED_RESOLUTIONS),
        "message": "Generation is available when the backend has a valid LTX API key and credits."
        if configured else "Add LTXV_API_KEY to the backend environment to enable generation.",
    }


@app.post("/api/v1/generations", status_code=202)
async def create_generation(payload: GenerationRequest):
    require_provider()
    if payload.model not in ALLOWED_MODELS:
        raise HTTPException(status_code=422, detail="Unsupported model.")
    endpoint = "image-to-video" if payload.type == "image_to_video" else "text-to-video"
    body = {
        "prompt": payload.prompt,
        "model": payload.model,
        "duration": payload.duration,
        "resolution": payload.resolution,
        "generate_audio": payload.generate_audio,
    }
    if payload.type == "image_to_video":
        body["image_uri"] = str(payload.image_uri)

    request_id = str(uuid.uuid4())
    try:
        async with httpx.AsyncClient(timeout=45.0) as client:
            response = await client.post(
                f"{LTX_BASE_URL}/v2/{endpoint}",
                headers={
                    "Authorization": f"Bearer {LTX_API_KEY}",
                    "Content-Type": "application/json",
                    "Idempotency-Key": request_id,
                },
                json=body,
            )
    except httpx.TimeoutException:
        raise HTTPException(status_code=504, detail={"code": "PROVIDER_TIMEOUT", "message": "LTX did not respond in time."})
    except httpx.HTTPError:
        raise HTTPException(status_code=502, detail={"code": "PROVIDER_UNAVAILABLE", "message": "Could not reach the video provider."})

    if response.status_code >= 400:
        try:
            provider_error = response.json()
        except ValueError:
            provider_error = {"message": "Provider rejected the request."}
        raise HTTPException(
            status_code=502 if response.status_code >= 500 else response.status_code,
            detail={"code": "PROVIDER_REQUEST_FAILED", "provider_status": response.status_code, "provider_error": provider_error},
        )

    data = response.json()
    return {
        "id": data["id"],
        "created_at": data.get("created_at"),
        "status": "pending",
        "provider": "LTX",
        "endpoint": endpoint,
        "estimated_cost_usd": estimate_cost(payload.model, payload.resolution, payload.duration),
        "currency": "USD",
        "note": "Estimate only; final charge follows provider billing.",
    }


@app.get("/api/v1/generations/{generation_id}")
async def get_generation(generation_id: str, type: Literal["text_to_video", "image_to_video"] = "text_to_video"):
    require_provider()
    endpoint = "image-to-video" if type == "image_to_video" else "text-to-video"
    async with httpx.AsyncClient(timeout=30.0) as client:
        response = await client.get(
            f"{LTX_BASE_URL}/v2/{endpoint}/{generation_id}",
            headers={"Authorization": f"Bearer {LTX_API_KEY}"},
        )
    if response.status_code == 404:
        raise HTTPException(status_code=404, detail={"code": "GENERATION_NOT_FOUND", "message": "Generation job was not found or has expired."})
    if response.status_code >= 400:
        raise HTTPException(status_code=502, detail={"code": "PROVIDER_STATUS_FAILED", "provider_status": response.status_code})
    data = response.json()
    result = data.get("result") or {}
    return {
        "id": data.get("id", generation_id),
        "status": data.get("status", "pending"),
        "video_url": result.get("video_url"),
        "error": data.get("error"),
        "created_at": data.get("created_at"),
        "completed_at": data.get("completed_at"),
    }
