package id.pundi.app.ui.quickadd

import java.time.LocalDate

private val BulanSingkat = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")

data class DateLabel(val isToday: Boolean, val text: String)

/** "19 Nov"; tahun ikut ditulis bila bukan tahun ini ("19 Nov 2025"). Nama bulan tidak bergantung locale perangkat. */
fun dateLabel(date: LocalDate, today: LocalDate): DateLabel {
    val dayMonth = "${date.dayOfMonth} ${BulanSingkat[date.monthValue - 1]}"
    val text = if (date.year == today.year) dayMonth else "$dayMonth ${date.year}"
    return DateLabel(isToday = date == today, text = text)
}
