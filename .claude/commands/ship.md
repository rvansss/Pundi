---
description: Verifikasi, commit, push, dan buat PR untuk cabang fitur
---

1. Pastikan bukan di `main`. Jalankan `./gradlew testDebugUnitTest lintDebug assembleDebug`; berhenti jika gagal.
2. Jalankan `/review`; berhenti jika masih ada "Wajib diperbaiki".
3. Commit sisa perubahan dengan pesan `feat|fix|chore(<area>): <ringkas> (FR-XXX-NN)`.
4. `git push -u origin <cabang>` lalu `gh pr create` dengan deskripsi: tujuan, FR, layar Figma, cara uji, risiko.
5. Tampilkan URL PR. Jangan merge sendiri.
