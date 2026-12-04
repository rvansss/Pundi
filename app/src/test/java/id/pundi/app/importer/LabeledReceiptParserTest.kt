package id.pundi.app.importer

import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LabeledReceiptParserTest {
    private fun golden(name: String) =
        checkNotNull(javaClass.classLoader!!.getResource("receipts/$name.txt")).readText()

    @Test
    fun golden_sintetis_label() {
        val r = LabeledReceiptParser.parse(golden("sintetis_label"))
        assertEquals(ParsedReceipt(25_000L, "Warung Contoh Sejahtera", LocalDateTime.of(2026, 3, 12, 14, 30), 100), r)
    }

    @Test
    fun tanpa_merchant_dan_waktu_keyakinan_rendah() {
        val r = LabeledReceiptParser.parse("Total: Rp 8.500")!!
        assertEquals(8_500L, r.amount)
        assertNull(r.merchant)
        assertNull(r.occurredAt)
        assertEquals(50, r.confidence)
    }

    @Test
    fun tanpa_nominal_atau_nol_null() {
        assertNull(LabeledReceiptParser.parse("Merchant: X"))
        assertNull(LabeledReceiptParser.parse("Total: Rp 0"))
        assertNull(LabeledReceiptParser.parse("Total: abc"))
    }
}
