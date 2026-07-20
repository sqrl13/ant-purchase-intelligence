package com.ant.intelligence.shared
import kotlin.test.*
class DomainTest {
    @Test fun totalsUseIntegerCents() { val item = SharedReceiptItem("1","A","A",1.0,199,199,"Food",1.0,false); assertTrue(PurchaseIntelligence.validateTotal(199, listOf(item)).matches) }
    @Test fun predictionNeedsFourDates() { assertNull(PurchaseIntelligence.replenishment(listOf(1,7,13))); assertEquals(6, PurchaseIntelligence.replenishment(listOf(1,7,13,19))?.typicalDays) }
}
