package id.pundi.app.domain.util

import java.util.Locale

/** Kunci aturan merchant: trim, huruf kecil, spasi ganda dilipat, tanda baca di tepi dibuang. Kosong = tanpa kunci. */
fun normalizeMerchant(raw: String): String =
    raw.lowercase(Locale.ROOT)
        .replace(Regex("\\s+"), " ")
        .trim { !it.isLetterOrDigit() }
