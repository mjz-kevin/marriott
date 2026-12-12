---
name: profile-select
description: >-
  选择并在本地记住当前的 AI SDLC 团队 profile。profile 的 *.yaml 文件位于当前用户
  家目录的 .cursor/profiles/（macOS/Linux 为 ~/.cursor/profiles，Windows 为
  %USERPROFILE%\.cursor\profiles）；用 `profile.py resolve` 获取确切路径。
  首次使用时列出可用 profile 供用户选择，把选择保存在本地（按仓库区分），
  之后每个 Agent 与 Skill 都从这里读取当前 profile、不再追问；只有用户明确要求
  切换时才重新选择。任何需要读取 profile 配置（Confluence 落点、Jira
  项目、命名模板、模板路径等）的流程，都应先用本 skill 获取当前
  profile 的路径。macOS 与 Windows 均可用。
---

# profile-select（选择并记住团队 profile）

集中管理「当前是哪个团队 profile」。**选择本身**保存在用户本机（不入库），
并按仓库根路径记忆，因此**每台机器 + 每个仓库只问一次**。

## profile 文件位置（profile 路径）

profile 的 `*.yaml` 文件安装在**当前用户家目录的 `.cursor/profiles/`
目录**（`init/templates/` 下的安装脚本会把 `profiles/` 复制进 `~/.cursor/`）：

- **macOS / Linux：** `~/.cursor/profiles/*.yaml`（即 `$HOME/.cursor/profiles/`）
- **Windows：** `%USERPROFILE%\.cursor\profiles\*.yaml`

若安装时设置了 `CURSOR_HOME` 环境变量，则基准目录为 `$CURSOR_HOME/profiles/`，
而不是家目录下的 `.cursor`。

**脚本如何找到它（不要写死）：** `profile.py` 在运行时从**脚本自身位置**
（`<cursor-home>/skills/profile-select/scripts/`）**向上回溯**解析该目录，直到
找到同级的 `.cursor/profiles`——因此当 skill 安装在 `~/.cursor/skills/...` 下时，
会解析到 `~/.cursor/profiles/`。始终以 `profile.py resolve` 打印的路径为
唯一事实来源；绝不要假设写死的路径。对于 skill 位于
`<repo>/.cursor/skills/profile-select/scripts/` 的开发检出，同样的向上回溯逻辑会解析到仓库的
`<repo>/.cursor/profiles/`。

| 维度 | 说明 |
|-----------|-------------|
| 定位 | 首次询问并记住 profile；之后静默返回已记住的 profile |
| 输入 | 用户在可用 profile 中的选择（仅首次使用或明确切换时） |
| 产出 | 当前 profile 的名称与绝对路径（供其他 Skill 读取配置） |
| 边界 | 不解读业务配置语义、不写业务文件；只负责「选哪个 + 记住 + 解析路径」 |

## 跨平台说明（macOS / Windows）

- 脚本只依赖 **Python 3 标准库**。
- **优先从 `setup.json` 解析 Python 解释器（与 `upload_confluence_v2.py` 同源）。** 运行下面任何命令之前，先读取已解析出的 profiles 目录下的 `setup.json`（即 `profile.py resolve` 结果的父目录 `.cursor/profiles/`——例如 `~/.cursor/profiles/setup.json`；文件很短），取与当前平台匹配的小节（`windows` / `macos` / `linux`）中的 `python` 字段，缺失则回退到 `common` 小节。把该绝对路径作为每条命令里的 `python`（开头的 `~` 展开为用户家目录）。只有当平台小节与 `common` 的 `python` 都为空（或文件不存在）时，才回退到系统 `PATH` 上的 `python` / `python3`。这样可让解释器与便携运行时布局保持一致（例如 macOS 上 `~/.cursor/AI-SDLC/runtime/python-*/bin/python3`，Windows 上 `C:/AI-SDLC/runtime/python-*/python.exe`）。
- 记忆文件的位置（可用 `PROFILE_SELECT_HOME` 覆盖）：
  - **Windows：** `%APPDATA%\ai-sdlc-profile-select\selection.json`
  - **macOS / Linux：** `~/.config/ai-sdlc-profile-select/selection.json`
- 记忆按**仓库根路径**分桶，因此不同仓库互不影响。

下面的命令假定以 skill 根目录 `.cursor/skills/profile-select` 作为工作
目录；脚本会从脚本位置向上回溯定位 `.cursor/profiles`
目录（安装后解析到 `~/.cursor/profiles/`），与
当前工作目录无关。

## 何时使用

任何需要读取 profile 配置的 Agent / Skill 都应在读取配置**之前**调用本 skill
以获取当前 profile：

- 当某个 Agent（eval / tech-solution / userstory）初始化并确定 profile 时。
- 当某个发布 / 编写类 Skill 需要 `mcp.confluence.*` / `mcp.jira.*` 之类配置时。

只读、仅展示、无需写入的场景，也应先解析 profile，
再读取对应的 yaml。

## 如何使用（供调用方遵循）

> 下面每条命令里的 `python` 都是占位符，代表从 `.cursor/profiles/setup.json` 解析出的解释器（见「跨平台说明」）；请替换为该绝对路径（只有当 `setup.json` 中为空时才回退到系统 `python` / `python3`）。

### 第 1 步 —— 是否已有记忆？

```bash
python scripts/profile.py show
```

- **退出码 0**（打印 profile 名称）-> 已记住，**直接进入第 3 步**，不要再追问用户。
- **退出码 2**（尚未选择 / 已记住的 profile 不再存在）-> 进入第 2 步询问用户。

### 第 2 步 —— 首次选择（仅当没有记忆时）

列出可用 profile 及其关键字段（team / name / Confluence space / Jira project），便于用户辨识：

```bash
python scripts/profile.py list
```

用 `AskQuestion` 让用户在这些选项中挑选一个（**必须由用户明确选择；不要推断**），
然后记住它：

```bash
python scripts/profile.py use <name>     # name 是去掉 .yaml 的文件名，例如 app-prod
```

若 `list` 找不到任何 profile，或用户选择的文件不存在 -> 阻塞、报告并停止；不要猜。

#### 提问规则（强制）

profile 选择是一个有独立生命周期的**独立决策**（问一次，之后记住）。绝不要把它折叠进其他问题：

1. **一个问题，只问 profile。** 第 2 步的 `AskQuestion` 只承载一个问题，其选项就是 `profile.py list` 打印出的 profile（每个 profile 一个选项，标注 name + team + Confluence space / Jira project）。不要把业务动作（发布 / 导出 PDF / 跳过 / 保留在 Jira 等）作为选项加入，也不要把「选择 / 配置 profile」作为选项塞进某个业务问题里。
2. **事前问，而不是事中问。** 在调用方的初始化步骤解析 profile（最晚也要在第一个需要配置的步骤之前），并在给出任何依赖它的业务选择**之前**完成本 skill。若后续步骤（如发布）发现没有已记住的 profile，先问这个独立问题，再在另一次后续提问中问业务问题。
3. **只通过脚本检测。** 「是否存在 profile」只依据 `profile.py show` / `list` / `resolve` 的退出码判断。绝不要根据*当前工作区*是否有 `.cursor/profiles/` 目录就断定「没有 profile」——安装后 profile 位于 `~/.cursor/profiles/`。
4. **完全没有 profile 是阻塞，不是选项。** 当 `list` 以 2 退出时，用一条独立消息报告 `blocked`（说明搜索了哪个目录，以及必须安装角色包 / 把 profile 复制到 `~/.cursor/profiles/`），然后停止。不要把绕过 profile 的变通做法（例如「手工输入 Confluence space / 父页面」）混进同一个问题里。

### 第 3 步 —— 解析路径并交给下游

```bash
python scripts/profile.py resolve        # 打印当前 profile 的绝对路径
```

把该路径（或其名称）传给需要配置的 Skill；下游按既有的键从这份 yaml
读取（例如 `mcp.confluence.space`）。若 resolve 返回退出码 2 -> 回到第 2 步。

## 切换 profile（仅当用户明确要求时）

只有用户明确说出类似「切到 X / 换成测试环境 / 用 cms」时才重新选择：

```bash
python scripts/profile.py list           # 可选，展示选项
python scripts/profile.py use <new-name>  # 覆盖记忆
```

清除当前仓库的记忆（下次会重新询问）：

```bash
python scripts/profile.py clear
```

**除非用户明确要求切换，否则不要再追问，也不要改动已记住的 profile。**

## 命令参考

| 命令 | 定位 | 关键退出码 |
|---------|---------|----------------|
| `profile.py show` | 显示当前仓库已记住的 profile | 0 已记住 / 2 未记住 |
| `profile.py list` | 列出可用 profile 及关键字段 | 0 / 2 无 profile |
| `profile.py use <name>` | 记住该选择（覆盖） | 0 / 2 name 不存在 |
| `profile.py resolve` | 打印当前 profile 的绝对路径 | 0 / 2 未记住 |
| `profile.py clear` | 清除当前仓库的记忆 | 0 |
| `profile.py path` | 打印记忆文件的位置 | 0 |

## 注意事项

- 记忆按仓库区分，因此切换仓库会再问一次——这是预期行为。
- 若已记住的 profile 在仓库中被删除或重命名，`show` / `resolve` 返回退出码 2
  并提示重新选择；不会静默回退到其他 profile。
- 本 skill 不修改 profile 内容，也不校验业务配置是否完整
  （那是各下游 Skill 的职责）。
