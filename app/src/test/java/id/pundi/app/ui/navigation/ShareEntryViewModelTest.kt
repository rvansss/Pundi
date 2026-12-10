package id.pundi.app.ui.navigation

import id.pundi.app.importer.PendingShare
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ShareEntryViewModelTest {
    @Test
    fun menandaiAdaBuktiSelamaTeksMenunggu() = runBlocking {
        val share = PendingShare()
        val vm = ShareEntryViewModel(share)
        assertEquals(false, vm.hasPendingShare.first())
        share.offer("Total: Rp 25.000")
        assertEquals(true, vm.hasPendingShare.first())
        share.consume()
        assertEquals(false, vm.hasPendingShare.first())
    }
}
