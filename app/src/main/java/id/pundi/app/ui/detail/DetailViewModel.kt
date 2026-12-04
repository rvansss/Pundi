package id.pundi.app.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.pundi.app.domain.model.HistoryItem
import id.pundi.app.domain.repository.HistoryRepository
import id.pundi.app.domain.usecase.DeleteTransaction
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Found(val item: HistoryItem) : DetailUiState
    /** Tidak ada atau sudah dihapus (soft delete). */
    data object NotFound : DetailUiState
}

sealed interface DetailEvent {
    /** Transaksi di-soft-delete; layar menutup dan menawarkan Urungkan. */
    data class Deleted(val id: String) : DetailEvent
    data object DeleteFailed : DetailEvent
}

@HiltViewModel
class DetailViewModel @Inject constructor(
    repository: HistoryRepository,
    private val deleteTransaction: DeleteTransaction,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val id: String = checkNotNull(savedStateHandle[ID_ARG]) { "Argumen id transaksi wajib ada" }

    val uiState: StateFlow<DetailUiState> = repository.observeItem(id)
        .map { if (it == null) DetailUiState.NotFound else DetailUiState.Found(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState.Loading)

    private val _events = Channel<DetailEvent>(Channel.BUFFERED)
    val events: Flow<DetailEvent> = _events.receiveAsFlow()

    private var deleting = false

    fun onDelete() {
        if (deleting) return
        deleting = true
        viewModelScope.launch {
            try {
                _events.send(if (deleteTransaction(id)) DetailEvent.Deleted(id) else DetailEvent.DeleteFailed)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _events.send(DetailEvent.DeleteFailed)
            } finally {
                deleting = false
            }
        }
    }

    companion object {
        const val ID_ARG = "id"
    }
}
