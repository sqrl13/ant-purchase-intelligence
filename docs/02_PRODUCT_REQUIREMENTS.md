# ANT — Product Requirements Document

## 1. Objective

Build a functional mobile-first web application that allows users to upload receipts and receive product-level insights about spending, recurring needs, and nutrition-related purchase patterns.

The MVP must demonstrate an end-to-end flow:

> Upload receipt → extract products → verify data → store purchase → generate insight → show prediction or recommendation.

---

## 2. Scope levels

### P0 — Required for the hackathon demo

- Demo authentication or lightweight user session.
- Upload a receipt image.
- AI extraction of merchant, date, total, currency, and line items.
- Receipt review and correction screen.
- Save receipt and items.
- Home feed with AI-generated insight cards.
- Spending pattern insight.
- Nutrition-related insight.
- Product replenishment prediction.
- Insight evidence view.
- Seeded historical data for a convincing demo.
- Responsive mobile interface.
- Working deployed demo.

### P1 — Strong MVP additions

- User goals.
- Weekly report.
- Receipt list and detail.
- Product history.
- Simple charts.
- Insight feedback.
- Shopping reminder list.
- Manual receipt entry fallback.
- PDF upload.
- Category editing.

### P2 — Post-hackathon

- Email receipt ingestion.
- Shared household.
- Store-level price comparison.
- Bank reconciliation.
- Barcode scanning.
- Pantry inventory.
- Push notifications.
- Subscription billing.
- Advanced health integrations.
- Retailer integrations.

---

## 3. User roles

### Standard user

Can:

- Upload receipts.
- Review extracted information.
- View and correct purchase history.
- View insights and predictions.
- Configure goals.
- Delete personal data.

### Demo user

A predefined user with seeded receipts and insights. Used by judges to test the product without building history manually.

### Administrator

Not required in the MVP user interface.

Operational administration may be handled directly through the database or hosting console during the hackathon.

---

## 4. Functional requirements

## 4.1 Authentication and session

### Requirements

- The app must support a persistent user session.
- The hackathon version may use email magic link, OAuth, or a predefined demo account.
- Judges must be able to access the demo without waiting for account approval.
- A “Try demo account” option should be visible.

### Acceptance criteria

- A user can enter the application from the landing page.
- Session data remains available after refresh.
- One user cannot access another user’s receipts.
- A demo account contains sufficient seeded data.

---

## 4.2 Onboarding

### Goals collected

Users may choose one or more:

- Save money.
- Spend with more intention.
- Improve purchase balance.
- Support a personal weight goal.
- Reduce food waste.
- Remember recurring essentials.
- Monitor price increases.

### Requirements

- Onboarding must take no more than three short screens.
- Goals must influence the ordering and wording of insights.
- Users may skip onboarding.
- Goals can be changed later.

### Acceptance criteria

- Selected goals are saved.
- The home screen prioritizes matching insights.
- Skipping onboarding does not block use.

---

## 4.3 Receipt upload

### Supported input for MVP

- JPG.
- PNG.
- WEBP.
- Mobile camera capture.

Optional P1:

- PDF.
- Digital receipt screenshot.

### Requirements

- The interface must clearly show upload progress.
- The user must see a preview before processing.
- Image size and type must be validated.
- The app should offer basic crop/rotate controls if feasible.
- Duplicate uploads should be detected where possible.

### Error states

- Unsupported file.
- File too large.
- Image unreadable.
- Receipt partially visible.
- AI extraction timeout.
- Duplicate receipt suspected.

### Acceptance criteria

- A valid receipt reaches the extraction pipeline.
- The user sees a clear processing state.
- Errors include a recovery action.
- Failed uploads do not create broken receipt records.

---

## 4.4 Receipt extraction

### Required fields

Receipt:

- Merchant name.
- Purchase date.
- Currency.
- Total.
- Subtotal, when present.
- Tax, when present.
- Discount, when present.
- Receipt number, when present.
- Confidence score.

Line item:

- Raw printed name.
- Normalized product name.
- Quantity.
- Unit price, when inferable.
- Line total.
- Category.
- Confidence score.

Optional enriched fields:

- Brand.
- Package size.
- Unit of measure.
- Promotion flag.
- Nutrition classification.
- Household-consumable flag.

### Requirements

- Extraction must return structured JSON.
- The result must preserve the original text where possible.
- Arithmetic consistency should be checked.
- Low-confidence fields should be highlighted.
- No receipt should be silently saved without review in the MVP.

### Acceptance criteria

- The system extracts at least the merchant, date, total, and visible products from the demo receipts.
- The structured result validates against the defined schema.
- The user can distinguish low-confidence fields.
- The system does not invent products not visible on the receipt.

---

## 4.5 Receipt review and correction

### Requirements

The user can:

- Edit merchant.
- Edit date.
- Edit total.
- Edit item names.
- Edit quantity and price.
- Delete a false item.
- Add a missing item.
- Change category.
- Confirm the receipt.

The interface should:

- Prioritize low-confidence fields.
- Show arithmetic mismatches.
- Save corrections.
- Use corrections for future normalization when possible.

### Acceptance criteria

- User edits persist.
- The confirmed total is stored.
- Deleted items are not included in insights.
- A correction does not modify the original raw image.
- The review screen can be completed on mobile.

---

## 4.6 Receipt history

### Requirements

Users can:

- View receipts ordered by date.
- Filter by merchant or date.
- Open receipt detail.
- See all line items.
- Delete a receipt.
- Reprocess a receipt if extraction failed.

### Acceptance criteria

- Deleting a receipt removes its contribution from future insights.
- Receipt details reflect corrected values.
- Empty and loading states are provided.

---

## 4.7 Product normalization

Different receipt labels may refer to the same product.

Examples:

- “SPARKLING COLA 2L”
- “SPARKLING COLA LIGHT 2 L”
- “SPRK COLA 2L”

The system should map them to a normalized product:

- Name: Sparkling cola.
- Brand: Willow Select.
- Variant: Light.
- Size: 2 L.
- Category: Soft drinks.

### Requirements

- Preserve raw item text.
- Store a normalized product identity.
- Allow user correction.
- Avoid merging products with materially different variants.
- Use deterministic rules before generative inference where possible.

### Acceptance criteria

- Repeated demo products are grouped correctly.
- Corrections affect future matching.
- Raw text remains available for audit.

---

## 4.8 Home insight feed

### Requirements

The home screen must show:

- Greeting and mascot.
- One high-priority discovery.
- Two to four additional insight cards.
- A visible receipt upload action.
- A small progress or data-quality indicator.
- Optional weekly summary.

The home screen should not lead with a generic monthly expense total.

### Insight card structure

- Category icon.
- Concise title.
- One meaningful number.
- One-sentence interpretation.
- Confidence or evidence indicator.
- Suggested action.
- Link to details.

### Acceptance criteria

- At least three insight types can be displayed.
- Each insight links to supporting evidence.
- Cards adapt to user goals.
- Empty state explains how to unlock insights.

---

## 4.9 Spending insights

### Required MVP insight types

#### Small recurring expenses

Example:

> “Coffee-to-go purchases totalled €46.20 this month.”

#### Frequency pattern

Example:

> “You buy snacks most often on Friday evenings.”

#### Category concentration

Example:

> “Take-away food represents 19% of your recorded spending.”

#### Price trend

Example:

> “Your usual coffee product is 12% more expensive than three months ago.”

#### Potential annualization

Example:

> “At the current rate, this habit may cost approximately €620 per year.”

### Rules

- Annualization must be labeled as a projection.
- Patterns require a minimum amount of evidence.
- One isolated purchase must not be described as a habit.
- Users must see the supporting purchases.

---

## 4.10 Nutrition-related insights

### Important boundary

ANT analyzes purchased products. It does not know with certainty:

- Who consumed them.
- How much was consumed.
- When they were consumed.
- Whether food was shared or discarded.
- The user’s medical condition.

Therefore, all health insights must be framed as purchase-based observations, not medical conclusions.

### Required MVP insight types

- Estimated share of ultra-processed purchases.
- Sugary drink purchase frequency.
- Fruit and vegetable purchase frequency.
- High-calorie discretionary purchase pattern.
- Potential substitution opportunity.
- Purchase consistency with selected user goals.

### Example

Good:

> “Sugary drinks appeared in 6 of your last 8 supermarket receipts.”

Bad:

> “You drink too much sugar.”

Good:

> “Replacing one weekly multipack with a zero-sugar alternative could reduce purchased sugar.”

Bad:

> “This will make you lose 4 kg.”

### Acceptance criteria

- Insight language clearly refers to purchases.
- Estimated values display uncertainty.
- No diagnosis or guaranteed weight-loss claim is shown.
- Evidence is accessible.

---

## 4.11 Product depletion prediction

### Goal

Estimate when a repeatedly purchased product may need replacement.

### Inputs

- Purchase dates.
- Quantities or package sizes.
- Frequency history.
- Household size, if known.
- User confirmation that the product ran out.
- Product type.

### Output

- Predicted date range.
- Confidence.
- Reasoning summary.
- Add-to-list action.

### Example

> “You usually buy milk every 5–7 days. Based on your last purchase, you may need it again between Tuesday and Thursday.”

### Requirements

- Use a range, not a false exact date.
- Do not predict after only one purchase.
- Allow users to dismiss inaccurate predictions.
- Dismissal should improve future estimates.

### Acceptance criteria

- Seeded products show plausible predictions.
- Predictions display confidence.
- User can add a product to a reminder list.
- Insufficient data produces an explanatory empty state.

---

## 4.12 Recommendations

### Requirements

Recommendations must be:

- Specific.
- Achievable.
- Connected to evidence.
- Aligned with user goals.
- Non-judgmental.
- Limited in number.

### Recommendation format

- Observation.
- Why it matters.
- Suggested action.
- Expected potential impact.
- Confidence.
- Optional commitment.

### Example

> Observation: “You bought bottled drinks 11 times this month.”
>
> Action: “Try carrying a reusable bottle on workdays.”
>
> Potential impact: “Could avoid approximately €18–€25 per month, based on your recent purchases.”

---

## 4.13 Goals

### Supported goals

- Monthly discretionary spending limit.
- Reduce a product category.
- Increase purchase frequency of a category.
- Notice unplanned purchases for a period.
- Reduce take-away purchases.
- Build a recurring shopping list.

### Requirements

- Users can create, pause, edit, and delete goals.
- Progress must be measured only from available receipt data.
- The app must disclose when data is incomplete.

---

## 4.14 Weekly report

### Content

- Receipts processed.
- Spending changes.
- Most repeated products.
- One spending insight.
- One nutrition-related insight.
- Upcoming predicted needs.
- One recommended action.
- Goal progress.

### Acceptance criteria

- Report can render from seeded data.
- Missing data does not break the report.
- Report uses concise, understandable language.

---

## 4.15 Insight feedback

### Requirements

Users can mark an insight:

- Useful.
- Not useful.
- Incorrect.
- Already knew this.
- Do not show similar insights.

Feedback should be stored and used to improve ranking.

---

## 5. Non-functional requirements

## 5.1 Performance

- Initial page load should feel immediate on a standard mobile connection.
- Receipt upload should show progress.
- Extraction should not block the entire interface.
- Long-running processing must expose status.
- Charts should render without noticeable lag for normal user history.

## 5.2 Accessibility

- Minimum WCAG AA color contrast.
- Keyboard-navigable web experience.
- Screen-reader labels.
- Touch targets at least 44×44 px.
- Do not communicate confidence or error using color alone.
- Support reduced-motion preferences.

## 5.3 Privacy and security

- User-scoped authorization on every receipt query.
- Private receipt storage.
- Signed URLs for temporary file access.
- Input validation.
- Rate limiting.
- No API keys exposed to the browser.
- Data deletion.
- Audit logging for critical data changes.
- PII minimization.

## 5.4 Reliability

- Extraction requests must be retryable.
- Idempotency should prevent duplicate processing.
- Partial failures must preserve recoverable state.
- Insight generation should fall back to deterministic summaries if AI generation fails.

## 5.5 Localization

MVP language:

- English for hackathon submission.
- Architecture should support Spanish later.

Store:

- Currency code.
- Locale.
- Time zone.
- Unit system.

---

## 6. Analytics events

Recommended events:

- `onboarding_started`
- `onboarding_completed`
- `receipt_upload_started`
- `receipt_upload_completed`
- `receipt_extraction_failed`
- `receipt_review_completed`
- `receipt_item_corrected`
- `insight_viewed`
- `insight_evidence_opened`
- `insight_feedback_submitted`
- `recommendation_accepted`
- `prediction_added_to_list`
- `goal_created`
- `weekly_report_viewed`

Do not include raw receipt text in analytics.

---

## 7. Explicit MVP exclusions

The hackathon MVP will not:

- Diagnose health conditions.
- Calculate medically accurate diets.
- Guarantee weight loss.
- Connect directly to banks.
- Purchase products automatically.
- Scrape retailer accounts without authorization.
- Provide tax or accounting services.
- Replace professional financial or medical advice.
- Support every receipt format perfectly.
- Build a full household inventory engine.
- Provide real-time store price comparison.

---

## 8. Definition of done

A feature is complete when:

- It works through the intended user flow.
- Empty, loading, success, and failure states exist.
- User data is scoped correctly.
- Acceptance criteria pass.
- Mobile layout is usable.
- Relevant analytics events are emitted.
- No placeholder copy remains in the demo path.
- The feature supports the three-minute demo narrative.
