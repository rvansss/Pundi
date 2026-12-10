package id.pundi.app.data.repository

import id.pundi.app.data.local.ImportQueueDao
import id.pundi.app.data.local.ImportQueueEntity
import id.pundi.app.domain.model.ImportItem
import id.pundi.app.domain.model.ImportSource
import id.pundi.app.domain.model.ImportStatus
import id.pundi.app.domain.repository.ImportQueueRepository
import java.time.Clock
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ImportQueueRepositoryImpl @Inject constructor(
    private val dao: ImportQueueDao,
    private val clock: Clock,
) : ImportQueueRepository {
    override fun observePending(): Flow<List<ImportItem>> =
        dao.observePending().map { rows -> rows.map { it.toDomain() } }

    override fun observeAutoSaved(since: Long): Flow<List<ImportItem>> =
        dao.observeAutoSaved(since).map { rows -> rows.map { it.toDomain() } }

    override fun observePendingCount(): Flow<Int> = dao.observePendingCount()

    override suspend fun get(id: String): ImportItem? = dao.get(id)?.toDomain()

    override suspend fun enqueue(
        amount: Long,
        merchant: String?,
        occurredAt: Long,
        source: ImportSource,
        suggestedCategoryId: String?,
        confidence: Int,
        status: ImportStatus,
        transactionId: String?,
    ): String {
        val now = clock.millis()
        val id = UUID.randomUUID().toString()
        dao.insert(
            ImportQueueEntity(
                id = id,
                amount = amount,
                merchant = merchant,
                occurredAt = occurredAt,
                source = source.name,
                suggestedCategoryId = suggestedCategoryId,
                confidence = confidence.coerceIn(0, 100),
                status = status.name,
                transactionId = transactionId,
                createdAt = now,
                updatedAt = now,
            ),
        )
        return id
    }

    override suspend fun transition(id: String, from: ImportStatus, to: ImportStatus): Boolean =
        dao.transition(id, from.name, to.name, clock.millis()) == 1

    override suspend fun setStatus(id: String, status: ImportStatus, transactionId: String?) =
        dao.setStatus(id, status.name, transactionId, clock.millis())
}

private fun ImportQueueEntity.toDomain() = ImportItem(
    id = id,
    amount = amount,
    merchant = merchant,
    occurredAt = occurredAt,
    source = runCatching { ImportSource.valueOf(source) }.getOrDefault(ImportSource.UNKNOWN),
    suggestedCategoryId = suggestedCategoryId,
    confidence = confidence,
    status = ImportStatus.valueOf(status),
    transactionId = transactionId,
    createdAt = createdAt,
    updatedAt = updatedAt,
)
