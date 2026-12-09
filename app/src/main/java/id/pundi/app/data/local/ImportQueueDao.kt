package id.pundi.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ImportQueueDao {
    @Insert
    suspend fun insert(item: ImportQueueEntity)

    @Query("SELECT * FROM import_queue WHERE status = 'PENDING' ORDER BY created_at DESC")
    fun observePending(): Flow<List<ImportQueueEntity>>

    /** Item simpan-otomatis sejak [since] (ms), terbaru dulu. */
    @Query("SELECT * FROM import_queue WHERE status = 'AUTO_SAVED' AND updated_at >= :since ORDER BY updated_at DESC")
    fun observeAutoSaved(since: Long): Flow<List<ImportQueueEntity>>

    @Query("SELECT * FROM import_queue WHERE id = :id")
    suspend fun get(id: String): ImportQueueEntity?

    @Query("SELECT COUNT(*) FROM import_queue WHERE status = 'PENDING'")
    fun observePendingCount(): Flow<Int>

    /** Klaim atomik: hanya berhasil (1 baris) bila status saat ini masih [from]. */
    @Query("UPDATE import_queue SET status = :to, updated_at = :now WHERE id = :id AND status = :from")
    suspend fun transition(id: String, from: String, to: String, now: Long): Int

    @Query(
        "UPDATE import_queue SET status = :status, transaction_id = :transactionId, " +
            "updated_at = :now WHERE id = :id",
    )
    suspend fun setStatus(id: String, status: String, transactionId: String?, now: Long)
}
