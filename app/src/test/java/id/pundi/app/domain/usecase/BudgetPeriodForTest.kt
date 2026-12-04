package id.pundi.app.domain.usecase

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetPeriodForTest {
    @Test fun mulaiTanggal1_samaDenganBulanKalender() {
        val p = budgetPeriodFor(LocalDate.of(2026, 12, 4), 1)
        assertEquals("2026-12", p.key)
        assertEquals(LocalDate.of(2026, 12, 1), p.start)
        assertEquals(LocalDate.of(2026, 12, 31), p.end)
    }

    @Test fun mulaiTanggal25_sebelumTanggalMulai_masukPeriodeBulanLalu() {
        val p = budgetPeriodFor(LocalDate.of(2027, 1, 10), 25)
        assertEquals("2026-12", p.key)
        assertEquals(LocalDate.of(2026, 12, 25), p.start)
        assertEquals(LocalDate.of(2027, 1, 24), p.end)
    }

    @Test fun tepatDiTanggalMulai_masukPeriodeBaru() {
        val p = budgetPeriodFor(LocalDate.of(2027, 1, 25), 25)
        assertEquals("2027-01", p.key)
        assertEquals(LocalDate.of(2027, 2, 24), p.end)
    }

    @Test fun hariTerakhirPeriode_masihPeriodeSama() {
        assertEquals("2026-12", budgetPeriodFor(LocalDate.of(2027, 1, 24), 25).key)
    }

    @Test fun lintasFebruariKabisat() {
        val p = budgetPeriodFor(LocalDate.of(2028, 2, 20), 28)
        assertEquals("2028-01", p.key)
        assertEquals(LocalDate.of(2028, 2, 27), p.end)
    }

    @Test fun tanggalMulaiDibatasi1sampai28() {
        assertEquals(1, coercePeriodStartDay(0))
        assertEquals(28, coercePeriodStartDay(31))
        assertEquals(LocalDate.of(2026, 12, 28), budgetPeriodFor(LocalDate.of(2026, 12, 30), 31).start)
    }
}
