package id.pundi.app.domain.usecase

import id.pundi.app.domain.model.DayGroup
import id.pundi.app.domain.model.HistoryItem
import id.pundi.app.domain.model.TransactionType
import id.pundi.app.domain.repository.HistoryRepository
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Riwayat dikelompokkan per hari (hari terbaru dulu) dengan subtotal pengeluaran/pemasukan. */
class ObserveHistory @Inject constructor(
    private val repository: HistoryRepository,
    private val clock: Clock,
) {
    operator fun invoke(): Flow<List<DayGroup>> =
        repository.observeItems().map { groupByDay(it, clock.zone) }
}

/** [items] diasumsikan sudah terurut terbaru dulu; urutan itu dipertahankan di dalam tiap hari. */
fun groupByDay(items: List<HistoryItem>, zone: ZoneId): List<DayGroup> =
    items.groupBy { Instant.ofEpochMilli(it.transaction.occurredAt).atZone(zone).toLocalDate() }
        .map { (date, dayItems) ->
            DayGroup(
                date = date,
                items = dayItems,
                expenseTotal = dayItems.filter { it.transaction.type == TransactionType.EXPENSE }.sumOf { it.transaction.amount },
                incomeTotal = dayItems.filter { it.transaction.type == TransactionType.INCOME }.sumOf { it.transaction.amount },
            )
        }
        .sortedByDescending { it.date }
