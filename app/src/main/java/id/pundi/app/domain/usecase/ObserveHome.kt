package id.pundi.app.domain.usecase

import id.pundi.app.domain.model.Greeting
import id.pundi.app.domain.model.HomeSummary
import id.pundi.app.domain.repository.HistoryRepository
import java.time.Clock
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

const val HOME_RECENT_COUNT = 3

/** Salam menurut jam: pagi 04–10, siang 11–14, sore 15–17, selain itu malam. */
fun greetingFor(hour: Int): Greeting = when (hour) {
    in 4..10 -> Greeting.PAGI
    in 11..14 -> Greeting.SIANG
    in 15..17 -> Greeting.SORE
    else -> Greeting.MALAM
}

/** Ringkasan Beranda: anggaran periode berjalan, [HOME_RECENT_COUNT] transaksi terakhir, dan salam. */
class ObserveHome @Inject constructor(
    private val budgetOverview: ObserveBudgetOverview,
    private val history: HistoryRepository,
    private val clock: Clock,
) {
    operator fun invoke(): Flow<HomeSummary> = combine(
        budgetOverview(),
        history.observeItems(),
    ) { overview, items ->
        HomeSummary(
            greeting = greetingFor(LocalTime.now(clock).hour),
            budget = overview.takeIf { it.lines.isNotEmpty() },
            recent = items.take(HOME_RECENT_COUNT),
        )
    }
}
