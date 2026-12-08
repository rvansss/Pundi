package id.pundi.app.data.repository

import id.pundi.app.data.local.TransactionDao
import id.pundi.app.data.local.TransactionWithCategory
import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.HistoryItem
import id.pundi.app.domain.model.Transaction
import id.pundi.app.domain.model.TransactionType
import id.pundi.app.domain.repository.HistoryRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HistoryRepositoryImpl @Inject constructor(
    private val dao: TransactionDao,
) : HistoryRepository {
    override fun observeItems(): Flow<List<HistoryItem>> =
        dao.observeAllWithCategory().map { rows -> rows.map { it.toHistoryItem() } }

    override fun observeItem(id: String): Flow<HistoryItem?> =
        dao.observeWithCategory(id).map { it?.toHistoryItem() }
}

private fun TransactionWithCategory.toHistoryItem() = HistoryItem(
    transaction = Transaction(
        id = transaction.id,
        amount = transaction.amount,
        type = TransactionType.valueOf(transaction.type),
        categoryId = transaction.categoryId,
        note = transaction.note,
        occurredAt = transaction.occurredAt,
        createdAt = transaction.createdAt,
        updatedAt = transaction.updatedAt,
        source = transaction.source.toTransactionSource(),
    ),
    category = Category(category.id, category.name, category.icon, category.colorHex),
)
