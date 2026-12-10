package id.pundi.app.data.repository

import id.pundi.app.data.local.TransactionDao
import id.pundi.app.data.local.TransactionEntity
import id.pundi.app.domain.model.Transaction
import id.pundi.app.domain.model.TransactionSource
import id.pundi.app.domain.model.TransactionType
import id.pundi.app.domain.repository.TransactionRepository
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val dao: TransactionDao,
) : TransactionRepository {
    override suspend fun add(transaction: Transaction) {
        dao.upsert(transaction.toEntity())
    }

    override suspend fun update(transaction: Transaction) {
        dao.update(transaction.toEntity())
    }

    override suspend fun get(id: String): Transaction? = dao.getById(id)?.toDomain()

    override suspend fun softDelete(id: String, now: Long) = dao.softDelete(id, now)

    override suspend fun restore(id: String, now: Long) = dao.restore(id, now)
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
    source = source.name,
)

private fun TransactionEntity.toDomain() = Transaction(
    id = id,
    amount = amount,
    type = TransactionType.valueOf(type),
    categoryId = categoryId,
    note = note,
    occurredAt = occurredAt,
    createdAt = createdAt,
    updatedAt = updatedAt,
    source = source.toTransactionSource(),
)

/** Nilai tak dikenal dianggap MANUAL. */
internal fun String.toTransactionSource(): TransactionSource =
    TransactionSource.entries.firstOrNull { it.name == this } ?: TransactionSource.MANUAL
