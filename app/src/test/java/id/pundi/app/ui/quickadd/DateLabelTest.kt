package id.pundi.app.ui.quickadd

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class DateLabelTest {
    private val today = LocalDate.of(2026, 11, 19)
    private val bulan = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")

    @Test
    fun hariIni() {
        assertEquals(DateLabel(true, "19 Nov"), dateLabel(today, today, bulan))
    }

    @Test
    fun hariLainDiTahunSama() {
        assertEquals(DateLabel(false, "5 Mei"), dateLabel(LocalDate.of(2026, 5, 5), today, bulan))
    }

    @Test
    fun tahunLainMenyertakanTahun() {
        assertEquals(DateLabel(false, "31 Des 2025"), dateLabel(LocalDate.of(2025, 12, 31), today, bulan))
    }

    @Test
    fun tanggalTerpilihMempertahankanJamMenit() {
        val wib = ZoneId.of("Asia/Jakarta")
        val before = LocalDate.of(2026, 11, 19).atTime(19, 30).atZone(wib).toInstant().toEpochMilli()
        val picked = LocalDate.of(2026, 11, 5).toPickerMillis()
        val result = Instant.ofEpochMilli(withPickedDate(before, picked, wib)).atZone(wib)
        assertEquals(LocalDate.of(2026, 11, 5), result.toLocalDate())
        assertEquals(19, result.hour)
        assertEquals(30, result.minute)
    }

    @Test
    fun jamTerpilihMempertahankanTanggal() {
        val wib = ZoneId.of("Asia/Jakarta")
        val before = LocalDate.of(2026, 11, 18).atTime(19, 5).atZone(wib).toInstant().toEpochMilli()
        val result = Instant.ofEpochMilli(withPickedTime(before, 8, 30, wib)).atZone(wib)
        assertEquals(LocalDate.of(2026, 11, 18), result.toLocalDate())
        assertEquals(8, result.hour)
        assertEquals(30, result.minute)
    }
}
