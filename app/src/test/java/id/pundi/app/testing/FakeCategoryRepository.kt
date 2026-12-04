package id.pundi.app.testing

import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.ManagedCategory
import id.pundi.app.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** Kategori di memori. Urutan daftar = sort_order. */
class FakeCategoryRepository(initial: List<Category>, archivedIds: Set<String> = emptySet()) : CategoryRepository {
    val entries = MutableStateFlow(initial.map { ManagedCategory(it, it.id in archivedIds, isDefault = false) })

    override fun observeActive(): Flow<List<Category>> =
        entries.map { list -> list.filter { !it.isArchived }.map { it.category } }

    override fun observeAll(): Flow<List<ManagedCategory>> = entries

    override suspend fun reorder(idsInOrder: List<String>) {
        val byId = entries.value.associateBy { it.category.id }
        entries.value = idsInOrder.mapNotNull { byId[it] }
    }

    override suspend fun setArchived(id: String, archived: Boolean) {
        entries.value = entries.value.map { if (it.category.id == id) it.copy(isArchived = archived) else it }
    }

    override suspend fun add(name: String, icon: String, colorHex: String): String {
        val id = "new-${entries.value.size}"
        entries.value = entries.value + ManagedCategory(Category(id, name, icon, colorHex), isArchived = false, isDefault = false)
        return id
    }
}
