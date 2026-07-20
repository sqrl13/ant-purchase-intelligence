# ANT — Build Plan

## 1. Build strategy

Build the complete demo path before expanding secondary features.

The first milestone is not “all screens designed.”

The first milestone is:

> One user can upload one receipt, review it, save it, and see one evidence-backed insight.

---

## 2. Phase 0 — Repository and guardrails

Tasks:

- Create repository.
- Add TypeScript strict mode.
- Configure linting and formatting.
- Add environment validation.
- Add documentation folder.
- Add contribution rules.
- Add sample `.env.example`.
- Add basic CI.
- Add error boundary.
- Add logging utility.

Verification:

- Fresh clone installs successfully.
- Development server starts.
- CI runs typecheck and tests.
- Missing environment variables fail clearly.

---

## 3. Phase 1 — Design foundation

Tasks:

- Implement color variables.
- Implement typography.
- Build button, card, input, badge, modal, skeleton, and navigation components.
- Build mascot placeholder component.
- Build responsive shell.
- Build landing page.
- Build demo login.
- Build empty home state.

Verification:

- Components have keyboard focus.
- Mobile width is usable.
- Contrast passes.
- Loading and disabled states work.
- No business logic is embedded in visual components.

---

## 4. Phase 2 — Database and authentication

Tasks:

- Create database migrations.
- Implement users.
- Implement receipt files.
- Implement receipts.
- Implement receipt items.
- Implement products and categories.
- Implement row-level security or server authorization.
- Add demo seed user.
- Add seed categories and merchants.

Verification:

- User A cannot access User B data.
- Demo seed is repeatable.
- Migration can run from an empty database.
- Receipt deletion is scoped correctly.

---

## 5. Phase 3 — Receipt upload

Tasks:

- Build scanner/upload screen.
- Validate file type and size.
- Generate signed upload URL.
- Upload to private storage.
- Create receipt draft.
- Show upload and processing status.
- Add duplicate hash detection.

Verification:

- Valid image uploads.
- Invalid file fails clearly.
- Refresh preserves draft.
- File is not publicly accessible.
- Duplicate warning works.

---

## 6. Phase 4 — AI extraction

Tasks:

- Define JSON schema.
- Implement extraction prompt.
- Call vision model.
- Validate response.
- Store raw extraction.
- Create receipt items.
- Compute confidence warnings.
- Add test fixtures.
- Add cached/mock mode.

Verification:

- Demo receipt extracts required fields.
- Invalid model output does not corrupt database.
- Unknown fields become null.
- No API key reaches client.
- Fixture tests pass.

---

## 7. Phase 5 — Review and confirmation

Tasks:

- Build receipt review screen.
- Edit merchant/date/total.
- Edit, add, delete items.
- Show total mismatch.
- Confirm receipt.
- Track user corrections.
- Update product aliases.

Verification:

- Corrections persist.
- Low-confidence fields are visible.
- Confirmed receipt contributes to analytics.
- Draft receipt does not.
- User correction is never overwritten automatically.

---

## 8. Phase 6 — Deterministic insights

Implement in this order:

1. Repeated small expense.
2. Category concentration.
3. Weekday frequency pattern.
4. Product price trend.
5. Annualized projection.

Tasks:

- Build aggregation queries.
- Define evidence thresholds.
- Store calculation payload.
- Store evidence rows.
- Rank insights.
- Build home cards.
- Build detail/evidence screen.

Verification:

- Every number can be reproduced.
- Evidence list matches calculation.
- Insufficient data creates no false pattern.
- Deleted receipt invalidates insight.
- User goal changes ranking.

---

## 9. Phase 7 — AI explanations

Tasks:

- Define language output schema.
- Send only verified facts.
- Generate title and summary.
- Validate wording.
- Add deterministic fallback templates.
- Add prohibited phrase tests.

Verification:

- Model cannot change numbers.
- Health wording refers to purchases.
- Projection is labeled.
- Unsafe output falls back.
- Summary remains concise.

---

## 10. Phase 8 — Replenishment prediction

Tasks:

- Group recurring normalized products.
- Compute purchase intervals.
- Remove outliers.
- Produce date range.
- Assign confidence.
- Build prediction cards.
- Add shopping list action.
- Store feedback.

Verification:

- Requires minimum history.
- Uses a range.
- Package size differences are handled.
- Dismissed prediction is stored.
- Seeded milk prediction is plausible.

---

## 11. Phase 9 — Nutrition insights

Tasks:

- Add food category attributes.
- Mark sugary drinks, fruit/vegetables, snacks, and ultra-processed likelihood.
- Compute receipt frequency.
- Build nutrition overview.
- Add one realistic recommendation.
- Add limitations copy.

Verification:

- No consumption claim.
- No diagnosis.
- No guaranteed weight loss.
- Category correction refreshes insight.
- Uncertain products are excluded or labeled.

---

## 12. Phase 10 — Demo polish

Tasks:

- Seed coherent three-month history.
- Finalize mascot states.
- Add transitions.
- Add weekly report.
- Add loading skeletons.
- Add useful empty states.
- Add demo reset button.
- Add analytics.
- Deploy stable environment.

Verification:

- Full demo flow completes in under three minutes.
- Demo account resets.
- No dead links.
- Mobile capture looks polished.
- Critical path has automated end-to-end test.

---

## 13. Phase 11 — Submission

Tasks:

- Write project description.
- Write README collaboration section.
- Add architecture diagram.
- Add setup instructions.
- Add test credentials.
- Record video.
- Add subtitles.
- Capture screenshots.
- Verify repository access.
- Add required Codex session information.

Verification:

- Video under three minutes.
- Submission language is English.
- Demo URL works in private/incognito window.
- Repository can be tested.
- No secrets or personal receipt data are present.

---

## 14. AI coding-agent instructions

Before implementing any feature:

1. Read the relevant documentation.
2. State which acceptance criteria are being implemented.
3. Inspect existing architecture.
4. Avoid adding a new library unless necessary.
5. Keep calculations deterministic.
6. Add tests.
7. Verify authorization.
8. Verify mobile UI.
9. Update documentation when behavior changes.
10. Do not expand scope without an explicit requirement.

After implementing:

- Run typecheck.
- Run lint.
- Run tests.
- Build production bundle.
- Summarize changed files.
- Report unresolved risks.
- Do not claim success if a command failed.

---

## 15. Prioritization rule

When time is limited, prioritize:

1. Working receipt upload.
2. Accurate review.
3. One compelling spending insight.
4. Evidence view.
5. One prediction.
6. One nutrition insight.
7. Visual polish.
8. Secondary features.

A smaller, complete product is better than a large, unfinished one.
