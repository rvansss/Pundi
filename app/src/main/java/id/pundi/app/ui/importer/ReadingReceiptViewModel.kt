package id.pundi.app.ui.importer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.pundi.app.domain.model.ImportSource
import id.pundi.app.domain.repository.ImportQueueRepository
import id.pundi.app.domain.usecase.SuggestCategory
import id.pundi.app.importer.LabeledReceiptParser
import id.pundi.app.importer.ParsedReceipt
import id.pundi.app.importer.PendingReceipt
import id.pundi.app.importer.PendingShare
import java.time.Clock
import java.time.LocalDateTime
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
    private val queue: ImportQueueRepository,
    private val suggestCategory: SuggestCategory,
    private val clock: Clock,
) : ViewModel() {
    private val _state = MutableStateFlow<ReadingReceiptState>(ReadingReceiptState.Membaca)
    val state: StateFlow<ReadingReceiptState> = _state

    /** Setiap bukti terbaca masuk antrean PENDING; Konfirmasi D2-05 mengubah statusnya. */
    private suspend fun enqueue(receipt: ParsedReceipt) {
        val millis = receipt.occurredAt!!.atZone(clock.zone).toInstant().toEpochMilli()
        val suggestion = runCatching { suggestCategory(receipt.merchant) }.getOrNull()
        val id = queue.enqueue(receipt.amount, receipt.merchant, millis, ImportSource.UNKNOWN, suggestion, receipt.confidence)
        pendingReceipt.offer(receipt, id, suggestion)
    }

    init {
        viewModelScope.launch {
            pendingShare.text.filterNotNull().collect {
                val text = pendingShare.consume() ?: return@collect
                _state.value = ReadingReceiptState.Membaca
                val receipt = withContext(Dispatchers.Default) { LabeledReceiptParser.parse(text) }
                val resolved = receipt?.let { it.copy(occurredAt = it.occurredAt ?: LocalDateTime.now(clock)) }
                resolved?.let { enqueue(it) }
                _state.value = resolved?.let { ReadingReceiptState.Selesai(it) } ?: ReadingReceiptState.TidakTerbaca
            }
        }
    }
}
