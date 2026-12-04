package id.pundi.app.domain.usecase

import id.pundi.app.domain.model.Transaction
import id.pundi.app.domain.model.TransactionType
import id.pundi.app.testing.FakeTransactionRepository
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class UpdateTransactionTest {
    private val repo = FakeTransactionRepository().apply {
        saved += Transaction("t1", 32_500, TransactionType.EXPENSE, "c1", "Sabun", 1_000, 100, 100)
    }
    private val clock = Clock.fixed(Instant.ofEpochMilli(9_000L), ZoneOffset.UTC)
    private val update = UpdateTransaction(repo, clock)

    private fun run(id: String = "t1", amount: Long = 60_000, categoryId: String = "c2", note: String? = "  Bioskop ") =
        runBlocking { update(id, amount, categoryId, occurredAt = 2_000L, note = note) }

    @Test
    fun berhasil_mengubahFieldDanMempertahankanIdentitas() {
        val tx = (run() as UpdateTransactionResult.Success).transaction
        assertEquals(tx, repo.saved.single())
        assertEquals("t1", tx.id)
        assertEquals(TransactionType.EXPENSE, tx.type)
        assertEquals(100L, tx.createdAt)
        assertEquals(9_000L, tx.updatedAt)
        assertEquals(60_000L, tx.amount)
        assertEquals("c2", tx.categoryId)
        assertEquals(2_000L, tx.occurredAt)
        assertEquals("Bioskop", tx.note)
    }

    @Test
    fun catatanKosongMenjadiNull() {
        assertEquals(null, (run(note = "  ") as UpdateTransactionResult.Success).transaction.note)
    }

    @Test
    fun nominalTidakSahDitolakTanpaMengubah() {
        listOf(0L, -5L, 1_000_000_000L).forEach {
            assertEquals(UpdateTransactionResult.InvalidAmount, run(amount = it))
        }
        assertEquals(32_500L, repo.saved.single().amount)
    }

    @Test
    fun kategoriKosongDitolak() {
        assertEquals(UpdateTransactionResult.MissingCategory, run(categoryId = " "))
    }

    @Test
    fun transaksiTidakAda_notFound() {
        assertEquals(UpdateTransactionResult.NotFound, run(id = "tidak-ada"))
    }
}
