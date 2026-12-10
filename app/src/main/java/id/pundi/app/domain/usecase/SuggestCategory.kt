package id.pundi.app.domain.usecase

import id.pundi.app.domain.repository.CategoryRepository
import id.pundi.app.domain.repository.MerchantRuleRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Saran kategori dari aturan merchant; null bila tak ada aturan atau kategorinya sudah diarsipkan/dihapus. */
class SuggestCategory @Inject constructor(
    private val rules: MerchantRuleRepository,
    private val categories: CategoryRepository,
) {
    suspend operator fun invoke(merchant: String?): String? {
        val id = rules.categoryFor(merchant) ?: return null
        return id.takeIf { categories.observeActive().first().any { c -> c.id == it } }
    }
}
