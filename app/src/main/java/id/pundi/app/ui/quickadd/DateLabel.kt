package id.pundi.app.ui.quickadd

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

private val BulanSingkat = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")

data class DateLabel(val isToday: Boolean, val text: String)

/** "19 Nov"; tahun ikut ditulis bila bukan tahun ini ("19 Nov 2025"). Nama bulan tidak bergantung locale perangkat. */
fun dateLabel(date: LocalDate, today: LocalDate): DateLabel {
    val dayMonth = "${date.dayOfMonth} ${BulanSingkat[date.monthValue - 1]}"
    val text = if (date.year == today.year) dayMonth else "$dayMonth ${date.year}"
    return DateLabel(isToday = date == today, text = text)
}

/** Epoch millis tengah malam UTC untuk [date], format yang dipakai Material3 DatePicker. */
fun LocalDate.toPickerMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

/**
 * Hasil DatePicker (tengah malam UTC pada tanggal terpilih) digabung dengan jam menit
 * transaksi sebelumnya, di zona waktu perangkat, agar urutan dalam sehari tetap masuk akal.
 */
fun withPickedDate(occurredAt: Long, pickedUtcMillis: Long, zone: ZoneId): Long {
    val picked = Instant.ofEpochMilli(pickedUtcMillis).atZone(ZoneOffset.UTC).toLocalDate()
    val time = Instant.ofEpochMilli(occurredAt).atZone(zone).toLocalTime()
    return picked.atTime(time).atZone(zone).toInstant().toEpochMilli()
}
