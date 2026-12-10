package id.pundi.app.domain.model

enum class ImportSource { EWALLET, MBANKING, UNKNOWN }

enum class ImportStatus { PENDING, CONFIRMED, DISMISSED, AUTO_SAVED }

/** Satu bukti di antrean impor. Tanpa teks OCR mentah atau data rekening. */
data class ImportItem(
    val id: String,
    /** Rupiah penuh. */
    val amount: Long,
    val merchant: String?,
    val occurredAt: Long,
    val source: ImportSource,
    val suggestedCategoryId: String?,
    /** 0–100. */
    val confidence: Int,
    val status: ImportStatus,
    val transactionId: String?,
    val createdAt: Long,
    val updatedAt: Long,
)
