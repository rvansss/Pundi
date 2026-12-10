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

    @Test fun merchantDipotongDanDirapikan() {
        assertEquals("Warung Bu Sri", sanitizeMerchant("  Warung\tBu   Sri\u0007 "))
        assertEquals(MAX_MERCHANT_LENGTH, sanitizeMerchant("A".repeat(500))?.length)
    }

    @Test fun merchantBerpolaNomorPanjangDitolak() {
        assertNull(sanitizeMerchant("Transfer 1234567890"))
        assertNull(sanitizeMerchant("REF 1234 5678 9012"))
        assertEquals("Toko 24 Jam 7", sanitizeMerchant("Toko 24 Jam 7"))
        assertNull(sanitizeMerchant("   "))
        assertNull(sanitizeMerchant(null))
    }

    @Test fun merchantTidakAmanDiabaikanParser_keyakinanTurun() {
        val r = LabeledReceiptParser.parse("Merchant: 1234567890123\nTotal: Rp 25.000")!!
        assertNull(r.merchant)
        assertEquals(50, r.confidence)
    }
}
