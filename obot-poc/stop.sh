#!/usr/bin/env bash
# 停止 Obot。--purge 同时删除容器、数据卷，以及 Obot 启动的 MCP 容器。
set -euo pipefail
cd "$(dirname "$0")"
export PATH="$PATH:/Applications/Docker.app/Contents/Resources/bin:$HOME/.orbstack/bin:/usr/local/bin"
docker rm -f obot >/dev/null 2>&1 && echo "已停止并删除容器 obot" || echo "容器 obot 不存在"
if [ "${1:-}" = "--purge" ]; then
  ids=$(docker ps -aq --filter label=mcp.server.id 2>/dev/null || true)
  [ -n "$ids" ] && docker rm -f $ids >/dev/null && echo "已删除 Obot 启动的 MCP 容器"
  docker volume rm obot-data >/dev/null 2>&1 && echo "已删除数据卷 obot-data" || true
  rm -f .owner-setup-token
fi
