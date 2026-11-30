package id.pundi.app.ui.detail

import androidx.lifecycle.SavedStateHandle
import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.HistoryItem
import id.pundi.app.domain.model.Transaction
import id.pundi.app.domain.model.TransactionType
import id.pundi.app.domain.repository.HistoryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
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

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun menemukanTransaksi_laluNotFoundBilaDihapus() = runTest {
        val vm = DetailViewModel(repo, SavedStateHandle(mapOf(DetailViewModel.ID_ARG to "t1")))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        assertEquals(DetailUiState.Found(item), vm.uiState.value)

        current.value = null // soft delete
        assertTrue(vm.uiState.value is DetailUiState.NotFound)
    }

    @Test(expected = IllegalStateException::class)
    fun tanpaArgumenId_gagalJelas() {
        DetailViewModel(repo, SavedStateHandle())
    }
}
