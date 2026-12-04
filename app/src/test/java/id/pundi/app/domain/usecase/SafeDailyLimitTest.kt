package id.pundi.app.domain.usecase

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class SafeDailyLimitTest {
    private val end = LocalDate.of(2026, 12, 31)

    @Test fun hariTersisa_termasukHariIni() {
        assertEquals(31, daysLeftInPeriod(LocalDate.of(2026, 12, 1), end))
        assertEquals(28, daysLeftInPeriod(LocalDate.of(2026, 12, 4), end))
    }

    @Test fun hariTerakhir_satuHari() {
        assertEquals(1, daysLeftInPeriod(end, end))
        assertEquals(500_000L, safeDailyLimit(1_000_000, 500_000, end, end))
    }

    @Test fun periodeSudahBerakhir_nol() {
        assertEquals(0, daysLeftInPeriod(LocalDate.of(2027, 1, 1), end))
        assertEquals(0L, safeDailyLimit(1_000_000, 0, LocalDate.of(2027, 1, 5), end))
    }

    @Test fun sisaNegatif_nol() {
        assertEquals(0L, safeDailyLimit(1_000_000, 1_200_000, LocalDate.of(2026, 12, 4), end))
    }

    @Test fun sisaTepatNol_nol() {
        assertEquals(0L, safeDailyLimit(1_000_000, 1_000_000, LocalDate.of(2026, 12, 4), end))
    }

    @Test fun dibulatkanKeBawahKelipatanSeribu() {
        // sisa 2.800.000 ÷ 28 hari = 100.000
        assertEquals(100_000L, safeDailyLimit(3_000_000, 200_000, LocalDate.of(2026, 12, 4), end))
        // sisa 1.000.000 ÷ 28 = 35.714 → 35.000
        assertEquals(35_000L, safeDailyLimit(1_000_000, 0, LocalDate.of(2026, 12, 4), end))
    }

    @Test fun periodeLintasBulan_tahunKabisat() {
        // 15 Feb–14 Mar 2028 (kabisat): dari 20 Feb sampai 14 Mar = 10 + 14 = 24 hari
        assertEquals(24, daysLeftInPeriod(LocalDate.of(2028, 2, 20), LocalDate.of(2028, 3, 14)))
    }
}
