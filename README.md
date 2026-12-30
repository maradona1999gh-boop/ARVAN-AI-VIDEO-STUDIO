# ARVAN AI VIDEO STUDIO

An Android-first cinematic AI video creation studio.

## Current milestone — 0.3.0
- Kotlin + Jetpack Compose Android application
- Direct Agnes AI video API integration (no Render backend required)
- Text-to-video using `agnes-video-2.5-flash`
- Image-to-video using a supplied HTTPS image URL as the first frame
- Vertical 9:16, 720P output; 4–12 second duration
- Asynchronous generation and result polling
- API key stored locally using Android Keystore AES-GCM encryption
- GitHub Actions checks for backend tests and Android APK build

## Free-use notes
Agnes documents free/default API access with request-per-minute limits and states that its core multimodal models are available to free users. The `agnes-video-2.5-flash` model has also been listed with a temporary $0/second promotion. Availability, quotas, promotional pricing, and access rules can change. Check the Agnes dashboard before each production use. The app does not promise unlimited generation.

Official references:
- [Agnes API FAQ](https://wiki.agnes-ai.com/en/docs/faqs)
- [Agnes model catalog](https://github.com/AgnesAI-Labs/skills/blob/main/agnes-ai-models/references/model_catalog.md)
- [Agnes API platform](https://platform.agnes-ai.com/)

## Configure the app
1. Install the Android APK.
2. Open Settings → Agnes AI API key.
3. Paste your Agnes API key (do not include the word `Bearer`) and save.
4. Open Text to Video or Image to Video and submit a prompt.
5. The app submits a job to `POST https://apihub.agnes-ai.com/v1/videos`, then polls the returned `video_id` at the Agnes result endpoint.

The API key is encrypted on the device using Android Keystore. This direct-to-provider integration is intended for personal testing. It is not a suitable secret-management architecture for a public multi-user release because a key used by a client app can potentially be extracted from a compromised device. A public release should move provider calls behind an authenticated server-side proxy.

## Current limitations
- Image-to-video currently accepts a publicly reachable HTTPS image URL; direct gallery upload is not implemented.
- Storyboard and Projects screens are still placeholders.
- Video generation requires network access and is subject to Agnes availability, free-tier limits, and model-specific rules.
- The APK produced by CI is a debug build, not a Play Store-signed release.

## Legacy backend
The `backend/` directory and `render.yaml` are retained from the earlier LTX prototype and are not used by app version 0.3.0. No Render deployment or LTX API key is required for the new direct Agnes flow.

## Package
`com.arvan.aivideostudio`
