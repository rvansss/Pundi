package id.pundi.app.domain.usecase

import id.pundi.app.domain.repository.CategoryRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Pilihan ikon kategori baru (Figma D2-15). Kunci dipetakan ke drawable di `categoryIconRes`. */
val CATEGORY_ICON_KEYS: List<String> = listOf(
    "home", "restaurant", "directions_car", "shopping_bag", "wifi", "music_note",
    "receipt", "wallet", "person", "cloud", "mail", "sparkle",
)

/** Pilihan warna latar kategori baru: accent, primary, warning, danger, surface-variant (mode terang). */
val CATEGORY_COLOR_HEXES: List<String> = listOf("#F6EBD8", "#DDE8DC", "#F7ECD3", "#F5DEDA", "#E6ECE4")

sealed interface AddCategoryResult {
    data class Added(val id: String) : AddCategoryResult
    data object InvalidName : AddCategoryResult
    data object DuplicateName : AddCategoryResult
    data object InvalidIcon : AddCategoryResult
    data object InvalidColor : AddCategoryResult
}

class AddCategory @Inject constructor(private val repository: CategoryRepository) {
    suspend operator fun invoke(name: String, icon: String, colorHex: String): AddCategoryResult {
        val clean = name.trim().replace(Regex("\\s+"), " ")
        if (clean.isEmpty() || clean.length > MAX_NAME_LENGTH) return AddCategoryResult.InvalidName
        if (icon !in CATEGORY_ICON_KEYS) return AddCategoryResult.InvalidIcon
        if (colorHex !in CATEGORY_COLOR_HEXES) return AddCategoryResult.InvalidColor
        val taken = repository.observeAll().first().any { it.category.name.equals(clean, ignoreCase = true) }
        if (taken) return AddCategoryResult.DuplicateName
        return AddCategoryResult.Added(repository.add(clean, icon, colorHex))
    }

    companion object {
        const val MAX_NAME_LENGTH = 24
    }
}
