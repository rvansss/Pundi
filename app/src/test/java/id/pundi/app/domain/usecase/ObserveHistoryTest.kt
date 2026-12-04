package id.pundi.app.domain.usecase

import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.HistoryItem
import id.pundi.app.domain.model.Transaction
import id.pundi.app.domain.model.TransactionType
import id.pundi.app.domain.repository.HistoryRepository
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ObserveHistoryTest {
    private val wib = ZoneId.of("Asia/Jakarta")
    private val category = Category("c1", "Makan & Minum", "restaurant", "#DDE8DC")

    private fun item(id: String, date: LocalDate, hour: Int, minute: Int, amount: Long, type: TransactionType = TransactionType.EXPENSE): HistoryItem {
        val at = date.atTime(hour, minute).atZone(wib).toInstant().toEpochMilli()
        return HistoryItem(Transaction(id, amount, type, "c1", null, at, at, at), category)
    }

    private val d19 = LocalDate.of(2026, 11, 19)
    private val d18 = LocalDate.of(2026, 11, 18)

    @Test
    fun kelompokPerHari_hariTerbaruDulu_urutanDalamHariDipertahankan() {
        val items = listOf(
            item("a", d19, 19, 0, 45_000),
            item("b", d19, 8, 0, 15_000),
            item("c", d18, 12, 0, 30_000),
        )
        val groups = groupByDay(items, wib)
        assertEquals(listOf(d19, d18), groups.map { it.date })
        assertEquals(listOf("a", "b"), groups[0].items.map { it.transaction.id })
        assertEquals(60_000L, groups[0].expenseTotal)
        assertEquals(30_000L, groups[1].expenseTotal)
    }

    @Test
    fun batasTengahMalamMengikutiZonaWaktu() {
        // 23:59 dan 00:01 WIB berbeda hari walau berselang 2 menit.
        val items = listOf(item("late", d19, 0, 1, 10_000), item("early", d18, 23, 59, 20_000))
        val groups = groupByDay(items, wib)
        assertEquals(listOf(d19, d18), groups.map { it.date })
        // Di UTC, keduanya jatuh pada hari yang sama (18 Nov).
        assertEquals(1, groupByDay(items, ZoneId.of("UTC")).size)
    }

    @Test
    fun subtotalMemisahkanPengeluaranDanPemasukan() {
        val items = listOf(
            item("a", d19, 10, 0, 45_000),
            item("b", d19, 9, 0, 500_000, TransactionType.INCOME),
        )
        val day = groupByDay(items, wib).single()
        assertEquals(45_000L, day.expenseTotal)
        assertEquals(500_000L, day.incomeTotal)
    }

    @Test
    fun tanpaTransaksi_kosong() {
        assertTrue(groupByDay(emptyList(), wib).isEmpty())
    }

    @Test
    fun useCaseMemakaiZonaDariClock() = runBlocking {
        val repo = object : HistoryRepository {
            override fun observeItems(): Flow<List<HistoryItem>> = flowOf(listOf(item("a", d19, 0, 1, 10_000)))
            override fun observeItem(id: String): Flow<HistoryItem?> = flowOf(null)
        }
        val groups = ObserveHistory(repo, Clock.system(wib))().first()
        assertEquals(d19, groups.single().date)
    }
}
