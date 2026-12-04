package id.pundi.app.domain.usecase

import id.pundi.app.testing.FakeBudgetRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetLimitUseCasesTest {
    private val repo = FakeBudgetRepository()
    private val set = SetBudgetLimit(repo)
    private val copy = CopyPreviousPeriodBudgets(repo)

    @Test fun simpanBatas() = runBlocking {
        assertEquals(SetBudgetLimitResult.Saved, set("c1", "2026-12", 500_000))
        assertEquals(mapOf("c1" to 500_000L), repo.getLimits("2026-12"))
    }

    @Test fun nolMenghapusBatas() = runBlocking {
        set("c1", "2026-12", 500_000)
        assertEquals(SetBudgetLimitResult.Removed, set("c1", "2026-12", 0))
        assertEquals(emptyMap<String, Long>(), repo.getLimits("2026-12"))
    }

    @Test fun negatifDanTerlaluBesarDitolak() = runBlocking {
        assertEquals(SetBudgetLimitResult.InvalidAmount, set("c1", "2026-12", -1))
        assertEquals(SetBudgetLimitResult.InvalidAmount, set("c1", "2026-12", 1_000_000_000L))
        assertEquals(SetBudgetLimitResult.MissingCategory, set(" ", "2026-12", 1_000))
        assertEquals(emptyMap<String, Long>(), repo.getLimits("2026-12"))
    }

    @Test fun salinBulanLalu_tidakMenimpasYangSudahAda() = runBlocking {
        repo.setLimit("c1", "2026-11", 900_000)
        repo.setLimit("c2", "2026-11", 300_000)
        repo.setLimit("c1", "2026-12", 1_000_000)
        assertEquals(1, copy("2026-12"))
        assertEquals(mapOf("c1" to 1_000_000L, "c2" to 300_000L), repo.getLimits("2026-12"))
    }

    @Test fun salinBulanLalu_lintasTahun() = runBlocking {
        repo.setLimit("c1", "2026-12", 700_000)
        assertEquals(1, copy("2027-01"))
        assertEquals(mapOf("c1" to 700_000L), repo.getLimits("2027-01"))
    }

    @Test fun salinBulanLalu_kosongMengembalikanNol() = runBlocking {
        assertEquals(0, copy("2026-12"))
    }
}
