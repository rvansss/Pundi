package id.pundi.app.domain.usecase

import id.pundi.app.domain.repository.BudgetRepository
import java.time.YearMonth
import javax.inject.Inject

/**
 * Menyalin batas anggaran periode sebelumnya ke [periodKey]. Kategori yang sudah punya batas di
 * periode ini tidak ditimpa. Mengembalikan jumlah kategori yang disalin.
 */
class CopyPreviousPeriodBudgets @Inject constructor(private val repository: BudgetRepository) {
    suspend operator fun invoke(periodKey: String): Int {
        val previousKey = YearMonth.parse(periodKey).minusMonths(1).toString()
        val current = repository.getLimits(periodKey)
        val toCopy = repository.getLimits(previousKey).filterKeys { it !in current }
        toCopy.forEach { (categoryId, amount) -> repository.setLimit(categoryId, periodKey, amount) }
        return toCopy.size
    }
}
