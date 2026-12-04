package id.pundi.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "budget",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index(value = ["category_id", "period_key"], unique = true)],
)
data class BudgetEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "category_id") val categoryId: String,
    /** Periode anggaran "YYYY-MM". */
    @ColumnInfo(name = "period_key") val periodKey: String,
    /** Rupiah penuh. */
    @ColumnInfo(name = "amount_limit") val amountLimit: Long,
    @ColumnInfo(name = "alert_80_sent") val alert80Sent: Boolean = false,
    @ColumnInfo(name = "alert_100_sent") val alert100Sent: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)
