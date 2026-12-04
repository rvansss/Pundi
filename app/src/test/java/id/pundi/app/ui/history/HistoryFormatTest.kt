package id.pundi.app.ui.history

import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.DayGroup
import id.pundi.app.domain.model.HistoryItem
import id.pundi.app.domain.model.Transaction
import id.pundi.app.domain.model.TransactionType
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class HistoryFormatTest {
    private val hari = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
    private val bulan = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
    private val today = LocalDate.of(2026, 11, 19) // Kamis

    @Test
    fun judulHariIniKemarinDanLain() {
        assertEquals(DayHeader(RelativeDay.Today, "Kam, 19 Nov"), dayHeader(today, today, hari, bulan))
        assertEquals(DayHeader(RelativeDay.Yesterday, "Rab, 18 Nov"), dayHeader(today.minusDays(1), today, hari, bulan))
        assertEquals(DayHeader(RelativeDay.Other, "Sel, 17 Nov"), dayHeader(today.minusDays(2), today, hari, bulan))
    }

    @Test
    fun jamMemakaiTitikDanZonaWaktu() {
        val at = today.atTime(9, 5).atZone(ZoneId.of("Asia/Jakarta")).toInstant().toEpochMilli()
        assertEquals("09.05", formatTime(at, ZoneId.of("Asia/Jakarta")))
        assertEquals("02.05", formatTime(at, ZoneId.of("UTC")))
    }

    private fun group(date: LocalDate, vararg amounts: Pair<Long, TransactionType>): DayGroup {
        val cat = Category("c", "Makan", "restaurant", "#000000")
        val items = amounts.mapIndexed { i, (amount, type) ->
            HistoryItem(Transaction("$date-$i", amount, type, "c", null, 0, 0, 0), cat)
        }
        return DayGroup(date, items, 0, 0)
    }

    @Test
    fun ringkasanBulanHanyaBulanBerjalanDanHanyaPengeluaran() {
        val groups = listOf(
            group(today, 45_000L to TransactionType.EXPENSE, 500_000L to TransactionType.INCOME),
            group(today.minusDays(10), 30_000L to TransactionType.EXPENSE),
            group(LocalDate.of(2026, 10, 31), 99_000L to TransactionType.EXPENSE),
        )
        val summary = summarizeMonth(groups, YearMonth.from(today))
        assertEquals(11, summary.monthNumber)
        assertEquals(75_000L, summary.expenseTotal)
        assertEquals(3, summary.count)
    }

    @Test
    fun ringkasanKosong() {
        assertEquals(MonthSummary(11, 0, 0), summarizeMonth(emptyList(), YearMonth.from(today)))
    }

    @Test
    fun labelBulan_tahunHanyaBilaBukanTahunIni() {
        val penuh = listOf("Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli", "Agustus", "September", "Oktober", "November", "Desember")
        assertEquals("November", monthLabel(YearMonth.of(2026, 11), today, penuh))
        assertEquals("Desember 2025", monthLabel(YearMonth.of(2025, 12), today, penuh))
    }

    @Test
    fun nominalBertanda() {
        assertEquals("-Rp 32.500", formatSigned(32_500, TransactionType.EXPENSE))
        assertEquals("+Rp 500.000", formatSigned(500_000, TransactionType.INCOME))
    }

    @Test
    fun tanggalPenuhSelaluDenganTahun() {
        assertEquals("Rab, 18 Nov 2026", formatFullDate(LocalDate.of(2026, 11, 18), hari, bulan))
    }
}
