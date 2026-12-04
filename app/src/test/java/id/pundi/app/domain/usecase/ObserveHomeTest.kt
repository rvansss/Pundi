package id.pundi.app.domain.usecase

import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.Greeting
import id.pundi.app.domain.model.HistoryItem
import id.pundi.app.domain.model.Transaction
import id.pundi.app.domain.model.TransactionType
import id.pundi.app.domain.repository.HistoryRepository
import id.pundi.app.domain.repository.PeriodSettingsRepository
import id.pundi.app.testing.FakeBudgetRepository
import id.pundi.app.testing.FakeCategoryRepository
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ObserveHomeTest {
    private val makan = Category("c1", "Makan", "restaurant", "#E6ECE4")
    private val clock = Clock.fixed(Instant.parse("2026-12-04T08:00:00Z"), ZoneOffset.UTC)
    private val budgets = FakeBudgetRepository()
    private val settings = object : PeriodSettingsRepository {
        override val startDay = flowOf(1)
        override suspend fun setStartDay(day: Int) = Unit
    }

    private fun item(id: String) = HistoryItem(
        Transaction(id, 1_000, TransactionType.EXPENSE, "c1", null, 1, 1, 1), makan,
    )

    private fun home(items: List<HistoryItem>) = ObserveHome(
        ObserveBudgetOverview(budgets, FakeCategoryRepository(listOf(makan)), settings, clock),
        object : HistoryRepository {
            override fun observeItems(): Flow<List<HistoryItem>> = flowOf(items)
            override fun observeItem(id: String): Flow<HistoryItem?> = flowOf(null)
        },
        clock,
    )

    @Test fun salamMenurutJam() {
        assertEquals(Greeting.MALAM, greetingFor(3))
        assertEquals(Greeting.PAGI, greetingFor(4))
        assertEquals(Greeting.PAGI, greetingFor(10))
        assertEquals(Greeting.SIANG, greetingFor(11))
        assertEquals(Greeting.SIANG, greetingFor(14))
        assertEquals(Greeting.SORE, greetingFor(15))
        assertEquals(Greeting.SORE, greetingFor(17))
        assertEquals(Greeting.MALAM, greetingFor(18))
        assertEquals(Greeting.MALAM, greetingFor(23))
    }

    @Test fun tanpaAnggaran_budgetNull_salamPagi() = runBlocking {
        val s = home(emptyList())().first()
        assertNull(s.budget)
        assertEquals(Greeting.PAGI, s.greeting)
    }

    @Test fun denganAnggaran_budgetTerisi() = runBlocking {
        budgets.setLimit("c1", "2026-12", 1_000_000)
        assertEquals(1_000_000L, home(emptyList())().first().budget?.totalLimit)
    }

    @Test fun transaksiTerakhir_dibatasiTiga_urutanDipertahankan() = runBlocking {
        val s = home(listOf(item("a"), item("b"), item("c"), item("d")))().first()
        assertEquals(listOf("a", "b", "c"), s.recent.map { it.transaction.id })
    }
}
