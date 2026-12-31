#!/usr/bin/env bash
# Tải 100 tệp 20 MB với 20 người dùng: qua máy chủ và trực tiếp lên kho S3 (SeaweedFS).
set -euo pipefail; cd "$(dirname "$0")"; . ../chung.sh; trap don EXIT; don; docker network create tn >/dev/null
moi_truong; chay_pg tn
docker run -d --name tn-s3 --network tn -v "$PWD:/cfg:ro" chrislusf/seaweedfs server -s3 -s3.config=/cfg/s3.json -master.volumeSizeLimitMB=1024 -volume.max=20 >/dev/null; sleep 8
docker exec tn-s3 sh -c 'echo "s3.bucket.create -name thu" | weed shell' >/dev/null
for cach in may-chu truc-tiep; do
  docker rm -f tn-app >/dev/null 2>&1 || true
  chay_app tn-app tn -e LUUTRU_DIACHI=http://tn-s3:8333 -e LUUTRU_VUNG=us-east-1 -e LUUTRU_BUCKET=thu -e LUUTRU_MAKHOA=ma-thu -e LUUTRU_KHOABIMAT=bi-mat-thu; cho_khoe tn-app
  echo "== $cach"; (while docker inspect tn-app >/dev/null 2>&1; do docker stats --no-stream --format '{{.CPUPerc}} {{.MemUsage}} {{.NetIO}}' tn-app; done > "/tmp/tn-stats" 2>/dev/null) & NEN=$!
  docker run --rm --network tn -v "$PWD:/k6:ro" -e CACH=$cach -e MB="${MB:-20}" -e VUS="${VUS:-20}" -e LAN="${LAN:-100}" -e DIA_CHI=http://tn-app:8080 grafana/k6 run --quiet /k6/tai-tep.js 2>&1 | grep -E 'iteration_duration|checks_succeeded|checks\.|http_req_failed'
  kill $NEN 2>/dev/null || true; wait $NEN 2>/dev/null || true
  echo "CPU cao nhất: $(sort -rn /tmp/tn-stats | head -1 | cut -d' ' -f1); mẫu cuối (CPU, bộ nhớ, mạng): $(tail -1 /tmp/tn-stats)"
done
