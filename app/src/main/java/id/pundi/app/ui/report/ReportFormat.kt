package id.pundi.app.ui.report

import id.pundi.app.domain.model.ReportBucket
import id.pundi.app.domain.model.ReportMode
import id.pundi.app.domain.model.ReportRange
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

val LocaleId: Locale = Locale.forLanguageTag("id-ID")

/** Nama bulan lengkap, mis. "November". */
fun monthName(date: LocalDate, locale: Locale = LocaleId): String = date.month.getDisplayName(TextStyle.FULL, locale)

/**
 * Label pemilih periode. Bulanan: "November 2026". Mingguan: "16–22 Nov 2026", lintas bulan
 * "30 Nov–6 Des 2026", lintas tahun "29 Des 2026–4 Jan 2027".
 */
fun periodLabel(mode: ReportMode, range: ReportRange, locale: Locale = LocaleId): String {
    val (s, e) = range.start to range.end
    fun short(d: LocalDate) = d.month.getDisplayName(TextStyle.SHORT, locale)
    return when {
        mode == ReportMode.BULANAN -> "${monthName(s, locale)} ${s.year}"
        s.year != e.year -> "${s.dayOfMonth} ${short(s)} ${s.year}–${e.dayOfMonth} ${short(e)} ${e.year}"
        s.month != e.month -> "${s.dayOfMonth} ${short(s)}–${e.dayOfMonth} ${short(e)} ${e.year}"
        else -> "${s.dayOfMonth}–${e.dayOfMonth} ${short(e)} ${e.year}"
    }
}

private fun groupThousands(v: Long): String = v.toString().reversed().chunked(3).joinToString(".").reversed()

/** Nominal ringkas untuk label batang: 0 = "–", "999", "312rb", "1,2jt", "3jt". Murni Long, bulatan ke bawah. */
fun formatCompact(amount: Long): String = when {
    amount <= 0 -> "–"
    amount < 1_000 -> amount.toString()
    amount < 1_000_000 -> "${amount / 1_000}rb"
    else -> {
        val tenths = amount / 100_000
        val whole = groupThousands(tenths / 10)
        if (tenths % 10 == 0L) "${whole}jt" else "$whole,${tenths % 10}jt"
    }
}

/** Tinggi batang (dp) proporsional terhadap batang terbesar; nol atau tanpa data memakai [minDp]. */
fun barHeightDp(total: Long, max: Long, areaDp: Int = 150, minDp: Int = 4): Int =
    if (max <= 0 || total <= 0) minDp else maxOf(minDp, (total * areaDp / max).toInt())

/** Indeks batang yang memuat [today]; bila tidak ada, batang terbesar (pertama); -1 bila kosong. */
fun highlightIndex(buckets: List<ReportBucket>, today: LocalDate): Int {
    val current = buckets.indexOfFirst { today >= it.range.start && today <= it.range.end }
    if (current >= 0) return current
    val max = buckets.maxOfOrNull { it.total } ?: return -1
    return buckets.indexOfFirst { it.total == max }
}

/** Label bawah batang: Bulanan "1–7" (satu hari: "29"); Mingguan nama hari singkat ("Sen"). */
fun bucketLabel(mode: ReportMode, range: ReportRange, locale: Locale = LocaleId): String = when {
    mode == ReportMode.MINGGUAN -> range.start.dayOfWeek.getDisplayName(TextStyle.SHORT, locale)
    range.start == range.end -> range.start.dayOfMonth.toString()
    else -> "${range.start.dayOfMonth}–${range.end.dayOfMonth}"
}
