package id.pundi.app.testing

import id.pundi.app.domain.model.ImportItem
import id.pundi.app.domain.model.ImportSource
import id.pundi.app.domain.model.ImportStatus
import id.pundi.app.domain.repository.ImportQueueRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** Fake in-memory antrean impor; id = "i1", "i2", ... */
class FakeImportQueueRepository : ImportQueueRepository {
    val items = MutableStateFlow<List<ImportItem>>(emptyList())

    override fun observePending() = items.map { l -> l.filter { it.status == ImportStatus.PENDING } }
    override fun observeAutoSaved(since: Long) = items.map { l -> l.filter { it.status == ImportStatus.AUTO_SAVED && it.updatedAt >= since } }
    override fun observePendingCount() = observePending().map { it.size }
    override suspend fun get(id: String) = items.value.firstOrNull { it.id == id }

    override suspend fun enqueue(
        amount: Long, merchant: String?, occurredAt: Long, source: ImportSource,
        suggestedCategoryId: String?, confidence: Int, status: ImportStatus, transactionId: String?,
    ): String {
        val id = "i${items.value.size + 1}"
        items.value += ImportItem(
            id, amount, merchant, occurredAt, source, suggestedCategoryId, confidence, status, transactionId, 0, 0,
        )
        return id
    }

    override suspend fun transition(id: String, from: ImportStatus, to: ImportStatus): Boolean {
        if (items.value.firstOrNull { it.id == id }?.status != from) return false
        items.value = items.value.map { if (it.id == id) it.copy(status = to) else it }
        return true
    }

    override suspend fun setStatus(id: String, status: ImportStatus, transactionId: String?) {
        items.value = items.value.map { if (it.id == id) it.copy(status = status, transactionId = transactionId) else it }
    }
}
