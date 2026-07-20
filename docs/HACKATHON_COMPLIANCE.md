# OpenAI Build Week compliance record

This document separates what ANT proves inside the repository from the actions only the entrant can complete in Devpost, YouTube, Git hosting and their Codex account. Do not mark an external action complete until it is verifiably done.

## Repository safeguards completed

- **Runnable Android demo:** `app` builds a debug APK that runs offline with synthetic data and a reproducible Scan -> review -> evidence -> prediction route.
- **Required model configuration:** the production extraction template defaults to `OPENAI_MODEL=gpt-5.6`. The [official API documentation](https://developers.openai.com/api/docs/models/gpt-5.6-sol) states that this alias routes to GPT-5.6 Sol and supports image input and structured outputs through the Responses API.
- **No third-party merchant demo:** visible seeded merchants and the prepared receipt use fictional names: Willow Market, Corner Coffee, Garden Table and Harbor Market. The prepared receipt states that it is synthetic and has no personal data.
- **Pre-publication guard:** `scripts/verify-hackathon.ps1` rejects an incorrect GPT-5.6 backend default, third-party demo-brand text in submission source and generated-video artefacts accidentally tracked by Git.
- **Honest demo scope:** the debug APK does not claim to call a deployed OCR backend. The production backend is documented separately and remains optional for judging.
- **Judge materials:** the repository contains the English Devpost draft, under-three-minute video script, final-video runbook, Codex collaboration narrative, build log and test-build packaging script.

## Entrant actions still required

- [ ] Confirm eligibility and register on Devpost.
- [ ] Confirm that the qualifying Codex thread actually used GPT-5.6, then use its real model wording in the video and submission. A backend default alone does not prove this requirement.
- [ ] Run `/feedback` in the qualifying Codex thread and paste the returned Session ID into Devpost.
- [ ] Put this repository in a working Git repository; publish it with a licence chosen by the owner, or share private read access with `testing@devpost.com` and `build-week-event@openai.com`.
- [ ] Upload the packaged APK and `SHA256SUMS.txt` to a free public test-build URL.
- [ ] Record the English video with audio from the current APK, keep it below three minutes, publish it publicly on YouTube and paste the URL in Devpost. Follow `HACKATHON_VIDEO_RUNBOOK.md`; do not submit the archived files in `output/`.
- [ ] Install the final APK on an Android device and rehearse the exact judge route.
- [ ] Review every submitted image, recording and repository asset for personal data, secrets, unlicensed material and third-party marks.
- [ ] Sign the Build Week scope declaration in `HACKATHON_BUILD_LOG.md`, including any pre-existing work and the dated Codex/session evidence.

## Verification commands

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\verify-hackathon.ps1
powershell -ExecutionPolicy Bypass -File .\scripts\package-hackathon-apk.ps1
```

The first command must pass immediately before publication. The second command creates `artifacts/hackathon/ANT-hackathon-demo.apk` and its SHA-256 manifest for the public test-build link.
