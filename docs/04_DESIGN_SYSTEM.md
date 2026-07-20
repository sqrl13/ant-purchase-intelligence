# ANT — Design System

## 1. Design direction

ANT should feel:

- Intelligent.
- Friendly.
- Premium.
- Calm.
- Approachable.
- Visually distinctive.
- More like a modern wellness product than a banking tool.

Reference qualities:

- Apple: clarity and hierarchy.
- Headspace: warmth and calm.
- Duolingo: character-led engagement.
- Oura: insight-first health presentation.
- Linear: polished product interface.

Do not copy any brand directly.

---

## 2. Brand idea

The ant mascot represents small actions accumulating into meaningful change.

Visual metaphors:

- Trails for behavioral patterns.
- Collections for grouped purchases.
- Tiny dots becoming a larger picture.
- Magnifying glass for discoveries.
- Pantry or nest for recurring needs.

Avoid cartoon overload. The mascot should support the interface, not dominate it.

---

## 3. Color system

Suggested palette:

### Neutral

- `neutral-950`: `#171816`
- `neutral-800`: `#31332F`
- `neutral-600`: `#656960`
- `neutral-400`: `#A8ADA3`
- `neutral-200`: `#E4E7E0`
- `neutral-100`: `#F1F3EE`
- `neutral-50`: `#FAFBF8`

### Brand green

- `brand-700`: `#246B4A`
- `brand-600`: `#2F7D57`
- `brand-500`: `#3C9368`
- `brand-200`: `#BDE5CF`
- `brand-100`: `#E5F5EC`

### Warm accent

- `amber-600`: `#B96C18`
- `amber-500`: `#D8862E`
- `amber-100`: `#FCEBD5`

### Informational

- `blue-600`: `#376C9A`
- `blue-100`: `#E6F1FA`

### Critical

- `red-600`: `#B44747`
- `red-100`: `#FAE7E7`

### Surface

- Main background: `neutral-50`.
- Primary cards: white.
- Highlight cards: `brand-100`, `amber-100`, or `blue-100`.
- Dark hero areas: `neutral-950`.

All final combinations must pass WCAG AA contrast.

---

## 4. Typography

Recommended family:

- Inter, Geist, or another neutral variable sans-serif.

Scale:

- Display: 40/48, weight 700.
- H1: 32/38, weight 700.
- H2: 24/30, weight 700.
- H3: 20/26, weight 600.
- Body large: 18/28, weight 400.
- Body: 16/24, weight 400.
- Small: 14/20, weight 400.
- Label: 13/18, weight 600.
- Metric: 32/36, weight 700.

Rules:

- Sentence case.
- Avoid all-caps headings.
- Numbers may use tabular figures.
- Keep line length below approximately 70 characters on desktop.

---

## 5. Spacing

Base unit: 4 px.

Common values:

- 4: micro spacing.
- 8: icon gap.
- 12: compact card spacing.
- 16: standard spacing.
- 20: card padding.
- 24: section spacing.
- 32: large section spacing.
- 48: screen separation.
- 64: landing-page separation.

---

## 6. Radius and elevation

### Radius

- Small controls: 10 px.
- Inputs: 12 px.
- Cards: 18 px.
- Large feature cards: 24 px.
- Pills: full radius.

### Elevation

Use subtle borders and soft shadows.

- Card border: `1px solid neutral-200`.
- Default shadow: low-opacity, broad blur.
- Hover shadow: slightly stronger.
- Avoid heavy floating shadows.

---

## 7. Iconography

Use a consistent rounded icon set.

Suggested categories:

- Receipt.
- Shopping bag.
- Wallet.
- Coffee.
- Fruit.
- Sparkle.
- Calendar.
- Trend.
- Magnifying glass.
- Bell.
- Shield.
- Heart.
- Leaf.

Icons support labels and should not replace important text.

---

## 8. Mascot rules

### Expressions

- Curious.
- Celebrating.
- Thinking.
- Pointing.
- Carrying a receipt.
- Inspecting with magnifying glass.
- Building a small pile.
- Resting during empty states.

### Use

- Onboarding.
- Empty states.
- Processing.
- Important discoveries.
- Weekly report.
- Celebration.

### Avoid

- Appearing on every card.
- Showing disappointment.
- Shaming body or spending behavior.
- Distracting movement.
- Communicating critical information only through expression.

---

## 9. Components

## 9.1 Button

Variants:

- Primary.
- Secondary.
- Tertiary.
- Destructive.
- Icon.
- Loading.

States:

- Default.
- Hover.
- Active.
- Focus.
- Disabled.
- Loading.

Rules:

- Minimum height: 44 px.
- Visible focus ring.
- Loading button keeps width stable.

## 9.2 Input

Variants:

- Text.
- Currency.
- Date.
- Search.
- Select.
- Quantity.
- File upload.

States:

- Default.
- Focus.
- Filled.
- Error.
- Disabled.
- Low-confidence AI field.

## 9.3 Insight card

Anatomy:

- Category label.
- Icon.
- Headline.
- Highlight metric.
- Supporting sentence.
- Evidence label.
- Primary action.
- Optional confidence badge.

Variants:

- Discovery.
- Prediction.
- Progress.
- Recommendation.
- Price trend.
- Caution.

## 9.4 Receipt card

- Merchant logo placeholder.
- Merchant name.
- Date.
- Total.
- Item count.
- Processing state.
- Optional warning.

## 9.5 Product row

- Product icon or category symbol.
- Normalized name.
- Raw name, optional.
- Quantity.
- Price.
- Category.
- Confidence indicator.
- Edit action.

## 9.6 Confidence badge

Labels:

- High confidence.
- Medium confidence.
- Check this.

Do not show meaningless decimal values by default.

## 9.7 Chart

Supported MVP charts:

- Line chart for price trends.
- Bar chart for category comparison.
- Calendar heatmap for purchase timing.
- Donut chart only when category composition is simple.

Every chart requires:

- Text title.
- Time range.
- Text summary.
- Accessible data alternative.

---

## 10. Motion

Use motion to explain state changes.

Recommended:

- Gentle mascot entrance.
- Receipt scanning line.
- Card expansion.
- Progress reveal.
- Subtle success celebration.

Duration:

- Micro interaction: 120–180 ms.
- Card transition: 180–240 ms.
- Illustrative animation: 300–600 ms.

Avoid:

- Constant looping motion.
- Aggressive bouncing.
- Confetti for sensitive health or spending changes.
- Motion that blocks interaction.

---

## 11. Content states

Every major component must define:

- Loading.
- Empty.
- Error.
- Partial.
- Success.
- Stale.
- Low confidence.
- Offline, if applicable.

Example empty insight state:

> “ANT needs a little more history before it can detect recurring patterns.”

Example error state:

> “I could not read this receipt clearly. Try a brighter photo or enter the missing items manually.”

---

## 12. Figma page structure

Recommended Figma pages:

1. Cover.
2. Foundations.
3. Components.
4. Mobile flows.
5. Desktop adaptation.
6. Prototype.
7. Illustrations and mascot.
8. Handoff notes.

Component naming:

- `Button/Primary/Default`
- `Card/Insight/Prediction`
- `Field/Text/LowConfidence`
- `Navigation/Bottom`
- `Receipt/ItemRow`
- `Badge/Confidence/Medium`

Use Auto Layout, variables, and reusable components.
