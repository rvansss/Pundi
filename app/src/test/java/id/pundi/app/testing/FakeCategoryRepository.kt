package id.pundi.app.testing

import id.pundi.app.domain.model.Category
import id.pundi.app.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeCategoryRepository(private val list: List<Category>) : CategoryRepository {
    override fun observeActive(): Flow<List<Category>> = flowOf(list)
}
