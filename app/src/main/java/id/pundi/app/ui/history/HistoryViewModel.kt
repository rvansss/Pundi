package id.pundi.app.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.DayGroup
import id.pundi.app.domain.usecase.ObserveHistory
import id.pundi.app.domain.model.TransactionSource
import id.pundi.app.domain.usecase.filterItems
import id.pundi.app.domain.usecase.groupByDay
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HistoryUiState(
    val today: LocalDate,
    val selectedMonth: YearMonth,
    /** Bulan yang punya transaksi ditambah bulan berjalan, terbaru dulu. */
    val monthOptions: List<YearMonth>,
    val summary: MonthSummary,
    val groups: List<DayGroup> = emptyList(),
    val query: String = "",
    val selectedCategoryId: String? = null,
    val selectedSource: TransactionSource? = null,
    /** Kategori yang muncul di riwayat, untuk pilihan filter. */
    val categoryOptions: List<Category> = emptyList(),
) {
    val hasActiveFilter: Boolean get() = query.isNotBlank() || selectedCategoryId != null || selectedSource != null

    /** Bulan terpilih belum punya transaksi dan tidak ada pencarian/filter yang bisa menjelaskannya (Figma D2-21). */
    val showEmptyState: Boolean get() = groups.isEmpty() && !hasActiveFilter
}

@HiltViewModel
class HistoryViewModel @Inject constructor(
    observeHistory: ObserveHistory,
    private val clock: Clock,
) : ViewModel() {
    private fun emptyState() = LocalDate.now(clock).let {
        val month = YearMonth.from(it)
        HistoryUiState(it, month, listOf(month), summarizeMonth(emptyList(), month))
    }

    private val query = MutableStateFlow("")
    private val categoryId = MutableStateFlow<String?>(null)
    private val source = MutableStateFlow<TransactionSource?>(null)
    /** null = ikut bulan berjalan. */
    private val month = MutableStateFlow<YearMonth?>(null)

    val uiState: StateFlow<HistoryUiState> = combine(observeHistory(), query, categoryId, source, month) { groups, q, cat, src, picked ->
        val today = LocalDate.now(clock)
        val selected = picked ?: YearMonth.from(today)
        val all = groups.flatMap { it.items }
        val filtered = groupByDay(filterItems(all, q, cat, src), clock.zone).filter { YearMonth.from(it.date) == selected }
        HistoryUiState(
            today = today,
            selectedMonth = selected,
            monthOptions = (groups.map { YearMonth.from(it.date) } + YearMonth.from(today)).distinct().sortedDescending(),
            summary = summarizeMonth(filtered, selected),
            groups = filtered,
            query = q,
            selectedCategoryId = cat,
            selectedSource = src,
            categoryOptions = all.map { it.category }.distinctBy { it.id }.sortedBy { it.name },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyState())

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onCategorySelected(id: String?) {
        categoryId.value = id
    }

    fun onSourceSelected(value: TransactionSource?) {
        source.value = value
    }

    fun onMonthSelected(value: YearMonth) {
        month.value = value
    }
}
