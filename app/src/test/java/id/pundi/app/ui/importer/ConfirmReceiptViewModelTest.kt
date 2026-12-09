package id.pundi.app.ui.importer

import id.pundi.app.domain.model.Category
import id.pundi.app.data.repository.FakeMerchantRuleDao
import id.pundi.app.data.repository.MerchantRuleRepositoryImpl
import id.pundi.app.domain.model.ImportSource
import id.pundi.app.domain.repository.ImportSettings
import id.pundi.app.domain.model.ImportStatus
import id.pundi.app.domain.model.TransactionSource
import id.pundi.app.domain.usecase.AddTransaction
import id.pundi.app.domain.usecase.ApproveImport
import id.pundi.app.domain.usecase.DismissImport
import id.pundi.app.importer.ParsedReceipt
import id.pundi.app.importer.PendingReceipt
import id.pundi.app.testing.FakeCategoryRepository
import id.pundi.app.testing.FakeImportQueueRepository
import id.pundi.app.testing.FakeImportSettingsRepository
import id.pundi.app.testing.FakeTransactionRepository
import java.time.Clock
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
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
class ConfirmReceiptViewModelTest {
    private val makan = Category("c1", "Makan & Minum", "restaurant", "#DDE8DC")
    private val transport = Category("c2", "Transportasi", "directions_car", "#F6EBD8")
    private val clock = Clock.fixed(Instant.parse("2026-11-19T05:00:00Z"), ZoneOffset.UTC)
    private val txRepo = FakeTransactionRepository()
    private val pending = PendingReceipt()
    private val queue = FakeImportQueueRepository()
    private var settings = ImportSettings()
    private val rules = MerchantRuleRepositoryImpl(FakeMerchantRuleDao(), clock)

    /** Meniru Membaca Bukti: bukti masuk antrean PENDING lalu dititipkan ke [pending]. */
    private suspend fun offer(r: ParsedReceipt) {
        val millis = (r.occurredAt ?: LocalDateTime.now(clock)).atZone(clock.zone).toInstant().toEpochMilli()
        pending.offer(r, queue.enqueue(r.amount, r.merchant, millis, ImportSource.UNKNOWN, null, r.confidence))
    }

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() =
        AddTransaction(txRepo, clock).let { add ->
            ConfirmReceiptViewModel(FakeCategoryRepository(listOf(makan, transport)), ApproveImport(queue, add), DismissImport(queue), rules, FakeImportSettingsRepository(settings), pending, clock)
        }

    @Test
    fun keadaanAwal_catatanMerchantDanKategoriPertama() = runTest {
        offer(ParsedReceipt(45_000, "Warung Bu Sri", null, 70))
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        val s = vm.uiState.value
        assertEquals("Warung Bu Sri", s.note)
        assertEquals(makan, s.selectedCategory)
        assertEquals(LocalDateTime.of(2026, 11, 19, 5, 0), s.occurredAt)
    }

    @Test
    fun simpan_denganIngat_menyimpanAturanMerchant() = runTest {
        offer(ParsedReceipt(45_000, "Warung Bu Sri", null, 70))
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        assertEquals(true, vm.uiState.value.remember)
        vm.onCategorySelected("c2")
        vm.onSave()
        vm.events.first()
        assertEquals("c2", rules.categoryFor("warung bu sri"))
    }

    @Test
    fun simpan_tanpaIngat_tidakMenyimpanAturan() = runTest {
        offer(ParsedReceipt(45_000, "Warung Bu Sri", null, 70))
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        vm.onRememberChange(false)
        vm.onSave()
        vm.events.first()
        assertNull(rules.categoryFor("Warung Bu Sri"))
    }

    @Test
    fun bawaanIngat_mengikutiPengaturanImpor() = runTest {
        settings = ImportSettings(rememberMerchant = false)
        offer(ParsedReceipt(45_000, "Warung Bu Sri", null, 70))
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        assertEquals(false, vm.uiState.value.remember)
    }

    @Test
    fun tanpaMerchant_tidakBisaIngat() = runTest {
        offer(ParsedReceipt(45_000, null, null, 70))
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        assertEquals(false, vm.uiState.value.canRemember)
    }

    @Test
    fun saranAturanMerchant_dipilihLebihDulu() = runTest {
        pending.offer(ParsedReceipt(45_000, "Ojek online", null, 70), queue.enqueue(45_000, "Ojek online", 1, ImportSource.UNKNOWN, "c2", 70), "c2")
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        assertEquals(transport, vm.uiState.value.selectedCategory)
    }

    @Test
    fun simpan_menyimpanTransaksiDanMengosongkanPending() = runTest {
        val at = LocalDateTime.of(2026, 11, 19, 12, 41)
        offer(ParsedReceipt(45_000, "Warung Bu Sri", at, 92))
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        vm.onCategorySelected("c2")
        vm.onNoteChange("Makan siang")
        vm.onSave()
        val event = vm.events.first()
        val tx = txRepo.saved.single()
        assertEquals(ConfirmReceiptEvent.Saved(tx.id), event)
        assertEquals(45_000L, tx.amount)
        assertEquals("c2", tx.categoryId)
        assertEquals("Makan siang", tx.note)
        assertEquals(TransactionSource.SHARE, tx.source)
        assertEquals(at.toInstant(ZoneOffset.UTC).toEpochMilli(), tx.occurredAt)
        assertNull(pending.receipt)
        assertEquals(ImportStatus.CONFIRMED, queue.items.value.single().status)
        assertEquals(tx.id, queue.items.value.single().transactionId)
    }

    @Test
    fun simpanGagal_mengirimFailedDanPendingTetap() = runTest {
        offer(ParsedReceipt(45_000, null, null, 50))
        txRepo.failWith = IllegalStateException("x")
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        vm.onSave()
        assertEquals(ConfirmReceiptEvent.Failed, vm.events.first())
        assertEquals(45_000L, pending.receipt?.amount)
        assertEquals(ImportStatus.PENDING, queue.items.value.single().status)
    }

    @Test
    fun abaikan_menutupTanpaMenyimpan() = runTest {
        offer(ParsedReceipt(45_000, "X", null, 80))
        val vm = viewModel()
        vm.onIgnore()
        assertEquals(ConfirmReceiptEvent.Closed, vm.events.first())
        assertEquals(0, txRepo.saved.size)
        assertNull(pending.receipt)
        assertEquals(ImportStatus.DISMISSED, queue.items.value.single().status)
    }

    @Test
    fun tanpaBuktiMenunggu_langsungClosed() = runTest {
        assertEquals(ConfirmReceiptEvent.Closed, viewModel().events.first())
    }
}
