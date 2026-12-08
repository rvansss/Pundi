package id.pundi.app.domain.usecase

import id.pundi.app.domain.model.Transaction
import id.pundi.app.domain.model.TransactionSource
import id.pundi.app.domain.model.TransactionType
import id.pundi.app.domain.repository.TransactionRepository
import java.time.Clock
import java.util.UUID
import javax.inject.Inject

sealed interface AddTransactionResult {
    data class Success(val transaction: Transaction) : AddTransactionResult
    data object InvalidAmount : AddTransactionResult
    data object MissingCategory : AddTransactionResult
}

class AddTransaction @Inject constructor(
    private val repository: TransactionRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(
        amount: Long,
        categoryId: String,
        occurredAt: Long,
        note: String? = null,
        type: TransactionType = TransactionType.EXPENSE,
        source: TransactionSource = TransactionSource.MANUAL,
    ): AddTransactionResult {
        if (amount !in MIN_AMOUNT..MAX_AMOUNT) return AddTransactionResult.InvalidAmount
        if (categoryId.isBlank()) return AddTransactionResult.MissingCategory

        val now = clock.millis()
        val transaction = Transaction(
            id = UUID.randomUUID().toString(),
            amount = amount,
            type = type,
            categoryId = categoryId,
            note = note?.trim()?.takeIf { it.isNotEmpty() },
            occurredAt = occurredAt,
            createdAt = now,
            updatedAt = now,
            source = source,
        )
        repository.add(transaction)
        return AddTransactionResult.Success(transaction)
    }

    companion object {
        const val MIN_AMOUNT = 1L
        const val MAX_AMOUNT = 999_999_999L
    }
}
