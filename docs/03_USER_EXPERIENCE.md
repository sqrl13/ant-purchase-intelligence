# ANT — User Experience Specification

## 1. Experience objective

ANT should feel like an intelligent personal companion that notices useful details, not like a finance spreadsheet.

The emotional sequence should be:

1. Curiosity: “What can my receipts reveal?”
2. Trust: “The extraction is accurate and correctable.”
3. Surprise: “I did not notice this pattern.”
4. Agency: “I can take a small action.”
5. Progress: “My behavior is changing.”

---

## 2. Information architecture

Primary navigation:

1. Home.
2. Receipts.
3. Add receipt.
4. Insights.
5. Profile.

Optional secondary areas:

- Goals.
- Weekly report.
- Shopping reminders.
- Product history.

Recommended mobile bottom navigation:

- Home.
- Receipts.
- Central scan button.
- Insights.
- Profile.

---

## 3. Main user flows

## 3.1 First-time user

1. Landing page.
2. Select “Get started.”
3. Lightweight authentication or demo.
4. Choose goals.
5. See educational receipt upload screen.
6. Upload first receipt.
7. Wait through transparent extraction.
8. Review extracted items.
9. Confirm receipt.
10. Receive first insight.
11. See explanation of future insights unlocked by more receipts.

## 3.2 Returning user

1. Open app.
2. See highest-priority insight.
3. Review predicted products.
4. Upload a new receipt.
5. Confirm extraction.
6. See updated insight or progress.

## 3.3 Judge demo flow

1. Open seeded demo.
2. Home shows compelling discovery.
3. Upload a prepared receipt.
4. Extraction succeeds quickly.
5. User corrects one low-confidence item.
6. Saving triggers a new pattern.
7. Open evidence view.
8. View a prediction.
9. View nutrition-related recommendation.
10. End on weekly impact summary.

---

## 4. Screen specifications

## 4.1 Landing page

### Purpose

Explain ANT in under ten seconds.

### Required content

- ANT logo and mascot.
- Headline: “Your receipts tell a story.”
- Supporting line: “Upload receipts and discover spending, nutrition, and recurring needs.”
- Primary CTA: “Try ANT.”
- Secondary CTA: “See demo.”
- Three short benefit cards:
  - Find hidden expenses.
  - Understand purchase habits.
  - Predict what runs out next.
- Privacy reassurance.

### Avoid

- Long feature lists.
- Complex dashboards.
- Banking imagery.
- Claims that ANT knows exactly what a user eats.

---

## 4.2 Onboarding goal selection

### Layout

- Progress indicator.
- Mascot illustration.
- Question: “What would you like ANT to help with?”
- Selectable goal chips or cards.
- Continue button.
- Skip option.

### Interaction

- Multiple goals allowed.
- Recommend no more than three.
- Explain that goals can change later.

---

## 4.3 Home

### Hierarchy

1. Greeting and mascot status.
2. Primary discovery.
3. Quick upload action.
4. Upcoming product predictions.
5. Additional insights.
6. Weekly progress.
7. Recent receipts.

### Primary discovery card

Must contain:

- Short category label.
- One clear statement.
- One highlighted metric.
- Evidence count.
- Suggested action.
- “See why” link.

Example:

> Small purchases
>
> Your workday coffees added up to **€46.20** this month.
>
> Based on 14 purchases.
>
> [See why] [Set a limit]

### Empty state

> “ANT is still learning. Upload two or three receipts to unlock recurring patterns.”

Provide a visible upload button and examples of future discoveries.

---

## 4.4 Receipt scanner

### States

- Camera permission prompt.
- Live camera frame.
- Captured preview.
- Uploading.
- Processing.
- Error.
- Success.

### Scanner guidance

Use short instructions:

- “Place the full receipt inside the frame.”
- “Avoid shadows and folds.”
- “Make sure prices are readable.”

### Processing animation

Show meaningful stages:

1. Reading receipt.
2. Finding products.
3. Checking totals.
4. Organizing categories.
5. Looking for patterns.

Never show fake percentage precision unless it reflects real progress.

---

## 4.5 Receipt review

### Layout

Header:

- Merchant.
- Date.
- Total.
- Extraction confidence.

Item list:

- Product name.
- Quantity.
- Line total.
- Category.
- Warning indicator if confidence is low.

Actions:

- Edit item.
- Delete item.
- Add item.
- Confirm receipt.

### UX rules

- Highlight only fields that need attention.
- Keep editing inline or in a bottom sheet.
- Show total mismatch warning.
- Allow confirmation with warnings after explicit user acknowledgment.
- Preserve draft if the user leaves.

---

## 4.6 Receipt detail

### Content

- Merchant and date.
- Total.
- Receipt image thumbnail.
- Item list.
- Category summary.
- Insights influenced by this receipt.
- Edit/delete actions.
- Processing metadata hidden under “Technical details.”

---

## 4.7 Insights feed

### Filters

- All.
- Spending.
- Nutrition.
- Habits.
- Predictions.
- Prices.

### Card types

- Discovery.
- Trend.
- Warning.
- Progress.
- Prediction.
- Recommendation.

### Ranking rules

Prioritize:

1. High usefulness.
2. High confidence.
3. Alignment with user goal.
4. Recency.
5. Actionability.
6. Novelty.

Avoid showing multiple cards that say essentially the same thing.

---

## 4.8 Insight detail and evidence

### Purpose

Build trust.

### Content

- Insight statement.
- Explanation in plain language.
- Evidence period.
- Supporting receipts and products.
- Calculation summary.
- Confidence.
- Limitations.
- Suggested action.
- Feedback buttons.

### Example calculation

> You purchased coffee-to-go 14 times between June 1 and June 30.
>
> Recorded total: €46.20.
>
> Average purchase: €3.30.
>
> Annual projection assumes the same monthly rate.

---

## 4.9 Nutrition section

### Modules

- Purchase balance overview.
- Sugary drinks.
- Fruit and vegetables.
- Ultra-processed products.
- Protein sources.
- Goal-related opportunities.

### Language rule

Always say:

- “Purchased.”
- “Recorded in your receipts.”
- “Estimated.”
- “May.”
- “Could.”

Do not say:

- “You consumed.”
- “Your diet is.”
- “You will lose.”
- “You are unhealthy.”

---

## 4.10 Prediction screen

### Timeline

Group predictions by:

- Soon.
- Next week.
- Later.

Each product card includes:

- Product.
- Last purchase.
- Typical interval.
- Predicted date range.
- Confidence.
- Add to shopping list.
- Dismiss.

### Example

> Milk
>
> Usually repurchased every 5–7 days.
>
> Likely needed: July 16–18.
>
> Medium confidence.

---

## 4.11 Weekly report

### Structure

1. “What ANT learned.”
2. Spending change.
3. Most repeated purchase.
4. Nutrition observation.
5. Predicted needs.
6. Goal progress.
7. One action for next week.

The report should be readable in under one minute.

---

## 4.12 Profile and settings

### Sections

- Personal goals.
- Household size.
- Currency and locale.
- Notifications.
- Data and privacy.
- Export.
- Delete account.
- Feedback.
- About ANT.

Optional profile data must be clearly marked as optional.

---

## 5. Interaction design rules

- One primary action per screen.
- Important actions remain reachable with one thumb.
- Avoid modal chains.
- Keep confirmation dialogs for destructive actions only.
- Use progressive disclosure.
- Show processing transparently.
- Never hide uncertainty.
- Never autoplay intrusive mascot dialogue.
- Allow users to mute mascot animations.

---

## 6. Copy system

### Insight title formula

- “Your Friday basket is different.”
- “Small coffees became a large total.”
- “You may need milk soon.”
- “Your usual basket costs more.”
- “One category is driving the change.”

### Recommendation formula

1. State observation.
2. Offer choice.
3. Estimate potential impact.
4. Avoid commands.

Example:

> “You bought takeaway lunch six times in two weeks. Preparing one additional lunch per week could save approximately €20–€35 per month.”

---

## 7. Accessibility requirements

- Text must remain readable at 200% zoom.
- Mascot is decorative unless conveying unique information.
- Insight meaning must not depend on illustrations.
- Charts require text summaries.
- Error messages must identify the field and recovery step.
- Motion must respect `prefers-reduced-motion`.
- Do not use red/green alone to indicate negative/positive outcomes.
- Form controls require visible labels.

---

## 8. Responsive behavior

### Mobile

Primary target. Single-column cards, bottom navigation, camera-first upload.

### Tablet

Two-column insight layout where useful.

### Desktop

Centered content with optional side navigation. Do not stretch cards across excessive width.

---

## 9. Demo data design

The seeded account should tell a coherent story.

Recommended persona:

- Busy professional.
- Goal: save money and improve nutrition.
- Three months of supermarket and coffee receipts.
- Repeated Friday snack purchases.
- Recurring milk and coffee products.
- A measurable price increase.
- A take-away spending pattern.
- A recent improvement after setting a goal.

The data should support every insight shown in the demo.
