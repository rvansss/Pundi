package id.pundi.app.ui.history

import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.HistoryItem
import id.pundi.app.domain.model.Transaction
import id.pundi.app.domain.model.TransactionType
import id.pundi.app.domain.repository.HistoryRepository
import id.pundi.app.domain.usecase.ObserveHistory
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {
    private val zone = ZoneId.of("Asia/Jakarta")
    private val now = LocalDate.of(2026, 11, 19).atTime(20, 0).atZone(zone).toInstant()
    private val clock = Clock.fixed(now, zone)
    private val makan = Category("c1", "Makan & Minum", "restaurant", "#000000")
    private val transport = Category("c2", "Transportasi", "directions_car", "#000000")

    private fun item(id: String, cat: Category, note: String?, amount: Long) =
        HistoryItem(Transaction(id, amount, TransactionType.EXPENSE, cat.id, note, now.toEpochMilli(), 0, 0), cat)

    private val repo = object : HistoryRepository {
        override fun observeItems(): Flow<List<HistoryItem>> = flowOf(
            listOf(item("a", makan, "Warung Bu Sri", 45_000), item("b", transport, "Ojek online", 25_000)),
        )
    }

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun pencarianMenyaringDaftarDanRingkasan() = runTest {
        val vm = HistoryViewModel(ObserveHistory(repo, clock), clock)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        assertEquals(2, vm.uiState.value.summary.count)
        assertFalse(vm.uiState.value.hasActiveFilter)

        vm.onQueryChange("ojek")
        val s = vm.uiState.value
        assertEquals(1, s.summary.count)
        assertEquals(25_000L, s.summary.expenseTotal)
        assertEquals(listOf("b"), s.groups.flatMap { it.items }.map { it.transaction.id })
        assertTrue(s.hasActiveFilter)
    }

    @Test
    fun filterKategori_danPilihanKategoriTetapLengkap() = runTest {
        val vm = HistoryViewModel(ObserveHistory(repo, clock), clock)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        vm.onCategorySelected("c1")
        val s = vm.uiState.value
        assertEquals(listOf("a"), s.groups.flatMap { it.items }.map { it.transaction.id })
        assertEquals(listOf("Makan & Minum", "Transportasi"), s.categoryOptions.map { it.name })

        vm.onCategorySelected(null)
        assertEquals(2, vm.uiState.value.summary.count)
    }

    @Test
    fun tanpaHasil_grupKosongTapiFilterAktif() = runTest {
        val vm = HistoryViewModel(ObserveHistory(repo, clock), clock)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        vm.onQueryChange("tidak ada")
        assertTrue(vm.uiState.value.groups.isEmpty())
        assertTrue(vm.uiState.value.hasActiveFilter)
    }
}
