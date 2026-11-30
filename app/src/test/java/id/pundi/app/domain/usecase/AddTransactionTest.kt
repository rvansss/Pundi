package id.pundi.app.domain.usecase

import id.pundi.app.domain.model.Transaction
import id.pundi.app.domain.model.TransactionType
import id.pundi.app.domain.repository.TransactionRepository
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeTransactionRepository : TransactionRepository {
    val saved = mutableListOf<Transaction>()
    override suspend fun add(transaction: Transaction) {
        saved += transaction
    }
}

class AddTransactionTest {
    private val repo = FakeTransactionRepository()
    private val clock = Clock.fixed(Instant.ofEpochMilli(5_000L), ZoneOffset.UTC)
    private val addTransaction = AddTransaction(repo, clock)

    private fun add(amount: Long = 45_000, categoryId: String = "c1", note: String? = null) =
        runBlocking { addTransaction(amount, categoryId, occurredAt = 1_000L, note = note) }

    @Test
    fun berhasil_menyimpanPengeluaranDenganCapWaktu() {
        val result = add(note = "  bakso  ")
        val saved = (result as AddTransactionResult.Success).transaction
        assertEquals(listOf(saved), repo.saved)
        assertEquals(45_000L, saved.amount)
        assertEquals(TransactionType.EXPENSE, saved.type)
        assertEquals("c1", saved.categoryId)
        assertEquals("bakso", saved.note)
        assertEquals(1_000L, saved.occurredAt)
        assertEquals(5_000L, saved.createdAt)
        assertEquals(5_000L, saved.updatedAt)
    }

    @Test
    fun catatanKosongMenjadiNull() {
        assertNull(((add(note = "   ")) as AddTransactionResult.Success).transaction.note)
    }

    @Test
    fun nominalDiLuarBatasDitolakTanpaMenyimpan() {
        listOf(0L, -1L, 1_000_000_000L).forEach {
            assertEquals(AddTransactionResult.InvalidAmount, add(amount = it))
        }
        assertTrue(repo.saved.isEmpty())
    }

    @Test
    fun batasNominalDiterima() {
        assertTrue(add(amount = 1) is AddTransactionResult.Success)
        assertTrue(add(amount = 999_999_999) is AddTransactionResult.Success)
    }

    @Test
    fun kategoriKosongDitolak() {
        assertEquals(AddTransactionResult.MissingCategory, add(categoryId = " "))
        assertTrue(repo.saved.isEmpty())
    }

    @Test
    fun idSetiapTransaksiUnik() {
        add()
        add()
        assertEquals(2, repo.saved.map { it.id }.toSet().size)
    }
}
