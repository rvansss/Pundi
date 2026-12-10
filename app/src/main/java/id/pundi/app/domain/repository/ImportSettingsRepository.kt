package id.pundi.app.domain.repository

import kotlinx.coroutines.flow.Flow

/** Pengaturan Impor Otomatis (D2-09). Bawaan: simpan otomatis mati, sisanya menyala. */
data class ImportSettings(
    /** Pundi muncul di menu Bagikan. */
    val acceptShare: Boolean = true,
    /** Simpan tanpa layar konfirmasi bila keyakinan ≥ 90% dan kategori tersaran. */
    val autoSave: Boolean = false,
    /** Bawaan toggle "Ingat merchant" di Konfirmasi. */
    val rememberMerchant: Boolean = true,
    /** Gambar bukti dibuang setelah dibaca; hanya angka dan teks yang disimpan. */
    val deleteImage: Boolean = true,
)

interface ImportSettingsRepository {
    val settings: Flow<ImportSettings>

    suspend fun setAcceptShare(value: Boolean)

    suspend fun setAutoSave(value: Boolean)

    suspend fun setRememberMerchant(value: Boolean)

    suspend fun setDeleteImage(value: Boolean)
}
