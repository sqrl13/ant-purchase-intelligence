# ANT - The story hiding in your receipts

This is a copy-ready English Devpost submission for OpenAI Build Week. Replace every bracketed field before submitting, and make only claims the entrant can verify.

## Category

**Apps for Your Life**

## Project name

**ANT - The story hiding in your receipts**

## Tagline

**See the small purchases that shape your life.**

## Description

A receipt looks like a list of products. Over time, it can become a portrait of the small moments you forget.

You do not usually lose sight of your habits in one dramatic decision. It happens while you are rushing between meetings, trying to get through a busy week, or rewarding yourself after a hard day. A coffee here. A Friday snack there. One more thing in the basket. If you want to save money, you may not notice how those small purchases add up. If you are trying to make your food shopping feel more balanced, you may remember the meal you planned to cook but not how often certain products actually appeared in your receipts.

That is not a failure of discipline. It is what being human is like: your memory keeps the story you hope is true; your receipts keep a quieter record of what happened.

ANT turns that record into a gentle, evidence-backed mirror. You review and confirm your receipts first; ANT then helps you notice recurring small expenses, category concentration, price movement, purchase-based nutrition observations and products you may need again soon. It never treats a purchase as proof of what you consumed, shared, stored or wasted. It never makes a medical claim, a weight-loss promise or a moral judgement about food.

The key interaction is trust. You can open every discovery and see the receipts used, the period analysed, the calculation and the limitation. ANT is not asking you to believe a black box. It helps you see a pattern and keeps the choice with you.

For the hackathon, ANT is a runnable native Android app with a deterministic offline demo. You can complete the full journey without an API key, account, camera or backend:

1. Open **Scan**.
2. Choose **Use prepared demo receipt**.
3. Review and correct the extracted receipt.
4. Confirm it.
5. Open a discovery, inspect the supporting receipts and calculation, then act on a predicted need.

## Why ANT matters

- **You start with recognition, not shame.** ANT makes ordinary habits visible without calling you careless, unhealthy or irresponsible.
- **You see proof before advice.** Each insight stores the supporting receipts, period, calculation and limitations.
- **You can trust its boundaries.** ANT speaks about purchases, not your consumption, diagnosis, motivation or character.
- **You keep your agency.** You can edit a receipt before it affects history, make a pattern a goal, save it or mark it as incorrect.
- **You are not required to give up privacy.** The hackathon journey runs locally with synthetic data. The planned production architecture keeps AI credentials on the server and makes account sync optional.

## Technical implementation

- Native Android: Kotlin, Jetpack Compose, Material 3, Hilt, Room, CameraX, ML Kit document scanning and DataStore.
- Deterministic Kotlin insight engine: currency is stored as integer cents; patterns and predictions do not depend on AI.
- Receipt workflow: local quality checks, multi-page ordering, structured `receipt-v3` validation, editable review, duplicate detection and persisted evidence.
- Production-ready foundations: Fastify/PostgreSQL backend, strict structured OCR contract, authenticated encrypted snapshots, token protection with Android Keystore, export/deletion endpoints and explicit Room migrations.
- Test coverage: domain calculations, receipt contracts, persistence/migrations, accessibility semantics, critical-path instrumentation, backend schema and production-config tests.

## How Codex was used

Use the confirmed wording in [`HACKATHON_CODEX_COLLABORATION.md`](HACKATHON_CODEX_COLLABORATION.md). In short, Codex accelerated the transition from product specification and design references into a runnable Kotlin/Compose application; helped build the deterministic insight engine and evidence model; implemented and audited the receipt review, privacy, backend and test flows; and surfaced unsupported product claims for correction.

**Important:** confirm the model label shown by the Codex session before submitting. The rules require Codex with GPT-5.6; do not claim a model version that is not recorded in the project thread or `/feedback` session.

## How to run

### Easiest: Android test build

Install the APK from `[PASTE_PUBLIC_TEST_BUILD_URL]` on an Android device. It has the package suffix `.debug`, runs offline and contains only synthetic demo data. The entrant can generate the upload artifact with `scripts/package-hackathon-apk.ps1`.

### Build from source

Prerequisites: JDK 17, Android SDK 36, and a recent Android Studio compatible with AGP 9.2 / Gradle 9.4.

```powershell
.\gradlew.bat :shared:allTests :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

Then install `app/build/outputs/apk/debug/app-debug.apk`, or open the root folder in Android Studio and run the `app` configuration.

### Reproducible demo path

The prepared receipt avoids camera, network, account and OCR-provider dependencies. It is the recommended judging route.

## Privacy and demo-data note

The submitted debug build contains synthetic receipts only. It does not require registration, collect analytics or call a backend during the prescribed demo. Do not use personal tickets, addresses, payment data, copyrighted music or third-party brand assets without permission in the video or screenshots.

## Links to include in Devpost

- Public YouTube demo: `[PASTE_PUBLIC_YOUTUBE_URL]`
- Code repository: `[PASTE_REPOSITORY_URL]`
- Public Android test build: `[PASTE_PUBLIC_TEST_BUILD_URL]`
- Codex `/feedback` session ID: `[PASTE_SESSION_ID]`
