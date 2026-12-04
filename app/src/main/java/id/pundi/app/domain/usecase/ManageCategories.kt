package id.pundi.app.domain.usecase

import id.pundi.app.domain.repository.CategoryRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first

sealed interface ArchiveCategoryResult {
    data object Done : ArchiveCategoryResult
    /** Kategori terakhir yang aktif tidak boleh diarsipkan (Catat Cepat butuh minimal satu). */
    data object LastActive : ArchiveCategoryResult
    data object NotFound : ArchiveCategoryResult
}

/** Mengarsipkan kategori; riwayat transaksi lama tetap utuh. Tidak boleh mengarsipkan kategori aktif terakhir. */
class ArchiveCategory @Inject constructor(private val repository: CategoryRepository) {
    suspend operator fun invoke(id: String): ArchiveCategoryResult {
        val all = repository.observeAll().first()
        val target = all.firstOrNull { it.category.id == id } ?: return ArchiveCategoryResult.NotFound
        if (target.isArchived) return ArchiveCategoryResult.Done
        if (all.count { !it.isArchived } <= 1) return ArchiveCategoryResult.LastActive
        repository.setArchived(id, true)
        return ArchiveCategoryResult.Done
    }
}

class UnarchiveCategory @Inject constructor(private val repository: CategoryRepository) {
    suspend operator fun invoke(id: String) = repository.setArchived(id, false)
}

/**
 * Menyimpan urutan kategori aktif. Id yang tidak dikenal atau diarsipkan diabaikan; kategori aktif yang
 * tidak disebut dipertahankan di belakang dengan urutan relatifnya, sehingga tidak ada yang hilang.
 */
class ReorderCategories @Inject constructor(private val repository: CategoryRepository) {
    suspend operator fun invoke(activeIdsInOrder: List<String>) {
        val all = repository.observeAll().first()
        val activeIds = all.filter { !it.isArchived }.map { it.category.id }.toSet()
        val requested = activeIdsInOrder.filter { it in activeIds }.distinct()
        val rest = all.map { it.category.id }.filter { it !in requested }
        repository.reorder(requested + rest)
    }
}
