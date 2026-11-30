# Pundi

> Catatan pundi kerja kerasmu!

Pundi adalah aplikasi Android untuk mencatat pengeluaran harian dengan cepat, mengatur anggaran bulanan per kategori, dan melihat ke mana uangmu pergi. Dibuat untuk mahasiswa dan individu di Indonesia.

## Fitur MVP
- Catat pengeluaran dalam ≤ 3 ketukan (nominal, kategori, catatan, tanggal)
- Riwayat transaksi, ubah, hapus dengan Undo
- Anggaran bulanan per kategori dengan status Aman / Waspada / Terlampaui dan batas aman per hari
- Laporan mingguan dan bulanan
- Share-to-Pundi: bagikan bukti transaksi dari aplikasi bank atau e-wallet ke Pundi, lalu konfirmasi dengan satu ketukan
- Pengingat harian dan backup manual

## Privasi
- Data tersimpan di perangkat (offline-first).
- Tidak membaca SMS atau notifikasi.
- Tidak meminta nomor rekening, kartu, kata sandi, atau PIN.

## Teknologi
Kotlin, Jetpack Compose, Material 3, Room, Hilt, Coroutines/Flow, DataStore, WorkManager. minSdk 26.

## Menjalankan
1. Buka folder ini di Android Studio.
2. Tunggu Gradle sync selesai.
3. Jalankan ke emulator atau perangkat (Run ▶), atau `./gradlew assembleDebug`.

## Desain
[Figma](https://www.figma.com/design/ka9usQ7CgAn6YIGJ1rLtk1) — Design 2 (Sage), dengan mode terang dan gelap.

## Status
Tahap awal: setup project dan fondasi teknis.
