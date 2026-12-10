package id.pundi.app.importer

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Bukti yang sedang dikonfirmasi: hasil baca ([receipt]) dan id item antreannya ([queueId], T-066e).
 * Hanya di memori; yang tersimpan di Room hanya item antrean tanpa teks OCR.
 */
@Singleton
class PendingReceipt @Inject constructor() {
    @Volatile
    var receipt: ParsedReceipt? = null
        private set

    @Volatile
    var queueId: String? = null
        private set

    /** Saran kategori dari aturan merchant (T-067a); dipilih lebih dulu di Konfirmasi. */
    @Volatile
    var suggestedCategoryId: String? = null
        private set

    fun offer(receipt: ParsedReceipt, queueId: String, suggestedCategoryId: String? = null) {
        this.receipt = receipt
        this.queueId = queueId
        this.suggestedCategoryId = suggestedCategoryId
    }

    fun clear() {
        receipt = null
        queueId = null
        suggestedCategoryId = null
    }
}
