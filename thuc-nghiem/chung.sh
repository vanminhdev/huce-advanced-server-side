# Hàm dùng chung. Biến IMAGE là image ứng dụng đã dựng: docker build -t cuahang:1.0.0 ../cua-hang
IMAGE="${IMAGE:-cuahang:1.0.0}"
export MSYS_NO_PATHCONV=1            # Git Bash trên Windows không đổi đường dẫn trong container
moi_truong() {
  echo "Ngày: $(date +%F)"; docker version --format 'Docker {{.Server.Version}}'
  docker info --format '{{.OperatingSystem}}, {{.NCPU}} CPU, {{.MemTotal}} byte RAM'
}
chay_pg() {                          # chay_pg <mạng>
  docker run -d --name tn-pg --network "$1" -e POSTGRES_USER=cuahang -e POSTGRES_PASSWORD=mk -e POSTGRES_DB=cuahang postgres:18 >/dev/null
  until docker exec tn-pg pg_isready -h 127.0.0.1 -U cuahang -d cuahang >/dev/null 2>&1; do sleep 1; done
}
chay_app() {                         # chay_app <tên> <mạng> [tham số docker thêm...]
  local ten="$1" mang="$2"; shift 2
  docker run -d --name "$ten" --hostname "$ten" --network "$mang" --memory=1g \
    -e DB_URL=jdbc:postgresql://tn-pg:5432/cuahang -e DB_PASSWORD=mk -e SPRING_PROFILES_ACTIVE=dev "$@" "$IMAGE" >/dev/null
}
cho_khoe() {                         # cho_khoe <tên container>
  for _ in $(seq 90); do
    docker logs "$1" 2>&1 | grep -q 'Started CuaHangApplication' && return 0
    sleep 1
  done
  docker logs "$1" | tail -20; return 1
}
sql() { docker exec -i tn-pg psql -U cuahang -d cuahang -qAt "$@"; }
don() {                              # chỉ xóa container và mạng có tên bắt đầu bằng "tn-", "tn"
  local ds; ds="$(docker ps -aq --filter name=^tn-)"
  [ -z "$ds" ] || docker rm -f $ds >/dev/null 2>&1 || true
  docker network rm tn >/dev/null 2>&1 || true
}
