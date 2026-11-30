package id.pundi.app.ui.quickadd

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.pundi.app.domain.repository.CategoryRepository
import id.pundi.app.domain.usecase.AddTransaction
import id.pundi.app.domain.usecase.AddTransactionResult
import id.pundi.app.ui.components.KeypadKey
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Kejadian sekali-pakai untuk layar. */
sealed interface QuickAddEvent {
    data object Saved : QuickAddEvent
    data object Failed : QuickAddEvent
}

/** Input pengguna yang belum tergabung dengan daftar kategori dari database. */
private data class Input(
    val amount: Long,
    val selectedCategoryId: String?,
    val occurredAt: Long,
    val note: String,
)

@HiltViewModel
class QuickAddViewModel @Inject constructor(
    categoryRepository: CategoryRepository,
    private val addTransaction: AddTransaction,
    clock: Clock,
) : ViewModel() {
    private val input = MutableStateFlow(
        Input(amount = 0, selectedCategoryId = null, occurredAt = clock.millis(), note = ""),
    )

    val uiState: StateFlow<QuickAddUiState> =
        combine(categoryRepository.observeActive(), input) { categories, input ->
            // Kategori pertama terpilih otomatis agar Quick Add cukup ≤ 3 ketukan.
            val selected = input.selectedCategoryId?.takeIf { id -> categories.any { it.id == id } }
                ?: categories.firstOrNull()?.id
            QuickAddUiState(input.amount, categories, selected, input.occurredAt, input.note)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), QuickAddUiState(occurredAt = input.value.occurredAt))

    private val _events = Channel<QuickAddEvent>(Channel.BUFFERED)
    val events: Flow<QuickAddEvent> = _events.receiveAsFlow()

    private var saving = false

    fun onKey(key: KeypadKey) = input.update { it.copy(amount = it.amount.applyKey(key)) }

    fun onCategorySelected(id: String) = input.update { it.copy(selectedCategoryId = id) }

    fun onDateChanged(occurredAt: Long) = input.update { it.copy(occurredAt = occurredAt) }

    fun onNoteChanged(note: String) = input.update { it.copy(note = note) }

    fun onSave() {
        val state = uiState.value
        val categoryId = state.selectedCategoryId
        if (!state.canSave || categoryId == null || saving) return
        saving = true
        viewModelScope.launch {
            try {
                val result = addTransaction(
                    amount = state.amount,
                    categoryId = categoryId,
                    occurredAt = state.occurredAt,
                    note = state.note,
                )
                _events.send(if (result is AddTransactionResult.Success) QuickAddEvent.Saved else QuickAddEvent.Failed)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _events.send(QuickAddEvent.Failed)
            } finally {
                saving = false
            }
        }
    }
}
