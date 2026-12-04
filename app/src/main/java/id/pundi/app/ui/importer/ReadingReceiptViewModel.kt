package id.pundi.app.ui.importer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.pundi.app.importer.LabeledReceiptParser
import id.pundi.app.importer.ParsedReceipt
import id.pundi.app.importer.PendingReceipt
import id.pundi.app.importer.PendingShare
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface ReadingReceiptState {
    data object Membaca : ReadingReceiptState

    data class Selesai(val receipt: ParsedReceipt) : ReadingReceiptState

    data object TidakTerbaca : ReadingReceiptState
}

/** Mengamati [PendingShare]; isi bukti tidak pernah dicatat ke log dan hanya hasil parse yang disimpan di state. */
@HiltViewModel
class ReadingReceiptViewModel @Inject constructor(
    private val pendingShare: PendingShare,
    private val pendingReceipt: PendingReceipt,
) : ViewModel() {
    private val _state = MutableStateFlow<ReadingReceiptState>(ReadingReceiptState.Membaca)
    val state: StateFlow<ReadingReceiptState> = _state

    init {
        viewModelScope.launch {
            pendingShare.text.filterNotNull().collect {
                val text = pendingShare.consume() ?: return@collect
                _state.value = ReadingReceiptState.Membaca
                val receipt = withContext(Dispatchers.Default) { LabeledReceiptParser.parse(text) }
                receipt?.let { pendingReceipt.offer(it) }
                _state.value = receipt?.let { ReadingReceiptState.Selesai(it) } ?: ReadingReceiptState.TidakTerbaca
            }
        }
    }
}
