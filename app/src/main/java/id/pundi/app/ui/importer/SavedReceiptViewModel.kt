package id.pundi.app.ui.importer

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.pundi.app.domain.model.BudgetLine
import id.pundi.app.domain.model.HistoryItem
import id.pundi.app.domain.repository.HistoryRepository
import id.pundi.app.domain.repository.ImportQueueRepository
import id.pundi.app.domain.usecase.ObserveBudgetOverview
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** [item] null selama memuat atau bila transaksi sudah dihapus; [budget] null bila kategori tanpa anggaran. */
data class SavedReceiptUiState(val item: HistoryItem? = null, val budget: BudgetLine? = null, val pendingCount: Int = 0)

/** D2-06. Sisa anggaran dari periode berjalan; [SavedReceiptUiState.pendingCount] = bukti lain di Kotak Masuk. */
@HiltViewModel
class SavedReceiptViewModel @Inject constructor(
    repository: HistoryRepository,
    observeBudgetOverview: ObserveBudgetOverview,
    queue: ImportQueueRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    val id: String = checkNotNull(savedStateHandle[ID_ARG]) { "Argumen id transaksi wajib ada" }

    val uiState: StateFlow<SavedReceiptUiState> =
        combine(repository.observeItem(id), observeBudgetOverview(), queue.observePendingCount()) { item, overview, pending ->
            SavedReceiptUiState(item, overview.lines.firstOrNull { it.category.id == item?.category?.id }, pending)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SavedReceiptUiState())

    companion object {
        const val ID_ARG = "id"
    }
}
