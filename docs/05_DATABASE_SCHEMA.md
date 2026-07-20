# ANT — Database Schema

## 1. Data model goals

The schema must support:

- Raw receipt preservation.
- Correctable extraction.
- Product normalization.
- User-scoped access.
- Reproducible insights.
- Prediction history.
- User goals and feedback.
- Auditability.
- Future shared households.

PostgreSQL is recommended.

Use UUID primary keys and UTC timestamps.

---

## 2. Core entities

## 2.1 users

| Field | Type | Notes |
|---|---|---|
| id | uuid | Primary key. |
| email | text | Unique, normalized. |
| display_name | text | Optional. |
| locale | text | Example: `en-US`. |
| timezone | text | IANA identifier. |
| currency_code | char(3) | Example: `EUR`. |
| household_size | integer | Optional, minimum 1. |
| onboarding_completed | boolean | Default false. |
| created_at | timestamptz | Required. |
| updated_at | timestamptz | Required. |
| deleted_at | timestamptz | Soft-delete marker. |

Constraints:

- Unique email for active users.
- Household size must be positive.

---

## 2.2 user_goals

| Field | Type | Notes |
|---|---|---|
| id | uuid | Primary key. |
| user_id | uuid | FK to users. |
| goal_type | text | Enum-like value. |
| title | text | User-facing title. |
| target_value | numeric | Optional. |
| target_unit | text | EUR, count, percentage, etc. |
| start_date | date | Required. |
| end_date | date | Optional. |
| status | text | active, paused, completed, archived. |
| metadata | jsonb | Flexible configuration. |
| created_at | timestamptz | Required. |
| updated_at | timestamptz | Required. |

Recommended goal types:

- `save_money`
- `reduce_impulse`
- `reduce_category`
- `increase_category`
- `improve_nutrition`
- `support_weight_goal`
- `reduce_food_waste`
- `remember_essentials`

---

## 2.3 receipt_files

Stores uploaded source files separately from parsed receipts.

| Field | Type | Notes |
|---|---|---|
| id | uuid | Primary key. |
| user_id | uuid | FK to users. |
| storage_path | text | Private object path. |
| mime_type | text | Required. |
| file_size_bytes | bigint | Required. |
| sha256 | text | Duplicate detection. |
| width | integer | Optional. |
| height | integer | Optional. |
| upload_status | text | pending, uploaded, failed. |
| created_at | timestamptz | Required. |
| deleted_at | timestamptz | Optional. |

Index:

- `(user_id, sha256)`.

---

## 2.4 receipts

| Field | Type | Notes |
|---|---|---|
| id | uuid | Primary key. |
| user_id | uuid | FK to users. |
| receipt_file_id | uuid | FK to receipt_files. |
| merchant_id | uuid | Optional FK. |
| raw_merchant_name | text | Extracted original. |
| purchase_date | date | Required after review. |
| purchase_time | time | Optional. |
| currency_code | char(3) | Required. |
| subtotal | numeric(12,2) | Optional. |
| tax_total | numeric(12,2) | Optional. |
| discount_total | numeric(12,2) | Optional. |
| total | numeric(12,2) | Required after review. |
| receipt_number | text | Optional. |
| status | text | uploaded, processing, review, confirmed, failed. |
| extraction_confidence | numeric(4,3) | 0–1. |
| extraction_version | text | Pipeline version. |
| raw_extraction | jsonb | Original structured AI output. |
| confirmed_at | timestamptz | Optional. |
| created_at | timestamptz | Required. |
| updated_at | timestamptz | Required. |
| deleted_at | timestamptz | Optional. |

Indexes:

- `(user_id, purchase_date desc)`.
- `(user_id, status)`.
- `(merchant_id, purchase_date)`.

---

## 2.5 merchants

| Field | Type | Notes |
|---|---|---|
| id | uuid | Primary key. |
| normalized_name | text | Canonical name. |
| merchant_type | text | supermarket, restaurant, pharmacy, online, fuel, other. |
| country_code | char(2) | Optional. |
| logo_url | text | Optional. |
| created_at | timestamptz | Required. |
| updated_at | timestamptz | Required. |

A future `merchant_aliases` table may map printed variants.

---

## 2.6 receipt_items

| Field | Type | Notes |
|---|---|---|
| id | uuid | Primary key. |
| receipt_id | uuid | FK to receipts. |
| user_id | uuid | Denormalized for secure querying. |
| product_id | uuid | Optional FK to products. |
| raw_name | text | Printed receipt text. |
| normalized_name | text | User-visible normalized name. |
| brand | text | Optional. |
| variant | text | Optional. |
| quantity | numeric(10,3) | Default 1. |
| unit | text | item, kg, g, l, ml, pack. |
| package_size | numeric(10,3) | Optional. |
| package_unit | text | Optional. |
| unit_price | numeric(12,4) | Optional. |
| line_total | numeric(12,2) | Required after review. |
| discount_amount | numeric(12,2) | Optional. |
| category_id | uuid | Optional FK. |
| extraction_confidence | numeric(4,3) | 0–1. |
| nutrition_metadata | jsonb | Estimated enrichment. |
| is_impulse_candidate | boolean | Derived, not definitive. |
| is_household_consumable | boolean | Derived. |
| user_corrected | boolean | Default false. |
| created_at | timestamptz | Required. |
| updated_at | timestamptz | Required. |
| deleted_at | timestamptz | Optional. |

Indexes:

- `(user_id, product_id, created_at)`.
- `(receipt_id)`.
- `(category_id, created_at)`.

---

## 2.7 products

Canonical product identity.

| Field | Type | Notes |
|---|---|---|
| id | uuid | Primary key. |
| canonical_name | text | Required. |
| brand | text | Optional. |
| variant | text | Optional. |
| package_size | numeric(10,3) | Optional. |
| package_unit | text | Optional. |
| category_id | uuid | FK. |
| barcode | text | Optional. |
| default_attributes | jsonb | Flexible metadata. |
| created_at | timestamptz | Required. |
| updated_at | timestamptz | Required. |

A product identity must not depend only on name. Variant and package size may materially change matching.

---

## 2.8 product_aliases

| Field | Type | Notes |
|---|---|---|
| id | uuid | Primary key. |
| product_id | uuid | FK to products. |
| merchant_id | uuid | Optional. |
| raw_pattern | text | Normalized printed pattern. |
| confidence | numeric(4,3) | Matching confidence. |
| source | text | system, user_correction, admin. |
| created_at | timestamptz | Required. |

---

## 2.9 categories

Hierarchical categories.

| Field | Type | Notes |
|---|---|---|
| id | uuid | Primary key. |
| parent_id | uuid | Self-reference. |
| slug | text | Unique. |
| name | text | User-facing. |
| domain | text | food, household, personal_care, transport, other. |
| attributes | jsonb | Classification metadata. |

Example hierarchy:

- Food
  - Fruit and vegetables
  - Dairy
  - Meat and fish
  - Snacks
  - Soft drinks
  - Prepared meals
- Household
  - Cleaning
  - Paper products
- Personal care
- Pharmacy
- Fuel
- Restaurant
- Online retail

---

## 2.10 insights

Materialized insight records.

| Field | Type | Notes |
|---|---|---|
| id | uuid | Primary key. |
| user_id | uuid | FK. |
| insight_type | text | Required. |
| status | text | active, dismissed, expired, superseded. |
| title | text | User-facing. |
| summary | text | Short explanation. |
| metric_value | numeric | Optional. |
| metric_unit | text | Optional. |
| period_start | date | Required where applicable. |
| period_end | date | Required where applicable. |
| confidence | numeric(4,3) | 0–1. |
| evidence_count | integer | Required. |
| calculation | jsonb | Reproducible inputs and method. |
| limitations | jsonb | Known caveats. |
| recommendation | jsonb | Optional. |
| generated_by | text | deterministic, model, hybrid. |
| model_version | text | Optional. |
| created_at | timestamptz | Required. |
| expires_at | timestamptz | Optional. |

Recommended insight types:

- `recurring_small_expense`
- `frequency_pattern`
- `category_concentration`
- `price_trend`
- `annualized_projection`
- `nutrition_frequency`
- `goal_progress`
- `replenishment_prediction`
- `basket_cost_change`
- `merchant_comparison`

---

## 2.11 insight_evidence

| Field | Type | Notes |
|---|---|---|
| id | uuid | Primary key. |
| insight_id | uuid | FK. |
| receipt_id | uuid | Optional FK. |
| receipt_item_id | uuid | Optional FK. |
| contribution | numeric | Optional weighted contribution. |
| metadata | jsonb | Reason for inclusion. |

At least one of receipt or receipt item should be present.

---

## 2.12 insight_feedback

| Field | Type | Notes |
|---|---|---|
| id | uuid | Primary key. |
| insight_id | uuid | FK. |
| user_id | uuid | FK. |
| feedback_type | text | useful, not_useful, incorrect, known, hide_similar. |
| comment | text | Optional. |
| created_at | timestamptz | Required. |

Unique constraint:

- One active feedback record per user and insight, or use upsert behavior.

---

## 2.13 predictions

| Field | Type | Notes |
|---|---|---|
| id | uuid | Primary key. |
| user_id | uuid | FK. |
| product_id | uuid | FK. |
| prediction_type | text | replenishment, spend, next_trip. |
| predicted_start | date | Optional. |
| predicted_end | date | Optional. |
| predicted_value | numeric | Optional. |
| predicted_unit | text | Optional. |
| confidence | numeric(4,3) | 0–1. |
| input_summary | jsonb | Purchase intervals and assumptions. |
| status | text | active, accepted, dismissed, expired, confirmed. |
| created_at | timestamptz | Required. |
| expires_at | timestamptz | Optional. |

---

## 2.14 shopping_list_items

| Field | Type | Notes |
|---|---|---|
| id | uuid | Primary key. |
| user_id | uuid | FK. |
| product_id | uuid | Optional. |
| name | text | Required. |
| quantity | numeric | Optional. |
| source | text | manual, prediction, recommendation. |
| source_prediction_id | uuid | Optional. |
| status | text | pending, purchased, dismissed. |
| created_at | timestamptz | Required. |
| completed_at | timestamptz | Optional. |

---

## 2.15 processing_jobs

| Field | Type | Notes |
|---|---|---|
| id | uuid | Primary key. |
| user_id | uuid | FK. |
| receipt_id | uuid | FK. |
| job_type | text | extract, normalize, enrich, insight_refresh. |
| status | text | queued, running, succeeded, failed. |
| attempt_count | integer | Default 0. |
| idempotency_key | text | Unique. |
| error_code | text | Optional. |
| error_message | text | Sanitized. |
| started_at | timestamptz | Optional. |
| completed_at | timestamptz | Optional. |
| created_at | timestamptz | Required. |

---

## 3. Relationships

- User has many receipts.
- Receipt has one source file.
- Receipt has many receipt items.
- Receipt item may map to one canonical product.
- Product belongs to one category.
- Insight belongs to one user.
- Insight has many evidence records.
- Prediction belongs to one user and product.
- Goal belongs to one user.
- Feedback belongs to one user and insight.

---

## 4. Data integrity rules

- Confirmed receipt total must be non-negative.
- Receipt item total must be non-negative.
- Quantity must be greater than zero.
- Currency must use ISO 4217 codes.
- Soft-deleted receipts must not contribute to insights.
- Unconfirmed receipts must not contribute to official user metrics.
- AI output must never overwrite user-corrected values without confirmation.
- Insight calculations must store enough information to reproduce the result.
- Predictions must include a confidence value and input summary.

---

## 5. Row-level security concept

For every user-owned table:

- `user_id = authenticated_user_id`.

Receipt items should carry `user_id` to simplify safe filtering.

Storage paths should include user ID:

`receipts/{user_id}/{receipt_file_id}/original.jpg`

Never expose a public bucket for raw receipts.

---

## 6. Example normalized receipt

```json
{
  "merchant": "Willow Market",
  "purchaseDate": "2026-07-14",
  "currency": "EUR",
  "total": 31.42,
  "items": [
    {
      "rawName": "LECHE ENT SEMI 1L",
      "normalizedName": "Semi-skimmed milk",
      "quantity": 2,
      "unit": "item",
      "packageSize": 1,
      "packageUnit": "l",
      "lineTotal": 2.10,
      "category": "dairy",
      "confidence": 0.93
    }
  ]
}
```

---

## 7. Migration strategy

Recommended migration order:

1. Users and goals.
2. Receipt files and receipts.
3. Categories, products, aliases.
4. Receipt items.
5. Jobs.
6. Insights and evidence.
7. Predictions.
8. Feedback and shopping list.

Seed:

- Category taxonomy.
- Demo user.
- Demo merchants.
- Three months of demo receipts.
- Precomputed demo insights.
