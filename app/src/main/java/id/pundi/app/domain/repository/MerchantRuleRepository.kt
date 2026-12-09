package id.pundi.app.domain.repository

interface MerchantRuleRepository {
    /** Id kategori tersimpan untuk [merchant] (dinormalisasi); null bila merchant null/kosong/tak ada aturan. */
    suspend fun categoryFor(merchant: String?): String?

    /** Menyimpan/menimpa aturan. Merchant yang kuncinya kosong diabaikan. */
    suspend fun remember(merchant: String, categoryId: String)
}
