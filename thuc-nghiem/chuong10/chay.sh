#!/usr/bin/env bash
# Số lần ứng dụng phải khởi động lại khi có và không có điều kiện service_healthy.
set -euo pipefail; cd "$(dirname "$0")"; . ../chung.sh; LAN="${LAN:-10}"
export APP_IMAGE="$IMAGE" DB_PASSWORD=mk THANHTOAN_KHOAWEBHOOK=k CONG="${CONG:-18080}" COMPOSE_PROJECT_NAME=tn10
moi_truong
for kieu in co khong; do
  F=(-f ../../trien-khai/compose.yaml); [ $kieu = co ] || F+=(-f khong-cho.yaml)
  loi=0; tong=0
  for _ in $(seq "$LAN"); do
    docker compose "${F[@]}" down -v >/dev/null 2>&1; bd=$(date +%s)
    docker compose "${F[@]}" up -d >/dev/null 2>&1
    until curl -fs "http://127.0.0.1:$CONG/actuator/health" >/dev/null; do sleep 1; done
    tong=$((tong + $(date +%s) - bd))
    n=$(docker inspect -f '{{.RestartCount}}' tn10-app-1); [ "$n" -eq 0 ] || loi=$((loi + 1))
  done
  echo "Chờ kiểm tra sức khỏe: $kieu; $loi/$LAN lần ứng dụng khởi động lỗi; sẵn sàng sau trung bình $((tong / LAN)) s"
done
docker compose -f ../../trien-khai/compose.yaml down -v >/dev/null 2>&1
