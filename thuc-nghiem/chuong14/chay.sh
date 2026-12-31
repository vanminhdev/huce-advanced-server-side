#!/usr/bin/env bash
# Cùng khai báo thanh-toan.thoi-gian-cho ở bốn nguồn, bỏ dần nguồn ưu tiên cao nhất.
set -euo pipefail; cd "$(dirname "$0")"; . ../chung.sh; trap don EXIT; don; docker network create tn >/dev/null; moi_truong; chay_pg tn
C=(-e DB_URL=jdbc:postgresql://tn-pg:5432/cuahang -e DB_PASSWORD=mk -e THANHTOAN_KHOAWEBHOOK=k)
doc() {                              # doc <tên> <số tham số docker> tham số docker... tham số ứng dụng...
  local ten="$1" n="$2"; shift 2; local d=("${@:1:n}"); local a=("${@:n+1}")
  docker rm -f tn-app >/dev/null 2>&1 || true
  docker run -d --name tn-app --network tn "${C[@]}" "${d[@]}" "$IMAGE" "${a[@]}" >/dev/null; cho_khoe tn-app
  echo "$ten: $(docker run --rm --network tn curlimages/curl -s http://tn-app:8080/api/thong-tin | grep -o '"thoiGianCho":"[^"]*"')"
}
doc "Đủ bốn nguồn" 4 -e SPRING_PROFILES_ACTIVE=dev -e THANHTOAN_THOIGIANCHO=3s --thanh-toan.thoi-gian-cho=1s
doc "Bỏ tham số dòng lệnh" 4 -e SPRING_PROFILES_ACTIVE=dev -e THANHTOAN_THOIGIANCHO=3s
doc "Bỏ tiếp biến môi trường" 2 -e SPRING_PROFILES_ACTIVE=dev
doc "Chỉ còn application.yaml" 0
echo "== Thiếu khóa webhook"
docker run --rm --network tn -e DB_URL=jdbc:postgresql://tn-pg:5432/cuahang -e DB_PASSWORD=mk "$IMAGE" 2>&1 | grep -A12 'APPLICATION FAILED' || true
