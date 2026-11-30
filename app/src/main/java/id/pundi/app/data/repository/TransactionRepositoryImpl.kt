package id.pundi.app.data.repository

import id.pundi.app.data.local.TransactionDao
import id.pundi.app.data.local.TransactionEntity
import id.pundi.app.domain.model.Transaction
import id.pundi.app.domain.repository.TransactionRepository
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val dao: TransactionDao,
) : TransactionRepository {
    override suspend fun add(transaction: Transaction) {
        dao.upsert(transaction.toEntity())
    }
}

private fun Transaction.toEntity() = TransactionEntity(
    id = id,
    amount = amount,
    type = type.name,
    categoryId = categoryId,
    note = note,
    occurredAt = occurredAt,
    createdAt = createdAt,
    updatedAt = updatedAt,
)
