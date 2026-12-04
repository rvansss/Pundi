package id.pundi.app.domain.usecase

import id.pundi.app.util.safePerDay
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Hari tersisa pada periode, termasuk hari ini. [periodEnd] adalah hari terakhir periode (inklusif).
 * Hari terakhir = 1; setelah periode berakhir = 0.
 */
fun daysLeftInPeriod(today: LocalDate, periodEnd: LocalDate): Int =
    (ChronoUnit.DAYS.between(today, periodEnd) + 1).coerceIn(0, Int.MAX_VALUE.toLong()).toInt()

/**
 * Batas aman per hari = max(0, [limit] − [spent]) ÷ hari tersisa, dibulatkan ke bawah ke Rp 1.000.
 * Sisa negatif (terlampaui) atau periode sudah berakhir menghasilkan 0.
 */
fun safeDailyLimit(limit: Long, spent: Long, today: LocalDate, periodEnd: LocalDate): Long =
    safePerDay(limit - spent, daysLeftInPeriod(today, periodEnd))
