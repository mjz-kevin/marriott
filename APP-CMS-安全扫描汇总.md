# APP / CMS 流水线安全扫描汇总

## 1. 扫描项说明

| 名称               | 类型            | 检查对象                       |
| ---------------- | ------------- | -------------------------- |
| detekt           | 静态检查          | Kotlin 代码风格、复杂度            |
| CodeQL           | SAST          | Kotlin / Java 源码安全漏洞       |
| Appdome          | 加固            | iOS 安装包二进制（非扫描）            |
| Aqua             | SCA           | 容器镜像、依赖包的 CVE              |
| Gitleaks         | 密钥扫描          | 仓库中的密钥、Token               |
| CAP              | 合规            | 镜像是否通过 CAP                 |
| Hadolint         | Dockerfile 检查 | Dockerfile 写法              |
| Base Image Check | 基础镜像检查        | 基础镜像合规                     |
| SonarQube        | SAST          | 业务源码缺陷与安全问题                |
| CVE              | 漏洞编号          | 公开已知漏洞的统一编号，格式 `CVE-年份-序号` |

## 2. 流水线清单

| 流水线                           | 团队      | 触发条件                                  | 扫描内容                                                                 | 扫描未通过时 CI 是否失败                                                                            |
| ----------------------------- | ------- | ------------------------------------- | -------------------------------------------------------------------- | ----------------------------------------------------------------------------------------- |
| detekt                        | Android | GitHub PR：Open / Reopen / Synchronize | Kotlin 静态检查（代码风格、复杂度）                                                | 是。GitHub PR 检查失败，合入被挡住（若该检查为必过）                                                           |
| Android Security Scan         | Android | 无 Trigger，仅手动执行                       | CodeQL：Kotlin / Java 源码安全漏洞（SAST）                                    | 仅本流水线会失败，不影响 Adhoc / Regression 打包                                                        |
| Android_Adhoc_Build           | Android | 手动构建测试包                               | 无安全扫描                                                                | 否                                                                                         |
| Android_Regression_Builds     | Android | 手动构建回归包                               | 无安全扫描                                                                | 否                                                                                         |
| iOS_Dragon_App_Testflight_Dev | iOS     | GitHub PR、定时 Nightly，或手动构建 TestFlight | 无安全扫描；可选 Appdome 二进制加固                                               | 否                                                                                         |
| iOS_Common_Security_Test      | iOS     | 流水线定义缺失，历史执行次数为 0                     | 无安全扫描                                                                | 否                                                                                         |
| cncms-CICD-Migration          | CMS 主线  | CI 阶段执行时                              | Aqua、Gitleaks、CAP、Hadolint、Base Image Check。`Sonarqube_Scan` 永久跳过    | Aqua、Gitleaks、CAP、Base Image Check 有问题也不失败；Sonar 未执行，不会使 CI 失败                            |
| cncms-CICD-deprecated         | CMS     | CI 阶段执行时                              | Aqua、Gitleaks、CAP、Hadolint、Base Image Check。`Sonarqube_Scan` 永久跳过    | Aqua、Gitleaks、CAP、Base Image Check 有问题也不失败；Sonar 未执行，不会使 CI 失败                            |
| DiDi-CICD-FE                  | CMS     | CI 阶段执行时                              | Aqua、Gitleaks、CAP、Hadolint、Base Image Check。`Sonarqube_Scan` 永久跳过    | Aqua、Gitleaks、CAP、Base Image Check 有问题也不失败；Sonar 未执行，不会使 CI 失败                            |
| MBY-CICD-FE                   | CMS     | CI 阶段执行时                              | Aqua、Gitleaks、CAP、Hadolint、Base Image Check，以及每次执行的 `Sonarqube_Scan` | Aqua、Gitleaks、CAP、Base Image Check 有问题也不失败；仅 Sonar 在 BLOCKER 漏洞或 Quality Gate 失败时会使 CI 失败 |
| Payment-Console-CICD          | CMS     | CI 阶段执行时                              | Aqua、Gitleaks、CAP、Hadolint、Base Image Check，以及 `Sonarqube_Scan`      | Aqua、Gitleaks、CAP、Base Image Check 有问题也不失败；仅 Sonar 在 BLOCKER 漏洞或 Quality Gate 失败时会使 CI 失败 |
| CN Console Unified            | CMS     | CI 阶段执行时                              | Aqua、Gitleaks、CAP、Hadolint、Base Image Check，以及 `Sonarqube_Scan`      | Aqua、Gitleaks、CAP、Base Image Check 有问题也不失败；仅 Sonar 在 BLOCKER 漏洞或 Quality Gate 失败时会使 CI 失败 |
| Camp-Utilities-CICD-FE        | CMS     | CI 阶段执行时                              | Aqua、Gitleaks、CAP、Hadolint、Base Image Check，以及 `Sonarqube_Scan`      | Aqua、Gitleaks、CAP、Base Image Check 有问题也不失败；仅 Sonar 在 BLOCKER 漏洞或 Quality Gate 失败时会使 CI 失败 |
| Campaign-Renderer-CICD-FE     | CMS     | CI 阶段执行时                              | Aqua、Gitleaks、CAP、Hadolint、Base Image Check，以及 `Sonarqube_Scan`      | Aqua、Gitleaks、CAP、Base Image Check 有问题也不失败；仅 Sonar 在 BLOCKER 漏洞或 Quality Gate 失败时会使 CI 失败 |
| cncms-integrity               | CMS     | GitHub PR / Push（检查流水线）               | 无上述安全扫描步骤                                                            | 否                                                                                         |
| cncms-oss-upload              | CMS     | 对象存储上传任务                              | 无上述安全扫描步骤                                                            | 否                                                                                         |
| member-day                    | CMS     | 该应用部署                                 | 无上述安全扫描步骤                                                            | 否                                                                                         |
| legal-page                    | CMS     | 该应用部署                                 | 无上述安全扫描步骤                                                            | 否                                                                                         |
| CDONLY                        | CMS     | 仅 CD、无 CI                             | 无上述安全扫描步骤                                                            | 否                                                                                         |

## 3. APP 与 CMS 差异

| 项           | APP                                           | CMS                                 |
| ----------- | --------------------------------------------- | ----------------------------------- |
| 扫描位置        | 独立流水线（detekt、Android Security Scan）；打包流水线不含扫描 | 嵌在 CICD 的 CI 阶段，构建时一并执行             |
| 依赖 / 镜像 CVE | 无                                             | Aqua；扫描未通过时 CI 不失败                  |
| 源码安全        | Android：detekt + 手动 CodeQL；iOS：无              | SonarQube（主线永久跳过；MBY 等流水线会执行）       |
| 密钥扫描        | 无                                             | Gitleaks；扫描未通过时 CI 不失败              |
| 日常交付        | Android PR 可由 detekt 挡住合入；测试包构建不受安全扫描影响       | 主线不因安全扫描失败；仅 Sonar 实际执行的流水线可使 CI 失败 |

## 4. CMS：Sonar 会导致 CI 失败的流水线

条件：`Sonarqube_Scan` 实际执行，且满足以下任一：

1. STO 严重度为 Critical（对应 SonarQube **BLOCKER** 类型漏洞，而非界面上的 CRITICAL）
2. Quality Gate 策略失败

High、覆盖率、Code Smell 不会使 CI 失败。

| 会使 CI 失败                         | 不会使 CI 失败                                      |
| -------------------------------- | ---------------------------------------------- |
| MBY-CICD-FE（每次 CI 均执行）           | cncms-CICD-Migration（主线，`Sonarqube_Scan` 永久跳过） |
| Payment-Console-CICD             | cncms-CICD-deprecated                          |
| CN Console Unified（`build=true`） | DiDi-CICD-FE                                   |
| Camp-Utilities-CICD-FE           | 无 `Sonarqube_Scan` 步骤的流水线                      |
| Campaign-Renderer-CICD-FE        |                                                |

说明：SonarQube 严重度 CRITICAL 映射为 STO High，不会触发 `fail_on_severity: critical`。仅 BLOCKER 映射为 STO Critical。

## 5. CMS 各扫描步骤失败策略

| 步骤               | 失败策略                                                                               | 扫描未通过时 CI 是否失败             |
| ---------------- | ---------------------------------------------------------------------------------- | -------------------------- |
| Aqua             | 步骤组 `MarkAsSuccess`                                                                | 否。即使存在 Critical CVE，CI 仍成功 |
| Gitleaks         | 未设置 `fail_on_severity`                                                             | 否。检出密钥不失败                  |
| CAP              | 不合规退出被注释；失败策略为 Ignore                                                              | 否                          |
| Hadolint         | 失败阈值为 `error`                                                                      | 是。Dockerfile error 时 CI 失败 |
| Base Image Check | `AllErrors → Ignore`                                                               | 否                          |
| Sonarqube_Scan   | `fail_on_severity: critical`；挂载 `account.Sonarqube_Quality_Gate`；无 `MarkAsSuccess` | 步骤实际执行且达到条件时：是，并阻止后续 CD    |
