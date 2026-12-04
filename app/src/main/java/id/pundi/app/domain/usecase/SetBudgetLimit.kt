package id.pundi.app.domain.usecase

import id.pundi.app.domain.repository.BudgetRepository
import javax.inject.Inject

sealed interface SetBudgetLimitResult {
    data object Saved : SetBudgetLimitResult
    data object Removed : SetBudgetLimitResult
    data object InvalidAmount : SetBudgetLimitResult
    data object MissingCategory : SetBudgetLimitResult
}

/** Mengatur batas anggaran satu kategori. Nominal 0 menghapus batas; negatif atau terlalu besar ditolak. */
class SetBudgetLimit @Inject constructor(private val repository: BudgetRepository) {
    suspend operator fun invoke(categoryId: String, periodKey: String, amount: Long): SetBudgetLimitResult {
        if (categoryId.isBlank()) return SetBudgetLimitResult.MissingCategory
        if (amount !in 0..MAX_LIMIT) return SetBudgetLimitResult.InvalidAmount
        if (amount == 0L) {
            repository.removeLimit(categoryId, periodKey)
            return SetBudgetLimitResult.Removed
        }
        repository.setLimit(categoryId, periodKey, amount)
        return SetBudgetLimitResult.Saved
    }

    companion object {
        const val MAX_LIMIT = 999_999_999L
    }
}
