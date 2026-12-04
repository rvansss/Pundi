package id.pundi.app.ui.report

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
