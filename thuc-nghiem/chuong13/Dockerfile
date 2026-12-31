# Một image dùng cho cả bốn vai trò của thực nghiệm: Jenkins, Docker để dựng, registry, máy chủ thử nghiệm
ARG NEN
FROM ${NEN}
USER root
RUN apt-get update && apt-get install -y --no-install-recommends docker.io docker-registry docker-compose openssh-server apache2-utils iptables curl \
 && rm -rf /var/lib/apt/lists/* && useradd -m -s /bin/bash -G docker trienkhai && mkdir -p /run/sshd
