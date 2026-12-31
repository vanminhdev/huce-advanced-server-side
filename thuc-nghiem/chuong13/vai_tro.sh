#!/usr/bin/env bash
# Chạy trong container: vai_tro.sh <dung|may-chu>
set -e
# cgroup v2: chuyển tiến trình vào nhóm con để container bên trong đặt được giới hạn bộ nhớ
mkdir -p /sys/fs/cgroup/init
xargs -rn1 < /sys/fs/cgroup/cgroup.procs > /sys/fs/cgroup/init/cgroup.procs 2>/dev/null || true
sed -e 's/ / +/g' -e 's/^/+/' < /sys/fs/cgroup/cgroup.controllers > /sys/fs/cgroup/cgroup.subtree_control
dockerd --host=unix:///var/run/docker.sock --host=tcp://0.0.0.0:2375 --tls=false --insecure-registry registry.example >/var/log/dockerd.log 2>&1 &
if [ "$1" = dung ]; then
  htpasswd -Bbn day "$MK_REGISTRY" > /tmp/htpasswd
  export REGISTRY_STORAGE_DELETE_ENABLED=true REGISTRY_AUTH=htpasswd REGISTRY_AUTH_HTPASSWD_REALM=thu REGISTRY_AUTH_HTPASSWD_PATH=/tmp/htpasswd
  printf 'version: 0.1\nstorage: {filesystem: {rootdirectory: /var/lib/docker/registry-thu}}\nhttp: {addr: ":80"}\n' > /tmp/registry.yml
  exec docker-registry serve /tmp/registry.yml >/var/log/registry.log 2>&1
fi
until docker info >/dev/null 2>&1; do sleep 1; done
install -d -o trienkhai -m 700 /home/trienkhai/.ssh; install -o trienkhai -m 600 /khoa/id.pub /home/trienkhai/.ssh/authorized_keys
install -d -o trienkhai /opt/cuahang; cp /trien-khai/compose.yaml /trien-khai/trien_khai.sh /opt/cuahang/
printf 'APP_IMAGE=\nDB_PASSWORD=mk\nTHANHTOAN_KHOAWEBHOOK=k\nCONG=8080\n' > /opt/cuahang/.env; chown -R trienkhai /opt/cuahang
until su trienkhai -c "docker login registry.example -u day -p $MK_REGISTRY" >/dev/null 2>&1; do sleep 1; done
exec /usr/sbin/sshd -D
