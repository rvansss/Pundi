#!/usr/bin/env bash
# Menjalankan /next berulang-ulang (satu tugas = satu commit) sampai selesai atau terblokir.
# Pemakaian:  scripts/autodev.sh [jumlah_tugas]   (default 5)
set -euo pipefail
cd "$(dirname "$0")/.."

N="${1:-5}"
LOG_DIR=".autodev-logs"
mkdir -p "$LOG_DIR"

if [ -n "$(git status --porcelain)" ]; then
  echo "Working tree belum bersih. Commit atau stash dulu." >&2
  exit 1
fi

for i in $(seq 1 "$N"); do
  before="$(git rev-parse HEAD)"
  stamp="$(date +%Y%m%d-%H%M%S)"
  echo "=== Tugas $i/$N ($stamp) ==="
  claude -p "/next" \
    --permission-mode acceptEdits \
    --max-turns 60 \
    2>&1 | tee "$LOG_DIR/$stamp.log"

  after="$(git rev-parse HEAD)"
  if [ "$before" = "$after" ]; then
    echo "Tidak ada commit baru. Berhenti (backlog selesai, terblokir, atau ada masalah). Lihat $LOG_DIR/$stamp.log"
    exit 0
  fi
  if git log -1 --pretty=%s | grep -q '^chore(backlog): blokir'; then
    echo "Tugas diblokir. Berhenti agar kamu bisa memeriksa docs/BACKLOG.md."
    exit 0
  fi
  git log -1 --oneline
done
echo "Selesai $N tugas. Periksa di emulator lalu review PR."
