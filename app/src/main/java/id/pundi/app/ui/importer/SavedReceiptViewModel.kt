package id.pundi.app.ui.importer

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.pundi.app.domain.model.HistoryItem
import id.pundi.app.domain.repository.HistoryRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/** D2-06. Item null selama memuat atau bila transaksi sudah dihapus; layar tetap menampilkan judul sukses. */
@HiltViewModel
class SavedReceiptViewModel @Inject constructor(
    repository: HistoryRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    val id: String = checkNotNull(savedStateHandle[ID_ARG]) { "Argumen id transaksi wajib ada" }

    val item: StateFlow<HistoryItem?> = repository.observeItem(id)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    companion object {
        const val ID_ARG = "id"
    }
}
