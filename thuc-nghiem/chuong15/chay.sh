#!/usr/bin/env bash
# Triển khai bản tốt, bản lỗi (tự quay về), sao lưu, xóa sạch rồi phục hồi và đo thời gian.
# Mô phỏng trên một máy; bản đầy đủ của giáo trình dùng hai máy ảo.
set -euo pipefail; cd "$(dirname "$0")"; . ../chung.sh; moi_truong
TAM="$(mktemp -d)"; cp ../../trien-khai/compose.yaml ../../trien-khai/*.sh "$TAM"; cd "$TAM"
export COMPOSE_PROJECT_NAME=tn15 BO_QUA_PULL=1
trap 'docker compose down -v >/dev/null 2>&1; rm -rf "$TAM"' EXIT
printf 'APP_IMAGE=\nDB_PASSWORD=mk\nTHANHTOAN_KHOAWEBHOOK=k\nCONG=18080\n' > .env
printf 'FROM %s\nENTRYPOINT ["java","-jar","khong-co.jar"]\n' "$IMAGE" | docker build -q -t cuahang:loi - >/dev/null
bash trien_khai.sh "$IMAGE" 2>&1 | tail -1
bash trien_khai.sh cuahang:loi 2>&1 | grep -v Container || true
echo "Đang chạy: $(docker compose ps app --format '{{.Image}}')"
until curl -fs http://127.0.0.1:18080/actuator/health >/dev/null; do sleep 1; done
curl -sf -o /dev/null -H 'Content-Type: application/json' -d '{"khachId":"00000000-0000-0000-0000-0000000000aa","dong":[{"sanPhamId":"00000000-0000-0000-0000-000000000001","ten":"But","donGia":5000,"soLuong":1}]}' http://127.0.0.1:18080/api/don-hang
DUMP="$(bash sao_luu.sh "$TAM")"; echo "Bản sao lưu: $(wc -c < "$DUMP") byte"
docker compose down -v >/dev/null 2>&1; echo "Đã xóa máy cũ (container và volume)"
t0=$(date +%s); docker compose up -d --wait db >/dev/null 2>&1; t1=$(date +%s)
docker compose exec -T db pg_restore -U cuahang -d cuahang --exit-on-error < "$DUMP"; t2=$(date +%s)
docker compose up -d app >/dev/null 2>&1; until curl -fs http://127.0.0.1:18080/actuator/health >/dev/null; do sleep 1; done; t3=$(date +%s)
echo "Dựng cơ sở dữ liệu: $((t1-t0)) s; phục hồi: $((t2-t1)) s; khởi động ứng dụng: $((t3-t2)) s; tổng: $((t3-t0)) s"
echo "Số đơn sau phục hồi: $(docker compose exec -T db psql -U cuahang -Atc 'SELECT count(*) FROM donhang.don_hang')"
