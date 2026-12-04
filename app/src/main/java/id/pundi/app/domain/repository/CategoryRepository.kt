package id.pundi.app.domain.repository

import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.ManagedCategory
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    /** Kategori aktif (tidak diarsipkan, tidak dihapus), berurutan sesuai sort_order. */
    fun observeActive(): Flow<List<Category>>

    /** Semua kategori (aktif dan diarsipkan, kecuali dihapus) berurutan sesuai sort_order. */
    fun observeAll(): Flow<List<ManagedCategory>>

    /** Menetapkan urutan: indeks pada [idsInOrder] menjadi sort_order. */
    suspend fun reorder(idsInOrder: List<String>)

    suspend fun setArchived(id: String, archived: Boolean)

    /** Menambah kategori pengeluaran kustom di urutan paling akhir. Mengembalikan id barunya. */
    suspend fun add(name: String, icon: String, colorHex: String): String
}
