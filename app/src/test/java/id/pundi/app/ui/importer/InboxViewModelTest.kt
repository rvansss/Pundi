package id.pundi.app.ui.importer

import id.pundi.app.data.repository.FakeMerchantRuleDao
import id.pundi.app.data.repository.MerchantRuleRepositoryImpl
import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.ImportSource
import id.pundi.app.domain.model.ImportStatus
import id.pundi.app.domain.usecase.AddTransaction
import id.pundi.app.domain.usecase.ApproveConfidentImports
import id.pundi.app.domain.usecase.ApproveImport
import id.pundi.app.domain.usecase.DeleteTransaction
import id.pundi.app.domain.usecase.DismissImport
import id.pundi.app.domain.usecase.UndoAutoSavedImport
import id.pundi.app.testing.FakeCategoryRepository
import id.pundi.app.testing.FakeImportQueueRepository
import id.pundi.app.testing.FakeTransactionRepository
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class InboxViewModelTest {
    private val makan = Category("c1", "Makan & Minum", "restaurant", "#DDE8DC")
    private val transport = Category("c2", "Transportasi", "directions_car", "#F6EBD8")
    private val clock = Clock.fixed(Instant.parse("2026-12-09T05:00:00Z"), ZoneOffset.UTC)
    private val queue = FakeImportQueueRepository()
    private val txRepo = FakeTransactionRepository()
    private val rules = MerchantRuleRepositoryImpl(FakeMerchantRuleDao(), clock)

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel(): InboxViewModel {
        val approve = ApproveImport(queue, AddTransaction(txRepo, clock))
        val vm = InboxViewModel(
            queue, FakeCategoryRepository(listOf(makan, transport)), approve, DismissImport(queue),
            ApproveConfidentImports(queue, approve), rules, UndoAutoSavedImport(queue, DeleteTransaction(txRepo, clock)), clock,
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        return vm
    }

    private suspend fun add(amount: Long, confidence: Int, category: String?) =
        queue.enqueue(amount, "Warung", 1L, ImportSource.EWALLET, category, confidence)

    @Test
    fun baris_menyertakanSaranKategoriDanHitunganYakin() = runTest {
        add(25_000, 92, "c2")
        add(150_000, 60, null)
        val s = viewModel().uiState.value
        assertEquals(2, s.pendingCount)
        assertEquals(1, s.confidentCount)
        assertEquals(transport, s.rows.first { it.item.amount == 25_000L }.category)
        assertFalse(s.rows.first { it.item.amount == 150_000L }.canApprove)
    }

    @Test
    fun tanpaSaran_baruBisaDisetujuiSetelahMemilihKategori() = runTest {
        val id = add(150_000, 60, null)
        val vm = viewModel()
        vm.onApprove(id)
        assertEquals(0, txRepo.saved.size)
        vm.onCategoryChosen(id, "c1")
        assertTrue(vm.uiState.value.rows.single().canApprove)
        vm.onApprove(id)
        assertEquals("c1", txRepo.saved.single().categoryId)
        assertEquals(ImportStatus.CONFIRMED, queue.items.value.single().status)
        assertEquals(0, vm.uiState.value.pendingCount)
    }

    @Test
    fun abaikan_menghapusDariDaftar() = runTest {
        val id = add(25_000, 92, "c2")
        val vm = viewModel()
        vm.onDismiss(id)
        assertEquals(ImportStatus.DISMISSED, queue.items.value.single().status)
        assertEquals(0, vm.uiState.value.pendingCount)
    }

    @Test
    fun setujuiYangYakin_hanyaMenyetujuiAmbangDanSaran() = runTest {
        add(25_000, 92, "c2")
        add(30_000, 89, "c1")
        add(40_000, 95, null)
        val vm = viewModel()
        vm.onApproveConfident()
        assertEquals(listOf(25_000L), txRepo.saved.map { it.amount })
        assertEquals(2, vm.uiState.value.pendingCount)
    }

    @Test
    fun pilihanManual_diingatTapiSaranTidak() = runTest {
        val manual = add(150_000, 60, null)
        val suggested = queue.enqueue(25_000, "Ojek", 1L, ImportSource.EWALLET, "c2", 92)
        val vm = viewModel()
        vm.onCategoryChosen(manual, "c1")
        vm.onApprove(manual)
        vm.onApprove(suggested)
        assertEquals("c1", rules.categoryFor("Warung"))
        assertNull(rules.categoryFor("Ojek"))
    }

    private suspend fun addAutoSaved(updatedAt: Long): String {
        val id = queue.enqueue(32_500, "Minimarket", 1L, ImportSource.EWALLET, "c2", 96, ImportStatus.AUTO_SAVED, "t1")
        queue.items.value = queue.items.value.map { if (it.id == id) it.copy(updatedAt = updatedAt) else it }
        return id
    }

    @Test
    fun tersimpanOtomatis_tampilHanyaDalamTigaHariTerakhir() = runTest {
        addAutoSaved(clock.millis() - 1_000)
        addAutoSaved(clock.millis() - 4 * 24 * 60 * 60 * 1000L)
        val s = viewModel().uiState.value
        assertEquals(1, s.autoSaved.size)
        assertEquals(transport, s.autoSaved.single().category)
        assertEquals(0, s.pendingCount)
    }

    @Test
    fun urungkan_mengembalikanKePendingDanMenghapusTransaksi() = runTest {
        val id = addAutoSaved(clock.millis())
        val vm = viewModel()
        vm.onUndo(id)
        assertEquals(ImportStatus.PENDING, queue.items.value.single().status)
        assertEquals(0, vm.uiState.value.autoSaved.size)
        assertEquals(1, vm.uiState.value.pendingCount)
    }
}
