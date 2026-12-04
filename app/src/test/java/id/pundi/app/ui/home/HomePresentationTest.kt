package id.pundi.app.ui.home

import id.pundi.app.domain.model.BudgetOverview
import id.pundi.app.domain.model.BudgetPeriod
import id.pundi.app.domain.model.BudgetStatus
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class HomePresentationTest {
    private fun overview(limit: Long, spent: Long) = BudgetOverview(
        BudgetPeriod("2026-11", LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)),
        emptyList(), limit, spent, BudgetStatus.AMAN, 12, 0,
    )

    @Test fun `sisa dan progress normal`() {
        val o = overview(2_000_000, 1_108_000)
        assertEquals(892_000L, o.remaining)
        assertEquals(0.554f, o.spentFraction, 0.0001f)
    }

    @Test fun `terlampaui membatasi sisa 0 dan progress 1`() {
        val o = overview(200_000, 208_000)
        assertEquals(0L, o.remaining)
        assertEquals(1f, o.spentFraction, 0f)
    }

    @Test fun `tanpa batas progress 0`() {
        assertEquals(0f, overview(0, 0).spentFraction, 0f)
    }
}
