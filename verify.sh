#!/usr/bin/env bash
# logisim-web-core — tek komutla doğrulama.
#   ./verify.sh
# Kontroller:
#   1) TeaVM JS derlemesi
#   2) Node.js ile selfTest doğruluk tablosu (NOT: 0→1, 1→0) kontrolü.
#   3) SPIN testi: süreç kendi kendine kapanmalı (tarayıcı donmasına yol açmasın)
#   4) Boyut ölçümü (ham / gzip)
set -uo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT"

JS="build/generated/teavm/js/logisim-web-core.js"
FAIL=0

say() { printf '%s\n' "$*"; }
ok()  { printf '  \033[32m✓\033[0m %s\n' "$*"; }
bad() { printf '  \033[31m✗\033[0m %s\n' "$*"; FAIL=1; }

say "== 1) Derleme =="
if ./gradlew generateJavaScript --console=plain -q > /tmp/lwc-build.log 2>&1; then
  ok "generateJavaScript"
  # TeaVM çıktısını proje ismiyle adlandırır; arayüz/script'ler logisim-web-core.js bekliyor.
  if [[ -f "build/generated/teavm/js/logisim-evolution-web-core-js.js" ]]; then
    cp "build/generated/teavm/js/logisim-evolution-web-core-js.js" "build/generated/teavm/js/logisim-web-core.js"
  fi
else
  bad "derleme başarısız (bkz. /tmp/lwc-build.log)"
  sed -n '1,20p' /tmp/lwc-build.log
  exit 1
fi

say "== 2) Truth table =="
OUT=$(node -e "
  const m = require('$ROOT/$JS');
  process.stdout.write(m.selfTest());
" 2>/dev/null)
if [[ "$OUT" == "NOT truth table: 0→1, 1→0" ]]; then
  ok "$OUT"
else
  bad "beklenmeyen çıktı: $OUT"
fi

say "== 3) Spin testi (olay döngüsü) =="
# Süreç 8 saniye içinde KENDİ kendine bitmeli. Bitmezse tarayıcı da donar.
START=$(date +%s%N)
timeout 8 node -e "
  const m = require('$ROOT/$JS');
  m.selfTest();
" >/dev/null 2>&1
CODE=$?
ELAPSED=$(( ($(date +%s%N) - START) / 1000000 ))
if [[ $CODE -eq 0 ]]; then
  ok "süreç kendiliğinden kapandı (${ELAPSED} ms)"
elif [[ $CODE -eq 124 ]]; then
  bad "SÜREÇ KİLİTLENDİ (8 s'de bitmedi) → tarayıcıda sayfa donar!"
  bad "İpucu: Simulator.automaticSimulationThread = false ayarı kaybolmuş olabilir."
else
  bad "beklenmeyen çıkış kodu: $CODE"
fi

say "== 4) Arayüz sırası (perde script'lerden önce olmalı) =="
ORDER=$(python3 - <<'PY'
import sys
h = open("web/app.html", encoding="utf8").read()
i_boot = h.find('id="boot"')
i_core = h.find('src="../build/generated/teavm/js/logisim-web-core.js')
i_app = h.find('src="app.js')
ok = i_boot > 0 and i_core > 0 and i_app > 0 and i_boot < i_core and i_boot < i_app
print("OK" if ok else "HATALI boot=%d core=%d app=%d" % (i_boot, i_core, i_app))
PY
)
if [[ "$ORDER" == "OK" ]]; then
  ok "açılış perdesi script'lerden önce (tıklamayı engellemez)"
else
  bad "$ORDER"
  bad "Açılış perdesi script'lerden sonra kalırsa sayfa hiç açılmaz!"
fi

say "== 5) Boyut =="
if [[ -f "$JS" ]]; then
  RAW=$(stat -c%s "$JS")
  GZ=$(gzip -c -9 "$JS" | wc -c)
  say "  ham   : ${RAW} B ($(( RAW / 1024 )) KB)"
  say "  gzip  : ${GZ} B ($(( GZ / 1024 )) KB)"
else
  bad "$JS yok"
fi

say ""
if [[ $FAIL -eq 0 ]]; then
  printf '\033[32mTÜM KONTROLLER GEÇTİ\033[0m\n'
else
  printf '\033[31mBAZI KONTROLLER BAŞARISIZ\033[0m\n'
fi
exit $FAIL