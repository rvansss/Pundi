package id.pundi.app.domain.model

data class Category(
    val id: String,
    val name: String,
    val icon: String,
    val colorHex: String,
)

/** Kategori untuk layar Kelola Kategori: [isArchived] true = disembunyikan dari pilihan Catat/Anggaran. */
data class ManagedCategory(val category: Category, val isArchived: Boolean, val isDefault: Boolean)
