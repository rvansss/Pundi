package id.pundi.app.ui.importer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.pundi.app.domain.model.Category
import id.pundi.app.domain.repository.CategoryRepository
import id.pundi.app.domain.repository.ImportSettingsRepository
import id.pundi.app.domain.repository.MerchantRuleRepository
import id.pundi.app.domain.usecase.ApproveImport
import id.pundi.app.domain.usecase.DismissImport
import id.pundi.app.importer.PendingReceipt
import java.time.Clock
import java.time.LocalDateTime
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ConfirmReceiptUiState(
    val amount: Long = 0,
    val confidence: Int = 0,
    val merchant: String? = null,
    val occurredAt: LocalDateTime = LocalDateTime.MIN,
    val note: String = "",
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: String? = null,
    val saving: Boolean = false,
    /** Simpan aturan merchant → kategori saat Simpan (Figma D2-05: aktif secara bawaan). */
    val remember: Boolean = true,
) {
    val canRemember: Boolean get() = !merchant.isNullOrBlank()
    val selectedCategory: Category? get() = categories.firstOrNull { it.id == selectedCategoryId } ?: categories.firstOrNull()
    val canSave: Boolean get() = amount > 0 && selectedCategory != null && !saving
}

sealed interface ConfirmReceiptEvent {
    data class Saved(val transactionId: String) : ConfirmReceiptEvent
    data object Failed : ConfirmReceiptEvent
    /** Tidak ada bukti menunggu (mis. proses dimulai ulang) atau pengguna memilih Abaikan. */
    data object Closed : ConfirmReceiptEvent
}

/** D2-05. Bukti diambil dari [PendingReceipt] (memori); dikosongkan setelah simpan atau Abaikan. */
@HiltViewModel
class ConfirmReceiptViewModel @Inject constructor(
    categoryRepository: CategoryRepository,
    private val approveImport: ApproveImport,
    private val dismissImport: DismissImport,
    private val merchantRules: MerchantRuleRepository,
    settings: ImportSettingsRepository,
    private val pending: PendingReceipt,
    private val clock: Clock,
) : ViewModel() {
    private val receipt = pending.receipt
    private val edits = MutableStateFlow(Edits(note = receipt?.merchant.orEmpty(), categoryId = pending.suggestedCategoryId))
    private val _events = Channel<ConfirmReceiptEvent>(Channel.BUFFERED)
    val events: Flow<ConfirmReceiptEvent> = _events.receiveAsFlow()

    private data class Edits(val note: String, val categoryId: String? = null, val saving: Boolean = false, val remember: Boolean = true)

    val uiState: StateFlow<ConfirmReceiptUiState> =
        combine(categoryRepository.observeActive(), edits) { categories, e ->
            ConfirmReceiptUiState(
                amount = receipt?.amount ?: 0,
                confidence = receipt?.confidence ?: 0,
                merchant = receipt?.merchant,
                occurredAt = receipt?.occurredAt ?: LocalDateTime.now(clock),
                note = e.note,
                categories = categories,
                selectedCategoryId = e.categoryId,
                saving = e.saving,
                remember = e.remember,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ConfirmReceiptUiState())

    init {
        // Bawaan toggle "Ingat" dari Pengaturan Impor; tidak menimpa pilihan pengguna yang sudah berubah.
        viewModelScope.launch {
            val default = runCatching { settings.settings.first().rememberMerchant }.getOrDefault(true)
            edits.update { if (it.remember) it.copy(remember = default) else it }
        }
        if (receipt == null || pending.queueId == null) _events.trySend(ConfirmReceiptEvent.Closed)
    }

    fun onNoteChange(note: String) = edits.let { it.value = it.value.copy(note = note) }

    fun onRememberChange(value: Boolean) = edits.let { it.value = it.value.copy(remember = value) }

    fun onCategorySelected(id: String) = edits.let { it.value = it.value.copy(categoryId = id) }

    fun onIgnore() {
        val queueId = pending.queueId
        pending.clear()
        viewModelScope.launch {
            // Gagal menandai DISMISSED tidak menghalangi menutup layar; item tetap terlihat di Kotak Masuk.
            queueId?.let { runCatching { dismissImport(it) } }
            _events.send(ConfirmReceiptEvent.Closed)
        }
    }

    fun onSave() {
        val state = uiState.value
        val category = state.selectedCategory
        if (!state.canSave || category == null) return
        edits.value = edits.value.copy(saving = true)
        viewModelScope.launch {
            val event = try {
                val queueId = pending.queueId
                val transactionId = queueId?.let { approveImport(it, category.id, state.note) }
                if (transactionId == null) {
                    ConfirmReceiptEvent.Failed
                } else {
                    // Aturan hanya kenyamanan; gagal menyimpannya tidak membatalkan transaksi yang sudah tersimpan.
                    if (state.remember && state.canRemember && receipt?.merchant != null) {
                        runCatching { merchantRules.remember(receipt.merchant, category.id) }
                    }
                    pending.clear()
                    ConfirmReceiptEvent.Saved(transactionId)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                ConfirmReceiptEvent.Failed
            }
            edits.value = edits.value.copy(saving = false)
            _events.send(event)
        }
    }
}
