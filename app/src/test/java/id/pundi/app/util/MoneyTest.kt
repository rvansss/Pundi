package id.pundi.app.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {
    @Test
    fun formatRupiah_nolDanAngkaKecil() {
        assertEquals("Rp 0", 0L.formatRupiah())
        assertEquals("Rp 999", 999L.formatRupiah())
    }

    @Test
    fun formatRupiah_pemisahRibuan() {
        assertEquals("Rp 1.000", 1_000L.formatRupiah())
        assertEquals("Rp 25.000", 25_000L.formatRupiah())
        assertEquals("Rp 1.250.000", 1_250_000L.formatRupiah())
        assertEquals("Rp 999.999.999", 999_999_999L.formatRupiah())
    }

    @Test
    fun formatRupiah_negatif() {
        assertEquals("-Rp 25.000", (-25_000L).formatRupiah())
        assertEquals("-Rp 500", (-500L).formatRupiah())
    }

    @Test
    fun parse_bentukYangSah() {
        assertEquals(25_000L, "25.000".parseRupiahOrNull())
        assertEquals(25_000L, "Rp 25.000".parseRupiahOrNull())
        assertEquals(25_000L, "25000".parseRupiahOrNull())
        assertEquals(1_250_000L, " Rp 1.250.000 ".parseRupiahOrNull())
        assertEquals(0L, "0".parseRupiahOrNull())
    }

    @Test
    fun parse_ditolak() {
        assertNull("".parseRupiahOrNull())
        assertNull("Rp".parseRupiahOrNull())
        assertNull("abc".parseRupiahOrNull())
        assertNull("Rp 1.5".parseRupiahOrNull())
        assertNull("1.2345".parseRupiahOrNull())
        assertNull("-25.000".parseRupiahOrNull())
        assertNull("99999999999999999999".parseRupiahOrNull())
    }

    @Test
    fun formatLaluParse_bolakBalik() {
        listOf(0L, 999L, 1_000L, 1_250_000L, 999_999_999L).forEach {
            assertEquals(it, it.formatRupiah().parseRupiahOrNull())
        }
    }

    @Test
    fun safePerDay_dibulatkanKeBawahKelipatanSeribu() {
        assertEquals(33_000L, safePerDay(1_000_000, 30))
        assertEquals(1_000_000L, safePerDay(1_000_000, 1))
    }

    @Test
    fun safePerDay_kasusTepi() {
        assertEquals(0L, safePerDay(-50_000, 10))
        assertEquals(0L, safePerDay(0, 10))
        assertEquals(0L, safePerDay(1_000_000, 0))
        assertEquals(0L, safePerDay(1_000_000, -1))
        assertEquals(0L, safePerDay(9_999, 10))
        assertEquals(2_000L, safePerDay(29_999, 10))
    }
}
