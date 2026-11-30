---
description: Review perubahan di cabang ini sebelum PR
---

Gunakan agent `reviewer` untuk meninjau `git diff main...HEAD`. Jika diff menyentuh `AndroidManifest.xml`, kode impor bukti (Share-to-Pundi), backup/restore, atau notifikasi, jalankan juga agent `security-reviewer`. Jalankan `./gradlew testDebugUnitTest lintDebug`. Tampilkan hasil: Wajib diperbaiki, Disarankan, Sudah baik, dan apakah siap PR.
