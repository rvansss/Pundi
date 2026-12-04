package id.pundi.app.ui.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.pundi.app.domain.model.Category
import id.pundi.app.domain.repository.CategoryRepository
import id.pundi.app.domain.repository.HistoryRepository
import id.pundi.app.domain.usecase.UpdateTransaction
import id.pundi.app.domain.usecase.UpdateTransactionResult
import id.pundi.app.ui.components.KeypadKey
import id.pundi.app.ui.detail.DetailViewModel
import id.pundi.app.ui.quickadd.applyKey
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditUiState(
    val loaded: Boolean = false,
    /** Transaksi tidak ada atau sudah dihapus. */
    val notFound: Boolean = false,
    val amount: Long = 0,
    /** Kategori aktif, ditambah kategori transaksi ini bila sudah diarsipkan/dihapus. */
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: String? = null,
    val occurredAt: Long = 0,
    val note: String = "",
) {
    val canSave: Boolean get() = loaded && amount > 0 && selectedCategoryId != null
}

sealed interface EditEvent {
    data object Saved : EditEvent
    data object Failed : EditEvent
}

private data class EditInput(val amount: Long, val categoryId: String, val occurredAt: Long, val note: String)

@HiltViewModel
class EditTransactionViewModel @Inject constructor(
    history: HistoryRepository,
    categoryRepository: CategoryRepository,
    private val updateTransaction: UpdateTransaction,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val id: String = checkNotNull(savedStateHandle[DetailViewModel.ID_ARG]) { "Argumen id transaksi wajib ada" }

    private val input = MutableStateFlow<EditInput?>(null)
    private val missing = MutableStateFlow(false)
    private val originalCategory = MutableStateFlow<Category?>(null)

    init {
        viewModelScope.launch {
            val item = history.observeItem(id).first()
            if (item == null) {
                missing.value = true
            } else {
                originalCategory.value = item.category
                input.value = EditInput(
                    amount = item.transaction.amount,
                    categoryId = item.category.id,
                    occurredAt = item.transaction.occurredAt,
                    note = item.transaction.note.orEmpty(),
                )
            }
        }
    }

    val uiState: StateFlow<EditUiState> =
        combine(categoryRepository.observeActive(), input, missing, originalCategory) { active, input, missing, original ->
            when {
                missing -> EditUiState(notFound = true)
                input == null -> EditUiState()
                else -> EditUiState(
                    loaded = true,
                    amount = input.amount,
                    categories = if (original != null && active.none { it.id == original.id }) active + original else active,
                    selectedCategoryId = input.categoryId,
                    occurredAt = input.occurredAt,
                    note = input.note,
                )
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EditUiState())

    private val _events = Channel<EditEvent>(Channel.BUFFERED)
    val events: Flow<EditEvent> = _events.receiveAsFlow()

    private var saving = false

    fun onKey(key: KeypadKey) = edit { it.copy(amount = it.amount.applyKey(key)) }

    fun onCategorySelected(categoryId: String) = edit { it.copy(categoryId = categoryId) }

    fun onDateChanged(occurredAt: Long) = edit { it.copy(occurredAt = occurredAt) }

    fun onNoteChanged(note: String) = edit { it.copy(note = note) }

    private fun edit(transform: (EditInput) -> EditInput) = input.update { it?.let(transform) }

    fun onSave() {
        val current = input.value
        if (current == null || current.amount <= 0 || saving) return
        saving = true
        viewModelScope.launch {
            try {
                val result = updateTransaction(id, current.amount, current.categoryId, current.occurredAt, current.note)
                _events.send(if (result is UpdateTransactionResult.Success) EditEvent.Saved else EditEvent.Failed)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _events.send(EditEvent.Failed)
            } finally {
                saving = false
            }
        }
    }
}
