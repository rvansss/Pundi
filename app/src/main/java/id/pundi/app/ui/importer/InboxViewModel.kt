package id.pundi.app.ui.importer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.ImportItem
import id.pundi.app.domain.repository.CategoryRepository
import id.pundi.app.domain.repository.ImportQueueRepository
import id.pundi.app.domain.repository.MerchantRuleRepository
import id.pundi.app.domain.usecase.ApproveConfidentImports
import id.pundi.app.domain.usecase.ApproveConfidentImports.Companion.CONFIDENT_THRESHOLD
import id.pundi.app.domain.usecase.ApproveImport
import id.pundi.app.domain.usecase.DismissImport
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Satu kartu di Kotak Masuk. [category] = pilihan pengguna, atau saran bila belum memilih; null = harus dipilih dulu. */
data class InboxRow(val item: ImportItem, val category: Category?) {
    val confident: Boolean get() = category != null && item.confidence >= CONFIDENT_THRESHOLD
    val canApprove: Boolean get() = category != null
}

data class InboxUiState(
    val rows: List<InboxRow> = emptyList(),
    /** Daftar kategori aktif untuk pemilih "+ Pilih". */
    val categories: List<Category> = emptyList(),
) {
    val pendingCount: Int get() = rows.size
    val confidentCount: Int get() = rows.count { it.confident }
}

/** D2-07. Hanya item PENDING; item simpan-otomatis menunggu T-068. */
@HiltViewModel
class InboxViewModel @Inject constructor(
    queue: ImportQueueRepository,
    categoryRepository: CategoryRepository,
    private val approveImport: ApproveImport,
    private val dismissImport: DismissImport,
    private val approveConfidentImports: ApproveConfidentImports,
    private val merchantRules: MerchantRuleRepository,
) : ViewModel() {
    private val chosen = MutableStateFlow<Map<String, String>>(emptyMap())

    val uiState: StateFlow<InboxUiState> =
        combine(queue.observePending(), categoryRepository.observeActive(), chosen) { items, categories, picks ->
            val byId = categories.associateBy { it.id }
            InboxUiState(
                rows = items.map { InboxRow(it, byId[picks[it.id] ?: it.suggestedCategoryId]) },
                categories = categories,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InboxUiState())

    fun onCategoryChosen(itemId: String, categoryId: String) {
        chosen.value = chosen.value + (itemId to categoryId)
    }

    fun onApprove(itemId: String) {
        val row = uiState.value.rows.firstOrNull { it.item.id == itemId } ?: return
        val category = row.category ?: return
        val merchant = row.item.merchant
        val pickedByUser = itemId in chosen.value
        viewModelScope.launch {
            val saved = approveImport(itemId, category.id, merchant)
            // Pilihan manual dianggap koreksi: ingat agar bukti berikutnya dari merchant ini langsung disarankan.
            if (saved != null && pickedByUser && merchant != null) runCatching { merchantRules.remember(merchant, category.id) }
        }
    }

    fun onDismiss(itemId: String) {
        viewModelScope.launch { dismissImport(itemId) }
    }

    /** Menyetujui yang yakin; yang kategorinya baru dipilih pengguna ikut lewat [onApprove], bukan di sini. */
    fun onApproveConfident() {
        viewModelScope.launch { approveConfidentImports() }
    }
}
