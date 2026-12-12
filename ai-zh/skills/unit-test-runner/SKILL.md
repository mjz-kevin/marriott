---
name: unit-test-runner
description: >-
  在 Feature 分支上运行团队 profile 声明的单元测试命令，汇总通过率、失败用例清单与覆盖率，
  并依据团队覆盖率阈值判定通过或不通过。
  适用于验证步骤需要运行单元测试并统计结果时；
  触发词：跑单测 / 执行单元测试 / 单测执行 / 覆盖率统计 / run unit tests / unit test runner。
metadata:
  agent: Dev Agent (D5)
---

# unit-test-runner — 运行单元测试并汇总通过率与覆盖率

在当前 Feature 分支上运行团队声明的单元测试命令，给出「通过 / 不通过」结论，并汇总通过率、失败用例与覆盖率。它是执行器；不生成用例（用例由开发步骤生成）。

| 维度 | 说明 |
|------|------|
| 定位 | 运行单元测试命令，汇总通过率 / 失败用例 / 覆盖率，依据阈值判定 |
| 输入 | Feature 分支的实现代码+单元测试代码+团队测试配置 |
| 产出 | 单元测试结论（通过 / 不通过）+通过率+失败用例清单+覆盖率 |
| 边界 | 只运行与统计；不编写 / 改动单元测试，不改动业务代码 |

## 0. 配置取值

`{profile}` 是当前 profile 的文件名（不含扩展名，例如 `app-prod` / `cms-test`），由调用方经 profile 选择步骤解析并传入（`profile.py resolve` 给出其绝对路径）；若未传入或文件不存在→停止，不要猜。

| 定位 | 配置键 |
|------|----|
| 测试工具 | `profiles/{profile}.yaml` → `test.unit.*.tool`（`gradle` / `xcodebuild` / `pnpm` / `pnpm-nx`）—— 决定如何组装命令 |
| 测试语义 | `profiles/{profile}.yaml` → `test.unit.*` 下的语义字段：gradle 用 `tasks`；单壳 xcodebuild 用 `project`/`scheme`/`destination`/`only_testing`，模块化用 `test_style: spm_module_scheme`+`modules_discovery`（`glob`/`scheme_from`/`test_target`/`include_if`/`package_dir`，运行时扫描 package 推导，不手写模块表）；pnpm 用 `script`；pnpm-nx 用 `nx.{command,targets,base_ref,head_ref}` —— 按被测端/仓库选取（APP：`ios` / `android`；CMS：`cncms` / `monorepo`） |
| 覆盖率阈值 | `profiles/{profile}.yaml` → `test.coverage`（`enabled` 决定是否统计并展示覆盖率；`min_line` 决定是否门禁：`min_line=0` 只报告不门禁，`min_line>0` 低于阈值判不通过。两个字段职责互不交叉） |

必需配置键缺失（TBD）→停止并索取；不要猜测试命令。

**命令组装（跨操作系统）**：本 Skill 不从 profile 取现成的命令字符串；而是运行时根据 `tool` 与语义字段组装命令，适配当前操作系统：

| tool | 组装方式 | 要点 |
|------|------|------|
| `gradle` | `<wrapper> <tasks...>` | 按操作系统选 wrapper：`gradlew.bat`（Windows） / `./gradlew`（Unix/macOS） |
| `xcodebuild` | 单壳：`xcodebuild test -project {project} -scheme {scheme} -destination '{destination}' -only-testing:{only_testing}`；模块化（`test_style: spm_module_scheme`）：在被测模块的 `package_dir` 内执行 `xcodebuild test -scheme {scheme} -destination '{destination}' -only-testing:{test_target}/{测试类}` | 仅 macOS；`{simulator}` 替换为本地可用的模拟器（通过 `xcrun simctl list devices available` 选一个）。模块化时按 `modules_discovery` 扫描 `Package.swift` 推导模块清单（不要读手写表），再按本次改动涉及的模块选取，只跑相关模块 |
| `pnpm` | `pnpm run {script}` | 跨平台一致 |
| `pnpm-nx` | `pnpm exec nx {nx.command} -t {nx.targets...} --base <sha> --head {nx.head_ref}` | **`--base` 的取值先分两步获取：① 执行 `git merge-base HEAD {nx.base_ref}`（先把 `base_ref` 中的 `{base}` 替换为 `repos.*.base`）得到 SHA；② 把该 SHA 作为 `--base` 传入。不要使用 `$(...)` 命令替换（Windows 不支持）** |

## 1. 前置

| # | 条件 |
|---|------|
| 1 | 位于待验证的 Feature 分支上，实现代码+单元测试代码已到位 |
| 2 | 编译已通过（编译失败时单元测试无法可靠运行；先修编译） |
| 3 | 能按端/仓库解析出唯一的单元测试命令与覆盖率规格 |
| 4 | 仓库的本地工作目录由调用方在运行时提供（单元测试在其中运行） |
| 5 | 测试运行环境已就绪：iOS 需要可用的模拟器+本地 Dependencies 已就绪（而非 SPM 即时拉取）；cncms 等若配置了 `test.unit.*.needs_services`（例如 postgres/redis），必须先把依赖服务起来（例如 `docker compose up -d`）。环境未就绪属于环境问题，不是代码失败 |

## 2. 工作流

```
- S1 根据tool与语义字段，结合当前操作系统组装单元测试命令（含monorepo base SHA的分步解析）
- S2 运行单元测试，完整捕获输出
- S3 汇总通过率、失败用例清单与覆盖率
- S4 依据覆盖率阈值（min_line）判定通过或不通过
- S5 报告结论：通过→继续 / 不通过→打回开发步骤
```

### S1 组装命令（跨操作系统）

根据 `test.unit.*.tool` 与语义字段组装命令（见「0. 配置取值」中的组装表），适配当前操作系统：按操作系统选 gradle wrapper，`gradlew.bat`/`./gradlew`；xcodebuild 仅 macOS，且 `{simulator}` 替换为本地可用的模拟器。**iOS 模块化（`test_style: spm_module_scheme`）**：该仓库的单元测试分散在各 SPM 模块中（主壳 target 只是占位，不要用它）。模块清单不手工维护；运行时按 `modules_discovery` 推导——通过 `glob` 扫描每个 `Package.swift`，从文件中的 `packageName` 取 `scheme`（目录名≠package 名，因此必须读文件），`test_target`=`{scheme}Tests`，`package_dir`=glob 命中的目录，且只纳入声明了 `.testTarget` 的模块（`include_if: has_test_target`）。然后按本次改动涉及的模块从推导清单中选取，在其 `package_dir` 内执行 `xcodebuild test -scheme {scheme}`，用 `-only-testing` 限定到本次改动的 `{test_target}/{测试类}`，只跑相关模块而非全量。**monorepo（pnpm-nx affected）先分两步获取比对 base**：① 把 `nx.base_ref` 中的 `{base}` 替换为 `repos.*.base`，执行 `git merge-base HEAD {base_ref}` 得到 SHA；② 把该 SHA 作为 `--base` 传入。不要使用 `$(...)` 命令替换（Windows 不支持）。

### S2 运行单元测试

运行 S1 组装出的命令，完整捕获输出。单元测试通常耗时较长，因此要给足超时，并保留完整日志以便定位失败用例，不要截断。

### S3 汇总

从测试输出中汇总：

| 汇总项 | 内容 |
|------|------|
| 通过率 | 通过数 / 总数（skipped 单独列出） |
| 失败用例 | 用例名+失败断言/错误信息+文件 |
| 覆盖率 | 行覆盖率（`coverage.enabled` 为 true 时统计并展示） |

### S4 阈值判定

两个覆盖率字段职责互不交叉：`enabled` 只决定是否统计并展示覆盖率，`min_line` 只决定是否门禁。

| 结论 | 判定标准 |
|------|------|
| 通过 | 所有用例通过，且（当 `min_line>0` 时）行覆盖率 ≥ `min_line` |
| 不通过 | 存在失败用例，或 `min_line>0` 且行覆盖率 < `min_line` |

当 `min_line=0` 时，无论 `enabled` 如何，覆盖率只报告不门禁（通过/不通过只取决于用例）。
当覆盖率不足但所有用例通过时，明确区分「用例失败」与「覆盖率不足」——两者的修复动作不同。

## 3. 强制规则

| 规则 | 说明 |
|------|------|
| 按语义组装命令 | 根据 `tool`+语义字段组装命令，不要从 profile 取现成的命令字符串 |
| 跨操作系统适配 | 按操作系统选 gradle wrapper；monorepo 的 base SHA 分两步获取（先 `git merge-base` 再传 `--base`），不要使用 `$(...)`；xcodebuild 仅 macOS |
| 只运行不改动 | 不编写 / 改动单元测试或业务代码；用例缺失或不合理记录为发现项并交给上游 |
| 阈值以配置为准 | 是否门禁只取决于 `min_line`（`min_line=0` 只报告不门禁，`min_line>0` 低于阈值判不通过）；`enabled` 只决定是否统计并展示覆盖率 |
| 区分失败类型 | 区分「用例失败」与「覆盖率不足」，各给修复方向 |
| 不要误判环境问题 | 测试环境不可用（模拟器/依赖）属于环境问题，不是代码失败 |
| 遵守重试上限 | 自循环带重试上限；超过上限则提示人工介入 |

## 4. 质量门禁

- 命令与覆盖率规格由团队配置的 `tool`+语义字段组装得出（不是猜的，也不是现成的命令字符串）
- 结论明确为通过 / 不通过，并附通过率+失败用例+覆盖率
- 覆盖率按 `min_line` 门禁（`min_line=0` 只报告，`min_line>0` 按阈值门禁）；`enabled` 决定是否统计并展示
- 区分「用例失败」与「覆盖率不足」，各附修复方向
- 给出「继续 / 打回 / 提示人工」中明确的下一步

## 5. 输出

```markdown
单元测试：{repo} / {framework} —— {通过 | 不通过}

- **通过率**：{pass}/{total}（skipped {skip}）
- **行覆盖率**：{cov}%（阈值min_line={min}）

（仅在不通过时列出）
| 失败用例 | 文件 | 失败信息 |
|------|------|------|
| {case} | {file} | {断言/错误} |

- **结论**：{通过→继续 / 打回开发步骤（用例失败或覆盖率不足） / 超过重试上限，提示人工介入}
```

## 6. 排障

| 现象 | 处理 |
|------|------|
| 测试环境不可用 | 按环境问题报告，不要判定为代码失败，不要打回 |
| 编译尚未通过 | 先修编译，暂缓单元测试 |
| 无法解析单元测试命令 | 停止；说明缺失的配置键与应提供者 |
| 所有用例通过但覆盖率不足 | 判不通过并注明是覆盖率不足；交给上游补测试，而不是改业务代码 |
| 反复失败超过重试上限 | 提示人工介入，不要无休止打回 |
| 因「另一个测试文件」编译失败导致单元测试完全跑不起来（iOS/Android 常见） | XCTest 的 test target 与 gradle 的 test source set 都是**整体编译**：同一 target 内任一测试文件编译失败（常见于生产代码改了但旧单测未同步）都会让整个单元测试任务失败，且即便 `-only-testing` 指定了单个类，仍会先整体编译该 target。按「测试 target 编译失败」报告，并列出无法编译的测试文件交给开发步骤同步修复；不要判定为被测代码的失败。iOS 示例：同一 target 内某个陈旧坏测试报 `type 'X' has no member 'Y'` |
| iOS 主壳 `DragonAppTests` 命中不到真实单元测试 | 主壳 target 只是占位；真实单元测试在各 SPM 模块的 `Module/ios-dragon-*/Tests/` 中。按 `test_style: spm_module_scheme` 运行通过 `modules_discovery` 推导出的模块 scheme，不要跑主壳 |
| iOS 裸跑 `swift test` 报 `no library for this platform` | 该模块依赖只含 iOS 切片的 xcframework，因此 macOS 编译必然失败。使用 `xcodebuild test -destination 'platform=iOS Simulator'`（模块 scheme），而不是裸跑 `swift test`。属于固有约束，不是代码失败 |
| 在 agent 沙箱内，iOS xcodebuild 无法访问模拟器服务（`CoreSimulatorService connection became invalid` / `Operation not permitted` / `Unable to discover any Simulator runtimes`） | agent 默认的命令沙箱拦截了对 CoreSimulatorService、DerivedData、SPM 缓存等的访问，导致 `xcodebuild`/`simctl` 无法启动。属于沙箱环境限制，不是代码失败：必须**在沙箱外运行**（解除命令沙箱 / 授予完整权限）后重跑，不要据此判定单元测试失败或打回 |
| Android 环境/密钥前置（同 build-verify） | 单元测试同样依赖 JDK 17、仓库根目录的 `secret_android_api_keys.json` 以及私有仓库凭证；若缺失，属于环境/凭证问题，不是代码失败 |
| Android 公共依赖下载失败 / `--offline` 无缓存（同 build-verify） | 在受限执行环境（agent 沙箱）中，Gradle(JDK)的出网 TLS 被拦截，单元测试联网取依赖同样会报 `SSLHandshakeException: protocol_version`。按 build-verify 的离线约定：先在正常终端预热 `~/.gradle`，再在 agent 侧使用 `GRADLE_USER_HOME=$HOME/.gradle ./gradlew <单元测试tasks> --offline`。属于环境问题，不是代码失败 |

## 7. 相关

- 上游：contract-diff（契约通过后运行单元测试）；单元测试代码由开发步骤的单元测试编写产出
- 下游：通过→acceptance-check（逐任务验收）；不通过→打回开发步骤修复
