# ARVAN AI VIDEO STUDIO

An Android-first cinematic AI video creation studio.

## Current milestone — 0.2.0
- Kotlin + Jetpack Compose Android application
- Text-to-video and image-to-video screens connected to the backend API
- LTX-2.5 Fast/Pro provider adapter with asynchronous job polling
- Estimated generation cost returned to the Android client
- FastAPI backend health and capability endpoints
- Render deployment blueprint
- GitHub Actions checks for backend tests and Android APK build

> Real generation requires deploying the backend and adding a valid LTX API key. The app does not contain provider credentials. Storyboard and project-library screens are currently placeholders, not completed production features.

## Provider and cost
The default model is `ltx-2-5-fast`. Current official LTX API rates list:
- 720p: $0.09 per generated second (Fast), $0.12 (Pro)
- 1080p: $0.13 per generated second (Fast), $0.17 (Pro)

The app currently requests an 8-second, vertical 720p Fast generation. The backend returns an estimate; the provider's final billing is authoritative. Prices can change. Check [official LTX pricing](https://docs.ltx.io/pricing).

## Deploy backend on Render
1. Open [Render](https://render.com/) and sign in.
2. Choose **New → Blueprint** and connect this repository.
3. Render reads the root `render.yaml` and creates the backend web service.
4. In the service environment settings, add `LTXV_API_KEY` using an API key from the [LTX Developer Console](https://console.ltx.io/).
5. Wait for deployment. Confirm `https://YOUR-SERVICE.onrender.com/api/health` returns JSON with `"status":"ok"`.
6. Open ARVAN AI VIDEO STUDIO → Settings and paste the service base URL (without a trailing path), then save.

The Render free web service may sleep when idle and cold-start on the next request. Provider generations are separately billed by LTX; the app does not include free or unlimited generation credits.

## Generate a video
- Text-to-video: enter a descriptive prompt and submit.
- Image-to-video: provide a publicly reachable HTTPS image URL and describe the desired motion.
- The app submits a job, polls its status, and opens the returned MP4 URL when ready.

## Run backend locally
```bash
cd backend
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --reload
```

Health check: `GET /api/health`

Tests:
```bash
cd backend
pytest -q
```

## Security
- Never put `LTXV_API_KEY` in the Android app or commit it to Git.
- Store the key only in the backend host's environment variables.
- Rotate the key if it is ever exposed.
- Configure `CORS_ORIGINS` to a restricted list if browser clients are added.

## Package
`com.arvan.aivideostudio`
