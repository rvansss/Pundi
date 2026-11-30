package id.pundi.app.ui.edit

import androidx.lifecycle.SavedStateHandle
import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.HistoryItem
import id.pundi.app.domain.model.Transaction
import id.pundi.app.domain.model.TransactionType
import id.pundi.app.domain.repository.CategoryRepository
import id.pundi.app.domain.repository.HistoryRepository
import id.pundi.app.domain.usecase.UpdateTransaction
import id.pundi.app.testing.FakeTransactionRepository
import id.pundi.app.ui.components.KeypadKey
import id.pundi.app.ui.detail.DetailViewModel
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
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
class EditTransactionViewModelTest {
    private val belanja = Category("c1", "Belanja", "shopping_bag", "#F6EBD8")
    private val hiburan = Category("c2", "Hiburan", "music_note", "#E6ECE4")
    private val tx = Transaction("t1", 32_500, TransactionType.EXPENSE, "c1", "Sabun & camilan", 1_000, 100, 100)
    private val clock = Clock.fixed(Instant.ofEpochMilli(9_000L), ZoneOffset.UTC)

    private val txRepo = FakeTransactionRepository().apply { saved += tx }

    private fun historyOf(item: HistoryItem?) = object : HistoryRepository {
        override fun observeItems(): Flow<List<HistoryItem>> = flowOf(emptyList())
        override fun observeItem(id: String): Flow<HistoryItem?> = flowOf(item)
    }

    private fun categoriesOf(vararg list: Category) = object : CategoryRepository {
        override fun observeActive(): Flow<List<Category>> = flowOf(list.toList())
    }

    private fun viewModel(
        item: HistoryItem? = HistoryItem(tx, belanja),
        active: List<Category> = listOf(belanja, hiburan),
    ) = EditTransactionViewModel(
        historyOf(item),
        categoriesOf(*active.toTypedArray()),
        UpdateTransaction(txRepo, clock),
        SavedStateHandle(mapOf(DetailViewModel.ID_ARG to "t1")),
    )

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun memuatNilaiAwalDariTransaksi() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        val s = vm.uiState.value
        assertTrue(s.loaded)
        assertEquals(32_500L, s.amount)
        assertEquals("c1", s.selectedCategoryId)
        assertEquals(1_000L, s.occurredAt)
        assertEquals("Sabun & camilan", s.note)
        assertTrue(s.canSave)
    }

    @Test
    fun kategoriDiarsipkanTetapMuncul() = runTest {
        val vm = viewModel(active = listOf(hiburan)) // belanja sudah diarsipkan
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        assertEquals(listOf("c2", "c1"), vm.uiState.value.categories.map { it.id })
    }

    @Test
    fun transaksiTidakAda_notFound() = runTest {
        val vm = viewModel(item = null)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        assertTrue(vm.uiState.value.notFound)
        assertFalse(vm.uiState.value.canSave)
    }

    @Test
    fun simpanPerubahan_menyimpanDanMengirimSaved() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        vm.onKey(KeypadKey.Backspace)       // 3.250
        vm.onKey(KeypadKey.TripleZero)      // 3.250.000
        vm.onCategorySelected("c2")
        vm.onNoteChanged("Bioskop")
        vm.onDateChanged(5_000L)
        vm.onSave()
        assertEquals(EditEvent.Saved, vm.events.first())
        val saved = txRepo.saved.single()
        assertEquals(3_250_000L, saved.amount)
        assertEquals("c2", saved.categoryId)
        assertEquals("Bioskop", saved.note)
        assertEquals(5_000L, saved.occurredAt)
        assertEquals(100L, saved.createdAt)
    }

    @Test
    fun nominalDikosongkan_tidakBisaSimpan() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        repeat(5) { vm.onKey(KeypadKey.Backspace) }
        assertEquals(0L, vm.uiState.value.amount)
        assertFalse(vm.uiState.value.canSave)
        vm.onSave()
        assertEquals(32_500L, txRepo.saved.single().amount)
    }

    @Test
    fun galatDatabase_failed() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        txRepo.failWith = IllegalStateException("disk penuh")
        vm.onSave()
        assertEquals(EditEvent.Failed, vm.events.first())
    }
}
