# ANT implementation status

Updated: 2026-07-18

This file is the source of truth for implementation claims. A feature is only marked implemented when its persisted flow and automated verification exist. External credentials, production identities and manual device checks remain explicit blockers.

## Implemented

- Native Android application using Kotlin, Jetpack Compose, Hilt and Room.
- CameraX capture, Android Photo Picker image import and a deterministic prepared-receipt demo path.
- One PDF or up to six ordered receipt images; originals are copied to private app storage and retained as source records.
- Local preflight measurements for resolution, contrast, blur, brightness, reflection, edge cutoff, wide/multiple-document risk and PDF validity, each with a recovery action.
- Multi-image preview with add/remove/reorder controls and deterministic overlap-line warnings using source page/line provenance.
- Structured `receipt-v3` document coverage for top visibility, bottom visibility, multiple-receipt risk and adjacent-page overlap, with uncertainty and possible gaps surfaced in review.
- Receipt review for merchant, date, total, line names, quantities, prices and categories.
- Advanced review for printed merchant/address/time/subtotal/tax/discount/receipt/payment category and product brand/variant/package/discount/promotion/weight/return/deposit/barcode/disposition fields.
- User-corrected printed names create exact local aliases and override the next extraction for that raw label.
- Confirmed-receipt persistence, duplicate hash protection and exclusion of drafts/deleted receipts from calculations.
- Deterministic spending insights, evidence relations, replenishment date ranges and shopping-list actions.
- Purchase-based nutrition wording; no consumption or medical claims.
- Fastify/PostgreSQL backend with strict OpenAI structured output, authentication, refresh-token rotation, encrypted snapshots, consent-gated telemetry endpoints, export and deletion.
- Production backend configuration validation, database readiness endpoint, restrictive browser-origin handling, configurable public legal/deletion pages and recorded legal-document acceptance at account creation.
- Android Keystore token protection, HTTPS release guard and explicit Room migrations 1 to 2 and 2 to 3.
- Backend extraction schema `receipt-v3`, multipart/PDF input, image preparation, per-field and document-coverage confidence, strict return validation and a 30-day per-user versioned idempotent result cache.
- Ordered PostgreSQL migration runner with checksum verification and advisory locking.
- KMP module with integer-cent validation, replenishment baseline and v3 sync interfaces.

## Partial

- **Receipt capture and review:** the source now includes optional ML Kit smart edges/crop/rotation/perspective/cleanup with CameraX fallback, plus `receipt-v3` coverage checks. JVM tests, debug lint, release lint and debug assembly passed on 2026-07-18. Device instrumentation still requires a connected emulator or physical device. ANT detects uncertain/gapped transitions and exact repeated lines, but does not yet create a geometrically stitched composite or silently merge ambiguous OCR lines.
- **Real OCR:** production builds can call the backend, but no deployed URL or provider credentials are present in the repository and the debug flavor intentionally uses the mock extractor.
- **Product identity:** canonical product and alias tables exist, but resolution is currently name-based and corrections are not yet a complete scored resolver.
- **Nutrition:** UI copy is purchase-based, but verified composition providers and nutrient provenance do not exist yet.
- **Inventory:** replenishment is calculated from repurchase intervals; inventory lots and user feedback are not implemented.
- **Sync:** encrypted v3 snapshots preserve structured receipt/item/source metadata, but raw source binaries, per-entity tombstones, conflict resolution, offline queues and key rotation are not implemented.
- **Accessibility:** automated semantics checks exist; manual TalkBack and extreme-font validation remain a release gate.
- **Receipt corpus:** expected results cover multiple formats, but most cases do not yet have corresponding synthetic image fixtures or live-model evaluation.

## Mocked

- Debug receipt extraction.
- Three-month demo receipt history and derived demo discoveries.
- Product normalization, category enrichment and nutrition classification in the prepared demo.

## Pending

- Complete the remaining phase-2 validation: geometric/OCR line stitching for difficult manual multipage captures and a private, consented real-receipt accuracy run with human ground truth. Smart-scanned pages and uncertain transitions already remain separately reviewable.
- Phase 3 canonical product resolver, user/merchant aliases, barcode and candidate selection.
- Phase 4 composition providers, Open Food Facts cache, generic-food provider, label extraction and source precedence.
- Household model, tracking modes, inventory lots, consumption/waste feedback and probabilistic stock.
- Entity-level sync/conflict handling, paging/search, notifications, provider observability and protected data-quality administration.

## Blocked externally

- Production OCR requires `OPENAI_API_KEY` and a deployed HTTPS backend/PostgreSQL environment.
- Signed release AAB requires an owner-created upload keystore and Google Play account.
- Publication requires final legal controller/provider/retention details and review.
- Real-receipt accuracy evaluation requires consented, redacted private fixtures and human ground truth.

## Tests associated

- `InsightEngineTest`: deterministic calculation thresholds and totals.
- `RepositoryIntegrationTest`: persistence, refresh, deletion, prediction/list behavior and correction-to-alias reuse.
- `MigrationTest`: Room 1 to 2 and 2 to 3 preservation, defaults and source-table validation.
- `ReceiptQualityAnalyzerTest`: raster quality metrics and PDF validity/recovery behavior.
- `ReceiptExtractionContractTest`: six-page limit and cross-page duplicate-line marking without collapsing same-page quantities.
- `ReceiptExtractionContractTest`: explicit missing top/bottom, uncertain overlap and gap warnings.
- `backend/test/contracts.test.ts`: strict `receipt-v3` document-coverage and adjacent-pair validation.
- `CriticalPathTest`: onboarding to receipt review, evidence and shopping list.
- `AccessibilityContractTest`: core Compose semantics.
- `backend/test/contracts.test.ts`: strict extraction and privacy/crypto contracts.
- `backend/test/production-config.test.ts`: production legal/CORS configuration, rendered public legal pages and required legal acceptance at registration.
- `shared/.../DomainTest.kt`: shared integer-cent and replenishment logic.

## Latest verification

- Backend `npm run check`: passed on 2026-07-18 (TypeScript build and 7/7 contract tests).
- Android `:shared:allTests :app:testDebugUnitTest :app:lintDebug :app:assembleDebug`: passed on 2026-07-18 with 115 executed tasks.
- Android `:app:lintRelease`: passed on 2026-07-18 with 53 actionable tasks.
- Debug APK is newly assembled at `app/build/outputs/apk/debug/app-debug.apk`; SHA-256 `327A4BD86B516FD6F60341C3B4EEED76B4E47F3F505DCFE248A301FA5F80753E`. Android `apksigner` verifies its debug v2 signature.
- No ADB/device or Docker CLI is installed in this workstation, so connected instrumentation and Docker Compose validation were not run here.
- A production AAB was intentionally not created: `scripts/verify-production.ps1` correctly fails without the owner-managed `keystore.properties`, and production URLs/legal values are still external inputs.
