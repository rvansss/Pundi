#!/usr/bin/env bash
# Hook PostToolUse: peringatkan jika file Kotlin yang baru diubah melanggar aturan Pundi.
# Exit 2 = kirim pesan ke Claude agar diperbaiki.
set -u

input="$(cat)"
file="$(printf '%s' "$input" | python3 -c 'import sys,json; print(json.load(sys.stdin).get("tool_input",{}).get("file_path",""))' 2>/dev/null)"

case "$file" in
  *.kt) ;;
  *) exit 0 ;;
esac
[ -f "$file" ] || exit 0

problems=""

# 1. Warna hardcode di luar tema
case "$file" in
  */ui/theme/*) ;;
  *) if grep -nE 'Color\(0x[0-9A-Fa-f]{6,8}\)' "$file" >/dev/null; then
       problems="$problems\n- Warna hardcode (Color(0x...)); pakai MaterialTheme.colorScheme / token tema."
     fi ;;
esac

# 2. Uang memakai Double/Float
if grep -nE '(amount|nominal|balance|limit)[A-Za-z]*\s*:\s*(Double|Float)' "$file" >/dev/null; then
  problems="$problems\n- Uang harus Long (Rupiah), bukan Double/Float."
fi

# 3. String UI hardcode di Text("...")
case "$file" in
  */ui/*) if grep -nE 'Text\(\s*"[^"$]+"' "$file" >/dev/null; then
            problems="$problems\n- String UI hardcode di Text(\"...\"); pindah ke res/values/strings.xml."
          fi ;;
esac

# 4. Izin/praktik yang dilarang
if grep -nE 'READ_SMS|RECEIVE_SMS|NotificationListenerService|AccessibilityService' "$file" >/dev/null; then
  problems="$problems\n- Dilarang: membaca SMS/notifikasi/accessibility. Lihat aturan privasi di CLAUDE.md."
fi

if [ -n "$problems" ]; then
  printf 'Pelanggaran aturan Pundi di %s:%b\n' "$file" "$problems" >&2
  exit 2
fi
exit 0
