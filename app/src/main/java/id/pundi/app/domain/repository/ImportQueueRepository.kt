package id.pundi.app.domain.repository

import id.pundi.app.domain.model.ImportItem
import id.pundi.app.domain.model.ImportSource
import id.pundi.app.domain.model.ImportStatus
import kotlinx.coroutines.flow.Flow

interface ImportQueueRepository {
    /** Item berstatus PENDING, terbaru dulu. */
    fun observePending(): Flow<List<ImportItem>>

    fun observePendingCount(): Flow<Int>

    /** Item AUTO_SAVED yang diubah sejak [since] (ms), terbaru dulu; untuk kartu "Tersimpan otomatis · Urungkan". */
    fun observeAutoSaved(since: Long): Flow<List<ImportItem>>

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

    /**
     * Mengubah status hanya jika masih [from]; false bila item tidak ada atau sudah diklaim proses lain.
     * Dipakai untuk mengklaim item sebelum membuat transaksi, supaya dua setujui bersamaan tidak menggandakannya.
     */
    suspend fun transition(id: String, from: ImportStatus, to: ImportStatus): Boolean

    suspend fun setStatus(id: String, status: ImportStatus, transactionId: String? = null)
}
