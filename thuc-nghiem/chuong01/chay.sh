#!/usr/bin/env bash
# Heap và số luồng khi rảnh và khi có tải. JVM trong container có heap tối đa 256 MB.
set -euo pipefail; cd "$(dirname "$0")"; . ../chung.sh; trap don EXIT; don; docker network create tn >/dev/null
moi_truong; chay_pg tn
# Image chạy chỉ có JRE, không có jcmd; tín hiệu 3 (SIGQUIT) khiến JVM in heap và stack của mọi luồng ra nhật ký
chay_app tn-app tn -e JAVA_TOOL_OPTIONS=-Xmx256m; cho_khoe tn-app
chup() {
  local out; out="$(docker exec tn-app sh -c 'kill -3 1; sleep 1' ; docker logs --since 3s tn-app 2>&1)"
  echo "Số luồng Java: $(grep -c 'java.lang.Thread.State' <<<"$out")"
  grep -E '^ *(garbage-first heap|DefNew|Tenured|Metaspace) .*used' <<<"$out"
}
echo "== Khi rảnh"; chup
echo "== Khi có tải (50 người dùng, 20 giây)"
docker run --rm -d --name tn-k6 --network tn -v "$PWD/../chuong11:/k6:ro" -e DIA_CHI=http://tn-app:8080 grafana/k6 run --vus 50 --duration 20s /k6/tai.js >/dev/null
sleep 12; chup
