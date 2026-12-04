package id.pundi.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    // REPLACE aman: tidak ada tabel yang mereferensikan budget.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(budget: BudgetEntity)

    @Query("SELECT * FROM budget WHERE period_key = :periodKey ORDER BY category_id")
    fun observeByPeriod(periodKey: String): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budget WHERE category_id = :categoryId AND period_key = :periodKey")
    suspend fun get(categoryId: String, periodKey: String): BudgetEntity?

    @Query("DELETE FROM budget WHERE category_id = :categoryId AND period_key = :periodKey")
    suspend fun delete(categoryId: String, periodKey: String)

    @Query("UPDATE budget SET alert_80_sent = :sent, updated_at = :now WHERE id = :id")
    suspend fun setAlert80Sent(id: String, sent: Boolean, now: Long)

    @Query("UPDATE budget SET alert_100_sent = :sent, updated_at = :now WHERE id = :id")
    suspend fun setAlert100Sent(id: String, sent: Boolean, now: Long)
}
