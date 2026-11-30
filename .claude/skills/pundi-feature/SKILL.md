---
name: pundi-feature
description: Alur lengkap mengerjakan satu fitur Pundi dari PRD dan Figma sampai PR. Gunakan saat memulai fitur baru atau melanjutkan fitur MVP (urutan 1–8 di CLAUDE.md).
---

# Alur mengerjakan fitur Pundi

1. **Pahami**: baca bagian terkait di PRD (ID FR), `CLAUDE.md`, dan frame Figma D2-xx (lihat tabel layar di PRD §10). Jika ada keputusan teknis berdampak besar yang belum ada di ADR, jelaskan trade-off dan tanyakan dulu.
2. **Rencana**: tulis rencana singkat (lapisan data → domain → UI → tes), sebutkan file yang akan dibuat/diubah dan ID FR. Tunggu persetujuan pengguna jika fitur > 1 layar.
3. **Cabang**: `git switch -c feat/<fitur>` dari `main`. Jangan commit ke `main`.
4. **Implementasi per lapisan** (delegasikan ke agent):
   - data/domain → `room-data`
   - layar → `compose-ui`
   - impor bukti → `parser-test`
5. **Verifikasi**: `./gradlew testDebugUnitTest lintDebug assembleDebug` harus hijau. Jalankan di emulator bila perlu dan cek 3 ketukan untuk Catat Cepat.
6. **Review**: jalankan `/review` (agent `reviewer`), perbaiki "Wajib diperbaiki".
7. **Commit**: pesan `feat(<area>): <ringkas> (FR-XXX-NN)`, commit kecil dan bermakna.
8. **PR**: `gh pr create` dengan deskripsi: tujuan, FR, layar Figma, cara uji, tangkapan layar. Perbarui centang MVP di README bila fitur selesai.

Definisi selesai: kriteria penerimaan Gherkin di PRD terpenuhi, tes hijau, tanpa pelanggaran aturan privasi.
