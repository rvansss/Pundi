package id.pundi.app.domain.usecase

import id.pundi.app.domain.model.BudgetPeriod
import java.time.LocalDate
import java.time.YearMonth

const val MIN_PERIOD_START_DAY = 1
const val MAX_PERIOD_START_DAY = 28

/** Membatasi tanggal mulai ke 1–28 agar selalu ada di setiap bulan. */
fun coercePeriodStartDay(day: Int): Int = day.coerceIn(MIN_PERIOD_START_DAY, MAX_PERIOD_START_DAY)

/** Periode anggaran yang memuat [date], dengan periode dimulai pada [startDay] tiap bulan. */
fun budgetPeriodFor(date: LocalDate, startDay: Int): BudgetPeriod {
    val day = coercePeriodStartDay(startDay)
    val startMonth = YearMonth.from(date).let { if (date.dayOfMonth >= day) it else it.minusMonths(1) }
    val start = startMonth.atDay(day)
    val end = startMonth.plusMonths(1).atDay(day).minusDays(1)
    return BudgetPeriod(key = startMonth.toString(), start = start, end = end)
}
