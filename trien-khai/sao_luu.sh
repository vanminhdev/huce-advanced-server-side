#!/usr/bin/env bash
# sao_luu.sh <thư mục đích>: tệp .dump chỉ xuất hiện khi sao lưu thành công
set -euo pipefail
cd "$(dirname "$0")"
TEP="$1/cuahang_$(date +%F_%H%M%S).dump"
docker compose exec -T db pg_dump -U cuahang -Fc cuahang > "$TEP.tam"
mv "$TEP.tam" "$TEP"
echo "$TEP"
