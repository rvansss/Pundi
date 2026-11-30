# Pundi — panduan untuk Claude Code

Aplikasi Android untuk mencatat pengeluaran harian dengan cepat, mengatur anggaran bulanan per kategori, dan melihat tren mingguan/bulanan. Target: mahasiswa dan individu di Indonesia. Pengembang: rvansss.

## Stack (keputusan yang sudah dipilih)
- Android native: Kotlin + Jetpack Compose + Material 3 (ADR-001)
- Offline-first, data lokal dengan Room; tanpa backend di MVP (ADR-002)
- Nominal uang disimpan sebagai `Long` dalam Rupiah, tidak pernah `Double`/`Float` (ADR-003)
- MVVM + UDF, Hilt, Coroutines/Flow, DataStore, WorkManager, Navigation Compose
- minSdk 26
- applicationId / namespace: `id.pundi.app`

## Aturan kode
- Semua teks yang tampil ke pengguna ada di `res/values/strings.xml`, bukan hardcode di Compose. Bahasa utama: Indonesia.
- Format uang lewat satu fungsi util: `Rp 25.000` (titik pemisah ribuan, tanpa desimal).
- Warna dan tipografi hanya dari tema (`ui/theme`), bukan nilai hex langsung di layar.
- Tanggal periode anggaran disimpan sebagai `period_key` "YYYY-MM".
- Hapus transaksi = soft delete (`deleted_at`) agar Undo 5 detik bisa jalan.
- Jangan menyimpan atau meminta data keuangan asli: nomor rekening, kartu, kata sandi, PIN bank.
- Jangan membaca SMS atau notifikasi. Share-to-Pundi hanya dari aksi Bagikan yang dilakukan pengguna sendiri.
- Pesan commit memakai ID kebutuhan jika ada, contoh: `feat(FR-03): quick add pengeluaran`.

## Aturan bisnis inti
- Status anggaran: Aman < 80%, Waspada 80–99%, Terlampaui ≥ 100%.
- Batas aman per hari = max(0, sisa anggaran) ÷ hari tersisa (termasuk hari ini), dibulatkan ke bawah ke kelipatan Rp 1.000.
- Quick Add harus bisa selesai dalam ≤ 3 ketukan.

## Model data (ringkas)
- `category`: id UUID, name, icon, color_hex, type, sort_order, is_default, archived_at, timestamps, deleted_at
- `transaction`: id UUID, amount Long, type, category_id, note, occurred_at, timestamps, deleted_at
- `budget`: id UUID, category_id, period_key, amount_limit Long, alert_80_sent, alert_100_sent, timestamps
- Tambahan untuk Share-to-Pundi: sumber transaksi, skor keyakinan, status antrean impor, aturan merchant.

## Urutan pengerjaan MVP
1. Catat Cepat → 2. Riwayat + ubah/hapus/Undo → 3. Anggaran + Beranda → 4. Kategori kustom → 5. Laporan → 6. Share-to-Pundi (intent ACTION_SEND text/plain + image/*, OCR ML Kit on-device, parser per format, kotak masuk konfirmasi) → 7. Pengingat, notifikasi 80%/100%, backup manual → 8. Onboarding, splash, mode gelap.

## Desain
Figma: https://www.figma.com/design/ka9usQ7CgAn6YIGJ1rLtk1 (pakai page "Screens — Design 2 (Sage)"). Token warna ada di page Foundations, mode Sage dan Sage Dark. Font: Plus Jakarta Sans.

## Agent dan skill
- Agent: `compose-ui`, `room-data`, `parser-test`, `ui-tester`, `build-fixer`, `reviewer`, `security-reviewer`.
- Skill Pundi: `pundi-feature`, `figma-to-compose`, `money-format`, `share-import`.
- Skill pihak ketiga (Google resmi, Chris Banes, rcosteira79) dikunci versinya di `.claude/skills/THIRD_PARTY.md`. Jika skill pihak ketiga bertentangan dengan keputusan di dokumen ini (mis. modul, navigasi, DI), keputusan Pundi yang menang.

## Alur kerja (otomatis oleh Claude)
- Sumber tugas: `docs/BACKLOG.md`. Satu tugas = satu commit kecil (± ≤ 150 baris diff), build + tes hijau, centang tugas di commit yang sama.
- `/next` mengerjakan satu tugas berikutnya; `scripts/autodev.sh N` menjalankannya N kali berurutan.
- Satu cabang per milestone (`feat/m1-catat-cepat`), PR per milestone. Jangan commit ke `main`, jangan merge sendiri.
- Gagal dua kali → tandai `[!]` di backlog dan berhenti, jangan menebak.
- Keputusan teknis berdampak besar yang belum ada di ADR: berhenti dan tanyakan pemilik produk.

## Perintah
- Build debug: `./gradlew assembleDebug`
- Unit test: `./gradlew testDebugUnitTest`
- Lint: `./gradlew lintDebug`

## Git
- Jangan commit ke `main` langsung; pakai branch `feat/...`, `fix/...`, `chore/...`.
- Jangan commit `local.properties`, keystore, atau berkas rahasia.
