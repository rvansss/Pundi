package id.pundi.app.domain.usecase

import id.pundi.app.domain.model.BudgetLine
import id.pundi.app.domain.model.BudgetOverview
import id.pundi.app.domain.model.BudgetPeriod
import id.pundi.app.domain.model.ManagedCategory
import id.pundi.app.domain.repository.BudgetRepository
import id.pundi.app.domain.repository.CategoryRepository
import id.pundi.app.domain.repository.PeriodSettingsRepository
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest

/** Ringkasan anggaran periode berjalan; ikut berubah saat tanggal mulai periode diubah. */
class ObserveBudgetOverview @Inject constructor(
    private val budgets: BudgetRepository,
    private val categories: CategoryRepository,
    private val settings: PeriodSettingsRepository,
    private val clock: Clock,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<BudgetOverview> = settings.startDay.flatMapLatest { startDay ->
        val today = LocalDate.now(clock)
        val period = budgetPeriodFor(today, startDay)
        combine(
            categories.observeAll(),
            budgets.observeLimits(period.key),
            budgets.observeSpent(period),
        ) { cats, limits, spent -> buildBudgetOverview(period, today, cats, limits, spent) }
    }
}

/**
 * Hanya kategori yang punya batas pada periode ini yang menjadi baris, urutan mengikuti [categories].
 * Kategori yang diarsipkan tetap dihitung selama masih punya batas.
 */
fun buildBudgetOverview(
    period: BudgetPeriod,
    today: LocalDate,
    categories: List<ManagedCategory>,
    limits: Map<String, Long>,
    spent: Map<String, Long>,
): BudgetOverview {
    val lines = categories.mapNotNull { entry ->
        val category = entry.category
        val limit = limits[category.id] ?: return@mapNotNull null
        val used = spent[category.id] ?: 0L
        BudgetLine(category, limit, used, budgetPercent(used, limit), budgetStatus(used, limit), entry.isArchived)
    }
    val totalLimit = lines.sumOf { it.limit }
    val totalSpent = lines.sumOf { it.spent }
    return BudgetOverview(
        period = period,
        lines = lines,
        totalLimit = totalLimit,
        totalSpent = totalSpent,
        status = budgetStatus(totalSpent, totalLimit),
        daysLeft = daysLeftInPeriod(today, period.end),
        safePerDay = safeDailyLimit(totalLimit, totalSpent, today, period.end),
    )
}
