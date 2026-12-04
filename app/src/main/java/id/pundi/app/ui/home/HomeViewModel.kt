package id.pundi.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.pundi.app.domain.model.BudgetOverview
import id.pundi.app.domain.model.HomeSummary
import id.pundi.app.domain.usecase.ObserveHome
import java.time.Clock
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** [summary] null = masih memuat. [zone] dipakai untuk jam transaksi. */
data class HomeUiState(val summary: HomeSummary? = null, val zone: ZoneId = ZoneId.systemDefault())

/** Sisa anggaran periode, tidak pernah negatif. */
val BudgetOverview.remaining: Long get() = (totalLimit - totalSpent).coerceAtLeast(0)

/** Porsi terpakai untuk progress hero, 0f..1f. */
val BudgetOverview.spentFraction: Float
    get() = if (totalLimit <= 0) 0f else (totalSpent.toFloat() / totalLimit).coerceIn(0f, 1f)

@HiltViewModel
class HomeViewModel @Inject constructor(observeHome: ObserveHome, clock: Clock) : ViewModel() {
    val uiState: StateFlow<HomeUiState> = observeHome()
        .map { HomeUiState(it, clock.zone) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState(zone = clock.zone))
}
