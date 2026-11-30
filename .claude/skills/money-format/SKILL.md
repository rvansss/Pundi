---
name: money-format
description: Aturan dan kode pemformatan serta parsing Rupiah di Pundi (Long, "Rp 25.000"). Gunakan setiap kali menampilkan atau membaca nominal uang.
---

# Rupiah di Pundi

- Simpan dan hitung sebagai `Long` (rupiah penuh). Tidak ada Double/Float.
- Tampilan: `Rp 25.000`, negatif `-Rp 25.000`; spasi setelah "Rp"; pemisah ribuan titik.
- Input keypad: tombol angka + "000"; batas wajar 1 s.d. 999.999.999.

```kotlin
package id.pundi.app.util

import java.text.NumberFormat
import java.util.Locale

private val idLocale = Locale("id", "ID")

fun Long.formatRupiah(): String {
    val body = NumberFormat.getIntegerInstance(idLocale).format(kotlin.math.abs(this))
    return if (this < 0) "-Rp $body" else "Rp $body"
}

/** "25.000", "Rp 25.000", "25000" -> 25000; null jika bukan angka. */
fun String.parseRupiahOrNull(): Long? =
    replace(Regex("[^0-9]"), "").takeIf { it.isNotEmpty() }?.toLongOrNull()

/** Batas aman per hari, dibulatkan ke bawah ke Rp 1.000. */
fun safePerDay(remaining: Long, daysLeft: Int): Long {
    if (daysLeft <= 0) return 0
    return (maxOf(0L, remaining) / daysLeft) / 1_000 * 1_000
}
```

Uji minimal: 0, 999, 1.000, 1.250.000, negatif, "Rp 1.5" (ditolak/aman), sisa negatif, daysLeft 0.
