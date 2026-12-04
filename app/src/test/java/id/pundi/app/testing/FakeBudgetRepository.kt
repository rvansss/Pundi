package id.pundi.app.testing

import id.pundi.app.domain.model.BudgetPeriod
import id.pundi.app.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** Penyimpanan di memori: kunci (periodKey, categoryId). */
class FakeBudgetRepository : BudgetRepository {
    val limits = mutableMapOf<Pair<String, String>, Long>()

    override fun observeLimits(periodKey: String): Flow<Map<String, Long>> = flowOf(limitsOf(periodKey))
    override fun observeSpent(period: BudgetPeriod): Flow<Map<String, Long>> = flowOf(emptyMap())
    override suspend fun getLimits(periodKey: String): Map<String, Long> = limitsOf(periodKey)

    override suspend fun setLimit(categoryId: String, periodKey: String, amount: Long) {
        limits[periodKey to categoryId] = amount
    }

    override suspend fun removeLimit(categoryId: String, periodKey: String) {
        limits.remove(periodKey to categoryId)
    }

    private fun limitsOf(periodKey: String) =
        limits.filterKeys { it.first == periodKey }.mapKeys { it.key.second }
}
