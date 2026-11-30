package id.pundi.app.ui.quickadd

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class DateLabelTest {
    private val today = LocalDate.of(2026, 11, 19)

    @Test
    fun hariIni() {
        assertEquals(DateLabel(true, "19 Nov"), dateLabel(today, today))
    }

    @Test
    fun hariLainDiTahunSama() {
        assertEquals(DateLabel(false, "5 Mei"), dateLabel(LocalDate.of(2026, 5, 5), today))
    }

    @Test
    fun tahunLainMenyertakanTahun() {
        assertEquals(DateLabel(false, "31 Des 2025"), dateLabel(LocalDate.of(2025, 12, 31), today))
    }
}
