package id.pundi.app.data.local

import androidx.annotation.StringRes
import id.pundi.app.R
import java.util.UUID

/** Kategori bawaan aktif dari Figma D2-14 (Kelola Kategori). Urutan = sort_order. */
enum class DefaultCategory(
    val key: String,
    @StringRes val nameRes: Int,
    val icon: String,
    val colorHex: String,
) {
    MakanMinum("makan_minum", R.string.category_makan_minum, "restaurant", "#DDE8DC"),
    Transportasi("transportasi", R.string.category_transportasi, "directions_car", "#F6EBD8"),
    Belanja("belanja", R.string.category_belanja, "shopping_bag", "#F6EBD8"),
    Hiburan("hiburan", R.string.category_hiburan, "music_note", "#E6ECE4"),
    InternetPulsa("internet_pulsa", R.string.category_internet_pulsa, "wifi", "#DDE8DC"),
    Lainnya("lainnya", R.string.category_lainnya, "more_horiz", "#E6ECE4"),
}

/** Id deterministik agar kategori bawaan sama di setiap pemasangan (aman untuk backup/restore). */
fun defaultCategoryId(key: String): String =
    UUID.nameUUIDFromBytes("pundi.category.$key".toByteArray()).toString()

fun defaultCategories(now: Long, nameOf: (DefaultCategory) -> String): List<CategoryEntity> =
    DefaultCategory.entries.mapIndexed { index, c ->
        CategoryEntity(
            id = defaultCategoryId(c.key),
            name = nameOf(c),
            icon = c.icon,
            colorHex = c.colorHex,
            type = "EXPENSE",
            sortOrder = index,
            isDefault = true,
            createdAt = now,
            updatedAt = now,
        )
    }
