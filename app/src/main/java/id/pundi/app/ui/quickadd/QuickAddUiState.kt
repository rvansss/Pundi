package id.pundi.app.ui.quickadd

import id.pundi.app.domain.model.Category

data class QuickAddUiState(
    val amount: Long = 0,
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: String? = null,
    /** Waktu transaksi (epoch millis); default saat layar dibuka. */
    val occurredAt: Long = 0,
    val note: String = "",
) {
    val canSave: Boolean get() = amount > 0 && selectedCategoryId != null
}
