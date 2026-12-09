package id.pundi.app.domain.usecase

import id.pundi.app.domain.model.ImportSource
import id.pundi.app.domain.model.ImportStatus
import id.pundi.app.domain.model.Transaction
import id.pundi.app.domain.model.TransactionSource
import id.pundi.app.domain.model.TransactionType
import id.pundi.app.testing.FakeImportQueueRepository
import id.pundi.app.testing.FakeTransactionRepository
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ImportQueueActionsTest {
    private val clock = Clock.fixed(Instant.ofEpochMilli(9_000L), ZoneOffset.UTC)
    private val queue = FakeImportQueueRepository()
    private val txRepo = FakeTransactionRepository()
    private val approve = ApproveImport(queue, AddTransaction(txRepo, clock))
    private val dismiss = DismissImport(queue)
    private val undo = UndoAutoSavedImport(queue, DeleteTransaction(txRepo, clock))
    private val approveConfident = ApproveConfidentImports(queue, approve)
    private val autoSave = AutoSaveImport(queue, AddTransaction(txRepo, clock))

    private fun enqueue(
        amount: Long = 25_000L,
        merchant: String? = "Kopi Kenangan",
        category: String? = "c1",
        confidence: Int = 95,
        status: ImportStatus = ImportStatus.PENDING,
        transactionId: String? = null,
    ) = runBlocking {
        queue.enqueue(amount, merchant, 500L, ImportSource.EWALLET, category, confidence, status, transactionId)
    }

    private fun status(id: String) = runBlocking { queue.get(id)!!.status }

    @Test fun setujui_membuatTransaksiShareDanConfirmed() = runBlocking {
        val id = enqueue()
        val txId = approve(id, "c2", "makan siang")
        val tx = txRepo.saved.single()
        assertEquals(txId, tx.id)
        assertEquals(25_000L, tx.amount)
        assertEquals("c2", tx.categoryId)
        assertEquals(500L, tx.occurredAt)
        assertEquals("makan siang", tx.note)
        assertEquals(TransactionSource.SHARE, tx.source)
        assertEquals(ImportStatus.CONFIRMED, status(id))
        assertEquals(txId, queue.get(id)!!.transactionId)
    }

    @Test fun setujui_bukanPendingAtauTidakAda_gagalTanpaEfek() = runBlocking {
        val id = enqueue(status = ImportStatus.DISMISSED)
        assertNull(approve(id, "c1", null))
        assertNull(approve("tidak-ada", "c1", null))
        assertTrue(txRepo.saved.isEmpty())
        assertEquals(ImportStatus.DISMISSED, status(id))
    }

    @Test fun setujui_nominalTidakValid_tetapPending() = runBlocking {
        val id = enqueue(amount = 0L)
        assertNull(approve(id, "c1", null))
        assertNull(approve(enqueue(), " ", null))
        assertTrue(txRepo.saved.isEmpty())
        assertEquals(ImportStatus.PENDING, status(id))
    }

    @Test fun abaikan_pendingJadiDismissed() = runBlocking {
        val id = enqueue()
        assertTrue(dismiss(id))
        assertEquals(ImportStatus.DISMISSED, status(id))
        assertFalse(dismiss(id))
        assertFalse(dismiss("tidak-ada"))
    }

    @Test fun undoAutoSaved_softDeleteDanKembaliPending() = runBlocking {
        txRepo.saved += Transaction("t1", 25_000, TransactionType.EXPENSE, "c1", null, 500, 1, 1, TransactionSource.SHARE)
        val id = enqueue(status = ImportStatus.AUTO_SAVED, transactionId = "t1")
        assertTrue(undo(id))
        assertTrue(txRepo.saved.isEmpty())
        assertEquals("t1", txRepo.trash.single().id)
        assertEquals(ImportStatus.PENDING, status(id))
        assertNull(queue.get(id)!!.transactionId)
    }

    @Test fun undo_bukanAutoSaved_gagalTanpaEfek() = runBlocking {
        txRepo.saved += Transaction("t1", 25_000, TransactionType.EXPENSE, "c1", null, 500, 1, 1)
        val confirmed = enqueue(status = ImportStatus.CONFIRMED, transactionId = "t1")
        assertFalse(undo(confirmed))
        assertFalse(undo(enqueue(status = ImportStatus.AUTO_SAVED, transactionId = null)))
        assertFalse(undo("tidak-ada"))
        assertEquals(1, txRepo.saved.size)
        assertEquals(ImportStatus.CONFIRMED, status(confirmed))
    }

    @Test fun setujuiYakin_hanyaAmbangDanBerkategori() = runBlocking {
        val tepat = enqueue(confidence = ApproveConfidentImports.CONFIDENT_THRESHOLD)
        val rendah = enqueue(confidence = 89)
        val tanpaKategori = enqueue(category = null, confidence = 99)
        val sudahAbaikan = enqueue(status = ImportStatus.DISMISSED)
        assertEquals(1, approveConfident())
        assertEquals(ImportStatus.CONFIRMED, status(tepat))
        assertEquals("Kopi Kenangan", txRepo.saved.single().note)
        assertEquals(ImportStatus.PENDING, status(rendah))
        assertEquals(ImportStatus.PENDING, status(tanpaKategori))
        assertEquals(ImportStatus.DISMISSED, status(sudahAbaikan))
        assertEquals(0, approveConfident())
    }

    @Test fun simpanOtomatis_yakinDanBerSaran_jadiAutoSavedDenganTransaksiShare() = runBlocking {
        val id = enqueue(confidence = 90)
        val txId = autoSave(id)
        assertEquals(txId, txRepo.saved.single().id)
        assertEquals(TransactionSource.SHARE, txRepo.saved.single().source)
        assertEquals(ImportStatus.AUTO_SAVED, status(id))
        assertEquals(txId, runBlocking { queue.get(id)!!.transactionId })
    }

    @Test fun simpanOtomatis_kurangYakinAtauTanpaSaran_tidakMenyimpan() = runBlocking {
        assertNull(autoSave(enqueue(confidence = 89)))
        assertNull(autoSave(enqueue(category = null)))
        assertEquals(0, txRepo.saved.size)
    }

    @Test fun setujuiBersamaan_hanyaSatuTransaksi() = runBlocking {
        val id = enqueue()
        val results = (1..5).map { async { approve(id, "c1", null) } }.map { it.await() }
        assertEquals(1, results.count { it != null })
        assertEquals(1, txRepo.saved.size)
    }

    @Test fun transaksiGagal_itemKembaliKePending() = runBlocking {
        val id = enqueue(amount = 0)
        assertNull(approve(id, "c1", null))
        assertEquals(ImportStatus.PENDING, status(id))
        txRepo.failWith = IllegalStateException("x")
        val ok = enqueue()
        try { approve(ok, "c1", null) } catch (_: IllegalStateException) {}
        assertEquals(ImportStatus.PENDING, status(ok))
    }
}
