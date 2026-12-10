package id.pundi.app.domain.model

enum class TransactionType { EXPENSE, INCOME }

/** Asal transaksi: dicatat manual atau dari Share-to-Pundi. */
enum class TransactionSource { MANUAL, SHARE }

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
    val source: TransactionSource = TransactionSource.MANUAL,
)
