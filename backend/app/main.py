from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware

app = FastAPI(title="ARVAN AI VIDEO STUDIO API", version="0.1.0")
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=False,
    allow_methods=["GET", "POST"],
    allow_headers=["*"],
)

@app.get("/api/health")
def health():
    return {"status": "ok", "service": "arvan-ai-video-studio", "version": "0.1.0"}

@app.get("/api/v1/capabilities")
def capabilities():
    return {
        "text_to_video": False,
        "image_to_video": False,
        "storyboard": False,
        "provider_status": "not_configured",
        "message": "Connect a video provider before enabling generation."
    }

@app.post("/api/v1/generations")
def create_generation():
    raise HTTPException(status_code=503, detail={
        "code": "VIDEO_PROVIDER_NOT_CONFIGURED",
        "message": "No video generation provider is configured yet."
    })
