#!/usr/bin/env bash
# Trung vị thời gian lấy 50 đơn kèm tên khách theo ba cách. 100.000 đơn, 10.000 khách.
set -euo pipefail; cd "$(dirname "$0")"; . ../chung.sh; trap don EXIT; don; docker network create tn >/dev/null
SO_LAN="${SO_LAN:-2000}"; moi_truong; chay_pg tn; sql < du-lieu.sql
do_mot() {                           # do_mot <tên> <tệp>
  docker cp -q "$2" tn-pg:/tmp/q.sql
  docker exec tn-pg sh -c "cd /tmp && rm -f pgbench_log* && pgbench -n -l -M prepared -t $SO_LAN -f q.sql -U cuahang cuahang >/dev/null 2>&1 && sort -n -k3 pgbench_log.* | awk '{a[NR]=\$3} END {printf \"%.3f ms (trung vị), %.3f ms (p95)\n\", a[int((NR+1)/2)]/1000, a[int(NR*0.95)]/1000}'" | sed "s/^/$1: /"
}
do_mot "JOIN xuyên lược đồ" join.sql
do_mot "Hai truy vấn" hai-truy-van.sql
do_mot "Bảng đọc riêng" bang-doc.sql
