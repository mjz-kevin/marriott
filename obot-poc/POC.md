# Obot PoC：一个 vMCP 聚合现有官方 MCP

目标：验证「Cursor 只配一个 MCP 地址 → Obot vMCP → 原样复用官方 MCP（不写工具代码）→ 每个人用自己的凭证」。

## 0. 前提

- 已安装并打开 Docker Desktop 或 OrbStack（`docker info` 能返回）
- 本机代理 `127.0.0.1:1082` 在运行（容器通过 `host.docker.internal:1082` 出网）
- 资源：Obot 要 2 CPU / 4 GB；每个按人部署的 MCP 容器另需约 150–300 MB

## 1. 检查环境

```bash
cd ~/marriott/obot-poc
./check.sh
```

## 2. 启动 Obot

```bash
./start.sh
open "http://localhost:8080/activate#token=$(cat .owner-setup-token)"   # 设置 owner 密码
```

停止：`./stop.sh`；彻底清理（含数据卷与 MCP 容器）：`./stop.sh --purge`

## 3. 在 Obot 里登记现有 MCP（管理员，MCP Servers → Catalog）

| 组件 | 类型 | 配置 | 凭证字段策略 |
| --- | --- | --- | --- |
| atlassian | Remote | URL `https://mcp.atlassian.com/v2/mcp` | 上游 OAuth（每人首次连接授权） |
| harness | Node / npx | 包 `harness-mcp-v2`；env `HARNESS_BASE_URL=https://marriott.harness.io` | `HARNESS_ACCOUNT_ID` 预置，`HARNESS_API_KEY` **连接时由用户提供** |
| figma | Node / npx | 包 `figma-developer-mcp`，参数 `--stdio` | `FIGMA_API_KEY` **连接时由用户提供** |
| github | Node / npx | 包 `github-mcp-server-js`；env `GITHUB_SERVER_URL=git.marriott.com`、`GITHUB_PERMISSION=read-write` | `GITHUB_TOKEN` **连接时由用户提供**（需本机/服务器能访问 GHES，可后置） |

建议顺序：atlassian → harness → figma → github（本机网络从易到难）。

## 4. 建 vMCP（MCP Gateway → vMCPs → Create）

1. 加入以上组件，为每个组件设置工具前缀（如 `jira_`、`harness_`），只勾选工具链用到的工具。
2. 用 Profile 把 vMCP 授权给自己（后续测试多用户时再加第二个账号）。
3. 复制连接地址：`http://localhost:8080/mcp-connect/<vmcp-id>`。

## 5. Cursor 接入（只这一条）

写到 `~/marriott/obot-poc/.cursor/mcp.json`，用 Cursor 打开本文件夹：

```json
{ "mcpServers": { "obot": { "url": "http://localhost:8080/mcp-connect/<vmcp-id>" } } }
```

首次连接 Cursor 会走 Obot 的 OAuth 登录，然后按组件提示填凭证 / 授权 Atlassian。

## 6. 验收清单

| # | 验证项 | 通过标准 | 结果 |
| --- | --- | --- | --- |
| 1 | 一个地址聚合 | Cursor 里只有 `obot` 一个 MCP，`tools/list` 含 atlassian / harness / figma 工具 | |
| 2 | 不写代码复用官方工具 | 工具名、参数来自官方 MCP，Obot 侧无自定义代码 | |
| 3 | Cursor 能完成 Obot OAuth | 连接后状态正常，无需手动贴 Token | |
| 4 | 按人凭证 | 用户 A 的 Harness/Figma 调用返回 A 本人身份；第二个账号连接后看到的是自己的身份 | |
| 5 | 按人隔离部署 | `docker ps` 可见每个用户各自的 harness/figma 容器 | |
| 6 | Atlassian 远程 MCP | 首次 OAuth 后能查 Jira/Confluence；他人看不到你的授权 | |
| 7 | 吊销 | 管理员撤销 Profile 或删除用户实例后，该用户立即无法调用 | |
| 8 | 审计 | Obot 审计日志能查到「谁、何时、调了哪个工具」 | |
| 9 | 离线 / 内网包 | 能否改用内网 npm 镜像或预制镜像运行 MCP（生产必需） | |
| 10 | GHES | 部署到能访问 `git.marriott.com` 的环境后 GitHub MCP 可用 | |

## 已知限制（先写下，验证时确认）

- Docker 模式挂载宿主 Docker socket，等同宿主机权限，只用于本机评估；生产用 Kubernetes。
- Docker Desktop 在公司规模下需要付费订阅；OrbStack 商用同样需要授权。
- Token 层面没有 `act` / `agent_owner` 这类「AI 调用」声明，如合规要求需另行补充。
- Confluence 写页仍走 `confluence-publish` 脚本，不经过 MCP。
