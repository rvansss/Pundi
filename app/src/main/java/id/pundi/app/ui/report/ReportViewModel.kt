package id.pundi.app.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.pundi.app.domain.model.Report
import id.pundi.app.domain.model.ReportMode
import id.pundi.app.domain.model.ReportRange
import id.pundi.app.domain.usecase.ObserveReport
import id.pundi.app.domain.usecase.nextReportRange
import id.pundi.app.domain.usecase.previousReportRange
import id.pundi.app.domain.usecase.reportRange
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/** [report] null = masih memuat. [canGoNext] false bila rentang berikutnya sepenuhnya setelah hari ini. */
data class ReportUiState(
    val mode: ReportMode,
    val range: ReportRange,
    val canGoNext: Boolean,
    val today: LocalDate,
    val report: Report? = null,
)

@HiltViewModel
class ReportViewModel @Inject constructor(private val observeReport: ObserveReport, private val clock: Clock) : ViewModel() {
    private data class Selection(val mode: ReportMode, val anchor: LocalDate)

    private val selection = MutableStateFlow(Selection(ReportMode.BULANAN, LocalDate.now(clock)))

    private fun stateOf(s: Selection, report: Report? = null): ReportUiState {
        val range = reportRange(s.mode, s.anchor)
        val canGoNext = nextReportRange(s.mode, range).start <= LocalDate.now(clock)
        return ReportUiState(s.mode, range, canGoNext, LocalDate.now(clock), report)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<ReportUiState> = selection
        .flatMapLatest { s -> observeReport(s.mode, s.anchor).map { stateOf(s, it) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), stateOf(selection.value))

    /** Ganti mode dan kembali ke periode berjalan. */
    fun onModeChange(mode: ReportMode) = selection.update { Selection(mode, LocalDate.now(clock)) }

    fun onPrevious() = selection.update { Selection(it.mode, previousReportRange(it.mode, reportRange(it.mode, it.anchor)).start) }

    fun onNext() = selection.update { s ->
        if (!stateOf(s).canGoNext) s else Selection(s.mode, nextReportRange(s.mode, reportRange(s.mode, s.anchor)).start)
    }
}
