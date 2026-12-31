#!/usr/bin/env bash
# trien_khai.sh <image>: triển khai bản mới, tự quay về bản cũ nếu không khỏe
set -euo pipefail
cd "$(dirname "$0")"
MOI="$1"
grep -q '^APP_IMAGE=' .env || { echo "Thiếu dòng APP_IMAGE= trong .env" >&2; exit 1; }
CU="$(sed -n 's/^APP_IMAGE=//p' .env)"
CONG="$(sed -n 's/^CONG=//p' .env)"

chay() { APP_IMAGE="$1" docker compose up -d app; }
khoe() {
  for _ in $(seq 1 30); do
    curl -fs "http://127.0.0.1:${CONG:-8080}/actuator/health" >/dev/null && return 0
    sleep 2
  done
  return 1
}

[ -n "${BO_QUA_PULL:-}" ] || docker pull "$MOI"
chay "$MOI"
if khoe; then
  sed -i "s|^APP_IMAGE=.*|APP_IMAGE=$MOI|" .env
  echo "Đã triển khai $MOI"
else
  echo "Bản mới không đạt kiểm tra sức khỏe" >&2
  [ -n "$CU" ] && chay "$CU"
  exit 1
fi
