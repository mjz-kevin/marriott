#!/usr/bin/env bash
# 环境检查：Docker 引擎、镜像仓库可达性、端口、代理。只读，不改任何东西。
set -u
ok()   { printf "  \033[32mOK\033[0m   %s\n" "$*"; }
bad()  { printf "  \033[31mFAIL\033[0m %s\n" "$*"; FAILED=1; }
warn() { printf "  \033[33mWARN\033[0m %s\n" "$*"; }
FAILED=0
cd "$(dirname "$0")"
# Docker Desktop / OrbStack 的 CLI 不一定在 PATH 里
export PATH="$PATH:/Applications/Docker.app/Contents/Resources/bin:$HOME/.orbstack/bin:/usr/local/bin"
[ -f .env ] && set -a && . ./.env && set +a
: "${OBOT_IMAGE:=docker.io/obot/obot:v0.28.2}" "${OBOT_PORT:=8080}"

echo "1) Docker"
if ! command -v docker >/dev/null; then
  bad "docker 命令不存在（装好 Docker Desktop / OrbStack 后重开终端）"
elif ! docker info >/dev/null 2>&1; then
  bad "Docker 引擎没有运行（打开 Docker Desktop / OrbStack 应用）"
else
  ok "$(docker version --format 'client {{.Client.Version}} / server {{.Server.Version}}')"
  ok "$(docker info --format '{{.OperatingSystem}}  CPUs={{.NCPU}}  Mem={{.MemTotal}}')"
  # Docker Desktop 会把容器里挂载的 /var/run/docker.sock 映射到引擎，宿主机上没有这个文件也没关系
  if docker run --rm -v /var/run/docker.sock:/var/run/docker.sock docker.io/library/docker:cli docker version --format '{{.Server.Version}}' >/dev/null 2>&1; then
    ok "容器内可访问 /var/run/docker.sock（Obot 用它启动 MCP 容器）"
  else
    bad "容器内无法访问 /var/run/docker.sock"
  fi
fi

echo "2) 网络（经代理 127.0.0.1:1082）"
P="--proxy http://127.0.0.1:1082 --max-time 15 -s -o /dev/null -w %{http_code}"
for u in https://registry-1.docker.io/v2/ https://mcp.atlassian.com/ https://marriott.harness.io/ https://api.figma.com/v1/ https://registry.npmjs.org/; do
  c=$(curl $P "$u" 2>/dev/null); [ "$c" != "000" ] && ok "$u -> $c" || bad "$u 不可达"
done
c=$(curl --max-time 8 -s -o /dev/null -w %{http_code} https://git.marriott.com/ 2>/dev/null)
[ "$c" != "000" ] && ok "git.marriott.com -> $c" || warn "git.marriott.com 不可达（GitHub MCP 需要内网/VPN，可先跳过）"

echo "3) 端口"
if lsof -nP -iTCP:"$OBOT_PORT" -sTCP:LISTEN >/dev/null 2>&1; then
  warn "端口 $OBOT_PORT 已被占用：$(lsof -nP -iTCP:$OBOT_PORT -sTCP:LISTEN | tail -1 | awk '{print $1, $2}')"
else
  ok "端口 $OBOT_PORT 空闲"
fi

echo
[ $FAILED -eq 0 ] && echo "环境就绪，执行 ./start.sh" || echo "先处理上面的 FAIL 项"
exit $FAILED
