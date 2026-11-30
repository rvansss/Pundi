package id.pundi.app.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.pundi.app.domain.model.HistoryItem
import id.pundi.app.domain.repository.HistoryRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Found(val item: HistoryItem) : DetailUiState
    /** Tidak ada atau sudah dihapus (soft delete). */
    data object NotFound : DetailUiState
}

@HiltViewModel
class DetailViewModel @Inject constructor(
    repository: HistoryRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val id: String = checkNotNull(savedStateHandle[ID_ARG]) { "Argumen id transaksi wajib ada" }

    val uiState: StateFlow<DetailUiState> = repository.observeItem(id)
        .map { if (it == null) DetailUiState.NotFound else DetailUiState.Found(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState.Loading)

    companion object {
        const val ID_ARG = "id"
    }
}
