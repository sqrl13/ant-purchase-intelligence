# Receipt evaluation corpus

The manifest defines minimum coverage for receipt extraction: languages, blurred or cropped images, discounts, weighted goods, refunds, duplicate lines and adversarial text. The synthetic PNG fixtures under `app/src/debug/assets/receipt-fixtures` support the reproducible smoke-test route.

Real receipts are never committed. A production evaluation suite must obtain consented, redacted samples from private storage using short-lived credentials. Each expected result should be reviewed by two people and measured for merchant/date/total accuracy, line precision and recall, arithmetic consistency, correction rate, latency and cost.
