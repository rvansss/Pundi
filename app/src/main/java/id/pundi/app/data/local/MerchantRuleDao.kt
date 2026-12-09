package id.pundi.app.data.local

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MerchantRuleDao {
    @Query("SELECT category_id FROM merchant_rule WHERE merchant_key = :key")
    suspend fun categoryIdFor(key: String): String?

    @Query("SELECT * FROM merchant_rule ORDER BY updated_at DESC")
    fun observeAll(): Flow<List<MerchantRuleEntity>>

    @Query(
        "INSERT INTO merchant_rule (merchant_key, category_id, created_at, updated_at) " +
            "VALUES (:key, :categoryId, :now, :now) " +
            "ON CONFLICT(merchant_key) DO UPDATE SET category_id = :categoryId, updated_at = :now",
    )
    suspend fun upsert(key: String, categoryId: String, now: Long)
}
