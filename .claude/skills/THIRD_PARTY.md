# Skill pihak ketiga (disalin dan dikunci versinya)

Disalin apa adanya dari repositori di bawah pada commit yang tercatat. Tidak ada skrip atau file non-markdown di dalamnya (sudah diperiksa 30 Nov 2026). Perbarui hanya dengan menyalin ulang dan meninjau perubahannya.

| Sumber | Lisensi | Commit | Skill yang dipakai |
|---|---|---|---|
| github.com/android/skills (resmi Google) | Apache-2.0 | 7f7b21730a605d112ca9f79b6e40105ce7b670ee | jetpack-compose-performance, edge-to-edge, testing-setup, android-intent-security, android-permissions-security, android-cli |
| github.com/chrisbanes/skills | Apache-2.0 | 47a65a24cd3c7859087cb26041bc43e91cb2cd67 | compose-state-and-effects, compose-component-design, compose-performance, compose-ui-testing-patterns, kotlin-concurrency-and-flow, kotlin-control-flow |
| github.com/rcosteira79/android-skills | MIT | fa39ae26f224fac45b32280f66ac839ae57b4c64 | android-data-layer, datastore, android-debugging |

Teks lisensi ada di `_licenses/`.

## Sengaja tidak dipakai
- `navigation-3` (resmi): proyek ini memakai Navigation Compose. Aktifkan hanya jika memutuskan pindah ke Navigation 3.
- `modularization`, `kmp-*`, `koin`, `paging`, `android-retrofit`: bertentangan dengan keputusan Pundi (satu modul `:app`, Hilt, tanpa jaringan di MVP).
- Skill alur kerja Chris Banes (`deliver-issue`, `shepherd`, `to-plan`, dll): bertabrakan dengan alur `/next` dan backlog Pundi.
- `using-chrisbanes-skills` (router): tidak perlu dengan jumlah skill sekecil ini.

## Catatan pemakaian
- `android-cli` mengajarkan perintah `android run`, `android emulator`, dan `android screen`. Alat `android` belum tentu terpasang; instalasinya manual lewat situs resmi Google, bukan otomatis oleh Claude.
- Skill hanya dimuat saat relevan; di daftar awal Claude hanya melihat nama dan deskripsinya.
