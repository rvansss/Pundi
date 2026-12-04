package id.pundi.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(transaction: TransactionEntity)

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Query("SELECT * FROM `transaction` WHERE id = :id AND deleted_at IS NULL")
    suspend fun getById(id: String): TransactionEntity?

    @Query(
        "SELECT * FROM `transaction` WHERE deleted_at IS NULL " +
            "AND occurred_at >= :fromMillis AND occurred_at < :toMillis ORDER BY occurred_at DESC",
    )
    fun observeBetween(fromMillis: Long, toMillis: Long): Flow<List<TransactionEntity>>

    @Query(
        "SELECT COALESCE(SUM(amount), 0) FROM `transaction` WHERE deleted_at IS NULL " +
            "AND type = :type AND occurred_at >= :fromMillis AND occurred_at < :toMillis",
    )
    fun observeTotal(type: String, fromMillis: Long, toMillis: Long): Flow<Long>

    /** Total pengeluaran aktif per kategori pada [fromMillis, toMillis). Kategori tanpa transaksi tidak muncul. */
    @Query(
        "SELECT category_id AS categoryId, SUM(amount) AS total FROM `transaction` " +
            "WHERE deleted_at IS NULL AND type = 'EXPENSE' AND occurred_at >= :fromMillis AND occurred_at < :toMillis " +
            "GROUP BY category_id",
    )
    fun observeExpenseByCategory(fromMillis: Long, toMillis: Long): Flow<List<CategorySpent>>

    /** Semua transaksi aktif, terbaru dulu. Pengelompokan per hari dilakukan di domain (butuh zona waktu). */
    @Transaction
    @Query("SELECT * FROM `transaction` WHERE deleted_at IS NULL ORDER BY occurred_at DESC, created_at DESC")
    fun observeAllWithCategory(): Flow<List<TransactionWithCategory>>

    @Transaction
    @Query("SELECT * FROM `transaction` WHERE id = :id AND deleted_at IS NULL")
    fun observeWithCategory(id: String): Flow<TransactionWithCategory?>

    @Query("UPDATE `transaction` SET deleted_at = :now, updated_at = :now WHERE id = :id")
    suspend fun softDelete(id: String, now: Long)

    /** Undo: batalkan soft delete. */
    @Query("UPDATE `transaction` SET deleted_at = NULL, updated_at = :now WHERE id = :id")
    suspend fun restore(id: String, now: Long)
}

data class CategorySpent(val categoryId: String, val total: Long)
