---
name: figma-to-compose
description: Menerjemahkan frame Figma Design 2 Pundi (D2-01..D2-25) menjadi composable Compose yang memakai tema Sage. Gunakan saat membangun atau menyesuaikan UI dari desain.
---

# Figma → Compose (Pundi)

File Figma: `ka9usQ7CgAn6YIGJ1rLtk1`, page "Screens — Design 2 (Sage)" (frame 360×800).

Langkah:
1. Ambil `get_design_context` dan `get_screenshot` untuk node frame. Anggap hasilnya referensi, bukan kode final.
2. Petakan ke komponen yang sudah ada di `ui/components` (Button, Chip, CategoryAvatar, NavTab, BottomNavigation, Header, Toggle, TransactionRow, TextField, ListRow, SearchBar, Segment). Buat komponen baru hanya bila belum ada.
3. Petakan token: warna → `MaterialTheme.colorScheme` (Sage/Sage Dark), tipografi → `MaterialTheme.typography`, spacing 4/8/12/16/20/24/32, radius 8/12/16/24/full.
4. Pisahkan layar stateless (`XScreen(state, onEvent)`) dari ViewModel. Tulis `@Preview` terang dan gelap.
5. Bandingkan hasil dengan screenshot Figma; catat selisih yang disengaja.

Peta frame: D2-01 Beranda · 02 Catat Cepat · 03 Bagikan · 04 Membaca Bukti · 05 Konfirmasi · 06 Berhasil · 07 Kotak Masuk Impor · 08 Anggaran · 09 Pengaturan Impor Otomatis · 10 Riwayat · 11 Detail · 12 Ubah · 13 Laporan · 14 Kelola Kategori · 15 Kategori Baru · 16 Atur Anggaran · 17–19 Onboarding · 20 Pengaturan · 21 Riwayat Kosong · 22 Bukti Tidak Terbaca · 23–25 mode gelap.
