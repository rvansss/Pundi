package id.pundi.app.data.repository

import id.pundi.app.data.local.BudgetDao
import id.pundi.app.data.local.TransactionDao
import id.pundi.app.domain.model.BudgetPeriod
import id.pundi.app.domain.repository.BudgetRepository
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BudgetRepositoryImpl @Inject constructor(
    private val budgetDao: BudgetDao,
    private val transactionDao: TransactionDao,
    private val clock: Clock,
) : BudgetRepository {
    override fun observeLimits(periodKey: String): Flow<Map<String, Long>> =
        budgetDao.observeByPeriod(periodKey).map { rows -> rows.associate { it.categoryId to it.amountLimit } }

    override fun observeSpent(period: BudgetPeriod): Flow<Map<String, Long>> {
        val from = period.start.atStartOfDay(clock.zone).toInstant().toEpochMilli()
        val to = period.end.plusDays(1).atStartOfDay(clock.zone).toInstant().toEpochMilli()
        return transactionDao.observeExpenseByCategory(from, to)
            .map { rows -> rows.associate { it.categoryId to it.total } }
    }
}
