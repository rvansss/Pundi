package id.pundi.app.ui.report

import id.pundi.app.domain.model.ReportBucket
import id.pundi.app.domain.model.ReportMode
import id.pundi.app.domain.model.ReportRange
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class ReportFormatTest {
    @Test fun `format ringkas`() {
        assertEquals("–", formatCompact(0))
        assertEquals("999", formatCompact(999))
        assertEquals("1rb", formatCompact(1_000))
        assertEquals("312rb", formatCompact(312_000))
        assertEquals("1,2jt", formatCompact(1_250_000))
        assertEquals("3jt", formatCompact(3_000_000))
        assertEquals("3.000jt", formatCompact(3_000_000_000))
    }

    @Test fun `tinggi batang proporsional`() {
        assertEquals(150, barHeightDp(431_000, 431_000))
        assertEquals(75, barHeightDp(215_500, 431_000))
        assertEquals(4, barHeightDp(0, 431_000))
        assertEquals(4, barHeightDp(1, 431_000_000))
        assertEquals(4, barHeightDp(0, 0))
    }

    private fun bucket(s: Int, e: Int, total: Long) = ReportBucket(ReportRange(LocalDate.of(2026, 11, s), LocalDate.of(2026, 11, e)), total)

    @Test fun `batang sorot dan label`() {
        val b = listOf(bucket(1, 7, 300), bucket(8, 14, 900), bucket(15, 21, 100), bucket(29, 30, 0))
        assertEquals(2, highlightIndex(b, LocalDate.of(2026, 11, 16)))
        assertEquals(1, highlightIndex(b, LocalDate.of(2026, 12, 3)))
        assertEquals(-1, highlightIndex(emptyList(), LocalDate.of(2026, 11, 16)))
        assertEquals("1–7", bucketLabel(ReportMode.BULANAN, b[0].range))
        assertEquals("29–30", bucketLabel(ReportMode.BULANAN, b[3].range))
        assertEquals("Sen", bucketLabel(ReportMode.MINGGUAN, ReportRange(LocalDate.of(2026, 11, 16), LocalDate.of(2026, 11, 16))))
        assertEquals("Min", bucketLabel(ReportMode.MINGGUAN, ReportRange(LocalDate.of(2026, 11, 22), LocalDate.of(2026, 11, 22))))
    }
}
