package id.pundi.app.domain.usecase

import id.pundi.app.domain.model.BudgetStatus

/**
 * Status anggaran dari [spent] terhadap [limit] (Rupiah penuh). Hitungan bilangan bulat murni,
 * tanpa Double, sehingga tepat di batas 80% dan 100%.
 * Batas ≤ 0 dianggap tidak ada ruang belanja: Terlampaui bila ada pengeluaran, selain itu Aman.
 */
fun budgetStatus(spent: Long, limit: Long): BudgetStatus = when {
    limit <= 0L -> if (spent > 0L) BudgetStatus.TERLAMPAUI else BudgetStatus.AMAN
    spent >= limit -> BudgetStatus.TERLAMPAUI
    spent * 100 >= limit * 80 -> BudgetStatus.WASPADA
    else -> BudgetStatus.AMAN
}

/** Persentase terpakai dibulatkan ke bawah (0 bila [limit] ≤ 0). Bisa > 100 saat terlampaui. */
fun budgetPercent(spent: Long, limit: Long): Int =
    if (limit <= 0L) 0 else (spent * 100 / limit).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
