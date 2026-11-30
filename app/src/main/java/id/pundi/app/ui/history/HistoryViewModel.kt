package id.pundi.app.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.DayGroup
import id.pundi.app.domain.usecase.ObserveHistory
import id.pundi.app.domain.usecase.filterItems
import id.pundi.app.domain.usecase.groupByDay
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HistoryUiState(
    val today: LocalDate,
    val summary: MonthSummary,
    val groups: List<DayGroup> = emptyList(),
    val query: String = "",
    val selectedCategoryId: String? = null,
    /** Kategori yang muncul di riwayat, untuk pilihan filter. */
    val categoryOptions: List<Category> = emptyList(),
) {
    val hasActiveFilter: Boolean get() = query.isNotBlank() || selectedCategoryId != null
}

@HiltViewModel
class HistoryViewModel @Inject constructor(
    observeHistory: ObserveHistory,
    private val clock: Clock,
) : ViewModel() {
    private fun emptyState() = LocalDate.now(clock).let { HistoryUiState(it, summarizeMonth(emptyList(), it)) }

    private val query = MutableStateFlow("")
    private val categoryId = MutableStateFlow<String?>(null)

    val uiState: StateFlow<HistoryUiState> = combine(observeHistory(), query, categoryId) { groups, q, cat ->
        val today = LocalDate.now(clock)
        val all = groups.flatMap { it.items }
        val filtered = groupByDay(filterItems(all, q, cat), clock.zone)
        HistoryUiState(
            today = today,
            summary = summarizeMonth(filtered, today),
            groups = filtered,
            query = q,
            selectedCategoryId = cat,
            categoryOptions = all.map { it.category }.distinctBy { it.id }.sortedBy { it.name },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyState())

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onCategorySelected(id: String?) {
        categoryId.value = id
    }
}
