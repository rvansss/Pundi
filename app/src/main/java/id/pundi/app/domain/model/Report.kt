package id.pundi.app.domain.model

import java.time.LocalDate

enum class ReportMode { MINGGUAN, BULANAN }

/** Rentang tanggal laporan, awal dan akhir inklusif. */
data class ReportRange(val start: LocalDate, val end: LocalDate)

/** Satu batang grafik: pengeluaran pada [range] (satu hari untuk Mingguan, satu pekan untuk Bulanan). */
data class ReportBucket(val range: ReportRange, val total: Long)

/** Porsi satu kategori dari total; [percent] dibulatkan ke bawah. */
data class CategoryShare(val category: Category, val total: Long, val percent: Int)

/**
 * Laporan pengeluaran satu rentang. [changePercent] = perubahan terhadap rentang sebelumnya
 * (negatif = lebih hemat), null bila rentang sebelumnya tanpa pengeluaran.
 */
data class Report(
    val mode: ReportMode,
    val range: ReportRange,
    val total: Long,
    val previousTotal: Long,
    val changePercent: Int?,
    val averagePerDay: Long,
    val buckets: List<ReportBucket>,
    val categories: List<CategoryShare>,
)
