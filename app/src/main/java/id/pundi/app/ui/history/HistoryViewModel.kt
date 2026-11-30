package id.pundi.app.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.pundi.app.domain.model.DayGroup
import id.pundi.app.domain.usecase.ObserveHistory
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class HistoryUiState(
    val today: LocalDate,
    val summary: MonthSummary,
    val groups: List<DayGroup> = emptyList(),
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    observeHistory: ObserveHistory,
    private val clock: Clock,
) : ViewModel() {
    private fun emptyState() = LocalDate.now(clock).let { HistoryUiState(it, summarizeMonth(emptyList(), it)) }

    val uiState: StateFlow<HistoryUiState> = observeHistory()
        .map { groups ->
            val today = LocalDate.now(clock)
            HistoryUiState(today, summarizeMonth(groups, today), groups)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyState())
}
