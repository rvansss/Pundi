package id.pundi.app.importer

import id.pundi.app.util.parseRupiahOrNull
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Hasil baca bukti. Hanya nominal, merchant, waktu; tidak ada nomor rekening/kartu/referensi. */
data class ParsedReceipt(
    val amount: Long,
    val merchant: String?,
    val occurredAt: LocalDateTime?,
    /** 0–100. Lihat ambang di share-import: ≥ 90 otomatis, 50–89 konfirmasi, < 50 tidak terbaca. */
    val confidence: Int,
)

const val MAX_MERCHANT_LENGTH = 60

private val CONTROL_CHARS = Regex("\\p{Cntrl}")
private val LONG_NUMBER = Regex("\\d(?:[\\s.-]?\\d){7,}")

/**
 * Membersihkan nama merchant dari hasil parse (wajib dipakai semua parser): buang karakter kontrol, rapikan spasi,
 * potong ke [MAX_MERCHANT_LENGTH]. Nilai kosong, atau yang memuat deretan ≥ 8 angka (mirip nomor rekening, kartu, atau
 * referensi), dianggap tidak terdeteksi (null) supaya tidak tersimpan permanen di antrean atau catatan transaksi.
 */
fun sanitizeMerchant(raw: String?): String? {
    val clean = raw?.replace(CONTROL_CHARS, " ")?.replace(Regex("\\s+"), " ")?.trim().orEmpty()
    if (clean.isEmpty() || LONG_NUMBER.containsMatchIn(clean)) return null
    return clean.take(MAX_MERCHANT_LENGTH).trim()
}

/** Satu parser per format bukti. `parse` mengembalikan null jika teks bukan formatnya atau nominal tidak ada. */
interface ReceiptParser {
    fun parse(text: String): ParsedReceipt?
}

/** Format sintetis berlabel (`Merchant:`, `Tanggal:`, `Total:`), dipakai sebagai kerangka dan golden test. */
object LabeledReceiptParser : ReceiptParser {
    private val dateFormat = DateTimeFormatter.ofPattern("d MMM yyyy HH:mm", Locale("id", "ID"))

    private fun field(text: String, label: String): String? =
        text.lineSequence()
            .map { it.trim() }
            .firstOrNull { it.startsWith("$label:", ignoreCase = true) }
            ?.substringAfter(':')?.trim()?.takeIf { it.isNotEmpty() }

    override fun parse(text: String): ParsedReceipt? {
        val amount = field(text, "Total")?.parseRupiahOrNull()?.takeIf { it > 0 } ?: return null
        val merchant = sanitizeMerchant(field(text, "Merchant"))
        val time = field(text, "Tanggal")?.let { runCatching { LocalDateTime.parse(it, dateFormat) }.getOrNull() }
        val confidence = 50 + (if (merchant != null) 20 else 0) + (if (time != null) 30 else 0)
        return ParsedReceipt(amount, merchant, time, confidence)
    }
}
