# How ANT was built with Codex

Use this document in the repository and adapt the first-person wording only if needed to keep it accurate for the entrant and team.

## Human direction and decisions

ANT did not begin as a feature list. It began with a human tension: people often know the life they want to live - spend with more calm, cook more, feel more balanced - while the tiny purchases that shape a week disappear from memory. A receipt can remember those moments without judging the person who made them.

The product direction was to turn that evidence into a gentle mirror, not another scorecard. Every insight must be traceable to confirmed receipts, use purchase-safe language, show its limits, and leave the decision with the user. ANT is deliberately not medical, banking, calorie-tracking, or investment software.

## Where Codex accelerated the work

Codex was used as an implementation and review partner to:

- turn product, UX, database and design requirements into a Kotlin/Jetpack Compose Android architecture;
- build the scan-to-review-to-confirm journey, deterministic purchase insights, evidence relations, predictions and goals;
- model receipt fields, source-page coverage, corrections, duplicate detection and explicit limitations;
- implement Room persistence, migrations, tests, Android Keystore token storage, and a separate backend boundary for structured receipt extraction;
- review wording that overclaimed health or consumption information and replace it with purchase-based observations;
- audit build, release, privacy, accessibility and production readiness gaps, then add reproducible checks and documentation.

## Key engineering decisions

1. **Deterministic calculation after extraction.** AI/OCR proposes structured receipt data; Kotlin validation and calculation generate spending patterns. This keeps evidence reproducible.
2. **Human confirmation before insight generation.** A receipt is editable and does not affect discoveries until confirmed.
3. **Evidence as product UI.** Insights retain receipt relations, a calculation and limitations instead of behaving like unexplainable recommendations.
4. **Local-first hackathon route.** The prepared synthetic receipt makes the demo runnable without credentials, network, or personal data.
5. **Production boundary.** AI provider keys remain server-side; release builds require a real HTTPS backend rather than embedding a secret.

## Required entrant confirmation

Before submission, add a short final paragraph with:

- the actual Codex model label used in the qualifying project thread;
- the `/feedback` Session ID submitted to Devpost;
- any team members and their roles;
- a concise statement distinguishing any pre-existing work from the meaningful Build Week extensions.

Do not state that a particular model version was used unless the project thread or the participant can verify it.
