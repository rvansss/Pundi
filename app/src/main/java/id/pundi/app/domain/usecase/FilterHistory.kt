package id.pundi.app.domain.usecase

import id.pundi.app.domain.model.HistoryItem
import id.pundi.app.domain.model.TransactionSource

/**
 * Menyaring riwayat. [query] dicocokkan (tanpa membedakan huruf besar/kecil, spasi tepi diabaikan)
 * dengan catatan atau nama kategori; [categoryId] null = semua kategori; [source] null = semua sumber. Urutan input dipertahankan.
 */
fun filterItems(items: List<HistoryItem>, query: String, categoryId: String?, source: TransactionSource? = null): List<HistoryItem> {
    val q = query.trim()
    return items.filter { item ->
        (categoryId == null || item.category.id == categoryId) &&
            (source == null || item.transaction.source == source) &&
            (q.isEmpty() ||
                item.transaction.note?.contains(q, ignoreCase = true) == true ||
                item.category.name.contains(q, ignoreCase = true))
    }
}
