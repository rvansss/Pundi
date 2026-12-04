package id.pundi.app.domain.model

import java.time.LocalDate

/**
 * Satu periode anggaran. [start] dan [end] inklusif. [key] = "YYYY-MM" dari bulan tempat periode
 * dimulai (periode 25 Jan–24 Feb berkunci "2027-01").
 */
data class BudgetPeriod(val key: String, val start: LocalDate, val end: LocalDate)
