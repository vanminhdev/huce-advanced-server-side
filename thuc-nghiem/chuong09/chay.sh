#!/usr/bin/env bash
# Dung lượng, thời gian dựng lại và lượng phải đẩy lên registry của ba Dockerfile sau khi sửa một dòng mã.
set -euo pipefail; cd "$(dirname "$0")"; . ../chung.sh
moi_truong; TAM="$(mktemp -d)"; cp -r ../../cua-hang/. "$TAM"; cp Dockerfile.* "$TAM"
TEP="$TAM/src/main/java/vn/example/cuahang/CuaHangApplication.java"
for loai in mot-giai-doan nhieu-giai-doan tach-layer; do
  docker build -q -f "$TAM/Dockerfile.$loai" -t "tn-img:$loai" "$TAM" >/dev/null
  docker image inspect "tn-img:$loai" --format '{{join .RootFS.Layers "\n"}}' | sort > "$TAM/cu"
  echo "// sửa lúc $(date +%s%N)" >> "$TEP"
  bat_dau=$(date +%s); docker build -q -f "$TAM/Dockerfile.$loai" -t "tn-img:$loai" "$TAM" >/dev/null; het=$(date +%s)
  docker image inspect "tn-img:$loai" --format '{{join .RootFS.Layers "\n"}}' | sort > "$TAM/moi"
  echo "$loai: $(docker image inspect "tn-img:$loai" --format '{{.Size}}') byte; dựng lại $((het - bat_dau)) s; layer mới: $(comm -13 "$TAM/cu" "$TAM/moi" | wc -l)"
  docker history "tn-img:$loai" --format '  {{.Size}}\t{{.CreatedBy}}' | cut -c1-90 | head -8
done
rm -rf "$TAM"
