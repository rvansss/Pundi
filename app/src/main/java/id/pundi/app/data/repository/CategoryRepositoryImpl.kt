package id.pundi.app.data.repository

import id.pundi.app.data.local.CategoryDao
import id.pundi.app.domain.model.Category
import id.pundi.app.domain.repository.CategoryRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CategoryRepositoryImpl @Inject constructor(
    private val dao: CategoryDao,
) : CategoryRepository {
    override fun observeActive(): Flow<List<Category>> =
        dao.observeActive().map { list -> list.map { Category(it.id, it.name, it.icon, it.colorHex) } }
}
