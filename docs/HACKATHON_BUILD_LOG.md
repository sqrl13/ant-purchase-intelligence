# ANT — OpenAI Build Week build log

The hackathon rules require a pre-existing project to distinguish prior work from the meaningful extension completed during the submission period. This file is the evidence summary for ANT. The entrant must review and correct it before publishing the repository or submitting to Devpost.

## Scope declaration

**Submission track:** Apps for Your Life  
**Intended platform:** Android 8.0+ native app  
**Build Week work:** the repository was materially extended during Build Week with a runnable Android demo, deterministic evidence-backed insight workflow, receipt review path, test coverage, hackathon documentation, and reproducible build artifacts.

If any item below existed before the submission period, mark it as pre-existing and describe precisely what changed during Build Week. Do not remove this distinction merely because a file was edited during the event.

## Meaningful Build Week extensions to verify

| Area | Implemented or extended work | Evidence in this repository |
|---|---|---|
| Runnable Android product | Native Kotlin/Compose navigation, onboarding, home, scan, review, discoveries, evidence, predictions, goals and profile. | `app/src/main/kotlin/com/ant/intelligence/` |
| Receipt trust workflow | Multi-source receipt input, quality checks, editable confirmation, source-page coverage, duplicate protection and persistence. | `core/`, `feature/`, `data/local/`, receipt contract tests |
| Evidence-backed insights | Deterministic purchase calculations, persisted receipt-to-insight relations, evidence UI and explicit limitations. | `domain/InsightEngine.kt`, `InsightEvidenceEntity`, evidence screens |
| Safer product claims | Purchase-based nutrition wording and non-medical, non-consumption limitations. | insight engine, UI copy, product documentation |
| Production boundary | Structured backend contract, protected credential boundary, authenticated optional sync, encryption and release checks. | `backend/`, `scripts/verify-production.ps1` |
| Quality gates | Room migrations, unit/instrumentation contracts, backend tests, lint and one-command hackathon validation. | `app/src/test`, `app/src/androidTest`, `backend/test`, `scripts/verify-hackathon.ps1` |
| Submission material | Judge setup, Devpost text, video script, collaboration narrative, test-build packaging and checklist. | `README.md`, `docs/HACKATHON_*.md`, `scripts/package-hackathon-apk.ps1` |

## Validation evidence

On 2026-07-19, the final hackathon build was verified:

- Backend TypeScript build and 8 contract/configuration tests passed, including the `gpt-5.6` default-model assertion.
- Android debug APK assembly, Android unit tests and debug lint passed.
- Android emulator instrumentation passed the critical judge route: onboarding, synthetic receipt processing, editable review, receipt confirmation, evidence and shopping-list prediction.
- Distribution APK: `artifacts/hackathon/ANT-hackathon-demo.apk`.
- SHA-256: `11288d6ac1011befd1e089136b4efcefcd7f4c2747dd4ae97cc1ab93f536ebdf`.

## Entrant sign-off before submission

- [ ] I confirm which ANT work, if any, pre-dated July 13, 2026.
- [ ] I have documented the meaningful Build Week extensions above accurately.
- [ ] I have retained the Codex thread/session evidence and entered the actual `/feedback` Session ID in Devpost.
- [ ] I have confirmed the exact model wording used in the submission narrative.
- [ ] I confirm that video, repository, APK and screenshots contain no personal receipts, secrets or unlicensed assets.
