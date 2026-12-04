package id.pundi.app.domain.model

import java.time.LocalDate

data class HistoryItem(val transaction: Transaction, val category: Category)

/** Transaksi pada satu hari (zona waktu perangkat) beserta subtotalnya. */
data class DayGroup(
    val date: LocalDate,
    val items: List<HistoryItem>,
    val expenseTotal: Long,
    val incomeTotal: Long,
)
