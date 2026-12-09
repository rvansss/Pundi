package id.pundi.app.domain.repository

import kotlinx.coroutines.flow.Flow

/** Aturan tersimpan; [merchantKey] sudah dinormalisasi (huruf kecil). */
data class MerchantRule(val merchantKey: String, val categoryId: String)

interface MerchantRuleRepository {
    /** Semua aturan, yang terbaru diubah dulu. */
    fun observeAll(): Flow<List<MerchantRule>>

    /** Id kategori tersimpan untuk [merchant] (dinormalisasi); null bila merchant null/kosong/tak ada aturan. */
    suspend fun categoryFor(merchant: String?): String?

    /** Menyimpan/menimpa aturan. Merchant yang kuncinya kosong diabaikan. */
    suspend fun remember(merchant: String, categoryId: String)
}
