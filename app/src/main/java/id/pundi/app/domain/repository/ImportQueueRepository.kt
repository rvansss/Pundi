package id.pundi.app.domain.repository

import id.pundi.app.domain.model.ImportItem
import id.pundi.app.domain.model.ImportSource
import id.pundi.app.domain.model.ImportStatus
import kotlinx.coroutines.flow.Flow

interface ImportQueueRepository {
    /** Item berstatus PENDING, terbaru dulu. */
    fun observePending(): Flow<List<ImportItem>>

    fun observePendingCount(): Flow<Int>

    suspend fun get(id: String): ImportItem?

    /** Menambah item PENDING (atau [status] lain, mis. AUTO_SAVED + [transactionId]); mengembalikan id. */
    suspend fun enqueue(
        amount: Long,
        merchant: String?,
        occurredAt: Long,
        source: ImportSource,
        suggestedCategoryId: String?,
        confidence: Int,
        status: ImportStatus = ImportStatus.PENDING,
        transactionId: String? = null,
    ): String

    suspend fun setStatus(id: String, status: ImportStatus, transactionId: String? = null)
}
