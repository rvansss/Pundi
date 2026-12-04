package id.pundi.app.importer

const val ACTION_SEND = "android.intent.action.SEND"
const val MIME_TEXT_PLAIN = "text/plain"

/** Teks bagikan yang lebih panjang dari ini bukan bukti transaksi dan diabaikan. */
const val MAX_SHARED_TEXT_LENGTH = 10_000

/**
 * Menyaring isi intent Bagikan. Hanya `ACTION_SEND` dengan `text/plain` dan teks tidak kosong yang lolos;
 * selain itu null. Spasi tepi dibuang. Fungsi ini sengaja tidak menyentuh Android agar mudah dites.
 */
fun extractSharedText(action: String?, mimeType: String?, text: CharSequence?): String? {
    if (action != ACTION_SEND || mimeType != MIME_TEXT_PLAIN) return null
    val clean = text?.toString()?.trim().orEmpty()
    if (clean.isEmpty() || clean.length > MAX_SHARED_TEXT_LENGTH) return null
    return clean
}
