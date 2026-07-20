# ANT — Technical Architecture

## 1. Architecture goals

The MVP architecture should be:

- Fast to build.
- Secure by default.
- Easy to deploy.
- Easy to demo.
- Observable.
- Replaceable where external services are used.
- Capable of moving from synchronous demo processing to background jobs.

Recommended implementation:

- Frontend: Next.js with TypeScript.
- UI: React and a utility-first CSS system.
- Database: PostgreSQL.
- Authentication and storage: Supabase or equivalent.
- AI extraction and reasoning: OpenAI API.
- Deployment: Vercel or equivalent web platform.
- Optional job queue: database-backed queue for MVP, managed queue later.

Exact library versions should be pinned in the repository, but this document intentionally avoids coupling the product to one minor version.

---

## 2. High-level components

### Web client

Responsibilities:

- Authentication.
- Receipt capture and upload.
- Review interface.
- Insight feed.
- Charts and evidence.
- Goals and profile.

### Application server

Responsibilities:

- Authorization.
- Signed upload URLs.
- Receipt record creation.
- AI request orchestration.
- Validation.
- Product normalization.
- Insight computation.
- Prediction generation.
- User feedback.
- API responses.

### Database

Responsibilities:

- User state.
- Receipts and items.
- Products and aliases.
- Insights and evidence.
- Predictions.
- Goals.
- Processing jobs.
- Feedback.

### Private object storage

Responsibilities:

- Original receipt images.
- Optional processed images.
- Temporary thumbnails.

### AI layer

Responsibilities:

- Structured receipt extraction.
- Product interpretation.
- Category classification.
- Natural-language explanation.
- Limited recommendation wording.

Important: numerical aggregation and evidence selection should be deterministic whenever possible.

---

## 3. Suggested request flow

## 3.1 Upload

1. Client requests upload authorization.
2. Server validates file metadata.
3. Server creates `receipt_file` and `receipt` draft.
4. Server returns a signed upload target.
5. Client uploads directly to private storage.
6. Client confirms upload completion.
7. Server creates an extraction job.

## 3.2 Extraction

1. Worker retrieves private image.
2. Image is resized or optimized if needed.
3. AI vision request returns structured JSON.
4. Server validates JSON against schema.
5. Arithmetic consistency checks run.
6. Draft receipt and items are stored.
7. Receipt status becomes `review`.

## 3.3 Confirmation

1. User edits low-confidence fields.
2. Server validates corrections.
3. Receipt becomes `confirmed`.
4. Product normalization updates.
5. Insight refresh job is created.
6. Predictions are recalculated.

## 3.4 Insight display

1. Client requests ranked active insights.
2. Server filters by user goals and status.
3. Client renders cards.
4. Evidence is loaded on demand.

---

## 4. API design

Recommended API routes:

### Authentication

- `POST /api/auth/demo`
- Auth provider routes as required.

### Upload

- `POST /api/receipts/upload-url`
- `POST /api/receipts/:id/upload-complete`

### Receipts

- `GET /api/receipts`
- `GET /api/receipts/:id`
- `PATCH /api/receipts/:id`
- `DELETE /api/receipts/:id`
- `POST /api/receipts/:id/reprocess`
- `POST /api/receipts/:id/confirm`

### Items

- `PATCH /api/receipt-items/:id`
- `POST /api/receipts/:id/items`
- `DELETE /api/receipt-items/:id`

### Insights

- `GET /api/insights`
- `GET /api/insights/:id`
- `POST /api/insights/:id/feedback`

### Predictions

- `GET /api/predictions`
- `POST /api/predictions/:id/accept`
- `POST /api/predictions/:id/dismiss`

### Goals

- `GET /api/goals`
- `POST /api/goals`
- `PATCH /api/goals/:id`
- `DELETE /api/goals/:id`

### Reports

- `GET /api/reports/weekly`

Use a consistent envelope:

```json
{
  "data": {},
  "error": null,
  "meta": {}
}
```

Error example:

```json
{
  "data": null,
  "error": {
    "code": "RECEIPT_UNREADABLE",
    "message": "The receipt could not be read clearly.",
    "recoverable": true
  },
  "meta": {}
}
```

---

## 5. Validation

Use schema validation at every boundary.

Validate:

- Request payloads.
- AI structured output.
- Database writes.
- Environment variables.
- Upload metadata.
- Numeric ranges.
- Currency codes.
- Date parsing.

Never trust AI output directly.

Extraction output should be rejected or repaired if it violates the schema.

---

## 6. Deterministic vs AI responsibilities

### Deterministic code should handle

- Totals.
- Counts.
- Frequencies.
- Time intervals.
- Category percentages.
- Price changes.
- Annualized projections.
- Confidence thresholds.
- Evidence selection.
- Ranking inputs.
- Duplicate detection.
- Data permissions.

### AI should handle

- Reading unstructured receipt text.
- Interpreting abbreviated product names.
- Suggesting categories when rules fail.
- Producing concise natural-language summaries.
- Generating non-judgmental recommendation wording.
- Explaining a verified numerical result.

Do not ask the model to calculate values that the server can calculate reliably.

---

## 7. Insight engine

Recommended pipeline:

1. Query confirmed receipt items.
2. Group by normalized product, category, merchant, weekday, and period.
3. Compute candidate patterns.
4. Apply minimum evidence thresholds.
5. Score candidates.
6. Select evidence.
7. Store calculation payload.
8. Optionally ask the model to phrase the result.
9. Validate wording against policy rules.
10. Save materialized insight.

Example candidate score:

- Confidence: 35%.
- Goal relevance: 25%.
- Estimated impact: 20%.
- Novelty: 10%.
- Recency: 10%.

---

## 8. Background jobs

MVP options:

### Simple

A server route starts processing and updates status synchronously for demo receipts.

### Better

Use a database jobs table and a scheduled worker.

Required properties:

- Idempotency.
- Retry count.
- Failure reason.
- Exponential backoff.
- Dead-letter state.
- User-visible status.

Do not process the same receipt twice because of repeated client requests.

---

## 9. Caching

Cache:

- Category taxonomy.
- Merchant normalization.
- Product aliases.
- Home insight feed for a short period.
- Weekly report.

Invalidate when:

- Receipt confirmed.
- Receipt deleted.
- Item corrected.
- Goal changed.
- Insight feedback changes ranking.

---

## 10. Security

### Authorization

Every resource access must verify ownership.

Never rely only on a client-provided user ID.

### Storage

- Private bucket.
- Short-lived signed URLs.
- Validate MIME type and magic bytes.
- Limit file size.
- Strip unnecessary image metadata where possible.

### Secrets

- Server-only environment variables.
- No OpenAI key in client bundle.
- Separate development and production credentials.

### Abuse protection

- Rate-limit extraction.
- Limit receipt uploads per user.
- Detect duplicate files.
- Validate image dimensions.
- Sanitize error logs.
- Avoid logging raw receipt content.

### Data deletion

Deleting a user should:

1. Revoke sessions.
2. Delete or anonymize database records.
3. Delete receipt files.
4. Delete derived insights.
5. Retain only legally necessary operational logs.

---

## 11. Observability

Track:

- Upload success rate.
- Extraction latency.
- Extraction error rate.
- Review correction rate.
- Insight generation latency.
- Model token usage.
- Cost per processed receipt.
- Prediction accuracy feedback.
- API errors.
- Job retries.

Structured logs should include:

- Request ID.
- Job ID.
- Receipt ID.
- User ID hash or internal ID.
- Stage.
- Duration.
- Error code.

Do not log raw receipt images or full extracted text.

---

## 12. Testing strategy

### Unit tests

- Totals validation.
- Product grouping.
- Annualization.
- Replenishment interval calculation.
- Insight thresholds.
- Ranking.
- Permission helpers.

### Integration tests

- Upload record creation.
- Extraction result persistence.
- Receipt confirmation.
- Insight refresh.
- Deletion invalidation.

### End-to-end tests

- Demo login.
- Upload prepared receipt.
- Review correction.
- Confirm.
- View new insight.
- Open evidence.
- Accept prediction.

### AI contract tests

Use fixed sample receipts and validate:

- JSON schema.
- Required fields.
- No invented lines.
- Confidence availability.
- Stable normalization.

---

## 13. Deployment environments

### Local

- Local web app.
- Local or hosted development database.
- Sample receipt fixtures.
- Mock AI mode.
- Seed command.

### Preview

- Per-branch deployment.
- Isolated database or safe preview schema.
- No production receipt data.

### Production demo

- Stable URL.
- Seeded demo account.
- Monitoring.
- Cost limits.
- Backup demo video in case of temporary failure.

---

## 14. Repository structure

```text
/
├─ app/
│  ├─ (marketing)/
│  ├─ (auth)/
│  ├─ app/
│  │  ├─ page.tsx
│  │  ├─ receipts/
│  │  ├─ insights/
│  │  └─ profile/
│  └─ api/
├─ components/
│  ├─ ui/
│  ├─ receipts/
│  ├─ insights/
│  └─ mascot/
├─ lib/
│  ├─ auth/
│  ├─ db/
│  ├─ ai/
│  ├─ insights/
│  ├─ predictions/
│  ├─ validation/
│  └─ analytics/
├─ db/
│  ├─ migrations/
│  └─ seed/
├─ tests/
├─ public/
├─ docs/
└─ scripts/
```

---

## 15. Cost controls

- Compress images before AI processing.
- Use one extraction call per receipt when possible.
- Store extraction results.
- Do not regenerate insight copy unnecessarily.
- Use deterministic templates for simple insights.
- Set per-user and global limits.
- Monitor token and image usage.
- Provide a demo mode that does not require repeated live extraction.
