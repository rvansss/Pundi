package id.pundi.app.ui.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.pundi.app.domain.model.BudgetOverview
import id.pundi.app.domain.usecase.ObserveBudgetOverview
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** [overview] null = masih memuat. Tanpa baris anggaran = keadaan kosong. */
data class BudgetUiState(val overview: BudgetOverview? = null) {
    val isEmpty: Boolean get() = overview != null && overview.lines.isEmpty()
}

@HiltViewModel
class BudgetViewModel @Inject constructor(observeBudgetOverview: ObserveBudgetOverview) : ViewModel() {
    val uiState: StateFlow<BudgetUiState> = observeBudgetOverview()
        .map { BudgetUiState(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BudgetUiState())
}
