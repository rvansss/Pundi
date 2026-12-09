package id.pundi.app.ui.importer

import id.pundi.app.data.repository.FakeMerchantRuleDao
import id.pundi.app.data.repository.MerchantRuleRepositoryImpl
import id.pundi.app.domain.model.Category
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
    private val rules = MerchantRuleRepositoryImpl(FakeMerchantRuleDao(), clock)
    private val categories = FakeCategoryRepository(listOf(Category("c2", "Transportasi", "directions_car", "#F6EBD8")))

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = ReadingReceiptViewModel(share, pending, queue, SuggestCategory(rules, categories), clock)

    private suspend fun read(): ReadingReceiptState {
        share.offer("Merchant: Ojek Online\nTotal: Rp 25.000")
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
}
