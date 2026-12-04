package id.pundi.app.domain.usecase

import id.pundi.app.domain.model.Category
import id.pundi.app.domain.model.HistoryItem
import id.pundi.app.domain.model.ReportMode
import id.pundi.app.domain.model.ReportRange
import id.pundi.app.domain.model.Transaction
import id.pundi.app.domain.model.TransactionType
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BuildReportTest {
    private val zone = ZoneOffset.UTC
    private val makan = Category("c1", "Makan", "restaurant", "#DDE8DC")
    private val transport = Category("c2", "Transport", "directions_car", "#F6EBD8")
    private val today = LocalDate.of(2026, 11, 19)

    private fun d(y: Int, m: Int, day: Int) = LocalDate.of(y, m, day)

    private fun tx(date: LocalDate, amount: Long, c: Category = makan, type: TransactionType = TransactionType.EXPENSE, hour: Int = 12) =
        HistoryItem(
            Transaction("t$date$amount$hour", amount, type, c.id, null, date.atTime(hour, 0).toInstant(zone).toEpochMilli(), 0, 0),
            c,
        )

    private fun report(items: List<HistoryItem>, mode: ReportMode = ReportMode.BULANAN, anchor: LocalDate = today) =
        buildReport(items, mode, anchor, today, zone)

    @Test fun rentangBulanan_bulanKalender_danSebelumnya() {
        assertEquals(ReportRange(d(2026, 11, 1), d(2026, 11, 30)), reportRange(ReportMode.BULANAN, today))
        assertEquals(
            ReportRange(d(2026, 10, 1), d(2026, 10, 31)),
            previousReportRange(ReportMode.BULANAN, reportRange(ReportMode.BULANAN, today)),
        )
        assertEquals(
            ReportRange(d(2027, 1, 1), d(2027, 1, 31)),
            nextReportRange(ReportMode.BULANAN, reportRange(ReportMode.BULANAN, d(2026, 12, 15))),
        )
    }

    @Test fun rentangMingguan_seninSampaiMinggu_lintasBulan() {
        // 19 Nov 2026 hari Kamis → Senin 16 s.d. Minggu 22
        assertEquals(ReportRange(d(2026, 11, 16), d(2026, 11, 22)), reportRange(ReportMode.MINGGUAN, today))
        assertEquals(ReportRange(d(2026, 11, 16), d(2026, 11, 22)), reportRange(ReportMode.MINGGUAN, d(2026, 11, 22)))
        assertEquals(ReportRange(d(2026, 11, 30), d(2026, 12, 6)), reportRange(ReportMode.MINGGUAN, d(2026, 12, 2)))
    }

    @Test fun total_hanyaPengeluaranDalamRentang_pemasukanDanBulanLainDiabaikan() {
        val r = report(
            listOf(
                tx(d(2026, 11, 1), 100_000), tx(d(2026, 11, 30), 50_000),
                tx(d(2026, 11, 10), 999_000, type = TransactionType.INCOME),
                tx(d(2026, 10, 31), 80_000), tx(d(2026, 12, 1), 70_000),
            ),
        )
        assertEquals(150_000L, r.total)
        assertEquals(80_000L, r.previousTotal)
    }

    @Test fun batasTengahMalam_mengikutiZonaWaktu() {
        val late = tx(d(2026, 11, 30), 10_000, hour = 23)
        assertEquals(10_000L, report(listOf(late)).total)
        // Pukul 23:00 UTC = 06:00 WIB hari berikutnya → masuk Desember bila zona WIB.
        val wib = buildReport(listOf(late), ReportMode.BULANAN, today, today, ZoneOffset.ofHours(7))
        assertEquals(0L, wib.total)
    }

    @Test fun perubahanPersen_lebihHematNegatif_lebihBorosPositif_tanpaPembandingNull() {
        val hemat = report(listOf(tx(d(2026, 10, 5), 1_000_000), tx(d(2026, 11, 5), 880_000)))
        assertEquals(-12, hemat.changePercent)
        val boros = report(listOf(tx(d(2026, 10, 5), 1_000_000), tx(d(2026, 11, 5), 1_250_000)))
        assertEquals(25, boros.changePercent)
        assertNull(report(listOf(tx(d(2026, 11, 5), 1_000))).changePercent)
    }

    @Test fun perubahanPersen_dibulatkanKeTerdekat() {
        // 1.000.000 → 995.000 = −0,5% → −1 (menjauhi nol); → 996.000 = −0,4% → 0
        assertEquals(-1, report(listOf(tx(d(2026, 10, 5), 1_000_000), tx(d(2026, 11, 5), 995_000))).changePercent)
        assertEquals(0, report(listOf(tx(d(2026, 10, 5), 1_000_000), tx(d(2026, 11, 5), 996_000))).changePercent)
    }

    @Test fun rataRata_dibagiHariBerjalan_bilaHariIniDiDalamRentang() {
        // Hari ini 19 Nov → 19 hari. 1.108.000 / 19 = 58.315
        assertEquals(58_315L, report(listOf(tx(d(2026, 11, 2), 1_108_000))).averagePerDay)
    }

    @Test fun rataRata_bulanLalu_dibagiPanjangBulan() {
        val r = report(listOf(tx(d(2026, 10, 2), 3_100_000)), anchor = d(2026, 10, 15))
        assertEquals(100_000L, r.averagePerDay)
    }

    @Test fun batangBulanan_limaPekan_29SampaiAkhirBulan() {
        val r = report(listOf(tx(d(2026, 11, 3), 312_000), tx(d(2026, 11, 10), 365_000), tx(d(2026, 11, 20), 431_000)))
        assertEquals(5, r.buckets.size)
        assertEquals(ReportRange(d(2026, 11, 29), d(2026, 11, 30)), r.buckets.last().range)
        assertEquals(listOf(312_000L, 365_000L, 431_000L, 0L, 0L), r.buckets.map { it.total })
    }

    @Test fun batangBulanan_februariNonKabisat_empatPekan() {
        val r = report(emptyList(), anchor = d(2027, 2, 10))
        assertEquals(4, r.buckets.size)
        assertEquals(d(2027, 2, 28), r.buckets.last().range.end)
    }

    @Test fun batangMingguan_tujuhHari() {
        val r = report(listOf(tx(d(2026, 11, 16), 10_000), tx(d(2026, 11, 22), 5_000)), ReportMode.MINGGUAN)
        assertEquals(7, r.buckets.size)
        assertEquals(10_000L, r.buckets.first().total)
        assertEquals(5_000L, r.buckets.last().total)
    }

    @Test fun kategori_terurutBesarKeKecil_persenDibulatkanKeBawah() {
        val r = report(listOf(tx(d(2026, 11, 3), 100_000, transport), tx(d(2026, 11, 4), 200_000, makan), tx(d(2026, 11, 5), 100_000, makan)))
        assertEquals(listOf("c1", "c2"), r.categories.map { it.category.id })
        assertEquals(listOf(300_000L, 100_000L), r.categories.map { it.total })
        assertEquals(listOf(75, 25), r.categories.map { it.percent })
    }

    @Test fun tanpaTransaksi_semuaNolDanKosong() {
        val r = report(emptyList())
        assertEquals(0L, r.total)
        assertEquals(0L, r.averagePerDay)
        assertEquals(emptyList<Any>(), r.categories)
        assertNull(r.changePercent)
    }
}
