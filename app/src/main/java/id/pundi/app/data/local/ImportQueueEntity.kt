package id.pundi.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Antrean impor Share-to-Pundi. Tanpa teks OCR mentah, gambar, nomor rekening/kartu/referensi. */
@Entity(
    tableName = "import_queue",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["suggested_category_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("suggested_category_id"), Index("status")],
)
data class ImportQueueEntity(
    @PrimaryKey val id: String,
    /** Rupiah penuh. */
    val amount: Long,
    val merchant: String? = null,
    @ColumnInfo(name = "occurred_at") val occurredAt: Long,
    val source: String,
    @ColumnInfo(name = "suggested_category_id") val suggestedCategoryId: String? = null,
    /** 0–100. */
    val confidence: Int,
    val status: String,
    /** Transaksi hasil (CONFIRMED/AUTO_SAVED), untuk Urungkan. */
    @ColumnInfo(name = "transaction_id") val transactionId: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)
