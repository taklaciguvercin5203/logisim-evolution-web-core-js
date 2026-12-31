#!/usr/bin/env bash
# logisim-web-core — tarayıcı/telefon test sunucusu.
#
# Kullanım:
#   ./serve.sh              # eksikse derler, 8000 portunda sunar
#   ./serve.sh 8080         # farklı port
#   ./serve.sh --no-build   # derlemeyi atla, doğrudan sun
#
# Çıktıda masaüstü (localhost) ve telefon (LAN IP) adresleri yazılır.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT"

PORT=8000
DO_BUILD=1
for arg in "$@"; do
  case "$arg" in
    --no-build) DO_BUILD=0 ;;
    ''|*[!0-9]*) ;;
    *) PORT="$arg" ;;
  esac
done

JS="build/generated/teavm/js/logisim-web-core.js"

if [[ "$DO_BUILD" -eq 1 ]]; then
  # Kaynak JS'ten yeniyse yeniden derle
  if [[ ! -f "$JS" ]] \
     || [[ -n "$(find src build.gradle.kts -newer "$JS" -type f -print -quit 2>/dev/null)" ]]; then
    echo "==> TeaVM derlemesi (generateJavaScript)…"
    ./gradlew generateJavaScript --console=plain -q
    # TeaVM çıktısını proje ismiyle adlandırır; arayüz/script'ler logisim-web-core.js bekliyor.
    if [[ -f "build/generated/teavm/js/logisim-evolution-web-core-js.js" ]]; then
      cp "build/generated/teavm/js/logisim-evolution-web-core-js.js" "build/generated/teavm/js/logisim-web-core.js"
    fi
  else
    echo "==> Çıktı güncel, derleme atlandı."
  fi
fi

if [[ ! -f "$JS" ]]; then
  echo "HATA: $JS yok. Önce: ./gradlew generateJavaScript" >&2
  exit 1
fi

RAW=$(stat -c%s "$JS")
GZ=$(gzip -c -9 "$JS" | wc -c)
echo "==> Çekirdek: ${RAW} B ham / ${GZ} B gzip"

# LAN IP (telefon için)
LAN_IP=""
if command -v ip >/dev/null 2>&1; then
  LAN_IP=$(ip route get 1.1.1.1 2>/dev/null | awk '{for(i=1;i<=NF;i++) if($i=="src") {print $(i+1); exit}}')
fi
if [[ -z "$LAN_IP" ]] && command -v hostname >/dev/null 2>&1; then
  LAN_IP=$(hostname -I 2>/dev/null | awk '{print $1}')
fi

echo
echo "  Devre tasarımı : http://localhost:${PORT}/web/app.html"
echo "  Çekirdek testi : http://localhost:${PORT}/web/"
if [[ -n "$LAN_IP" ]]; then
  echo "  Telefon        : http://${LAN_IP}:${PORT}/web/app.html     (aynı Wi-Fi ağında)"
fi
echo "  Android USB (adb reverse tcp:${PORT} tcp:${PORT}) → http://localhost:${PORT}/web/app.html"
echo
echo "  Not: gzip acik (${GZ} B transfer), onbellek kapali (bayat dosya servis edilmez)."
echo "  ILK ACILISTA sert yenile:  Ctrl+Shift+R  (Mac: Cmd+Shift+R)"
echo "  Durdurmak icin: Ctrl+C"
echo

exec python3 "$ROOT/serve.py" "$PORT"