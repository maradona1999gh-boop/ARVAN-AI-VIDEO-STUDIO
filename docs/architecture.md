# Architecture

## Product direction
Android-first cinematic creator studio. The first release establishes the app shell and a provider-neutral cloud API boundary. Video generation remains disabled until a real provider and credentials are configured.

## Android
- Kotlin + Jetpack Compose
- Package: com.arvan.aivideostudio
- Screens: Home, Text-to-Video, Image-to-Video, AI Storyboard, Projects, Settings
- Minimum Android: API 26

## Backend
- FastAPI
- GET /api/health
- GET /api/v1/capabilities
- POST /api/v1/generations returns HTTP 503 until a provider is configured

## Security and cost
- Provider credentials stay server-side.
- Never commit API keys or production secrets.
- Free credits and open-weight models are subject to quotas, GPU costs, and model licences.
- Never claim a video was generated unless a provider returns a verifiable artifact.

## Next milestones
1. Add project persistence and generation job status.
2. Select and verify a video provider and commercial licence.
3. Add secure provider configuration and server-side job queue.
4. Implement storyboard, generation progress, retry/cancel, and MP4 export.
