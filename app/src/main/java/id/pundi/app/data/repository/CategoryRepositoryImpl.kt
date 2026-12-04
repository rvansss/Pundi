package id.pundi.app.data.repository

import id.pundi.app.data.local.CategoryDao
import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.ManagedCategory
import id.pundi.app.domain.repository.CategoryRepository
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CategoryRepositoryImpl @Inject constructor(
    private val dao: CategoryDao,
    private val clock: Clock,
) : CategoryRepository {
    override fun observeActive(): Flow<List<Category>> =
        dao.observeActive().map { list -> list.map { Category(it.id, it.name, it.icon, it.colorHex) } }

    override fun observeAll(): Flow<List<ManagedCategory>> = dao.observeAll().map { list ->
        list.map { ManagedCategory(Category(it.id, it.name, it.icon, it.colorHex), it.archivedAt != null, it.isDefault) }
    }

    override suspend fun reorder(idsInOrder: List<String>) = dao.reorder(idsInOrder, clock.millis())

    override suspend fun setArchived(id: String, archived: Boolean) {
        val now = clock.millis()
        dao.setArchivedAt(id, if (archived) now else null, now)
    }
}
