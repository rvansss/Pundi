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

    fun offer(receipt: ParsedReceipt, queueId: String) {
        this.receipt = receipt
        this.queueId = queueId
    }

    fun clear() {
        receipt = null
        queueId = null
    }
}
