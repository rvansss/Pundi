package id.pundi.app.domain.repository

import id.pundi.app.domain.model.BudgetPeriod
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {
    /** Batas anggaran per id kategori untuk periode [periodKey] ("YYYY-MM"). */
    fun observeLimits(periodKey: String): Flow<Map<String, Long>>

    /** Total pengeluaran per id kategori selama [period] (hari awal dan akhir inklusif). */
    fun observeSpent(period: BudgetPeriod): Flow<Map<String, Long>>

    /** Batas anggaran per id kategori untuk [periodKey] sekali baca. */
    suspend fun getLimits(periodKey: String): Map<String, Long>

    /** Membuat atau mengganti batas. Mengganti batas mengosongkan penanda notifikasi 80%/100%. */
    suspend fun setLimit(categoryId: String, periodKey: String, amount: Long)

    suspend fun removeLimit(categoryId: String, periodKey: String)
}
