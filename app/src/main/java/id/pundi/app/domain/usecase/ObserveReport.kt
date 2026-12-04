package id.pundi.app.domain.usecase

import id.pundi.app.domain.model.Report
import id.pundi.app.domain.model.ReportMode
import id.pundi.app.domain.repository.HistoryRepository
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Laporan pengeluaran untuk rentang yang memuat [anchor]; ikut berubah saat transaksi berubah. */
class ObserveReport @Inject constructor(
    private val history: HistoryRepository,
    private val clock: Clock,
) {
    operator fun invoke(mode: ReportMode, anchor: LocalDate): Flow<Report> =
        history.observeItems().map { buildReport(it, mode, anchor, LocalDate.now(clock), clock.zone) }
}
