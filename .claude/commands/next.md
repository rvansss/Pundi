---
description: Kerjakan SATU tugas berikutnya dari docs/BACKLOG.md sebagai satu commit kecil
---

Kerjakan tugas berikutnya secara otomatis. Ikuti langkah ini persis dan berhenti setelah satu commit.

1. Baca `CLAUDE.md` dan `docs/BACKLOG.md`. Pilih tugas pertama yang `- [ ]` dan tidak bertanda `[!]`. Jika tidak ada, hentikan dan laporkan "backlog selesai atau semua terblokir".
2. Pastikan cabang kerja benar: nama `feat/<milestone>` (mis. `feat/m1-catat-cepat`, huruf kecil). Buat dari `main` bila belum ada. Jangan pernah commit ke `main`.
3. Jalankan `git status`; jika ada perubahan yang bukan milikmu, hentikan dan laporkan.
4. Baca bagian PRD/Figma yang relevan untuk tugas itu (ID layar D2-xx dan FR di baris tugas). Gunakan agent yang sesuai: data/domain → `room-data`, layar → `compose-ui`, impor bukti → `parser-test`. Setelah layar selesai, minta `ui-tester` menambah tes.
5. Implementasikan HANYA tugas itu. Jangan menambah fitur lain. Jika tugas ternyata lebih dari ± 150 baris diff, pecah: kerjakan bagian pertama, tambahkan sub-tugas baru di BACKLOG (T-xxxa, T-xxxb), dan commit hanya bagian yang selesai.
6. Verifikasi: `./gradlew testDebugUnitTest lintDebug assembleDebug`. Jika gagal, panggil agent `build-fixer`, lalu ulangi. Setelah dua kali gagal berurutan (termasuk upaya `build-fixer`): batalkan perubahan tugas itu (`git restore .` dan hapus file baru milikmu), tandai tugas `[!]` di BACKLOG dengan satu baris alasan di "Catatan blokir", commit hanya perubahan BACKLOG itu dengan pesan `chore(backlog): blokir T-xxx`, lalu berhenti.
7. Jika lolos: centang tugas di BACKLOG, lalu satu commit berisi kode + centang. Pesan: `feat(<area>): <ringkas Indonesia> (T-xxx, FR-xxx)`.
8. Jika tugas itu yang terakhir dari milestonenya: jalankan `/review` (termasuk `security-reviewer` bila relevan), perbaiki temuan "Wajib diperbaiki" sebagai commit terpisah, lalu `git push -u origin <cabang>` dan `gh pr create` (judul milestone, daftar tugas, layar Figma, cara uji manual di emulator). Jangan merge.
9. Akhiri dengan ringkasan 3 baris: tugas, hasil tes, hash commit. Tidak lebih.

Larangan: menyentuh `main`, force push, mengubah `.claude/settings.json`, menambah izin/dependensi di luar tugas, menyimpan data keuangan asli.
