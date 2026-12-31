#!/usr/bin/env bash
# Pipeline Jenkins thật: một thay đổi đúng, một thay đổi làm hỏng kiểm thử, một thay đổi đúng khi đã có thư viện trong bộ nhớ đệm.
# GIU=1 để giữ lại Jenkins ở http://127.0.0.1:18081 sau khi đo.
set -euo pipefail; cd "$(dirname "$0")"; . ../chung.sh; moi_truong
GOC="$(cd ../.. && (pwd -W 2>/dev/null || pwd))"
docker build -q -t tn-jenkins "$GOC/jenkins" >/dev/null
docker build -q --build-arg NEN=tn-jenkins -t tn13 - < Dockerfile >/dev/null
xoa() { local ds; ds="$(docker ps -aq --filter name=^tn13-)"; [ -z "$ds" ] || docker rm -fv $ds >/dev/null; docker volume rm tn13-chung >/dev/null 2>&1 || true; docker network rm tn13 >/dev/null 2>&1 || true; }
xoa; [ -n "${GIU:-}" ] || trap xoa EXIT
docker network create tn13 >/dev/null; docker volume create tn13-chung >/dev/null
MK="$(head -c 12 /dev/urandom | od -An -tx1 | tr -d ' \n')"
docker run --rm -u root --entrypoint bash -v tn13-chung:/c tn13 -c 'mkdir -p /c/khoa /c/git; ssh-keygen -q -t ed25519 -N "" -f /c/khoa/id; git init -q --bare -b main /c/git/cuahang.git; chown -R jenkins /c/khoa /c/git'
docker run -d --name tn13-dung --privileged --network tn13 --network-alias registry.example -v /var/lib/docker -v "$PWD/vai_tro.sh:/vai_tro.sh:ro" -e MK_REGISTRY="$MK" --entrypoint bash tn13 /vai_tro.sh dung >/dev/null
docker run -d --name tn13-may-chu --privileged --network tn13 --network-alias may-chu -v /var/lib/docker -v "$PWD/vai_tro.sh:/vai_tro.sh:ro" -v "$GOC/trien-khai:/trien-khai:ro" \
  --mount type=volume,src=tn13-chung,dst=/khoa,volume-subpath=khoa -e MK_REGISTRY="$MK" --entrypoint bash tn13 /vai_tro.sh may-chu >/dev/null
docker run -d --name tn13-jenkins --network tn13 -u jenkins -p 127.0.0.1:18081:8080 -v "$PWD/casc.yaml:/casc.yaml:ro" -v "$GOC/cua-hang:/ma:ro" -v "$GOC/jenkins:/jk:ro" \
  --mount type=volume,src=tn13-chung,dst=/khoa,volume-subpath=khoa --mount type=volume,src=tn13-chung,dst=/git,volume-subpath=git \
  -e MK_REGISTRY="$MK" -e DOCKER_HOST=tcp://tn13-dung:2375 -e CASC_JENKINS_CONFIG=/casc.yaml \
  -e JAVA_OPTS='-Xmx512m -Djenkins.install.runSetupWizard=false -Dhudson.security.csrf.GlobalCrumbIssuerConfiguration.DISABLE_CSRF_PROTECTION=true -Dhudson.plugins.git.GitSCM.ALLOW_LOCAL_CHECKOUT=true' tn13 >/dev/null
# Kiểm thử của ứng dụng cần PostgreSQL ở 127.0.0.1:55432, nên đặt cơ sở dữ liệu cùng mạng với Jenkins
docker run -d --name tn13-pg --network container:tn13-jenkins -e POSTGRES_USER=cuahang -e POSTGRES_PASSWORD=mat-khau-thu -e POSTGRES_DB=cuahang postgres:18 -c port=55432 >/dev/null
echo "Jenkins $(docker exec tn13-jenkins java -jar /usr/share/jenkins/jenkins.war --version), $(docker exec tn13-jenkins java -version 2>&1 | head -1)"
docker exec tn13-jenkins bash -c 'mkdir -p ~/.ssh; for i in $(seq 90); do ssh-keyscan may-chu 2>/dev/null > ~/.ssh/known_hosts; [ -s ~/.ssh/known_hosts ] && exit 0; sleep 1; done; exit 1'
docker save postgres:18 | docker exec -i tn13-may-chu docker load >/dev/null
J=http://localhost:8080
trong() { docker exec tn13-jenkins "$@"; }
trong bash -c "until curl -fs $J/job/cuahang/api/json >/dev/null; do sleep 2; done"
trong bash -c 'git clone -q /git/cuahang.git ~/lam 2>/dev/null; cd ~/lam && git config user.name thu && git config user.email thu@example.com; cd /ma && tar --exclude=target -cf - . | tar -xf - -C ~/lam; cp /jk/Jenkinsfile ~/lam/'
so=0
day() {                              # day <lời nhắn> <lệnh sửa>
  so=$((so+1)); trong bash -c "cd ~/lam && $2; git add -A && git commit -qm '$1' && git push -q origin HEAD:main; curl -fs -X POST '$J/job/cuahang/build?delay=0' >/dev/null"
  until trong curl -fs "$J/job/cuahang/job/main/$so/api/json?tree=building" 2>/dev/null | grep -q '"building":false'; do sleep 3; done
  echo "== $1 ($(trong bash -c 'cd ~/lam && git rev-parse HEAD' | cut -c1-12))"
  echo "Kiểm thử: $(trong curl -s "$J/job/cuahang/job/main/$so/testReport/api/json?tree=passCount,failCount,skipCount")"
  echo "Image trong registry: $(trong curl -s -u "day:$MK" http://registry.example/v2/cuahang/tags/list)"
  echo "Máy chủ đang chạy: $(docker exec tn13-may-chu bash -c 'grep ^APP_IMAGE /opt/cuahang/.env')"
}
day 'Thay đổi đúng' 'true'
day 'Thay đổi làm hỏng kiểm thử' "sed -i 's/isEqualTo(499_999)/isEqualTo(499_998)/' src/test/java/vn/example/cuahang/chuong2/KhuyenMaiTest.java"
day 'Sửa lại kiểm thử' "git revert -n HEAD"
trong curl -s --data-urlencode "script=$(cat lay_buoc.groovy)" "$J/scriptText"
