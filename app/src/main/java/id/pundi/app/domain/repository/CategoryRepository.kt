package id.pundi.app.domain.repository

import id.pundi.app.domain.model.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    /** Kategori aktif (tidak diarsipkan, tidak dihapus), berurutan sesuai sort_order. */
    fun observeActive(): Flow<List<Category>>
}
