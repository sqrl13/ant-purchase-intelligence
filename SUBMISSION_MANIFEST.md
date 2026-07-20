# ANT submission manifest

This repository is the code and documentation package for the OpenAI Build Week committee. It is intentionally separate from the video upload and Devpost account fields.

## Included in the repository

- Runnable Android source code in `app/`.
- Kotlin Multiplatform domain foundation in `shared/`, `composeApp/` and `iosApp/`.
- Optional production-backend source in `backend/`; it is not required for the offline judge route.
- Android instrumentation, unit and receipt-corpus tests.
- Synthetic prepared receipt fixture only; no personal receipt or production secret.
- English judge instructions and evidence in `README.md` and `docs/HACKATHON_*.md`.
- `artifacts/hackathon/ANT-hackathon-demo.apk` and `SHA256SUMS.txt` as the upload-ready Android test build.

## Submitted outside the repository

| Item | Owner action |
|---|---|
| Public code URL | Create/push the repository with the included MIT licence, or share private read access with the two addresses specified in the rules. |
| Public test-build URL | Upload the APK to a public GitHub Release or equivalent free link. |
| Public YouTube video | Upload the final English, audio-enabled demonstration under three minutes. |
| Codex Session ID | Run `/feedback` in the qualifying Codex thread and paste the real Session ID into Devpost. |
| Devpost submission | Select **Apps for Your Life**, paste the English description and enter all public URLs. |

## Required final checks

1. Run `powershell -ExecutionPolicy Bypass -File .\scripts\verify-hackathon.ps1`.
2. Install the packaged APK and rehearse the route in `docs/HACKATHON_VIDEO_RUNBOOK.md`.
3. Check that the video shows the same build, contains no third-party trademarks or copyrighted music, and includes English audio.
4. Complete the placeholders in the root `README.md` with the actual public links and verified Codex evidence.

The official rules, not this file, are the source of truth: https://openai.devpost.com/rules
