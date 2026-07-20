# ANT — AI System Specification

## 1. AI system objective

Use AI where it creates clear value:

- Understand unstructured receipts.
- Interpret abbreviated product names.
- Classify ambiguous products.
- Explain verified patterns naturally.
- Generate helpful, non-judgmental recommendations.

The AI must not be the source of truth for calculations that can be performed deterministically.

---

## 2. AI pipeline

1. Image preparation.
2. Receipt extraction.
3. Schema validation.
4. Arithmetic checks.
5. Product normalization.
6. Category enrichment.
7. User review.
8. Deterministic pattern detection.
9. AI-assisted explanation.
10. Safety and wording validation.
11. Insight storage.

---

## 3. Receipt extraction contract

The extraction model must return JSON only.

Suggested conceptual schema:

```json
{
  "merchant": {
    "rawName": "string|null",
    "normalizedName": "string|null",
    "confidence": 0.0
  },
  "purchaseDate": {
    "value": "YYYY-MM-DD|null",
    "confidence": 0.0
  },
  "currency": "EUR",
  "subtotal": 0.0,
  "tax": 0.0,
  "discount": 0.0,
  "total": 0.0,
  "items": [
    {
      "rawName": "string",
      "normalizedName": "string|null",
      "brand": "string|null",
      "variant": "string|null",
      "quantity": 1,
      "unit": "item",
      "packageSize": null,
      "packageUnit": null,
      "unitPrice": null,
      "lineTotal": 0.0,
      "category": "string|null",
      "confidence": 0.0
    }
  ],
  "warnings": []
}
```

### Extraction rules

- Do not invent unreadable text.
- Use `null` when unknown.
- Preserve raw printed names.
- Include every visible product line.
- Exclude payment, loyalty, and footer lines from products.
- Do not force subtotal/tax fields if absent.
- Flag arithmetic inconsistencies.
- Flag cropped or unreadable areas.
- Return confidence per important field.

---

## 4. Suggested extraction system prompt

```text
You extract structured data from retail receipts.

Your output must match the provided JSON schema exactly.

Rules:
1. Use only information visible in the receipt.
2. Never invent products, prices, dates, merchants, or quantities.
3. Preserve the original printed product text in rawName.
4. Use null for unknown values.
5. Separate purchased products from payment lines, loyalty messages, totals, and advertisements.
6. Treat discounts as discounts, not products.
7. If quantity and unit price are ambiguous, keep quantity as 1 and use the visible line total.
8. Add a warning when the image is cropped, blurred, or internally inconsistent.
9. Confidence values must reflect visual certainty, not optimism.
10. Return JSON only.
```

---

## 5. Product normalization

### Objective

Map noisy receipt text to reusable product identities.

### Normalization sequence

1. Normalize casing and punctuation.
2. Remove merchant-specific line codes.
3. Parse package size.
4. Match known alias.
5. Match canonical product by tokens and attributes.
6. Use AI only for unresolved items.
7. Save high-confidence alias.
8. Ask user to confirm uncertain matches.

### AI normalization output

- Canonical name.
- Brand.
- Variant.
- Package size.
- Category.
- Confidence.
- Explanation for low-confidence match.

### Guardrails

Do not merge:

- Regular and zero-sugar variants.
- Different package sizes when depletion prediction depends on size.
- Food and non-food products with similar abbreviations.
- Adult and baby products.
- Medication with general household goods.

---

## 6. Nutrition enrichment

### Boundary

ANT may enrich products with general nutrition attributes, but must not present medical certainty.

Possible attributes:

- Food vs non-food.
- Broad food group.
- Sugary drink flag.
- Ultra-processed likelihood.
- Fruit/vegetable flag.
- Protein-source flag.
- Treat/snack flag.
- Estimated calorie range, only when sufficiently identifiable.
- Confidence.
- Data source.

### Rules

- Prefer verified product databases when available.
- AI estimates must be labeled.
- Do not infer exact nutritional values from a vague receipt label.
- Do not infer consumption.
- Do not infer a health condition.
- Do not generate a personalized clinical diet.

---

## 7. Pattern detection

Pattern detection should be code-driven.

### Minimum evidence recommendations

- Recurring product: at least 3 purchases.
- Weekday pattern: at least 4 relevant purchase events across 3 weeks.
- Price trend: at least 3 comparable purchases.
- Category shift: at least 2 sufficiently populated periods.
- Replenishment prediction: at least 3 purchase intervals, preferably more.
- Annual projection: at least 4 weeks of representative history.

Thresholds may be adjusted for the demo but must remain credible.

### Candidate patterns

- Repeated low-value purchase.
- Category concentration.
- Merchant concentration.
- Weekday or time-of-day tendency.
- Payday proximity.
- Purchase interval.
- Basket cost change.
- Product price change.
- Goal progress.
- Nutrition-category frequency.

---

## 8. Replenishment prediction

Recommended baseline:

1. Collect confirmed purchase dates for the same normalized product.
2. Compute intervals.
3. Remove extreme outliers.
4. Weight recent intervals more strongly.
5. Adjust for quantity/package size if available.
6. Produce a date range from central estimate plus uncertainty.
7. Lower confidence when history is sparse or inconsistent.

Example:

- Intervals: 6, 5, 7, 6 days.
- Estimate: 6 days.
- Range: 5–7 days.
- Confidence: high.

Do not use AI alone to invent the next date.

AI may explain:

> “You usually repurchase this product every five to seven days.”

---

## 9. Insight wording

### Input to language model

Provide only verified structured facts:

- Insight type.
- Metric.
- Period.
- Evidence count.
- User goal.
- Calculation.
- Limitations.
- Allowed recommendation range.

### Output schema

```json
{
  "title": "string",
  "summary": "string",
  "actionLabel": "string|null",
  "recommendation": "string|null",
  "limitationsNote": "string|null"
}
```

### Wording prompt principles

```text
Write concise product insight copy.

Tone:
- Clear
- Warm
- Observant
- Non-judgmental
- Practical

Rules:
1. Do not change or recalculate the provided numbers.
2. Do not claim the user consumed a purchased product.
3. Do not diagnose health conditions.
4. Do not guarantee savings or weight loss.
5. Distinguish actual totals from projections.
6. Mention uncertainty when confidence is not high.
7. Prefer one useful action over several generic tips.
8. Avoid shame, fear, or moral judgment.
9. Keep the title under 10 words.
10. Keep the summary under 35 words.
```

---

## 10. Recommendation safeguards

### Financial

Allowed:

- Highlighting recurring costs.
- Estimating potential savings from changing a habit.
- Suggesting a spending target.
- Comparing recorded prices.

Not allowed:

- Personalized investment advice.
- Credit recommendations.
- Claims about affordability without broader financial data.
- Guaranteed savings.

### Health and weight

Allowed:

- Purchase-based nutrition observations.
- General substitutions.
- Suggestions to consult a qualified professional when appropriate.
- Describing estimated purchased calories or sugar with uncertainty.

Not allowed:

- Diagnosis.
- Medical treatment.
- Guaranteed weight loss.
- Extreme calorie restriction.
- Encouraging disordered eating.
- Moralizing food.
- Assuming all purchases were consumed by the user.

---

## 11. Insight confidence

Recommended mapping:

- High: ≥ 0.80 and adequate evidence.
- Medium: 0.55–0.79.
- Low: < 0.55.

Low-confidence insights should usually remain hidden until more data exists.

User-facing labels:

- High confidence: “Based on a consistent pattern.”
- Medium confidence: “Possible pattern.”
- Low confidence: “ANT is still learning.”

---

## 12. Hallucination prevention

- Structured outputs only.
- Schema validation.
- Reject unknown fields.
- Numeric values supplied by code.
- Evidence IDs supplied by code.
- Model cannot select receipts outside supplied evidence.
- Model output is treated as presentation text, not stored truth.
- User corrections take precedence.
- Keep raw extraction for audit.
- Test against adversarial receipt layouts.

---

## 13. Evaluation dataset

Create a local fixture set containing:

- Clear supermarket receipt.
- Blurred receipt.
- Cropped receipt.
- Discount-heavy receipt.
- Quantity-by-weight receipt.
- Restaurant receipt.
- Pharmacy receipt.
- Fuel receipt.
- Multilingual receipt.
- Digital order screenshot.
- Duplicate receipt.
- Receipt with refund or return.

For each fixture, store expected:

- Merchant.
- Date.
- Total.
- Item count.
- Key line items.
- Known ambiguities.

Measure:

- Field accuracy.
- Line-item recall.
- Line-item precision.
- Total consistency.
- User correction rate.
- Processing latency.
- Cost.

---

## 14. AI failure modes

### Extraction failure

Fallback:

- Ask for a clearer photo.
- Allow manual entry.
- Save draft.
- Retry safely.

### Invalid JSON

Fallback:

- One repair attempt.
- If still invalid, mark failed.
- Do not create partial trusted data silently.

### Uncertain product

Fallback:

- Keep raw name.
- Assign broad category.
- Ask user during review.

### Unsafe health wording

Fallback:

- Use deterministic neutral template.
- Log blocked output category.
- Do not display generated text.

### AI service unavailable

Fallback:

- Demo receipts may use cached extraction.
- Existing insights remain available.
- Upload status explains delay.
