package id.pundi.app.data.local

import androidx.room.Embedded
import androidx.room.Relation

/** Transaksi beserta kategorinya (kategori yang diarsipkan/dihapus tetap ikut agar riwayat tidak kehilangan nama). */
data class TransactionWithCategory(
    @Embedded val transaction: TransactionEntity,
    @Relation(parentColumn = "category_id", entityColumn = "id")
    val category: CategoryEntity,
)
