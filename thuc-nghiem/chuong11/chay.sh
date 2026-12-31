#!/usr/bin/env bash
# Dừng app2 ở giây 20 khi 50 người dùng đang gửi yêu cầu trong 60 giây. Ba cách dừng.
set -euo pipefail; cd "$(dirname "$0")"; . ../chung.sh; trap don EXIT; don; docker network create tn >/dev/null
GIAY="${GIAY:-60}"; DUNG_LUC="${DUNG_LUC:-20}"; moi_truong
mkdir -p certs; [ -f certs/privkey.pem ] || docker run --rm -v "$PWD/certs:/c" --entrypoint openssl alpine/openssl req -x509 -newkey rsa:2048 -nodes \
  -keyout /c/privkey.pem -out /c/fullchain.pem -days 30 -subj /CN=cuahang.example 2>/dev/null
chay_pg tn
for cach in stop kill stop-khong-em; do
  docker rm -f tn-app1 tn-app2 tn-nginx >/dev/null 2>&1 || true
  EM=graceful; [ "$cach" != stop-khong-em ] || EM=immediate
  chay_app tn-app1 tn --network-alias app1 -e SERVER_SHUTDOWN=$EM; cho_khoe tn-app1
  chay_app tn-app2 tn --network-alias app2 -e SERVER_SHUTDOWN=$EM; cho_khoe tn-app2
  docker run -d --name tn-nginx --network tn --network-alias cuahang.example \
    -v "$PWD/../../trien-khai/nginx/cuahang.conf:/etc/nginx/conf.d/default.conf:ro" -v "$PWD/certs:/etc/nginx/certs:ro" nginx:stable >/dev/null; sleep 2
  [ "$cach" != stop ] || for _ in $(seq 10); do docker run --rm --network tn curlimages/curl -sk https://cuahang.example/api/thong-tin | grep -o '"may":"[^"]*"'; done
  (sleep "$DUNG_LUC"; docker "${cach%%-*}" tn-app2 >/dev/null) &
  echo "== $cach"
  docker run --rm --network tn -v "$PWD:/k6:ro" -e DIA_CHI=https://cuahang.example grafana/k6 run --quiet --vus 50 --duration "${GIAY}s" /k6/tai.js 2>&1 | grep -E 'http_req_failed|http_reqs|http_req_duration' ; wait
done
