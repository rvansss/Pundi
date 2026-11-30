package id.pundi.app.domain.model

enum class TransactionType { EXPENSE, INCOME }

data class Transaction(
    val id: String,
    /** Rupiah penuh, selalu positif; arah ditentukan [type]. */
    val amount: Long,
    val type: TransactionType,
    val categoryId: String,
    val note: String?,
    val occurredAt: Long,
    val createdAt: Long,
    val updatedAt: Long,
)
