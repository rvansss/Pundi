package id.pundi.app.domain.repository

import id.pundi.app.domain.model.BudgetPeriod
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {
    /** Batas anggaran per id kategori untuk periode [periodKey] ("YYYY-MM"). */
    fun observeLimits(periodKey: String): Flow<Map<String, Long>>

    /** Total pengeluaran per id kategori selama [period] (hari awal dan akhir inklusif). */
    fun observeSpent(period: BudgetPeriod): Flow<Map<String, Long>>
}
