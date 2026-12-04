package id.pundi.app.ui.quickadd

import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.ManagedCategory
import id.pundi.app.domain.repository.CategoryRepository
import id.pundi.app.testing.FakeTransactionRepository
import id.pundi.app.domain.usecase.AddTransaction
import id.pundi.app.ui.components.KeypadKey
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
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

private class FakeCategoryRepository(initial: List<Category>) : CategoryRepository {
    val categories = MutableStateFlow(initial)
    override fun observeActive(): Flow<List<Category>> = categories
    override fun observeAll(): Flow<List<ManagedCategory>> = TODO("tidak dipakai")
    override suspend fun reorder(idsInOrder: List<String>) = TODO("tidak dipakai")
    override suspend fun setArchived(id: String, archived: Boolean) = TODO("tidak dipakai")
    override suspend fun add(name: String, icon: String, colorHex: String): String = TODO("tidak dipakai")
}

@OptIn(ExperimentalCoroutinesApi::class)
class QuickAddViewModelTest {
    private val makan = Category("c1", "Makan & Minum", "restaurant", "#DDE8DC")
    private val transport = Category("c2", "Transportasi", "directions_car", "#F6EBD8")
    private val clock = Clock.fixed(Instant.ofEpochMilli(7_000L), ZoneOffset.UTC)

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    private val txRepo = FakeTransactionRepository()

    private fun viewModel(repo: FakeCategoryRepository = FakeCategoryRepository(listOf(makan, transport))) =
        QuickAddViewModel(repo, AddTransaction(txRepo, clock), clock)

    @Test
    fun keadaanAwal_nominalNolDanTidakBisaSimpan() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        val s = vm.uiState.value
        assertEquals(0L, s.amount)
        assertEquals(7_000L, s.occurredAt)
        assertEquals("", s.note)
        assertFalse(s.canSave)
    }

    @Test
    fun kategoriPertamaTerpilihOtomatis() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        assertEquals("c1", vm.uiState.value.selectedCategoryId)
    }

    @Test
    fun ketukanKeypadMengubahNominal_danBisaSimpanBilaTerisi() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        vm.onKey(KeypadKey.Digit(4))
        vm.onKey(KeypadKey.Digit(5))
        vm.onKey(KeypadKey.TripleZero)
        assertEquals(45_000L, vm.uiState.value.amount)
        assertTrue(vm.uiState.value.canSave)
    }

    @Test
    fun pilihKategori_tanggal_dan_catatan() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        vm.onCategorySelected("c2")
        vm.onDateChanged(9_000L)
        vm.onNoteChanged("bensin")
        val s = vm.uiState.value
        assertEquals("c2", s.selectedCategoryId)
        assertEquals(9_000L, s.occurredAt)
        assertEquals("bensin", s.note)
    }

    @Test
    fun kategoriTerpilihYangHilangKembaliKePertama() = runTest {
        val repo = FakeCategoryRepository(listOf(makan, transport))
        val vm = viewModel(repo)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        vm.onCategorySelected("c2")
        repo.categories.value = listOf(makan)
        assertEquals("c1", vm.uiState.value.selectedCategoryId)
    }

    @Test
    fun tanpaKategori_tidakBisaSimpan() = runTest {
        val vm = viewModel(FakeCategoryRepository(emptyList()))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        vm.onKey(KeypadKey.Digit(5))
        assertEquals(null, vm.uiState.value.selectedCategoryId)
        assertFalse(vm.uiState.value.canSave)
    }

    @Test
    fun simpan_menyimpanTransaksiDanMengirimEventSaved() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        vm.onKey(KeypadKey.Digit(4))
        vm.onKey(KeypadKey.Digit(5))
        vm.onKey(KeypadKey.TripleZero)
        vm.onCategorySelected("c2")
        vm.onNoteChanged("bensin")
        vm.onSave()
        assertEquals(QuickAddEvent.Saved, vm.events.first())
        val tx = txRepo.saved.single()
        assertEquals(45_000L, tx.amount)
        assertEquals("c2", tx.categoryId)
        assertEquals("bensin", tx.note)
        assertEquals(7_000L, tx.occurredAt)
    }

    @Test
    fun simpan_tanpaNominalTidakMenyimpan() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        vm.onSave()
        assertTrue(txRepo.saved.isEmpty())
    }

    @Test
    fun simpan_galatDatabaseMenjadiEventFailed_danBisaDicobaLagi() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        vm.onKey(KeypadKey.Digit(5))
        txRepo.failWith = IllegalStateException("disk penuh")
        vm.onSave()
        assertEquals(QuickAddEvent.Failed, vm.events.first())
        txRepo.failWith = null
        vm.onSave()
        assertEquals(QuickAddEvent.Saved, vm.events.first())
        assertEquals(1, txRepo.saved.size)
    }
}
