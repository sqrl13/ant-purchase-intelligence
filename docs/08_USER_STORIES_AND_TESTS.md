# ANT — User Stories and Acceptance Tests

## 1. Epic: First-time experience

### Story 1.1

As a new user, I want to understand ANT quickly so that I can decide whether it is useful.

Acceptance criteria:

- Landing page explains the product in one headline and one supporting sentence.
- Three benefits are visible without extensive scrolling.
- A demo option is available.
- No bank connection is required.

### Story 1.2

As a new user, I want to choose my goals so that insights feel relevant.

Acceptance criteria:

- User can select multiple goals.
- User can skip.
- Selections persist.
- Home ranking changes based on selected goals.

---

## 2. Epic: Receipt upload

### Story 2.1

As a user, I want to upload a receipt image so that ANT can analyze my purchases.

Acceptance criteria:

- JPG, PNG, or WEBP is accepted.
- Invalid files show an actionable error.
- Upload progress is visible.
- The original image is stored privately.
- Duplicate upload is warned.

### Story 2.2

As a user, I want to know what ANT is doing during processing.

Acceptance criteria:

- Processing screen displays meaningful stages.
- The interface remains responsive.
- Failure exposes retry and manual options.
- Refreshing the page does not lose the job.

---

## 3. Epic: Review and correction

### Story 3.1

As a user, I want to review extracted products so that incorrect AI data does not affect my insights.

Acceptance criteria:

- Merchant, date, total, and items are visible.
- Low-confidence fields are highlighted.
- User can edit or delete each line.
- User can add a missing line.
- Corrections persist.

### Story 3.2

As a user, I want to see when item totals do not match the receipt total.

Acceptance criteria:

- Mismatch is calculated.
- Warning explains the difference.
- User may continue after acknowledgment.
- Confirmed receipt stores final user values.

---

## 4. Epic: Insights

### Story 4.1

As a user, I want ANT to identify recurring small expenses so that I understand their cumulative impact.

Acceptance criteria:

- At least three supporting purchases exist.
- Exact recorded total is shown.
- Annual projection is separately labeled.
- Evidence view lists supporting receipts.
- User can mark insight incorrect.

### Story 4.2

As a user, I want to understand when I tend to make certain purchases.

Acceptance criteria:

- Pattern spans multiple weeks.
- Weekday or time claim is supported by evidence.
- Isolated purchases do not create a habit insight.
- The wording uses “recorded purchases,” not assumptions about motivation.

### Story 4.3

As a user, I want to see product price changes.

Acceptance criteria:

- Comparisons use the same or equivalent package.
- At least three comparable observations exist.
- Store differences are explained.
- Percentage calculation is reproducible.

---

## 5. Epic: Nutrition and weight-related support

### Story 5.1

As a user interested in nutrition, I want to see which food categories appear frequently in my purchases.

Acceptance criteria:

- Insight refers to purchases, not consumption.
- Category classification confidence is available.
- User may correct a category.
- No medical diagnosis is made.

### Story 5.2

As a user supporting a weight goal, I want one practical purchase change.

Acceptance criteria:

- Recommendation is based on repeated purchase evidence.
- Recommendation is optional and non-judgmental.
- Potential impact is estimated, not guaranteed.
- The app does not prescribe an extreme diet.
- A limitations note is available.

---

## 6. Epic: Predictions

### Story 6.1

As a user, I want ANT to estimate when an essential product may run out.

Acceptance criteria:

- At least three purchase intervals exist.
- Prediction uses a date range.
- Confidence is visible.
- User can add product to a list.
- User can dismiss inaccurate prediction.

### Story 6.2

As a user, I want to confirm whether a prediction was correct so ANT can improve.

Acceptance criteria:

- User can mark “needed earlier,” “about right,” or “not needed.”
- Feedback is stored.
- Future prediction inputs include feedback where applicable.

---

## 7. Epic: Goals and progress

### Story 7.1

As a user, I want to reduce take-away purchases.

Acceptance criteria:

- Goal has a baseline.
- Progress uses confirmed receipts only.
- Missing receipt data is disclosed.
- Goal can be paused.

### Story 7.2

As a user, I want to celebrate improvement without feeling punished for setbacks.

Acceptance criteria:

- Positive progress receives supportive feedback.
- Negative change uses neutral language.
- No streak is destroyed with dramatic failure messaging.
- User can restart or adjust the goal.

---

## 8. Epic: Privacy

### Story 8.1

As a user, I want to delete a receipt.

Acceptance criteria:

- Confirmation is required.
- Receipt file and structured data are removed or soft-deleted according to policy.
- Derived insights are refreshed.
- Deleted receipt no longer appears as evidence.

### Story 8.2

As a user, I want to delete my account.

Acceptance criteria:

- Consequences are clearly explained.
- Reauthentication may be required.
- Personal receipt files are deleted.
- User receives confirmation.

---

## 9. Critical end-to-end test

### Scenario

Seeded user uploads a new supermarket receipt containing milk, cola, snacks, and cleaning products.

### Steps

1. User enters demo account.
2. Home displays existing coffee spending insight.
3. User taps scan.
4. User uploads fixture image.
5. Processing completes.
6. Review screen highlights one ambiguous product.
7. User corrects product to “Cola Zero 2 L.”
8. User confirms receipt.
9. Home refreshes.
10. New insight appears: Friday snack frequency increased.
11. User opens evidence.
12. New receipt appears in evidence.
13. Prediction screen updates milk date range.
14. User adds milk to shopping list.

### Pass conditions

- No unauthorized data exposure.
- No broken loading state.
- Corrected item is used.
- Insight evidence is reproducible.
- Prediction uses a range.
- Mobile layout remains usable.

---

## 10. Edge cases

### Receipt edge cases

- No date.
- No merchant.
- Handwritten receipt.
- Multiple currencies.
- Return or negative line.
- Buy-one-get-one promotion.
- Weighted produce.
- Loyalty discount.
- Tax-included totals.
- Duplicate image.
- Multiple receipts in one image.

### Product edge cases

- Abbreviation collides with another product.
- Same product, different package size.
- Generic merchant brand.
- Product bundle.
- Shared household purchase.
- Gift.
- Product returned later.
- Non-consumable health item.

### Insight edge cases

- Too little data.
- Large one-time event.
- Seasonal behavior.
- Missing weeks.
- User uploads only some receipts.
- Price changed because package size changed.
- Category corrected after insight generation.
- Receipt deleted after insight generated.

---

## 11. Quality checklist per screen

- Does it have loading, empty, error, and success states?
- Is the primary action obvious?
- Is the text understandable without technical knowledge?
- Is uncertainty visible?
- Can a keyboard user complete the flow?
- Are mobile touch targets sufficient?
- Does every displayed metric have a source?
- Is sensitive language non-judgmental?
- Does the screen support the hackathon demo?
