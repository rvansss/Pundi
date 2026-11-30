package id.pundi.app.domain.repository

import id.pundi.app.domain.model.HistoryItem
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    /** Transaksi aktif beserta kategori, terbaru dulu. */
    fun observeItems(): Flow<List<HistoryItem>>
}
