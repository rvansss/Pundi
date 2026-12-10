# Backlog Pundi (1 tugas = 1 commit)

Aturan tugas: kecil (± ≤ 150 baris diff), build + tes hijau, bisa di-revert sendiri.
Urutan dari atas ke bawah. `/next` mengerjakan tugas pertama yang belum dicentang, lalu mencentangnya di commit yang sama.
Tanda `[!]` = diblokir, lihat catatan di bawah tugas. Rujukan layar: D2-xx di Figma Design 2; FR di PRD.

## M0 Fondasi
- [x] T-001 Dependensi inti lewat version catalog: Hilt, Room (KSP), Navigation Compose, DataStore, Lifecycle
- [x] T-002 Tema Sage dan Sage Dark (Color, Type Plus Jakarta Sans, Theme) dari token PRD §10
- [x] T-003 Util uang: formatRupiah, parseRupiahOrNull, safePerDay + unit test (skill money-format)
- [x] T-004 Hilt: Application + @AndroidEntryPoint MainActivity
- [x] T-005 Navigasi: NavHost, bottom navigation 4 tab + tombol + tengah, layar placeholder

## M1 Catat Cepat (FR-TRX-01..04, D2-02)
- [x] T-010 Room: Category, Transaction, DAO, database (exportSchema) + tes DAO
- [x] T-011 Seed kategori bawaan saat pertama dipasang (daftar 6 aktif dari Design 2)
- [x] T-012 TransactionRepository + use case AddTransaction + unit test
- [x] T-013 Komponen keypad + tombol 000 (stateless) + preview terang/gelap
- [x] T-014 QuickAddViewModel + UiState (nominal, kategori, tanggal, catatan) + unit test
- [x] T-015 Layar Catat Cepat D2-02 tersambung ke ViewModel
- [x] T-015a Pemilih tanggal (DatePicker) pada chip tanggal di Catat Cepat
- [x] T-016 Simpan → tutup sheet → snackbar sukses

## M2 Riwayat (FR-TRX-05..07, D2-10..12, D2-21)
- [x] T-020 Query transaksi per hari + subtotal + tes
- [x] T-021 Layar Riwayat D2-10 (daftar per hari)
- [x] T-022 Pencarian + filter chip
- [x] T-022a Chip periode (pilih bulan) di Riwayat; ringkasan mengikuti bulan terpilih
- [x] T-023 Layar Detail Transaksi D2-11
- [x] T-024 Ubah transaksi: use case UpdateTransaction + EditTransactionViewModel + tes
- [x] T-024a Layar Ubah Transaksi D2-12 (nominal via sheet keypad, chip kategori, tanggal, jam, catatan) + tombol Ubah di Detail + navigasi
- [x] T-025 Hapus (soft delete) + Undo 5 detik + tes
- [x] T-026 Keadaan kosong D2-21

## M3 Anggaran + Beranda (FR-BUD-01..06, FR-HOME-01, D2-01, D2-08, D2-16)
- [x] T-030 Room: Budget + DAO + tes migrasi
- [x] T-031 Use case status anggaran (Aman/Waspada/Terlampaui) + tes
- [x] T-032 Use case batas aman per hari + tes (kasus tepi: sisa negatif, hari terakhir)
- [x] T-033 Tanggal mulai periode (DataStore, 1–28) + tes
- [x] T-034 Data + domain Anggaran: BudgetRepository, query pengeluaran per kategori, ObserveBudgetOverview + tes
- [x] T-034a Layar Anggaran D2-08 (UI + ViewModel dari ObserveBudgetOverview)
- [x] T-035 Use case atur batas anggaran + salin bulan lalu (repo tulis) + tes
- [x] T-035a Layar Atur Anggaran D2-16 (UI + ViewModel) dan sambungkan tombol Atur di Anggaran
- [x] T-036 Use case ObserveHome: salam, ringkasan anggaran, 3 transaksi terakhir + tes
- [x] T-036a Layar Beranda D2-01 (hero, aksi cepat, transaksi terakhir) + HomeViewModel + navigasi. Tanpa nama pengguna, lonceng, dan banner impor (menunggu M6/onboarding); tombol Impor menunggu M6

## M4 Kategori (FR-CAT-01..03, D2-14..15)
- [x] T-040 Data + domain Kelola Kategori: observeAll, urutkan, arsipkan/pulihkan (tidak boleh arsipkan kategori aktif terakhir) + tes
- [x] T-040a Layar Kelola Kategori D2-14 (UI + ViewModel, urutkan dan arsipkan)
- [x] T-041 Use case AddCategory (validasi nama, ikon, warna; urutan terakhir) + tes
- [x] T-041a Sheet Kategori Baru D2-15 (UI + ViewModel, 6 drawable ikon baru) dan sambungkan "+ Tambah kategori" di Kelola Kategori

## M5 Laporan (FR-RPT-01..03, D2-13)
- [x] T-050 Agregasi laporan mingguan/bulanan (buildReport, ObserveReport: total, perbandingan, rata-rata, batang, kategori) + tes
- [x] T-051 Layar Laporan D2-13: toggle, total, perbandingan
- [x] T-052 Grafik batang + komposisi kategori

## M6 Share-to-Pundi (FR-IMP-01..10, D2-03..07, D2-09, D2-22)
- [x] T-060 ShareReceiverActivity + intent-filter ACTION_SEND text/plain
- [x] T-060a Tombol "Cara bagikan bukti" di keadaan kosong Riwayat D2-21 (menunggu alur Share-to-Pundi)
- [x] T-061 Antarmuka parser + satu format sintetis (nominal, merchant, waktu) + golden test
- [x] T-062 Pembungkus ML Kit OCR + dukungan image/*
- [x] T-063 Layar Membaca Bukti D2-04
- [x] T-064 ViewModel Konfirmasi D2-05 + simpan (PendingReceipt, AddTransaction) + tes
- [x] T-064a Layar Konfirmasi D2-05 (UI, route KONFIRMASI_IMPOR, 13 string konfirmasi_*, sambung dari Membaca Bukti); draf ada di `git stash` cabang ini
- [x] T-065 Layar Berhasil Dicatat D2-06 (route BERHASIL_IMPOR, sambung dari Konfirmasi); dibuat tanpa akses Figma
- [x] T-065a Sesuaikan D2-06 dengan frame Figma (ilustrasi, teks, kartu sisa anggaran, Kembali ke Beranda); tombol "Tinjau N transaksi lain" menunggu T-066
- [x] T-065b Tes ViewModel D2-06 + hitungan sisa anggaran (tes Compose UI belum)
- [x] T-066 Antrean impor (Room): tabel import_queue, migrasi 2→3, ImportQueueRepository + tes
- [x] T-066b Kolom `source` di transaction (migrasi 3→4, default MANUAL, SHARE dari impor) + tes migrasi
- [x] T-066c Use case Setujui/Abaikan/Urungkan/Setujui yang yakin (≥ 90%) + tes
- [x] T-066e Alur Membaca Bukti → antrean: tiap bukti terbaca jadi PENDING; Konfirmasi D2-05 memakai item antrean (Simpan → CONFIRMED, Abaikan → DISMISSED, tutup → tetap PENDING). Keputusan pemilik produk 2026-12-08
- [x] T-066d ViewModel Kotak Masuk D2-07 (daftar PENDING, pilih kategori, setujui, abaikan, setujui yang yakin) + tes
- [x] T-066f Layar Kotak Masuk D2-07 (UI dari Figma node 7:1057, route KOTAK_MASUK; tanpa kartu "Tersimpan otomatis" sampai T-068)
- [x] T-066g Tombol "Tinjau N transaksi lain" di Berhasil Dicatat D2-06 → Kotak Masuk
- [x] T-066a Chip filter Sumber di Riwayat (Semua/Dicatat manual/Dari Bagikan); label "via E-Wallet" per baris belum
- [x] T-067 Aturan merchant (data): tabel merchant_rule, migrasi 4→5, normalizeMerchant, MerchantRuleRepository, SuggestCategory + tes
- [x] T-067a Terapkan saran kategori: Membaca Bukti mengisi suggestedCategoryId dari SuggestCategory; Konfirmasi D2-05 memilihnya lebih dulu
- [x] T-067b Toggle "Ingat merchant ini" di Konfirmasi D2-05 dan setujui di Kotak Masuk → MerchantRuleRepository.remember
- [x] T-068 Pengaturan Impor Otomatis (data): ImportSettings di DataStore (terima share, simpan otomatis, ingat merchant, hapus gambar) + tes
- [x] T-068a Simpan otomatis: bukti ≥ 90% dengan saran kategori dan pengaturan aktif → transaksi + item AUTO_SAVED (lewat ImportSettings); toggle Ingat di Konfirmasi memakai bawaan rememberMerchant
- [x] T-068b ViewModel Pengaturan Impor Otomatis D2-09 + MerchantRuleRepository.observeAll + tes
- [x] T-068e Layar Pengaturan Impor Otomatis D2-09 (UI Figma 7:1303: kartu pengantar, 4 toggle, daftar Aturan Merchant, route IMPOR_OTOMATIS; pintu masuk lewat T-083)
- [x] T-068c Toggle "Terima bukti dari share" mengaktifkan/menonaktifkan ShareReceiverActivity (PackageManager)
- [x] T-068d Kartu "Tersimpan otomatis · Urungkan" di Kotak Masuk D2-07 (item AUTO_SAVED + UndoAutoSavedImport)
- [x] T-069 Layar Bukti Tidak Terbaca D2-22 → isi manual
- [ ] T-070a [!] Parser format BRImo (satu format per commit, golden test). Menunggu sampel sintetis di `app/src/test/resources/receipts/brimo/`.
- [ ] T-070b [!] Parser format SeaBank (satu format per commit, golden test). Menunggu sampel sintetis di `app/src/test/resources/receipts/seabank/`.
- [ ] T-070c [!] Parser format GoPay (satu format per commit, golden test). Menunggu sampel sintetis di `app/src/test/resources/receipts/gopay/`.
- [ ] T-070d [!] Parser format ShopeePay (satu format per commit, golden test). Menunggu sampel sintetis di `app/src/test/resources/receipts/shopeepay/`.
- [ ] T-070e [!] Parser format DANA (satu format per commit, golden test). Menunggu sampel sintetis di `app/src/test/resources/receipts/dana/`.

## M7 Pengingat, notifikasi, backup (FR-SET)
- [ ] T-080 WorkManager pengingat harian + izin notifikasi
- [ ] T-081 Notifikasi anggaran 80% dan 100%
- [ ] T-082 Backup dan restore manual (SAF, JSON)
- [ ] T-083 Layar Pengaturan D2-20. Wajib memuat titik masuk ke Kelola Kategori D2-14 (route `PundiRoute.KELOLA_KATEGORI` sudah ada, belum ada pintu masuk)

## M8 Penyelesaian (FR-ONB-01)
- [ ] T-090 Onboarding D2-17..19
- [ ] T-091 Splash screen
- [ ] T-092 Audit mode gelap D2-23..25
- [ ] T-093 Aksesibilitas dan performa

## Catatan blokir
(diisi otomatis oleh /next bila tugas gagal dua kali)
