package id.pundi.app.domain.model

enum class Greeting { PAGI, SIANG, SORE, MALAM }

/**
 * Data Beranda. [budget] null = belum ada anggaran periode ini (hero memakai keadaan kosong).
 * [recent] adalah transaksi terakhir, terbaru dulu.
 */
data class HomeSummary(
    val greeting: Greeting,
    val budget: BudgetOverview?,
    val recent: List<HistoryItem>,
)
