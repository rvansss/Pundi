package id.pundi.app.domain.repository

import id.pundi.app.domain.model.Transaction

interface TransactionRepository {
    suspend fun add(transaction: Transaction)

    suspend fun update(transaction: Transaction)

    /** Transaksi aktif (belum di-soft-delete), atau null. */
    suspend fun get(id: String): Transaction?
}
