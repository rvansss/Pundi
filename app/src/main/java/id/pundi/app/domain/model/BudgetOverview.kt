package id.pundi.app.domain.model

/** Satu baris anggaran kategori pada sebuah periode. [percent] dibulatkan ke bawah, bisa > 100. */
data class BudgetLine(
    val category: Category,
    val limit: Long,
    val spent: Long,
    val percent: Int,
    val status: BudgetStatus,
    /** Kategori diarsipkan tetapi masih punya batas pada periode ini; tetap dihitung agar total jujur. */
    val isArchived: Boolean = false,
)

/**
 * Ringkasan anggaran satu periode. [safePerDay] dihitung dari total batas dikurangi total terpakai
 * pada kategori yang dianggarkan.
 */
data class BudgetOverview(
    val period: BudgetPeriod,
    val lines: List<BudgetLine>,
    val totalLimit: Long,
    val totalSpent: Long,
    val status: BudgetStatus,
    val daysLeft: Int,
    val safePerDay: Long,
)
