#!/usr/bin/env bash
# Chia ứng dụng ba lớp thành module theo từng bước; mỗi bước chạy kiểm thử hành vi và đếm vi phạm bằng Spring Modulith.
set -euo pipefail; cd "$(dirname "$0")"; GOC="$PWD"; MVN="${MVN:-mvn}"
echo "Ngày: $(date +%F)"
TAM="$(mktemp -d)"; trap 'rm -rf "$TAM"' EXIT
cp -r ba-lop/. "$TAM"; cd "$TAM"; git init -q; git config core.autocrlf false
do_buoc() {
  $MVN -B clean test > log.txt 2>&1 || { tail -30 log.txt; exit 1; }
  echo "== $1"; sed -n '/^Module: /,/^\[INFO\]/p' log.txt | grep -v '^\[INFO\]'
  grep -E 'Tests run:.* in ' log.txt | sed 's/.*Tests run/Kiểm thử/'
  mkdir -p "$GOC/so-do"; cp target/spring-modulith-docs/components.puml "$GOC/so-do/$1.puml"
}
do_buoc buoc-0-ba-lop
for p in "$GOC"/buoc-*.patch; do git apply "$p"; do_buoc "$(basename "$p" .patch)"; done
