# OpenAI Build Week submission checklist

## Repository and eligibility

- [ ] Confirm entrant/team eligibility and appoint the Devpost representative if this is a team.
- [ ] Confirm that ANT is original work of the entrant/team and that committed assets, SDKs and libraries are used under their applicable licences.
- [ ] Choose one repository route: public with a licence chosen by the owner, or private with read access for `testing@devpost.com` and `build-week-event@openai.com`.
- [ ] Add the repository URL to Devpost.
- [ ] Review `HACKATHON_CODEX_COLLABORATION.md`, record the actual model/session information, and obtain the `/feedback` Session ID.
- [ ] If any ANT work existed before July 13, document the meaningful Build Week extension and retain dated evidence such as commits and session history.

## Runnable demo

- [ ] Run `powershell -ExecutionPolicy Bypass -File .\scripts\verify-hackathon.ps1`.
- [ ] Install the generated debug APK on at least one Android device.
- [ ] Run `powershell -ExecutionPolicy Bypass -File .\scripts\package-hackathon-apk.ps1` and upload its APK to a public GitHub Release or another free public test-build URL. Include that URL in the Devpost description or repository README.
- [ ] Reset demo data and rehearse the exact judge route in `HACKATHON_SUBMISSION.md`.
- [ ] Confirm that no personal tickets, private emails, API keys, passwords or customer data appear in the repository, video, screenshots or logs.

## Video and Devpost form

- [ ] Select **Apps for Your Life**.
- [ ] Paste the English project description from `HACKATHON_SUBMISSION.md`.
- [ ] Check that the title, video and description lead with the human problem, not a feature list: people can forget the small purchases that shape their routines.
- [ ] Check that every wellbeing example refers to purchases shown in receipts, never to consumption, diagnosis, weight loss or moral judgement.
- [ ] Record the video with `HACKATHON_VIDEO_SCRIPT.md` and verify it is public on YouTube, has audio, and is under three minutes.
- [ ] Include the public YouTube URL, repository URL and `/feedback` Session ID.
- [ ] Include a public Android test-build URL so judges can test ANT without compiling from source.
- [ ] Ensure the video demonstrates the actual offline demo behaviour and explains the confirmed Codex/model use.
- [ ] Save a Devpost draft, then make the final submission before **July 21, 2026, 5:00 PM PDT**.

## Not required for the hackathon demo

- [ ] Do not block submission on Google Play, a signed production AAB, production OCR credentials, a public backend, or final company legal text.
- [ ] Do not describe those future capabilities as already deployed or publicly production-ready.
