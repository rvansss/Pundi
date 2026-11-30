# Setup alur kerja Claude Code untuk Pundi

Catatan: alur ini dirancang sebagai alur agentic standar (rencana → implementasi per agent → tes → review → PR). Jika alur "adellianotch" punya aturan khusus, sesuaikan `CLAUDE.md` dan `.claude/skills/pundi-feature/SKILL.md`.

## 1. Prasyarat (Arch Linux)
```bash
sudo pacman -S git github-cli jdk17-openjdk nodejs npm
npm install -g @anthropic-ai/claude-code      # atau ikuti panduan resmi
gh auth login
claude --version
```
Android Studio (via JetBrains Toolbox) + SDK di `~/Android/Sdk`. Tambahkan ke `~/.bashrc`:
```bash
export ANDROID_HOME=$HOME/Android/Sdk
export PATH=$PATH:$ANDROID_HOME/platform-tools:$ANDROID_HOME/cmdline-tools/latest/bin
```

## 2. Salin paket ke repo
Salin isi paket ini ke root repo `/home/rvansss/projects/Pundi`:
`CLAUDE.md`, `README.md`, `.claude/`, `.github/`, `docs/`.
```bash
cd ~/projects/Pundi
chmod +x .claude/hooks/check-hardcoded.sh
git switch -c chore/claude-workflow
git add -A && git commit -m "chore: tambah paket workflow Claude Code"
```
Pastikan `.gitignore` memuat `local.properties`, `*.jks`, `*.keystore`, `.idea/`, `.autodev-logs/`.

## 3. Hubungkan Figma
```bash
claude plugin install figma@claude-plugins-official
```
Lalu di Claude Code ketik `/mcp` → pilih figma → Authenticate. File desain: `ka9usQ7CgAn6YIGJ1rLtk1`.

## 4. Plugin JetBrains (opsional)
Di Android Studio: Settings → Plugins → cari "Claude Code [Beta]" → pasang, atau cukup jalankan `claude` di terminal bawaan Android Studio.

## 5. Siapkan proyek Android
1. Package tetap `id.pundi.app` (tidak perlu rename).
2. Tambahkan dependensi (Room, Hilt, Navigation Compose, DataStore, WorkManager, ML Kit) — minta Claude lewat `/feature setup-dependensi` setelah kamu menempelkan `gradle/libs.versions.toml` dan `app/build.gradle.kts`.
3. `./gradlew assembleDebug` harus lolos sebelum fitur pertama.

## 6. Alur harian
```text
cd ~/projects/Pundi && claude
> /feature catat-cepat        # baca PRD+Figma, beri rencana, tunggu OK
(setujui rencana)             # agent room-data → compose-ui → tes
> /review                     # agent reviewer
> /ship                       # tes, commit, push, buka PR
```
Urutan fitur MVP: 1 Catat Cepat → 2 Riwayat → 3 Anggaran + Beranda → 4 Kategori → 5 Laporan → 6 Share-to-Pundi → 7 Pengingat/notifikasi/backup → 8 Onboarding/splash/mode gelap.

## 7. Isi paket
| Bagian | Fungsi |
|---|---|
| `CLAUDE.md` | Aturan proyek yang selalu dibaca |
| `agents/compose-ui` | Layar Compose dari Figma |
| `agents/room-data` | Room, domain, aturan anggaran |
| `agents/parser-test` | Share-to-Pundi + golden test |
| `agents/reviewer` | Review read-only |
| `skills/pundi-feature` | Alur fitur end-to-end |
| `skills/figma-to-compose` | Peta frame D2-xx dan token |
| `skills/money-format` | Rupiah Long + kode formatter |
| `skills/share-import` | Aturan impor bukti |
| `skills/*` pihak ketiga | 14 skill Android/Compose/Kotlin (Google, Chris Banes, rcosteira79), lihat `skills/THIRD_PARTY.md` |
| `agents/build-fixer`, `ui-tester`, `security-reviewer` | Perbaiki build, tulis tes UI, review keamanan |
| `commands` | `/feature`, `/review`, `/ship` |
| `settings.json` | Izin aman + blok file rahasia + hook |
| `hooks/check-hardcoded.sh` | Tolak warna/string hardcode, Double untuk uang, izin SMS |
| `.github/workflows` | CI: tes, lint, build |

## 8. Tips
- Satu fitur = satu cabang = satu PR kecil. Jangan campur fitur.
- Jangan pernah menempelkan data transaksi asli, nomor rekening, atau tangkapan layar bank asli ke Claude atau repo.
- Setelah desain berubah di Figma, perbarui PRD dan tabel layar di `skills/figma-to-compose`.

## 9. Pengembangan otomatis (satu tugas = satu commit)
```bash
git switch main && git pull
scripts/autodev.sh 3      # kerjakan 3 tugas berikutnya dari docs/BACKLOG.md
git log --oneline         # periksa commit kecilnya
```
- Mode manual satu tugas: di `claude` ketik `/next`.
- Setelah tugas terakhir milestone, Claude membuka PR. Kamu coba di emulator, review, lalu merge sendiri.
- Tugas bertanda `[!]` berarti terblokir; baca "Catatan blokir" di backlog.
- Claude membaca `gradle/libs.versions.toml` dan `app/build.gradle.kts` langsung dari repo; tidak perlu ditempel ke chat.
