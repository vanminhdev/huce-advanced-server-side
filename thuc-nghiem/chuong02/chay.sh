#!/usr/bin/env bash
# Thêm rồi xóa một hình thức khuyến mãi ở hai bản mã, đếm tệp và dòng thay đổi bằng git, chạy kiểm thử sau mỗi bước.
set -euo pipefail; cd "$(dirname "$0")"; GOC="$PWD"; MVN="${MVN:-mvn}"
echo "Ngày: $(date +%F)"
TAM="$(mktemp -d)"; trap 'rm -rf "$TAM"' EXIT
for ban in if giao-dien; do
  cp -r "ban-$ban" "$TAM/$ban"; cd "$TAM/$ban"; rm -rf target; echo target/ > .gitignore
  git init -q; git config user.name thu; git config user.email thu@example.com; git config core.autocrlf false
  git add -A; git commit -qm goc
  echo "== $ban, ban đầu: $($MVN -q -B test >"$TAM/log" 2>&1 && echo 'kiểm thử đạt' || { cat "$TAM/log"; echo 'kiểm thử hỏng'; })"
  for viec in them xoa; do
    git checkout -q -b "$viec" "$(git rev-list --max-parents=0 HEAD)"
    python "$GOC/thay_doi.py" "$ban" "$viec"; git add -A
    echo "-- $ban, $viec: $($MVN -q -B test >"$TAM/log" 2>&1 && echo 'kiểm thử đạt' || { tail -20 "$TAM/log"; echo 'kiểm thử hỏng'; })"
    git diff --cached --no-renames --name-status; git diff --cached --no-renames --numstat; git diff --cached --no-renames --shortstat
    git commit -qm "$viec"
  done
  cd "$GOC"
done
