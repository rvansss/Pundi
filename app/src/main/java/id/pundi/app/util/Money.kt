package id.pundi.app.util

private val groupedDigits = Regex("""\d{1,3}(\.\d{3})+""")
private val plainDigits = Regex("""\d+""")

/**
 * Format Rupiah: "Rp 25.000", negatif "-Rp 25.000". Pemisah ribuan titik, tanpa desimal.
 * Pengelompokan dibuat manual agar tidak bergantung pada data locale JVM/perangkat.
 */
fun Long.formatRupiah(): String {
    val digits = toString().removePrefix("-")
    val body = digits.reversed().chunked(3).joinToString(".").reversed()
    return if (this < 0) "-Rp $body" else "Rp $body"
}

/**
 * "25.000", "Rp 25.000", "25000" -> 25000. Null jika bukan angka Rupiah yang sah,
 * termasuk pecahan seperti "Rp 1.5" (titik hanya boleh sebagai pemisah ribuan) dan overflow Long.
 */
fun String.parseRupiahOrNull(): Long? {
    val body = trim().removePrefix("Rp").trim()
    if (!plainDigits.matches(body) && !groupedDigits.matches(body)) return null
    return body.replace(".", "").toLongOrNull()
}

/** Batas aman per hari = max(0, sisa) ÷ hari tersisa (termasuk hari ini), dibulatkan ke bawah ke Rp 1.000. */
fun safePerDay(remaining: Long, daysLeft: Int): Long {
    if (daysLeft <= 0) return 0
    return (maxOf(0L, remaining) / daysLeft) / 1_000 * 1_000
}
