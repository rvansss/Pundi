package id.pundi.app.importer

import javax.inject.Inject
import javax.inject.Singleton

/** Hasil baca bukti yang menunggu konfirmasi. Hanya di memori: tidak pernah ditulis ke disk atau log. */
@Singleton
class PendingReceipt @Inject constructor() {
    @Volatile
    var receipt: ParsedReceipt? = null
        private set

    fun offer(receipt: ParsedReceipt) {
        this.receipt = receipt
    }

    fun clear() {
        receipt = null
    }
}
