package id.pundi.app.domain.usecase

import id.pundi.app.domain.model.BudgetStatus
import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.ManagedCategory
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class BuildBudgetOverviewTest {
    private val makan = Category("c1", "Makan", "i", "#000000")
    private val transport = Category("c2", "Transport", "i", "#000000")
    private val hiburan = Category("c3", "Hiburan", "i", "#000000")
    private fun m(c: Category, archived: Boolean = false) = ManagedCategory(c, archived, isDefault = false)
    private val today = LocalDate.of(2026, 12, 4)
    private val period = budgetPeriodFor(today, 1)

    @Test fun hanyaKategoriBerbatasYangMenjadiBaris_urutanMengikutiKategori() {
        val o = buildBudgetOverview(
            period, today, listOf(m(makan), m(transport), m(hiburan)),
            limits = mapOf("c2" to 200_000L, "c1" to 1_000_000L), spent = emptyMap(),
        )
        assertEquals(listOf("c1", "c2"), o.lines.map { it.category.id })
    }

    @Test fun totalStatusDanBatasAmanPerHari() {
        val o = buildBudgetOverview(
            period, today, listOf(m(makan), m(transport)),
            limits = mapOf("c1" to 2_000_000L, "c2" to 1_000_000L),
            spent = mapOf("c1" to 1_700_000L, "c2" to 100_000L),
        )
        assertEquals(3_000_000L, o.totalLimit)
        assertEquals(1_800_000L, o.totalSpent)
        assertEquals(BudgetStatus.AMAN, o.status)
        assertEquals(BudgetStatus.WASPADA, o.lines[0].status)
        assertEquals(85, o.lines[0].percent)
        assertEquals(28, o.daysLeft)
        assertEquals(42_000L, o.safePerDay) // 1.200.000 ÷ 28 = 42.857
    }

    @Test fun pengeluaranKategoriTakBerbatasTidakMasukTotal() {
        val o = buildBudgetOverview(
            period, today, listOf(m(makan), m(hiburan)),
            limits = mapOf("c1" to 500_000L), spent = mapOf("c1" to 100_000L, "c3" to 900_000L),
        )
        assertEquals(100_000L, o.totalSpent)
    }

    @Test fun terlampaui_batasAmanNol() {
        val o = buildBudgetOverview(
            period, today, listOf(m(makan)), limits = mapOf("c1" to 100_000L), spent = mapOf("c1" to 150_000L),
        )
        assertEquals(BudgetStatus.TERLAMPAUI, o.status)
        assertEquals(150, o.lines.single().percent)
        assertEquals(0L, o.safePerDay)
    }

    @Test fun tanpaAnggaran_kosongDanAman() {
        val o = buildBudgetOverview(period, today, listOf(m(makan)), emptyMap(), emptyMap())
        assertEquals(emptyList<Any>(), o.lines)
        assertEquals(BudgetStatus.AMAN, o.status)
        assertEquals(0L, o.safePerDay)
    }

    @Test fun kategoriTerarsipBerbatas_tetapDihitung_danDitandai() {
        val o = buildBudgetOverview(
            period, today, listOf(m(makan, archived = true), m(transport)),
            limits = mapOf("c1" to 900_000L, "c2" to 300_000L),
            spent = mapOf("c1" to 500_000L, "c2" to 100_000L),
        )
        assertEquals(1_200_000L, o.totalLimit)
        assertEquals(600_000L, o.totalSpent)
        assertEquals(listOf(true, false), o.lines.map { it.isArchived })
    }

    @Test fun kategoriTerarsipTanpaBatas_tidakMasukBaris() {
        val o = buildBudgetOverview(period, today, listOf(m(makan, archived = true)), emptyMap(), mapOf("c1" to 50_000L))
        assertEquals(emptyList<Any>(), o.lines)
    }
}
