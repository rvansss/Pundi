package id.pundi.app.ui.importer

import androidx.lifecycle.SavedStateHandle
import id.pundi.app.domain.model.BudgetLine
import id.pundi.app.domain.model.BudgetStatus
import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.HistoryItem
import id.pundi.app.domain.model.ImportSource
import id.pundi.app.domain.model.ImportStatus
import id.pundi.app.domain.model.Transaction
import id.pundi.app.domain.model.TransactionType
import id.pundi.app.domain.repository.HistoryRepository
import id.pundi.app.domain.repository.PeriodSettingsRepository
import id.pundi.app.domain.usecase.ObserveBudgetOverview
import id.pundi.app.testing.FakeBudgetRepository
import id.pundi.app.testing.FakeCategoryRepository
import id.pundi.app.testing.FakeImportQueueRepository
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SavedReceiptViewModelTest {
    private val makan = Category("c1", "Makan & Minum", "restaurant", "#DDE8DC")
    private val transport = Category("c2", "Transportasi", "directions_car", "#F6EBD8")
    private val clock = Clock.fixed(Instant.parse("2026-12-04T08:00:00Z"), ZoneOffset.UTC)
    private val budgets = FakeBudgetRepository()
    private val settings = object : PeriodSettingsRepository {
        override val startDay = flowOf(1)
        override suspend fun setStartDay(day: Int) = Unit
    }

    private fun item(category: Category) = HistoryItem(
        Transaction("t1", 25_000, TransactionType.EXPENSE, category.id, "Warung Contoh", 1, 1, 1), category,
    )

    private val queue = FakeImportQueueRepository()

    private fun viewModel(current: HistoryItem?) = SavedReceiptViewModel(
        object : HistoryRepository {
            override fun observeItems(): Flow<List<HistoryItem>> = flowOf(emptyList())
            override fun observeItem(id: String): Flow<HistoryItem?> = flowOf(current)
        },
        ObserveBudgetOverview(budgets, FakeCategoryRepository(listOf(makan, transport)), settings, clock),
        queue,
        SavedStateHandle(mapOf(SavedReceiptViewModel.ID_ARG to "t1")),
    )

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun itemDanAnggaranKategoriYangCocok() = runTest {
        budgets.setLimit("c1", "2026-12", 900_000)
        budgets.setLimit("c2", "2026-12", 300_000)
        val tx = item(makan)
        val vm = viewModel(tx)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        val s = vm.uiState.value
        assertEquals(tx, s.item)
        assertEquals("c1", s.budget?.category?.id)
        assertEquals(900_000L, s.budget?.limit)
    }

    @Test
    fun kategoriTanpaAnggaran_budgetNull() = runTest {
        budgets.setLimit("c1", "2026-12", 900_000)
        val vm = viewModel(item(transport))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        assertEquals("c2", vm.uiState.value.item?.category?.id)
        assertNull(vm.uiState.value.budget)
    }

    @Test
    fun transaksiTidakAda_itemDanBudgetNull() = runTest {
        budgets.setLimit("c1", "2026-12", 900_000)
        val vm = viewModel(null)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        assertNull(vm.uiState.value.item)
        assertNull(vm.uiState.value.budget)
    }

    @Test
    fun buktiLainMenunggu_dihitungDariAntrean() = runTest {
        val vm = viewModel(item(makan))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        assertEquals(0, vm.uiState.value.pendingCount)
        queue.enqueue(25_000, "A", 1, ImportSource.UNKNOWN, null, 70)
        queue.enqueue(30_000, "B", 1, ImportSource.UNKNOWN, null, 70, status = ImportStatus.CONFIRMED)
        assertEquals(1, vm.uiState.value.pendingCount)
    }

    @Test(expected = IllegalStateException::class)
    fun tanpaArgumenId_gagalJelas() {
        SavedReceiptViewModel(
            object : HistoryRepository {
                override fun observeItems(): Flow<List<HistoryItem>> = flowOf(emptyList())
                override fun observeItem(id: String): Flow<HistoryItem?> = flowOf(null)
            },
            ObserveBudgetOverview(budgets, FakeCategoryRepository(emptyList()), settings, clock),
            queue,
            SavedStateHandle(),
        )
    }

    private fun line(limit: Long, spent: Long) = BudgetLine(makan, limit, spent, 0, BudgetStatus.AMAN)

    @Test fun sisaNormal() = assertEquals(BudgetLeft(315_000, 35), budgetLeft(line(900_000, 585_000)))

    @Test fun terlampaui_sisaDanPersenNol() = assertEquals(BudgetLeft(0, 0), budgetLeft(line(100_000, 125_000)))

    @Test fun persenSisaDibulatkanKeBawah() = assertEquals(BudgetLeft(200_000, 66), budgetLeft(line(300_000, 100_000)))

    @Test fun batasNol_persenNol() = assertEquals(BudgetLeft(0, 0), budgetLeft(line(0, 0)))
}
