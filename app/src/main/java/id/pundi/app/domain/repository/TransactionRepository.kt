package id.pundi.app.domain.repository

import id.pundi.app.domain.model.Transaction

interface TransactionRepository {
    suspend fun add(transaction: Transaction)
}
