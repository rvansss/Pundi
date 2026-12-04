package id.pundi.app.domain.usecase

import id.pundi.app.domain.model.Transaction
import id.pundi.app.domain.repository.TransactionRepository
import java.time.Clock
import javax.inject.Inject

sealed interface UpdateTransactionResult {
    data class Success(val transaction: Transaction) : UpdateTransactionResult
    data object InvalidAmount : UpdateTransactionResult
    data object MissingCategory : UpdateTransactionResult
    /** Transaksi tidak ada atau sudah dihapus. */
    data object NotFound : UpdateTransactionResult
}

/** Mengubah nominal, kategori, waktu, dan catatan. Id, tipe, dan created_at tetap; updated_at diperbarui. */
class UpdateTransaction @Inject constructor(
    private val repository: TransactionRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(
        id: String,
        amount: Long,
        categoryId: String,
        occurredAt: Long,
        note: String?,
    ): UpdateTransactionResult {
        if (amount !in AddTransaction.MIN_AMOUNT..AddTransaction.MAX_AMOUNT) return UpdateTransactionResult.InvalidAmount
        if (categoryId.isBlank()) return UpdateTransactionResult.MissingCategory
        val existing = repository.get(id) ?: return UpdateTransactionResult.NotFound

        val updated = existing.copy(
            amount = amount,
            categoryId = categoryId,
            occurredAt = occurredAt,
            note = note?.trim()?.takeIf { it.isNotEmpty() },
            updatedAt = clock.millis(),
        )
        repository.update(updated)
        return UpdateTransactionResult.Success(updated)
    }
}
