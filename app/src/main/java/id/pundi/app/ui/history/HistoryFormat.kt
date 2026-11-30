package id.pundi.app.ui.history

import id.pundi.app.domain.model.DayGroup
import id.pundi.app.domain.model.TransactionType
import id.pundi.app.ui.quickadd.dateLabel
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

enum class RelativeDay { Today, Yesterday, Other }

/** Judul grup hari: [text] = "Kam, 19 Nov"; [relative] menentukan awalan "Hari ini · " / "Kemarin · ". */
data class DayHeader(val relative: RelativeDay, val text: String)

fun dayHeader(date: LocalDate, today: LocalDate, dayNames: List<String>, monthNames: List<String>): DayHeader {
    val relative = when (date) {
        today -> RelativeDay.Today
        today.minusDays(1) -> RelativeDay.Yesterday
        else -> RelativeDay.Other
    }
    val text = "${dayNames[date.dayOfWeek.value - 1]}, ${dateLabel(date, today, monthNames).text}"
    return DayHeader(relative, text)
}

/** Jam transaksi, format "12.41" (titik, bukan titik dua, mengikuti Figma). */
fun formatTime(epochMillis: Long, zone: ZoneId): String {
    val t = Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalTime()
    return "%02d.%02d".format(t.hour, t.minute)
}

/** Ringkasan satu bulan: total pengeluaran dan jumlah transaksi (semua tipe) pada [month]. */
data class MonthSummary(val monthNumber: Int, val expenseTotal: Long, val count: Int)

fun summarizeMonth(groups: List<DayGroup>, month: YearMonth): MonthSummary {
    val inMonth = groups.filter { YearMonth.from(it.date) == month }
    return MonthSummary(
        monthNumber = month.monthValue,
        expenseTotal = inMonth.sumOf { day ->
            day.items.filter { it.transaction.type == TransactionType.EXPENSE }.sumOf { it.transaction.amount }
        },
        count = inMonth.sumOf { it.items.size },
    )
}

/** "November"; tahun ikut ditulis bila bukan tahun ini ("Desember 2025"). [monthNames] = nama bulan lengkap. */
fun monthLabel(month: YearMonth, today: LocalDate, monthNames: List<String>): String {
    val name = monthNames[month.monthValue - 1]
    return if (month.year == today.year) name else "$name ${month.year}"
}
