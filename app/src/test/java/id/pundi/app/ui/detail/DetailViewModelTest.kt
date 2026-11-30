package id.pundi.app.ui.detail

import androidx.lifecycle.SavedStateHandle
import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.HistoryItem
import id.pundi.app.domain.model.Transaction
import id.pundi.app.domain.model.TransactionType
import id.pundi.app.domain.repository.HistoryRepository
import id.pundi.app.domain.usecase.DeleteTransaction
import id.pundi.app.testing.FakeTransactionRepository
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {
    private val cat = Category("c1", "Belanja", "shopping_bag", "#F6EBD8")
    private val item = HistoryItem(Transaction("t1", 32_500, TransactionType.EXPENSE, "c1", "Sabun", 1_000, 1_000, 1_000), cat)
    private val current = MutableStateFlow<HistoryItem?>(item)

    private val repo = object : HistoryRepository {
        override fun observeItems(): Flow<List<HistoryItem>> = flowOf(emptyList())
        override fun observeItem(id: String): Flow<HistoryItem?> = current
    }

    private val txRepo = FakeTransactionRepository().apply { saved += item.transaction }
    private val clock = Clock.fixed(Instant.ofEpochMilli(9_000L), ZoneOffset.UTC)

    private fun viewModel(id: String = "t1") =
        DetailViewModel(repo, DeleteTransaction(txRepo, clock), SavedStateHandle(mapOf(DetailViewModel.ID_ARG to id)))

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun menemukanTransaksi_laluNotFoundBilaDihapus() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        assertEquals(DetailUiState.Found(item), vm.uiState.value)

        current.value = null // soft delete
        assertTrue(vm.uiState.value is DetailUiState.NotFound)
    }

    @Test(expected = IllegalStateException::class)
    fun tanpaArgumenId_gagalJelas() {
        DetailViewModel(repo, DeleteTransaction(txRepo, clock), SavedStateHandle())
    }

    @Test
    fun hapus_softDeleteDanEventDeleted() = runTest {
        val vm = viewModel()
        vm.onDelete()
        assertEquals(DetailEvent.Deleted("t1"), vm.events.first())
        assertTrue(txRepo.saved.isEmpty())
        assertEquals("t1", txRepo.trash.single().id) // baris tetap ada, bisa di-undo
    }

    @Test
    fun hapusTransaksiYangTidakAda_deleteFailed() = runTest {
        val vm = viewModel(id = "tidak-ada")
        vm.onDelete()
        assertEquals(DetailEvent.DeleteFailed, vm.events.first())
    }

    @Test
    fun hapus_galatDatabaseMenjadiDeleteFailed() = runTest {
        val vm = viewModel()
        txRepo.failWith = IllegalStateException("disk penuh")
        vm.onDelete()
        assertEquals(DetailEvent.DeleteFailed, vm.events.first())
    }
}
