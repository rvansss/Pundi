package id.pundi.app.domain.usecase

import id.pundi.app.domain.model.CategoryShare
import id.pundi.app.domain.model.HistoryItem
import id.pundi.app.domain.model.Report
import id.pundi.app.domain.model.ReportBucket
import id.pundi.app.domain.model.ReportMode
import id.pundi.app.domain.model.ReportRange
import id.pundi.app.domain.model.TransactionType
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

/** Mingguan = Senin–Minggu yang memuat [anchor]; Bulanan = bulan kalender yang memuat [anchor]. */
fun reportRange(mode: ReportMode, anchor: LocalDate): ReportRange = when (mode) {
    ReportMode.MINGGUAN -> {
        val start = anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        ReportRange(start, start.plusDays(6))
    }
    ReportMode.BULANAN -> YearMonth.from(anchor).let { ReportRange(it.atDay(1), it.atEndOfMonth()) }
}

/** Rentang sebelumnya dengan jenis yang sama (pekan lalu atau bulan lalu). */
fun previousReportRange(mode: ReportMode, range: ReportRange): ReportRange =
    reportRange(mode, range.start.minusDays(1))

/** Rentang berikutnya dengan jenis yang sama. */
fun nextReportRange(mode: ReportMode, range: ReportRange): ReportRange =
    reportRange(mode, range.end.plusDays(1))

/**
 * Laporan pengeluaran (hanya EXPENSE) untuk rentang yang memuat [anchor].
 * Batang: Mingguan = 7 hari; Bulanan = pekan tanggal 1–7, 8–14, 15–21, 22–28, 29–akhir bulan.
 * Rata-rata per hari dibagi hari yang sudah berjalan bila [today] ada di dalam rentang, selain itu panjang rentang.
 */
fun buildReport(
    items: List<HistoryItem>,
    mode: ReportMode,
    anchor: LocalDate,
    today: LocalDate,
    zone: ZoneId,
): Report {
    val range = reportRange(mode, anchor)
    val previous = previousReportRange(mode, range)
    val expenses = items.filter { it.transaction.type == TransactionType.EXPENSE }
        .map { it to Instant.ofEpochMilli(it.transaction.occurredAt).atZone(zone).toLocalDate() }

    fun inRange(r: ReportRange) = expenses.filter { (_, date) -> date >= r.start && date <= r.end }
    val current = inRange(range)
    val total = current.sumOf { it.first.transaction.amount }
    val previousTotal = inRange(previous).sumOf { it.first.transaction.amount }

    val buckets = bucketRanges(mode, range).map { b ->
        ReportBucket(b, current.filter { (_, d) -> d >= b.start && d <= b.end }.sumOf { it.first.transaction.amount })
    }
    val categories = current.groupBy { it.first.category }
        .map { (category, rows) ->
            val sum = rows.sumOf { it.first.transaction.amount }
            CategoryShare(category, sum, if (total > 0) (sum * 100 / total).toInt() else 0)
        }
        .sortedByDescending { it.total }

    val daysCounted = if (today in range.start..range.end) {
        ChronoUnit.DAYS.between(range.start, today) + 1
    } else {
        ChronoUnit.DAYS.between(range.start, range.end) + 1
    }
    return Report(
        mode = mode,
        range = range,
        total = total,
        previousTotal = previousTotal,
        changePercent = if (previousTotal > 0) percentChange(total, previousTotal) else null,
        averagePerDay = total / daysCounted,
        buckets = buckets,
        categories = categories,
    )
}

private fun bucketRanges(mode: ReportMode, range: ReportRange): List<ReportRange> = when (mode) {
    ReportMode.MINGGUAN -> (0L..6L).map { ReportRange(range.start.plusDays(it), range.start.plusDays(it)) }
    ReportMode.BULANAN -> generateSequence(range.start) { it.plusDays(7) }
        .takeWhile { it <= range.end }
        .map { s -> ReportRange(s, minOf(s.plusDays(6), range.end)) }
        .toList()
}

/** Persentase perubahan dibulatkan ke terdekat (setengah menjauhi nol), bilangan bulat murni. */
private fun percentChange(current: Long, previous: Long): Int {
    val diff = (current - previous) * 100
    val half = previous / 2
    return ((if (diff >= 0) diff + half else diff - half) / previous).toInt()
}
