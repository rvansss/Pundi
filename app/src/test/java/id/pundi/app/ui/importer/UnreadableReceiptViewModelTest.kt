package id.pundi.app.ui.importer

import id.pundi.app.importer.MAX_SHARED_TEXT_LENGTH
import id.pundi.app.importer.PendingShare
import id.pundi.app.importer.ReceiptTextRecognizer
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UnreadableReceiptViewModelTest {
    private val share = PendingShare()
    private val recognizer = object : ReceiptTextRecognizer {
        override suspend fun recognize(uri: android.net.Uri): String? = null
    }
    private val vm = UnreadableReceiptViewModel(recognizer, share)

    @Test
    fun gambarTerbaca_teksDititipkan() = runBlocking {
        assertEquals(true, vm.handoff { "Total: Rp 25.000" })
        assertEquals("Total: Rp 25.000", share.text.value)
        assertEquals(false, vm.failed.value)
    }

    @Test
    fun teksTerlaluPanjang_dipotong() = runBlocking {
        vm.handoff { "x".repeat(MAX_SHARED_TEXT_LENGTH + 50) }
        assertEquals(MAX_SHARED_TEXT_LENGTH, share.text.value?.length)
    }

    @Test
    fun tidakTerbacaAtauError_menandaiGagalTanpaMenitipkan() = runBlocking {
        assertEquals(false, vm.handoff { null })
        assertEquals(true, vm.failed.value)
        assertEquals(false, vm.handoff { error("OCR rusak") })
        assertNull(share.text.value)
    }
}
