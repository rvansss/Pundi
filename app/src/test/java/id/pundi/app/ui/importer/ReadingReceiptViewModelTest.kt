package id.pundi.app.ui.importer

import id.pundi.app.data.repository.FakeMerchantRuleDao
import id.pundi.app.data.repository.MerchantRuleRepositoryImpl
import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.ImportStatus
import id.pundi.app.domain.repository.ImportSettings
import id.pundi.app.domain.usecase.AddTransaction
import id.pundi.app.domain.usecase.AutoSaveImport
import id.pundi.app.testing.FakeImportSettingsRepository
import id.pundi.app.testing.FakeTransactionRepository
import id.pundi.app.domain.usecase.SuggestCategory
import id.pundi.app.importer.PendingReceipt
import id.pundi.app.importer.PendingShare
import id.pundi.app.testing.FakeCategoryRepository
import id.pundi.app.testing.FakeImportQueueRepository
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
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
class ReadingReceiptViewModelTest {
    private val clock = Clock.fixed(Instant.parse("2026-12-09T05:00:00Z"), ZoneOffset.UTC)
    private val share = PendingShare()
    private val pending = PendingReceipt()
    private val queue = FakeImportQueueRepository()
    private val txRepo = FakeTransactionRepository()
    private var settings = ImportSettings()
    private val rules = MerchantRuleRepositoryImpl(FakeMerchantRuleDao(), clock)
    private val categories = FakeCategoryRepository(listOf(Category("c2", "Transportasi", "directions_car", "#F6EBD8")))

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = ReadingReceiptViewModel(share, pending, queue, SuggestCategory(rules, categories), AutoSaveImport(queue, AddTransaction(txRepo, clock)), FakeImportSettingsRepository(settings), clock)

    private suspend fun read(): ReadingReceiptState {
        share.offer("Merchant: Ojek Online\nTanggal: 19 Nov 2026 12:41\nTotal: Rp 25.000")
        return viewModel().state.first { it !is ReadingReceiptState.Membaca }
    }

    @Test
    fun buktiTerbaca_masukAntreanDenganSaranDariAturan() = runTest {
        rules.remember("ojek online", "c2")
        assertEquals(true, read() is ReadingReceiptState.Selesai)
        val item = queue.items.value.single()
        assertEquals("c2", item.suggestedCategoryId)
        assertEquals(item.id, pending.queueId)
        assertEquals("c2", pending.suggestedCategoryId)
    }

    @Test
    fun tanpaAturan_antreanTanpaSaran() = runTest {
        read()
        assertNull(queue.items.value.single().suggestedCategoryId)
        assertNull(pending.suggestedCategoryId)
    }

    @Test
    fun simpanOtomatisAktif_yakinDanBerSaran_langsungTersimpan() = runTest {
        settings = ImportSettings(autoSave = true)
        rules.remember("ojek online", "c2")
        val state = read()
        assertEquals(txRepo.saved.single().id, (state as ReadingReceiptState.TersimpanOtomatis).transactionId)
        assertEquals(ImportStatus.AUTO_SAVED, queue.items.value.single().status)
        assertNull(pending.receipt)
    }

    @Test
    fun simpanOtomatisMati_tetapKeKonfirmasi() = runTest {
        rules.remember("ojek online", "c2")
        assertEquals(true, read() is ReadingReceiptState.Selesai)
        assertEquals(0, txRepo.saved.size)
        assertEquals(ImportStatus.PENDING, queue.items.value.single().status)
    }
}
