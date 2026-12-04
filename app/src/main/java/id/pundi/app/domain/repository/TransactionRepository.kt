package id.pundi.app.domain.repository

import id.pundi.app.domain.model.Transaction

interface TransactionRepository {
    suspend fun add(transaction: Transaction)

    suspend fun update(transaction: Transaction)

    /** Transaksi aktif (belum di-soft-delete), atau null. */
    suspend fun get(id: String): Transaction?

    /** Soft delete: mengisi deleted_at, baris tetap ada agar bisa di-undo. */
    suspend fun softDelete(id: String, now: Long)

    /** Membatalkan soft delete (Undo). */
    suspend fun restore(id: String, now: Long)
}
