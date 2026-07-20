package com.ant.intelligence.data

import com.ant.intelligence.domain.*

object DemoRepository {
    val receiptDraft = ReceiptDraft(
        merchant = "Willow Market",
        purchaseDate = "14 Jul 2026",
        total = 31.42,
        items = listOf(
            ReceiptItem("1", "LECHE ENT SEMI 1L", "Semi-skimmed milk 1 L", 2.10, "Dairy", Confidence.HIGH),
            ReceiptItem("2", "SPARKLING COLA 2L", "Sparkling cola 2 L", 2.25, "Soft drinks", Confidence.CHECK_THIS),
            ReceiptItem("3", "PAT FRIT ART 150G", "Potato snacks", 3.90, "Snacks", Confidence.MEDIUM),
            ReceiptItem("4", "LIMP MULTI 750ML", "Cleaning spray", 2.99, "Household", Confidence.HIGH),
            ReceiptItem("5", "12 VERIFIED LINES", "Other products", 20.18, "Mixed", Confidence.HIGH),
        ),
    )

    val fridayEvidence = listOf(
        PurchaseEvent("3 Jul 2026", 1, "Friday", 12.40, "Willow Market"),
        PurchaseEvent("10 Jul 2026", 2, "Friday", 9.80, "Harbor Market"),
        PurchaseEvent("17 Jul 2026", 3, "Friday", 14.10, "Willow Market"),
        PurchaseEvent("24 Jul 2026", 4, "Friday", 11.98, "Harbor Market"),
        PurchaseEvent("5 Jun 2026", 5, "Friday", 12.10, "Willow Market"),
        PurchaseEvent("12 Jun 2026", 6, "Friday", 13.50, "Harbor Market"),
        PurchaseEvent("19 Jun 2026", 7, "Friday", 10.95, "Willow Market"),
        PurchaseEvent("26 Jun 2026", 8, "Friday", 11.75, "Harbor Market"),
    ) + (1..12).map { PurchaseEvent("Other day $it", it, "Tuesday", 8.50, "Comparable purchase") }

    val discoveries = listOf(
        Discovery("47", "You bought coffee 47 times in three months.", "Recorded purchases · High confidence", "frequency"),
        Discovery("€186", "Your small purchases added up.", "36 confirmed receipts · Projection excluded", "spending"),
        Discovery("42%", "Friday snack purchases were higher.", "8 weeks · Medium confidence", "weekday"),
        Discovery("+11%", "Your usual basket costs more than two months ago.", "Equivalent products compared", "price"),
        Discovery("3", "Products may be needed this week.", "Predicted ranges · Medium confidence", "prediction"),
    )
}
