# ANT — Hackathon Demo and Submission Plan

## 1. Submission objective

Demonstrate a complete and memorable product experience in under three minutes.

The demo must prove:

- ANT completes a real receipt workflow.
- ANT extracts product-level data.
- The user remains in control through review.
- ANT finds a non-obvious pattern.
- ANT supports financial awareness and purchase-balance goals.
- ANT predicts a recurring need.
- The documented Codex contribution is meaningful and verified by the entrant.
- The project is more than a static prototype.

---

## 2. Recommended category

Apps for Your Life.

Reason:

ANT is a consumer application for everyday spending, household management, nutrition awareness, and self-improvement.

---

## 3. Core hackathon story

> Most of us do not make one dramatic bad decision. We make many small, forgettable purchases while living a busy life. A receipt remembers those moments without judging us. ANT turns confirmed receipts into an evidence-backed mirror: it helps people see what keeps appearing, why the pattern was found and what they may want to do next.

---

## 4. One-sentence pitch

> ANT helps people see the small purchases that shape their routines - with evidence, not judgement.

---

## 5. Demo persona

Name: Alex.

Goals:

- Spend with more intention on small workday purchases.
- Make supermarket choices that feel closer to personal intentions.
- Stop forgetting household essentials.

Seeded history:

- Three months.
- Repeated coffee purchases.
- Friday snack pattern.
- Milk purchased every 5–7 days.
- Take-away lunch spike.
- Price increase in one regular product.
- One recent goal improvement.

---

## 6. Three-minute demo script

### 0:00–0:20 — Problem

Show discarded receipt visual and bank transaction.

Narration:

> “I do not forget my habits because I do not care. I forget them because they are made of tiny moments: a coffee between meetings, a Friday snack, one more thing in the basket. My receipt remembers what my memory skips.”

### 0:20–0:35 — Product

Open ANT home screen.

> “ANT turns product-level receipt data into a gentle, evidence-backed mirror. It is not here to judge me; it is here to help me see.”

Show primary card:

> “Your workday coffees cost €46.20 this month.”

### 0:35–1:15 — Live receipt flow

- Tap central scan button.
- Upload prepared receipt.
- Show processing stages.
- Open review.
- Correct one ambiguous item.
- Confirm.

Narration:

> “ANT shows confidence and lets the user correct anything before it affects future insights. No extraction gets to define a person’s story without their review.”

### 1:15–1:55 — New discovery

Return home.

Reveal new card:

> “Snacks appeared in four consecutive Friday purchases.”

Open detail.

Show supporting receipts and calculation.

Narration:

> “The number is calculated deterministically from confirmed purchases. The key moment is not the card: it is the proof behind it.”

### 1:55–2:25 — Nutrition opportunity

Open nutrition insight:

> “Sugary drinks appeared in six of the last eight supermarket receipts.”

Show suggested small action.

Narration:

> “ANT analyses purchases, not medical data. It can show that a product appeared in a receipt; it cannot know who consumed it, whether it was shared or what it means for someone’s health.”

### 2:25–2:45 — Prediction

Open predicted needs.

> “Milk is likely needed between Tuesday and Thursday.”

Add to shopping list.

### 2:45–3:00 — Closing

Show weekly summary.

> “ANT is not here to tell people who to be. It helps them see the small choices that shape their life - then keeps the next choice theirs.”

End on logo and tagline.

---

## 7. Demo implementation scope

Must be real:

- Receipt upload.
- Structured extraction.
- Review correction.
- Saving data.
- One recalculated insight.
- Evidence screen.
- One prediction.

May be seeded:

- Historical receipt dataset.
- Existing insight history.
- Weekly report.
- Product aliases.
- Baseline goal data.

Must not be fake:

- Buttons shown in the core demo.
- Extraction result.
- Evidence relation.
- Recalculated insight.
- Prediction inputs.

---

## 8. Judge criteria alignment

### Technological implementation

Show:

- Vision extraction.
- Structured output validation.
- Product normalization.
- Deterministic analytics.
- AI-generated explanations.
- Confidence and correction loop.
- Real repository history.

### Design

Show:

- Complete onboarding-to-insight experience.
- Consistent design system.
- Loading and error states.
- Mobile-first interaction.
- Trust through evidence.

### Potential impact

Explain:

- Receipts contain product-level data absent from bank categorization.
- Small repeated purchases can be made visible.
- Nutrition intentions can be compared with shopping behavior.
- Replenishment predictions reduce forgetfulness and waste.

### Quality of idea

Differentiate:

- Not another budgeting dashboard.
- Not just OCR.
- Not merely a calorie tracker.
- A purchase-memory and behavioral intelligence layer.

---

## 9. Codex and GPT documentation

README should describe:

- Which features were built with Codex.
- Which architecture decisions the human made.
- How extraction prompts evolved.
- How structured output was validated.
- Where deterministic logic was chosen instead of model reasoning.
- How Codex assisted with tests, database migrations, UI components, and debugging.
- Where the user corrected or rejected Codex suggestions.

Include:

- Dated commits.
- Session ID required by the event.
- Clear distinction between pre-existing and hackathon work, if applicable.

---

## 10. Submission assets

Required:

- Public YouTube demo under three minutes.
- English audio or subtitles.
- Project description.
- Screenshots.
- Repository access.
- Test URL.
- Demo credentials.
- Setup instructions.
- Codex collaboration section.
- Session ID.

Recommended screenshots:

1. Home insight feed.
2. Receipt review.
3. Evidence view.
4. Prediction timeline.
5. Weekly report.

---

## 11. Demo reliability checklist

Before recording:

- Seed script runs.
- Demo account works.
- Prepared receipt is readable.
- Extraction result is predictable enough.
- A cached fallback exists.
- No private keys are exposed.
- All demo buttons work.
- Mobile viewport is fixed.
- Notifications are disabled.
- Browser tabs are clean.
- Audio is clear.
- Video remains below three minutes.

---

## 12. Risks and mitigations

### AI extraction is slow

Mitigation:

- Optimize image.
- Prewarm route.
- Use prepared receipt.
- Keep cached extraction fallback for recording.

### Live insight does not change

Mitigation:

- Use seeded history designed around the uploaded receipt.
- Add deterministic refresh test.
- Verify cache invalidation.

### Nutrition claim appears too strong

Mitigation:

- Use purchase-based wording.
- Include limitations.
- Avoid medical or guaranteed weight-loss claims.

### Demo feels like OCR only

Mitigation:

- Spend more time on insight evidence and prediction than on scanning.

### Product looks like a budgeting clone

Mitigation:

- Lead with discoveries.
- Keep totals secondary.
- Use mascot and pattern narrative.
