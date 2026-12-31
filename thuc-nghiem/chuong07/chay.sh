#!/usr/bin/env bash
# Dừng đột ngột khi bộ xử lý đang chạy, rồi khởi động lại. Đối chiếu tồn kho với số đơn.
set -euo pipefail; cd "$(dirname "$0")"; . ../chung.sh; trap don EXIT; don; docker network create tn >/dev/null
SP=00000000-0000-0000-0000-000000000001; KH=00000000-0000-0000-0000-0000000000aa; SO_DON="${SO_DON:-20}"
moi_truong; chay_pg tn
chay_app tn-app tn -e KHO_TREXULY=5s; cho_khoe tn-app
sql -c "INSERT INTO kho.ton VALUES ('$SP', 1000)"
for _ in $(seq "$SO_DON"); do
  docker run --rm --network tn curlimages/curl -sf -o /dev/null -H 'Content-Type: application/json' \
    -d "{\"khachId\":\"$KH\",\"dong\":[{\"sanPhamId\":\"$SP\",\"ten\":\"But\",\"donGia\":5000,\"soLuong\":1}]}" http://tn-app:8080/api/don-hang
done
docker kill tn-app >/dev/null
echo "Ngay sau sự cố: đơn=$(sql -c 'SELECT count(*) FROM donhang.don_hang') tồn=$(sql -c 'SELECT so_luong FROM kho.ton') chưa xong=$(sql -c "SELECT count(*) FROM event_publication WHERE completion_date IS NULL")"
docker start tn-app >/dev/null; sleep "${CHO:-45}"
echo "Sau khởi động lại: đơn=$(sql -c 'SELECT count(*) FROM donhang.don_hang') tồn=$(sql -c 'SELECT so_luong FROM kho.ton') chưa xong=$(sql -c "SELECT count(*) FROM event_publication WHERE completion_date IS NULL")"
