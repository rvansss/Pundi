package id.pundi.app.domain.usecase

import id.pundi.app.domain.model.Transaction
import id.pundi.app.domain.model.TransactionType
import id.pundi.app.testing.FakeTransactionRepository
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeleteTransactionTest {
    private val tx = Transaction("t1", 25_000, TransactionType.EXPENSE, "c1", null, 1_000, 100, 100)
    private val repo = FakeTransactionRepository().apply { saved += tx }
    private val clock = Clock.fixed(Instant.ofEpochMilli(9_000L), ZoneOffset.UTC)
    private val delete = DeleteTransaction(repo, clock)
    private val restore = RestoreTransaction(repo, clock)

    @Test
    fun hapus_memindahkanKeSoftDelete_bukanMenghapusPermanen() = runBlocking {
        assertTrue(delete("t1"))
        assertTrue(repo.saved.isEmpty())
        assertEquals(9_000L, repo.trash.single().updatedAt)
    }

    @Test
    fun undo_mengembalikanTransaksi() = runBlocking {
        delete("t1")
        restore("t1")
        assertEquals("t1", repo.saved.single().id)
        assertTrue(repo.trash.isEmpty())
    }

    @Test
    fun hapusTransaksiYangTidakAda_false() = runBlocking {
        assertFalse(delete("tidak-ada"))
    }

    @Test
    fun hapusDuaKali_keduaGagal() = runBlocking {
        assertTrue(delete("t1"))
        assertFalse(delete("t1"))
    }
}
