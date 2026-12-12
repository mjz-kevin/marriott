---
name: build-verify
description: >-
  在 Feature 分支上运行团队 profile 声明的编译 / 构建命令，判定构建是否通过，并对失败日志做
  结构化根因分析（错误类别 / 文件位置 / 根因 / 建议）。
  适用于验证步骤需要确认代码可编译、
  可构建时，或开发提交后需要做构建检查时；
  触发词：编译验证 / 构建验证 / build 校验 / 编译检查 / build verify / compile check。
metadata:
  agent: Dev Agent (D5)
---

# build-verify — 编译 / 构建验证与失败的结构化根因分析

在当前 Feature 分支上运行团队声明的构建命令，给出「通过 / 不通过」的构建结论；失败时把失败日志拆解成结构化条目，便于开发步骤精准修复。

| 维度 | 说明 |
|------|------|
| 定位 | 运行团队构建命令，判定构建是否通过，并对失败日志给出结构化根因分析 |
| 输入 | Feature 分支的代码+团队构建配置 |
| 产出 | 构建结论（通过 / 不通过）+失败时的结构化根因条目 |
| 边界 | 只做编译 / 构建验证；不改代码、不跑单元测试（单元测试是 unit-test-runner 步骤的职责） |

## 0. 配置取值

`{profile}` 是当前 profile 的文件名（不含扩展名，例如 `app-prod` / `cms-test`），由调用方经 profile 选择步骤解析并传入（`profile.py resolve` 给出其绝对路径）；若未传入或文件不存在→停止，不要猜。

| 定位 | 配置键 |
|------|----|
| 构建工具 | `profiles/{profile}.yaml` → `code.build.*.tool`（`gradle` / `xcodebuild` / `pnpm` / `pnpm-nx`）—— 决定如何组装命令与解析日志 |
| 构建语义 | `profiles/{profile}.yaml` → `code.build.*` 下的语义字段：gradle 用 `tasks`（+可选 `static_check_tasks`）；xcodebuild 用 `project`/`scheme`/`destination`/`action`；pnpm 用 `steps`；pnpm-nx 用 `steps`+`nx.{command,targets}` —— 按被测端/仓库选取（APP：`ios` / `android`；CMS：`cncms` / `monorepo`） |

必需配置键缺失（TBD）→停止并索取；不要猜构建命令。

**命令组装（跨操作系统）**：本 Skill 不从 profile 取现成的命令字符串；而是运行时根据 `tool` 与语义字段组装命令，适配当前操作系统，以避免依赖特定 shell 语法：

| tool | 组装方式 | Windows 差异 |
|------|------|------|
| `gradle` | 逐任务组装：`<wrapper> <tasks...>`；若存在 `static_check_tasks`，再单独执行一次 | wrapper 为 `gradlew.bat`（Windows）或 `./gradlew`（Unix/macOS） |
| `xcodebuild` | 单壳：`xcodebuild -project {project} -scheme {scheme} -destination '{destination}' {action}`；模块化（`build_style: spm_module_scheme`）：在被测模块的 `package_dir` 内执行 `xcodebuild -scheme {scheme} -destination '{destination}' build`，使用模拟器 target 以规避签名 | 仅 macOS；在 Windows 上判定为环境不支持并报告，不要判定为代码失败 |
| `pnpm` | **逐步**执行 `steps` 中的每一项（每步一条 `pnpm <step>`），不要用 `&&` 拼接 | 逐步执行天然兼容 PowerShell/CMD |
| `pnpm-nx` | 先按 `steps` 逐步安装依赖，再执行 `pnpm exec nx {nx.command} -t {nx.targets...}`（用 `pnpm exec`，不用 `npx`） | 同上，逐步执行 |

## 1. 前置

| # | 条件 |
|---|------|
| 1 | 位于待验证的 Feature 分支上，代码已到位 |
| 2 | 能按端/仓库解析出唯一的构建命令 |
| 3 | 仓库的本地工作目录由调用方在运行时提供（构建在其中运行） |
| 4 | 本地构建工具链可用（例如 xcodebuild / gradlew / pnpm）；若不可用，按环境问题报告，不要把失败判定为代码问题 |
| 5 | Android（gradle）额外前置：JDK 版本与仓库/CI 一致（Dragon App = JDK 17）；Vault 密钥文件 `secret_android_api_keys.json` 已放在仓库根目录（否则 config 阶段失败）；若依赖私有仓库（腾讯 EdgeOne 等），其凭证已配置。以上属于环境/凭证前置；若缺失，按环境问题报告，不是代码失败 |
| 6 | **在受限执行环境（例如 Cursor agent 沙箱）中执行 Android 构建时**：该环境的 Gradle(JDK)出网 TLS 常被沙箱代理拦截（表现为 `SSLHandshakeException: protocol_version`，即便 `curl` 同一 URL 返回 200），因此任何需要即时下载公共依赖（Maven Central `repo.maven.apache.org` / Google Maven `dl.google.com`）的操作都会失败。**前置**：先在网络正常的终端里填满依赖缓存（见 S1 的离线构建约定），在 agent 侧一律使用 `--offline`+指向已填满缓存的 `GRADLE_USER_HOME` 运行，绝不即时联网。缓存完整时，增量/离线构建可稳定通过；此类下载失败属于环境问题，不是代码失败 |

## 2. 工作流

```
- S1 根据tool与语义字段，结合当前操作系统组装构建命令
- S2 运行构建，完整捕获输出
- S3 判定通过或不通过（退出码+关键日志）
- S4 不通过→结构化根因分析（类别 / 位置 / 根因 / 建议）
- S5 报告结论：通过→继续 / 不通过→打回开发步骤
```

> 双端 Story：本 Skill 每次运行只对单端/单仓库执行一套构建；双端 Story 验证两次，每端一次，各有自己的结论。

### S1 组装命令（跨操作系统）

根据 `code.build.*.tool` 与语义字段组装命令（见「0. 配置取值」中的组装表），适配当前操作系统：`gradle` 的 wrapper 在 Windows 上是 `gradlew.bat`，在 Unix/macOS 上是 `./gradlew`；`pnpm`/`pnpm-nx` 多步执行要**逐步**执行，不要用 `&&`；`xcodebuild` 仅 macOS。不要从 profile 取现成的命令字符串。

**受限执行环境（agent 沙箱）中 Android 的离线构建约定**（见前置#6）：该环境中 Gradle(JDK)的 TLS 出网被拦截，无法下载公共依赖，因此不要即时联网；改为「先预热，再离线」：

1. **预热（一次性，在网络正常的终端里执行，不在 agent 里）**：完整构建一次，把依赖填入本机 Gradle 缓存 `~/.gradle`：`./gradlew assembleOneTstDebug`（改动依赖后再预热一次）。
2. **在 agent 侧离线运行**：显式指向已填满的缓存并加上 `--offline`，组装为：
   `GRADLE_USER_HOME=$HOME/.gradle ./gradlew <tasks...> --offline`（Windows 上使用 `gradlew.bat` 并相应设置 `GRADLE_USER_HOME`）。
   —— 目标是让构建只消费缓存，绝不发起那条被拦截的 TLS 连接。
3. **判定**：在 `--offline` 下，若报「No cached version of ... available for offline mode」，说明缓存中缺少该依赖→属于**预热未覆盖**（环境问题），报告需在正常终端里重新预热，**不要判定为代码失败**；缓存完整时可正常编译，只有编译期语法/类型错误才是代码问题。

### S2 运行构建

运行 S1 组装出的命令，完整捕获 stdout/stderr。构建通常耗时较长，因此要给足超时，并保留完整日志以便根因分析，不要截断。多步执行（例如 pnpm 的 `steps`）逐步进行；任一步退出码非零即判不通过，并保留该步的日志。若仓库配置了 `code.build.*.static_check_tasks`（例如 Android 的 detekt），再执行一次并把其失败纳入构建结论。

### S4 失败的结构化根因分析

不通过时，把日志拆解成条目；不要直接堆原始日志：

| 归因项 | 内容 |
|------|------|
| 错误类别 | 语法错误 / 类型错误 / 依赖缺失 / 链接错误 / 资源缺失 / 配置错误 |
| 位置 | 文件路径+行号（能定位时） |
| 根因 | 一句话说明为何失败 |
| 修复建议 | 给开发的可执行建议 |

同类错误聚合计数；优先列出第一个根因错误（其余通常是其级联结果）。

### S5 结论

| 结论 | 动作 |
|------|------|
| 通过 | 进入下一个验证项 |
| 不通过（未达重试上限） | 打回开发步骤修复，并附结构化根因分析 |
| 不通过（超过重试上限） | 提示开发人员介入补充信息或直接改代码 |
| 环境 / 工具链问题 | 按环境问题报告，不要判定为代码失败，不要打回 |

## 3. 强制规则

| 规则 | 说明 |
|------|------|
| 按语义组装命令 | 根据 `tool`+语义字段组装命令，不要从 profile 取现成的命令字符串，不要自行换工具 |
| 跨操作系统适配 | 按操作系统选 gradle wrapper（`gradlew.bat`/`./gradlew`），多步执行逐步进行且不用 `&&`，xcodebuild 仅 macOS |
| 按退出码+日志判定 | 以退出码为主判定，辅以关键日志；不要依据片段输出臆测 |
| 失败必做根因分析 | 失败必须拆解成结构化根因条目，不要直接堆原始日志 |
| 区分环境问题 | 工具链不可用等环境问题不判定为代码失败 |
| 只读不改 | 本步骤不改代码；修复是开发步骤的职责 |
| 遵守重试上限 | 自循环带重试上限；超过上限则提示人工介入，不要无休止打回 |

## 4. 质量门禁

- 命令由团队配置的 `tool`+语义字段组装得出（不是猜的，也不是现成的命令字符串）
- 结论明确为通过 / 不通过，并有退出码+关键日志支撑
- 不通过时根因条目包含类别 / 位置 / 根因 / 建议
- 环境 / 工具链问题与代码失败已区分
- 给出「继续 / 打回 / 提示人工」中明确的下一步

## 5. 输出

```markdown
构建验证：{repo} / {tool} —— {通过 | 不通过}

（仅在不通过时列出）
| 错误类别 | 位置 | 根因 | 修复建议 | 计数 |
|------|------|------|------|:--:|
| {category} | {file:line} | {根因} | {建议} | {n} |

- **结论**：{通过→继续 / 打回开发步骤 / 超过重试上限，提示人工介入}
```

## 6. 排障

| 现象 | 处理 |
|------|------|
| 构建工具链不可用 | 按环境问题报告，不要判定为代码失败，不要打回 |
| 在 Windows 上遇到 xcodebuild（iOS） | iOS 只能在 macOS 上构建；报告环境不支持，不要判定为代码失败 |
| iOS 主壳真机构建报缺少 provisioning profile（`No profiles for '...' were found`） | `generic/platform=iOS` 真机 target 需要签名；本地/Agent 上缺少企业证书属于环境问题，不是代码失败。改用**模拟器 target**（`platform=iOS Simulator`）验证编译；模拟器构建免签名，等价于 CI 的 `CODE_SIGNING_ALLOWED=NO` |
| 在 agent 沙箱内，iOS xcodebuild 无法访问模拟器服务（`CoreSimulatorService connection became invalid` / `Operation not permitted` / `Unable to discover any Simulator runtimes`） | agent 默认的命令沙箱拦截了对 CoreSimulatorService、DerivedData、SPM 缓存等的访问，导致 `xcodebuild`/`simctl` 无法启动。属于沙箱环境限制，不是代码失败：必须**在沙箱外运行**（解除命令沙箱 / 授予完整权限）后重跑，不要据此判定构建失败或打回 |
| iOS 单元测试/模块只能面向 iOS 编译（裸跑 `swift build` 报 `no library for this platform`） | 该模块依赖只含 iOS 切片的 xcframework（例如 QTSDKMonitor/BVSDK）；macOS 编译必然失败。使用 `xcodebuild -destination 'platform=iOS Simulator'`（或指定模块 scheme），而不是裸跑 `swift build`/`swift test`。属于固有约束，不是代码失败 |
| 无法解析构建命令 | 停止；说明缺失的配置键与应提供者 |
| 日志过大 | 把完整日志留存到文件；归因中只列关键条目 |
| 同一错误反复出现且超过重试上限 | 提示开发人员介入，不要无休止打回 |
| Android JDK 版本不匹配 | Android（gradle）必须使用仓库/CI 声明的 JDK（Dragon App = JDK 17）；不要用 Android Studio 内置的更高版本 JDK（例如 JDK 25）执行构建，因为 Gradle 8.11.1/AGP 8.9.3/Kotlin 2.1.10 不支持且会失败。属于环境问题；报告应改用 JDK 17，不要判定为代码失败 |
| Android 缺少密钥文件（`API Key file is missing : secret_android_api_keys.json`） | 该文件来自 Vault 且不入库（在.gitignore 中）；缺失时 `build.gradle` 的 config 阶段会抛 `GradleException`，根本无法编译。属于环境/凭证问题：报告需从 Vault 取得该密钥 JSON 并放到仓库根目录，不要判定为代码失败 |
| Android 私有依赖仓库 401/403（例如腾讯 EdgeOne `maven.cnb.cool`） | 该 Maven 仓库需要凭证（`EDGE_ONE_REPO_USER`/`EDGE_ONE_REPO_PW`，同样来自 Vault/配置）；凭证缺失会导致依赖解析被拒。属于环境/凭证问题：报告需配置仓库凭证，不要判定为代码失败 |
| Android 本地代码落后基线导致符号无法解析（例如 `AppConfig` 缺字段、`NonExistentClass`、`Unresolved reference`） | 多因本地分支落后远端基线、代码不自洽。判定前先确认已同步到基线分支（`repos.android.base`，Dragon App = dev）；只有同步后仍失败才是代码问题 |
| Android 公共依赖下载失败（`Could not download/GET ...`、`SSLHandshakeException: protocol_version`，来自 Maven Central `repo.maven.apache.org` / Google Maven `dl.google.com`，而非私有仓库） | 在受限执行环境（agent 沙箱）中，Gradle(JDK)的出网 TLS 被沙箱代理拦截（同一 URL 用 `curl` 返回 200、拿到真实证书、走 TLSv1.3——说明网络与证书都正常，只是 JDK 通道被拦截）。属于环境问题，不是代码失败：按 S1 的「离线构建约定」，先在正常终端预热 `~/.gradle`，再执行 `GRADLE_USER_HOME=$HOME/.gradle ./gradlew ... --offline`；不要反复联网重试 |
| Android `--offline` 报「No cached version of ... available for offline mode」 | 预热未覆盖该依赖（常因版本升级/新增依赖）。属于环境问题：在网络正常的终端里完整构建一次以预热缓存，再回到 agent 上离线运行；不要判定为代码失败 |

## 7. 相关

- 上游：开发步骤在 Feature 分支上的实现代码
- 下游：通过→contract-diff（接口契约检查）；不通过→打回开发步骤修复
