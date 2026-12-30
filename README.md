# ARVAN AI VIDEO STUDIO

An Android-first cinematic AI video creation studio.

## Current milestone — 0.1.0
- Kotlin + Jetpack Compose Android shell
- Home, Text-to-Video, Image-to-Video, Storyboard, Projects, Settings screens
- FastAPI backend health and capability endpoints
- GitHub Actions workflow for debug APK build

> Video generation is not active yet. A real provider, server deployment, credentials, quota handling, and licensing review are required before generation can be enabled.

## Build Android APK
The GitHub Actions workflow builds a debug APK on pushes to `main`. Download it from the successful workflow run's Artifacts section.

## Run backend locally
```bash
cd backend
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --reload
```

Health check: `GET /api/health`

## Package
`com.arvan.aivideostudio`
