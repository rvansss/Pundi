package id.pundi.app.ui.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.pundi.app.domain.model.ManagedCategory
import id.pundi.app.domain.repository.BudgetRepository
import id.pundi.app.domain.repository.CategoryRepository
import id.pundi.app.domain.repository.PeriodSettingsRepository
import id.pundi.app.domain.usecase.AddCategory
import id.pundi.app.domain.usecase.AddCategoryResult
import id.pundi.app.domain.usecase.ArchiveCategory
import id.pundi.app.domain.usecase.CATEGORY_COLOR_HEXES
import id.pundi.app.domain.usecase.CATEGORY_ICON_KEYS
import id.pundi.app.domain.usecase.ArchiveCategoryResult
import id.pundi.app.domain.usecase.ReorderCategories
import id.pundi.app.domain.usecase.UnarchiveCategory
import id.pundi.app.domain.usecase.budgetPeriodFor
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class KelolaKategoriUiState(
    val active: List<ManagedCategory> = emptyList(),
    val archived: List<ManagedCategory> = emptyList(),
    /** Batas anggaran periode berjalan per id kategori. */
    val limits: Map<String, Long> = emptyMap(),
    /** Sheet "Kategori baru"; null = tertutup. */
    val newCategory: NewCategoryState? = null,
) {
    fun limitOf(categoryId: String): Long = limits[categoryId] ?: 0L
}

enum class NameError { Empty, Duplicate }

data class NewCategoryState(
    val name: String = "",
    val icon: String = CATEGORY_ICON_KEYS.first(),
    val colorHex: String = CATEGORY_COLOR_HEXES.first(),
    val error: NameError? = null,
)

sealed interface KelolaKategoriEvent {
    data object Added : KelolaKategoriEvent
    data object LastActive : KelolaKategoriEvent
}

@HiltViewModel
class KelolaKategoriViewModel @Inject constructor(
    categories: CategoryRepository,
    budgets: BudgetRepository,
    settings: PeriodSettingsRepository,
    private val archiveCategory: ArchiveCategory,
    private val unarchiveCategory: UnarchiveCategory,
    private val reorderCategories: ReorderCategories,
    private val addCategory: AddCategory,
    clock: Clock,
) : ViewModel() {
    @OptIn(ExperimentalCoroutinesApi::class)
    private val limits: Flow<Map<String, Long>> = settings.startDay.flatMapLatest {
        budgets.observeLimits(budgetPeriodFor(LocalDate.now(clock), it).key)
    }

    private val newCategory = MutableStateFlow<NewCategoryState?>(null)

    val uiState: StateFlow<KelolaKategoriUiState> = combine(categories.observeAll(), limits, newCategory) { all, l, n ->
        KelolaKategoriUiState(all.filter { !it.isArchived }, all.filter { it.isArchived }, l, n)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), KelolaKategoriUiState())

    private val _events = Channel<KelolaKategoriEvent>(Channel.BUFFERED)
    val events: Flow<KelolaKategoriEvent> = _events.receiveAsFlow()

    fun onArchive(id: String) {
        viewModelScope.launch {
            if (archiveCategory(id) == ArchiveCategoryResult.LastActive) _events.send(KelolaKategoriEvent.LastActive)
        }
    }

    fun onUnarchive(id: String) {
        viewModelScope.launch { unarchiveCategory(id) }
    }

    fun onReorder(activeIdsInOrder: List<String>) {
        viewModelScope.launch { reorderCategories(activeIdsInOrder) }
    }

    fun onTambahKategori() { newCategory.value = NewCategoryState() }

    fun onDismissNew() { newCategory.value = null }

    fun onNameChange(name: String) = newCategory.update { it?.copy(name = name.take(AddCategory.MAX_NAME_LENGTH), error = null) }

    fun onIconSelected(icon: String) = newCategory.update { it?.copy(icon = icon) }

    fun onColorSelected(hex: String) = newCategory.update { it?.copy(colorHex = hex) }

    fun onSimpanNew() {
        val draft = newCategory.value ?: return
        viewModelScope.launch {
            when (addCategory(draft.name, draft.icon, draft.colorHex)) {
                is AddCategoryResult.Added -> {
                    newCategory.value = null
                    _events.send(KelolaKategoriEvent.Added)
                }
                AddCategoryResult.DuplicateName -> newCategory.update { it?.copy(error = NameError.Duplicate) }
                else -> newCategory.update { it?.copy(error = NameError.Empty) }
            }
        }
    }
}
