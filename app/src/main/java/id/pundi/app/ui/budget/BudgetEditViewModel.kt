package id.pundi.app.ui.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.pundi.app.domain.model.BudgetPeriod
import id.pundi.app.domain.model.Category
import id.pundi.app.domain.repository.BudgetRepository
import id.pundi.app.domain.repository.CategoryRepository
import id.pundi.app.domain.repository.PeriodSettingsRepository
import id.pundi.app.domain.usecase.CopyPreviousPeriodBudgets
import id.pundi.app.domain.usecase.SetBudgetLimit
import id.pundi.app.domain.usecase.SetBudgetLimitResult
import id.pundi.app.domain.usecase.budgetPeriodFor
import id.pundi.app.ui.components.KeypadKey
import id.pundi.app.ui.quickadd.applyKey
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BudgetEditUiState(
    val period: BudgetPeriod? = null,
    val startDay: Int = 1,
    val categories: List<Category> = emptyList(),
    /** Kategori di [categories] yang sedang disembunyikan tetapi masih punya batas periode ini. */
    val archivedIds: Set<String> = emptySet(),
    /** Draf batas per id kategori; kategori tanpa entri = belum diatur (0). */
    val draft: Map<String, Long> = emptyMap(),
    val saving: Boolean = false,
) {
    val total: Long get() = draft.values.sum()
    fun limitOf(categoryId: String): Long = draft[categoryId] ?: 0L
}

sealed interface BudgetEditEvent {
    data object Saved : BudgetEditEvent
    data object SaveFailed : BudgetEditEvent
    data object CopyDone : BudgetEditEvent
    data object CopyEmpty : BudgetEditEvent
}

@HiltViewModel
class BudgetEditViewModel @Inject constructor(
    private val budgets: BudgetRepository,
    private val categories: CategoryRepository,
    private val settings: PeriodSettingsRepository,
    private val setBudgetLimit: SetBudgetLimit,
    private val copyPrevious: CopyPreviousPeriodBudgets,
    private val clock: Clock,
) : ViewModel() {
    private val _uiState = MutableStateFlow(BudgetEditUiState())
    val uiState: StateFlow<BudgetEditUiState> = _uiState.asStateFlow()

    private val _events = Channel<BudgetEditEvent>(Channel.BUFFERED)
    val events: Flow<BudgetEditEvent> = _events.receiveAsFlow()

    /** Batas yang sudah tersimpan; dipakai untuk menentukan kategori yang berubah. */
    private var saved: Map<String, Long> = emptyMap()

    init {
        viewModelScope.launch {
            val startDay = settings.startDay.first()
            val period = budgetPeriodFor(LocalDate.now(clock), startDay)
            saved = budgets.getLimits(period.key)
            val shown = categories.observeAll().first().filter { !it.isArchived || (saved[it.category.id] ?: 0L) > 0L }
            _uiState.value = BudgetEditUiState(
                period, startDay, shown.map { it.category }, shown.filter { it.isArchived }.map { it.category.id }.toSet(), saved,
            )
        }
    }

    fun onKey(categoryId: String, key: KeypadKey) = _uiState.update { s ->
        val next = s.limitOf(categoryId).applyKey(key)
        if (next > SetBudgetLimit.MAX_LIMIT) s else s.copy(draft = s.draft + (categoryId to next))
    }

    fun copyPreviousMonth() {
        val period = _uiState.value.period ?: return
        viewModelScope.launch {
            val count = copyPrevious(period.key)
            if (count == 0) {
                _events.send(BudgetEditEvent.CopyEmpty)
                return@launch
            }
            val before = saved
            saved = budgets.getLimits(period.key)
            // Isian draf yang belum disimpan dipertahankan; kategori yang baru disalin mengisi yang kosong.
            _uiState.update { s ->
                s.copy(draft = saved.filterKeys { it !in before && s.limitOf(it) == 0L } + s.draft)
            }
            _events.send(BudgetEditEvent.CopyDone)
        }
    }

    fun save() {
        val s = _uiState.value
        val period = s.period ?: return
        if (s.saving) return
        _uiState.update { it.copy(saving = true) }
        viewModelScope.launch {
            val changed = s.categories.map { it.id }.filter { s.limitOf(it) != (saved[it] ?: 0L) }
            val ok = changed.all { categoryId ->
                val r = setBudgetLimit(categoryId, period.key, s.limitOf(categoryId))
                r == SetBudgetLimitResult.Saved || r == SetBudgetLimitResult.Removed
            }
            _uiState.update { it.copy(saving = false) }
            _events.send(if (ok) BudgetEditEvent.Saved else BudgetEditEvent.SaveFailed)
        }
    }
}
