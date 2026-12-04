package id.pundi.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    // Bukan REPLACE: REPLACE = hapus lalu sisip, yang melanggar FK RESTRICT bila kategori sudah dipakai transaksi.
    @Insert
    suspend fun insert(category: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    @Update
    suspend fun update(category: CategoryEntity)

    @Query("SELECT * FROM category WHERE deleted_at IS NULL AND archived_at IS NULL ORDER BY sort_order, name")
    fun observeActive(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM category WHERE id = :id AND deleted_at IS NULL")
    suspend fun getById(id: String): CategoryEntity?

    @Query("SELECT COALESCE(MAX(sort_order), -1) FROM category")
    suspend fun maxSortOrder(): Int

    @Query("SELECT COUNT(*) FROM category")
    suspend fun count(): Int

    @Query("UPDATE category SET deleted_at = :now, updated_at = :now WHERE id = :id")
    suspend fun softDelete(id: String, now: Long)

    /** Semua kategori yang belum dihapus, termasuk yang diarsipkan (untuk layar Kelola Kategori). */
    @Query("SELECT * FROM category WHERE deleted_at IS NULL ORDER BY sort_order, name")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("UPDATE category SET sort_order = :sortOrder, updated_at = :now WHERE id = :id AND deleted_at IS NULL")
    suspend fun setSortOrder(id: String, sortOrder: Int, now: Long)

    /** [archivedAt] null = kembalikan ke aktif. */
    @Query("UPDATE category SET archived_at = :archivedAt, updated_at = :now WHERE id = :id AND deleted_at IS NULL")
    suspend fun setArchivedAt(id: String, archivedAt: Long?, now: Long)

    @Transaction
    suspend fun reorder(idsInOrder: List<String>, now: Long) {
        idsInOrder.forEachIndexed { index, id -> setSortOrder(id, index, now) }
    }
}
