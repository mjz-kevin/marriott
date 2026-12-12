#!/usr/bin/env bash
# 启动 Obot（Docker 评估模式，内置 PostgreSQL），开启认证，预置本地 owner 账号。
set -euo pipefail
cd "$(dirname "$0")"
export PATH="$PATH:/Applications/Docker.app/Contents/Resources/bin:$HOME/.orbstack/bin:/usr/local/bin"
[ -f .env ] || cp .env.example .env
set -a; . ./.env; set +a

if docker ps -a --format '{{.Names}}' | grep -qx obot; then
  if [ "${1:-}" = "--recreate" ]; then
    echo "重建容器 obot（保留数据卷 obot-data）..."
    docker rm -f obot >/dev/null
  else
    echo "容器 obot 已存在：$(docker ps -a --filter name=^obot$ --format '{{.Status}}')"
    echo "重启用 docker start obot；改了 .env 用 ./start.sh --recreate；全新开始用 ./stop.sh --purge 后再 ./start.sh"
    exit 0
  fi
fi

echo "拉取镜像 $OBOT_IMAGE ..."
docker pull -q "$OBOT_IMAGE"

# 一次性 owner 激活 token，只写进 0600 文件，不打印到日志；重建时沿用同一个值
umask 077
[ -s .owner-setup-token ] || openssl rand -hex 32 > .owner-setup-token
SETUP_TOKEN=$(cat .owner-setup-token)

docker run -d --name obot --hostname obot --restart unless-stopped \
  -v obot-data:/data \
  -v /var/run/docker.sock:/var/run/docker.sock \
  -p "127.0.0.1:${OBOT_PORT}:8080" \
  -e OBOT_SERVER_HOSTNAME="localhost:${OBOT_PORT}" \
  -e OBOT_SERVER_ENABLE_AUTHENTICATION=true \
  -e OBOT_SERVER_LOCAL_AUTH_INITIAL_OWNER_EMAIL="$OBOT_OWNER_EMAIL" \
  -e OBOT_SERVER_LOCAL_AUTH_INITIAL_OWNER_SETUP_TOKEN="$SETUP_TOKEN" \
  -e OBOT_SERVER_MCPBASE_IMAGE="${OBOT_MCP_BASE_IMAGE:-marriott/obot-mcp-base:v0.28.0}" \
  -e HTTP_PROXY -e HTTPS_PROXY -e NO_PROXY \
  -e http_proxy="$HTTP_PROXY" -e https_proxy="$HTTPS_PROXY" -e no_proxy="$NO_PROXY" \
  "$OBOT_IMAGE" >/dev/null

echo "等待 Obot 就绪 ..."
for i in $(seq 1 60); do
  curl -fs -o /dev/null "http://localhost:${OBOT_PORT}/" && break
  sleep 2
done
curl -fs -o /dev/null "http://localhost:${OBOT_PORT}/" || { echo "超时，查看日志：docker logs obot"; exit 1; }

echo
echo "Obot 已启动： http://localhost:${OBOT_PORT}"
echo "首次激活 owner（链接等同密码，不要截图/外发）："
echo "  open \"http://localhost:${OBOT_PORT}/activate#token=\$(cat .owner-setup-token)\""
echo "设置 ≥12 位密码后，用 ${OBOT_OWNER_EMAIL} 登录。下一步见 POC.md 第 3 节。"
