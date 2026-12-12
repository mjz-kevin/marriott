---
name: test-case-authoring
description: 通过 Jira MCP（Atlassian-MCP-Server）拉取测试用例并生成 BDD/Gherkin 场景 + 伪代码（`test-case-authoring`）。拉取用例时，如果用户没有提供用例链接 / Jira Issue Key，主动询问。当用户给出 Jira Issue Key（例如 CNAPP-611）、用例链接，或要求 generate pseudocode/feature from Jira（从 Jira 生成伪代码/feature）时使用。
---

# test-case-authoring：Jira 用例 -> 伪代码

通过 **Jira MCP** 从 Jira 读取测试用例（Issue），把它们翻译成结构化的伪代码与 feature 文件，作为编写真实自动化脚本前的中间产物，便于评审逻辑、确认定位器策略。

> # ⛔ STOP 边界（本 Skill 最重要的规则，先读这条）
> **本 Skill 的职责到此为止：只产出两个文件 - `pre_code/<KEY>.md`（伪代码）+ `features/<KEY>.feature`。生成后必须 STOP，展示给用户，并明确询问「需要修改吗？」，然后原地等待。**
> - ⛔ **绝不**在同一轮里继续生成/修改任何 step（`steps/*_steps.py`）、Page Object（`pages/*.py`）、`steps/__init__.py` 或 `plan/debug.py` - 那些是下一阶段 `test-case-to-script` 的产物，只有在**用户明确确认之后**才允许。
> - ⛔ 这条约束**同样适用于被委派的子 agent（例如 ai-test-agent）**：子 agent 不得「从伪代码一路直冲到可执行脚本」，必须停在 feature 并交还用户确认。
> - ⛔ **即使上游 Agent / 用户在委派提示里写了「生成可执行脚本 / 产出 step/page / 注册 debug.py / 从用例产出脚本」，本阶段仍然只做到 `pre_code + feature` 并在 feature 处强制停住** - `pre_code + feature` 是**一个独立的输出结果**；产出后停下来等用户反馈/确认，确认后才进入 `test-case-to-script` 产出 step/page。提示里的「产出脚本」只是对整条主线的描述，**不构成在同一轮里越过本门禁的授权**；遇到这类提示时，先只交付这两个文件，并明确告诉用户「已到 feature，等你确认后我继续做 step/page」。
> - ⛔ 本 Skill 全程**不要修改项目已有的历史文件**（见下文「只保护项目已有的历史文件」硬约束）；在那次事故中，`login_steps.py` 等历史文件被重写，这是违规。

> **主动索要用例链接（第一步）**：进入本 Skill 后，**如果用户没有提供用例链接或 Jira Issue Key，先主动询问** - 「请提供这条测试用例的链接或 Jira Issue Key（例如 `CNAPP-611`）」。当用户给出 Jira 用例链接（例如 `https://marriottcloud.atlassian.net/browse/CNAPP-611`）时，先从中解析出 Issue Key 再拉取；拿到 Key/链接后才按「工作流」继续，不要编造用例内容。

> **命名约定**：用 **Jira Issue Key** 作为文件名主干（与现有 Android 用例一致），例如 `CNAPP-611` -> `pre_code/CNAPP-611.md` + `features/CNAPP-611.feature`。

## Jira MCP 接入（必须先满足）

配置以仓库内的 **`.cursor/mcp.example.macos.json`** 为模板（macOS / Linux）：

1. **复制配置文件**
   ```bash
   cp .cursor/mcp.example.macos.json .cursor/mcp.json
   ```
2. **填入凭证**（`mcp.json` 不入库，本地维护）
   - `confluenceRest.email` / `confluenceRest.api_token`：Atlassian API Token -> https://id.atlassian.com/manage-profile/security/api-tokens
   - `mcpServers.Atlassian-MCP-Server`：保留示例中的 `url`（`https://mcp.atlassian.com/v1/mcp/authv2`），并在 Cursor 中完成 OAuth 授权。
3. **在 Cursor 中启用该 MCP**：Settings -> MCP，确认 `Atlassian-MCP-Server` 已连接；若状态是 needsAuth，按提示完成登录。
4. **工作前自检**（Agent 必须执行）：
   - 用 `GetDynamicTools` 检查 **`Atlassian-MCP-Server`** 命名空间存在且有可用的 Jira 相关工具；
   - 如果不可用：停止生成，提示用户按上面步骤补全 `mcp.json` 与授权，**不要编造用例内容**。

## 流水线位置

主线第一段：**Jira 用例 -> 伪代码** -> 可执行代码（`test-case-to-script`）-> 调试（`test-debug-script`）。

## 工作流

```
- [ ] 0. 确认 Jira MCP 可用（GetDynamicTools -> Atlassian-MCP-Server）；不可用则引导用户配置 mcp.json
- [ ] 1. 解析用户输入的**用例链接或 Issue Key**（例如 `CNAPP-611`，或 Jira 用例链接 -> 解析出 Key）；**如果都没给，主动询问**「请提供用例链接或 Jira Issue Key」
- [ ] 2. 通过 CallDynamicTool 调用 Jira MCP 拉取 Issue（summary、description、status、labels，以及团队自定义字段如「测试步骤/预期结果」- 以 MCP 实际返回的字段为准）
- [ ] 3. 把 Jira 内容结构化成「前置条件 + 操作步骤 + 预期结果」；字段缺失时与用户确认或标记 <to be supplemented by Jira>
- [ ] 4. 识别每条用例涉及的页面；**先读 [Page Map & Inventory 导航页](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4280157316) 判断涉及页面中哪些在知识库中缺失**，然后主动搜索 tests/mobile/ios/pages/ 下已有的 Page Object，匹配元素并内联真实的元组定位器
- [ ] 4.1 ⛔ [缺失元素采集门禁（二选一对话框，不强制阻塞）] 如果某页面/控件在现有 Page Object 中无匹配（成为部分缺失/完全缺失）：**当场停下、列出缺口，并用 `AskQuestion` 让用户二选一** - 「现在连真机采集」（请连接真机并把 App 停在 `<缺失页面>`，立即进入 `test-page-elements` 场景 A 持久化元素，采完回填 `<to be confirmed>`）或「先占位，调试阶段再采」（继续用 `<to be confirmed>`/占位符，把缺口标注为「调试阶段再采」，流程继续）。**用户在对话框里做出选择之前，不要继续生成缺失的那部分**（见「⛔ 缺失元素采集门禁」）
- [ ] 4.5 主动搜索 Android 同名 feature（tests/mobile/android/features/**/<JIRA_KEY>.feature）；**如果存在**，参考其步骤拆分、措辞与 Scenario Outline/Examples 结构来组织 iOS feature（对齐步骤与参数化；marker 仍以 pytest.ini 为准）；**如果不存在**，也仿照这种格式 - 即参考任意一份 Android feature 母版样例（例如 tests/mobile/android/features/commerce/*.feature）的通用格式：Scenario Outline + Examples 参数化、把长链路拆成清晰的步骤、步骤用英文且每行上方加一行中文注释
- [ ] 5. 映射成 Gherkin 场景头（步骤用英文 + 每行上方中文注释）+ 编号步骤明细（含行内定位器与控制流）
- [ ] 6. 读取 .cursor/profiles/test_script_memory.yaml 并应用 scope 匹配的通用规则
- [ ] 7. 写入 tests/mobile/ios/pre_code/<JIRA_KEY>.md（目录不存在则自动创建）；在文件头注明 Jira Key 与链接；**在结尾追加一份「页面与元素定位器缺口清单」**（ready / 部分缺失 / 完全缺失，包含缺失页面、建议新增的 Page Object、待采集的元素）
- [ ] 8. 同步生成/更新 tests/mobile/ios/features/<JIRA_KEY>.feature（默认平铺在 features/ 下，iOS 用例少时不建子目录；只有用例变多需要按业务域分组时才建 features/<domain>/ - 业务域不明确就问用户）；如果有同名 Android feature，参考其结构；没有同名参考时，也仿照 Android 母版样例的通用格式（Scenario Outline/Examples + 步骤）
- [ ] 9. ⛔ **⛔**：输出伪代码 + feature 后**立即停止**，把两个文件展示给用户，主动询问「需要修改吗？」，然后**原地等待用户回复**（见「⛔ 确认门禁」）。**在用户明确确认之前，不要生成/修改任何 step / Page Object / `steps/__init__.py` / `plan/debug.py`，也不要进入 `test-case-to-script`**（同样适用于子 agent 执行）。**即使委派提示里写了「产出脚本 / 产出 step/page」，也在此强制停住 - `pre_code + feature` 是一次独立交付，必须等用户反馈/确认。**
```

> **只保护「项目已有的历史文件」（硬约束）**：本流程在新建文件夹/文件时，不得修改**当前项目中已存在的历史文件**（包括 `tests/mobile/ios/features/debug.py`、`tests/pytest.ini`、Android 侧的任何文件，以及现有的 iOS `conftest.py`/`pages`/`steps` 等）。**本流程新建的文件以及后续新增的文件可以自由修改/追加。** 新文件要优先贴合现有 iOS 风格（参考 Android 框架 + iOS 母版），做到「合理但对历史文件零侵入」。

### 从 Jira 拉取用例（MCP 调用原则）

- **Issue Key 优先**：当用户说「CNAPP-611」「从 Jira 拉 CNAPP-298」等时，一律以 Key 为主键。
- **调用前先发现工具**：每次运行前先用 `GetDynamicTools` 查看 `Atlassian-MCP-Server` 下的工具名与参数 schema，再 `CallDynamicTool`（不要硬编码过期的工具名）。
- **字段映射**（按实际返回灵活解析）：
  - `summary` -> Feature / Scenario 标题参考
  - `description` 或自定义的测试步骤字段 -> 编号步骤明细的来源
  - Issue 类型 / labels / components -> 映射成用户类型等 marker（**只用 `tests/pytest.ini` 中已注册的 marker**，例如 `@GuestUser`、`@MemberUser`、`@PlatinumUser`、`@resetAPP`、`@mockAPI`；`ios` marker **未**在 `pytest.ini` 注册，**不要写 `@ios`**，否则收集时会报未知 marker）
- **可追溯**：在伪代码文件顶部写一段 YAML 或 Markdown 元信息块，例如：
  ```markdown
  <!-- jira: CNAPP-611 | https://marriottcloud.atlassian.net/browse/CNAPP-611 -->
  ```

## 产物落地约定（必须遵守）

本 Skill 每次产出**两个文件**（同名用 **Jira Key**）：

1. **伪代码 -> `tests/mobile/ios/pre_code/<JIRA_KEY>.md`**
   - 目录 `tests/mobile/ios/pre_code/` **不存在则自动创建**。
   - 示例：`CNAPP-611.md`。

2. **feature -> `tests/mobile/ios/features/<JIRA_KEY>.feature`**
   - 默认**平铺**在 `features/` 下（iOS 用例少，不建子目录，避免过度结构化）；只有用例变多需要按业务域分组时才建 `features/<domain>/<JIRA_KEY>.feature`（业务域从 Jira components/labels/用户说明推断；不明确就问用户）。
   - **优先参考同名 Android feature**：生成前先检查 `tests/mobile/android/features/**/<JIRA_KEY>.feature`（例如 `commerce/CNAPP-383.feature`）。**如果存在**，把它的步骤拆分、措辞与 `Scenario Outline` + `Examples` 参数化结构对齐进 iOS feature（把订房流程这类长链路拆成清晰的步骤：find hotel -> property list -> detail -> rate list -> reservation review -> guest info）。**如果没有同名参考，也仿照这种格式**：参考任意一份 Android feature 母版样例（`tests/mobile/android/features/commerce/*.feature` 等）的通用格式 - `Scenario Outline` + `Examples` 参数化、长链路拆成清晰步骤、步骤用英文且每行上方加一行中文注释。Android 文件仅供参考，**不得修改**。
   - **步骤用英文 + 每行上方中文注释**（与 Android 母版样例的英文步骤措辞对齐，例如 `Given in home page` / `When find hotel by location=<location>`；在每条英文步骤上方用 `# 中文说明` 注释）；场景标签**只用 `pytest.ini` 中已注册的 marker**（例如 `@GuestUser`/`@MemberUser`），**不要写 `@ios`**。
   - feature 注册**不动现有的 `features/debug.py`**：改为在新增的 `tests/mobile/ios/plan/debug.py` 里逐条通过 `scenarios(...)` 注册（与 Android `plan/debug.py` 对齐）；step 文件不写 `scenarios()`。

> 对应关系：`pre_code/CNAPP-611.md` <-> `features/CNAPP-611.feature`（用例变多后按业务域分组时为 `features/<domain>/CNAPP-611.feature`）。

## 伪代码格式

**Gherkin 场景头** + **编号步骤明细**（内联 `[locator: ...]`、控制流）。元素内联规则：

- 优先取 `tests/mobile/ios/pages/` 下已有 Page Object 中的元组定位器；
- 找不到就标 `<to be confirmed>` 并**立即触发「⛔ 缺失元素采集门禁」**：主动请用户走 `test-page-elements`（场景 A）连真机采集并回填真实定位器。

**必须追加一份「页面与元素定位器缺口清单」**：在伪代码结尾单独一节，逐条对照每个场景步骤盘点，明确列出 -
- ready：可直接复用的页面 + 对应 Page Object + 可用元素；
- 部分缺失：页面存在但部分元素定位器缺失（列出缺哪些元素，待合并进已有页面）；
- 完全缺失：整页没有匹配的现有页面（列出缺失页面、建议新增的 Page Object 文件名，以及该页面待采集的元素定位器清单）。
用表格呈现，结尾附采集建议（哪些合并进已有页面、哪些新建页面文件）。目的：给后续 `test-page-elements` 真机采集一份明确的参照清单。

> ### ⛔ 标记「ready」的硬性门槛（防止「空标 ready」事故，不可放宽）
> **某个页面/控件要被判定为「ready」，以下三条必须同时成立；否则降级为部分缺失 / 完全缺失：**
> 1. **点名到类**：该页面在 `tests/mobile/ios/pages/` 下有明确对应的 Page Object 类（写出类名，例如 `LoginPage`）；
> 2. **点名到真实定位器/方法**：该步骤用到的**每一个关键控件**都能在该类中找到对应的**真实元组定位器**（或封装了真实定位器的方法），并逐个写出属性/方法名（例如 `LoginPage.USER_ID_INPUT`、`LoginPage.LOGIN_BUTTON`、`LoginPage.click_login()`）- **不是只写「复用 LoginPage」或「ready」**；
> 3. **有知识库背书**：该页面在 [Page Map & Inventory](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4280157316) -> page_doc 中有对应的 `iOS Page Elements - <Page Name> (<slug>)` 文档可印证（即这个页面真的在真机上采集过）。
>
> **尤其警惕「同名方法幻觉」**：Page Object 里有一个名字看起来相关的方法（例如 `LoginPage.input_account_and_password()`）**并不意味着**该页面所有控件都已采集 - 必须逐个控件核验到真实定位器。如果某控件只有方法名、而方法体里找不到真实定位器（或定位器指向另一个页面/占位符），该控件**不是 ready**。
> **登录流程尤其如此**：一条登录链路常有多个中间页面（「账户页 -> 点击登录 -> 登录弹窗/表单页 -> 输入并提交」），其中「登录弹窗/表单页」很容易因为 `LoginPage` 恰好有个同名方法就被误判 ready，而该页面的实际控件可能从未采集、page_doc 也没有这个页面。**对这类中间页面，要逐个控件对照上面三条门槛核验**；未核验就在缺口清单里诚实标为部分缺失/完全缺失，让缺失元素采集门禁弹对话框 - **多问一次也比空标 ready、把缺口藏到调试阶段才暴露要好。**
>
> **缺口清单是交给 `test-case-to-script` 的执行契约（最重要的关联逻辑）**：`to-script` 会逐步骤按这份清单的分级决定「真实现 / 温和降级 / 占位」- **ready** 的步骤要求**真正接上 Page Object 落地**（所以这里要点名可复用的 Page Object 类 + 具体方法/定位器，例如 `PropertyDetailPage.view_rooms()`、`GuestInfoPage.fill_guest_info()`/`CITY_INPUT`，不要只写「ready」）；**部分缺失**必须写明「哪个定位器待真机复核、用于哪条断言」，好让 `to-script` 做温和的归一化包含降级并加标注；**完全缺失**必须给出建议新增的 Page Object 与待采集元素，好让 `to-script` 被允许对该步骤占位。清单越精确，`to-script` 把「ready」步骤误降级成 `NotImplementedError` 的情况就越少。

完整示例与定位器策略见本 Skill 后半部分。

### Gherkin 场景头示例

```gherkin
  @MemberUser
  Scenario: Member user completes booking
    # 在首页
    Given in home page
    # 按测试用例执行步骤
    When do the steps in the test case
    # 达到 Jira 中的预期结果
    Then reach the expected result in Jira
```

> 步骤用英文（与 Android 母版样例的步骤措辞对齐），每条步骤上方加一行 `# 中文注释`；标签只用 `pytest.ini` 中已注册的 marker（`@GuestUser`/`@MemberUser`/`@PlatinumUser`/...），**不要写 `@ios`**。

### 编号步骤与行内定位器（片段示例）

```
1. 在目的地输入框输入「Shanghai」 [locator: accessibility_id="destinationField"]
2. 点击「Find Hotel」 [locator: accessibility_id="findHotelButton"]
```

## 定位器策略

### 主动搜索已有 Page Object（核心，必须执行）

0. **先读 Page Map & Inventory 导航文档（判断页面是否缺失）**：搜索具体 Page Object 之前，先用 `Atlassian-MCP-Server` 的 `getConfluencePage` 读一次 [iOS Page Map & Inventory（知识库导航）](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4280157316)（pageId `4280157316`）- 它是页面元素知识库的**导航入口/索引**：第 2 节是页面关系图（谁能跳到谁），第 3 节是页面清单（已采集的所有页面的 slug / 页面名 / 登录态 / 元素数 / 文档链接）。用它对照本用例涉及的页面，快速判断**知识库覆盖了哪些页面、清单里缺哪些**，并借关系图补上可能被忽略的关联页面；需要某页面的具体元素时，通过该行的文档链接点进 [page_doc](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/folder/4280157634/page_doc) 下对应的页面。清单里缺失的页面基本都会成为完全缺失，可以提前预判并直接进入下面第 4 步的「⛔ 缺失元素采集门禁」。（导航文档只是索引/关系图，没有元素表；元素定位器仍以 `tests/mobile/ios/pages/` 下的 Page Object 为唯一数据源；页面结构规范见 [README](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4261314561/iOS+Page+Elements+Documentation+Specification+README)。）
1. 按用例场景判断页面 -> `tests/mobile/ios/pages/<page>_page.py`
2. 匹配类属性定位器 -> 内联 `[locator: ...]`；**判定「ready」必须逐个控件核验到真实元组定位器**（不能只因为存在同名方法就算，见上文「⛔ 标记 ready 的硬性门槛」）
3. 从 `base_pages.py` 复用 tab 切换等语义
4. 当 Page Object 无匹配、或某控件只有方法名而找不到可核验的真实定位器、或该页面在 page_doc 中没有文档时，先标 `<to be confirmed>`/降级为部分缺失或完全缺失，并**立即触发「⛔ 缺失元素采集门禁」**：主动请用户连真机，走 `test-page-elements`（场景 A）采集并回填真实定位器（不要停留在「标一个 `<to be confirmed>` 就继续」，更不要空标 ready）

优先级：`accessibility_id` > `ios_predicate` > `ios_class_chain` > `xpath`。生成前读取 `.cursor/profiles/test_script_memory.yaml`。

## ⛔ 缺失元素采集门禁（对话框选择 - 不再强制阻塞流程）

**只要搜索已有 Page Object 时发现用例中某页面/控件缺定位器（缺口清单出现部分缺失或完全缺失），就必须当场停下，把缺口列给用户，并用 `AskQuestion` 让用户在「现在连真机采集」与「先占位，调试阶段再采」之间二选一。** 目的：让用户知情，同时不强行卡死整条流程（用户可以按需把采集推迟到真机调试阶段）。

> ### 两个触发条件（任一命中就停下来弹对话框）
> **本门禁有两条独立的触发判据，不要只看代码层：**
> 1. **代码层缺口（Page Object 缺失）**：搜索 `tests/mobile/ios/pages/` 后，用例中的页面/控件在现有 Page Object 中无匹配（成为部分缺失/完全缺失）。
> 2. **知识库层缺口（page_doc 中缺该页面）**：第 4 步读取 [Page Map & Inventory 导航文档](https://marriottcloud.atlassian.net/wiki/spaces/~712020dbd6441f05734e4da1386119f88cfbe0/pages/4280157316) 时发现用例涉及的某页面**在知识库 page_doc 清单中缺失** - **即使该页面的元素在项目 Page Object 里恰好是完整的**，也要主动告知用户「知识库缺这个页面的文档，是否用 `test-page-elements` 采集并补上 page_doc + 更新导航文档」，由用户决定补/跳过，**不得默默跳过**。
> 这两条判据可能互相冲突：常见的「Page Object 里有、page_doc 里没有」的缺口 - **此时判据 1 判为 ready 但判据 2 命中，仍然必须停下来问用户**；不要因为代码能跑就跳过知识库采集提示。

**提示话术（列完所有缺失页面后，用 `AskQuestion` 让用户二选一）**：

> 我搜索了 `tests/mobile/ios/pages/` 下已有的 Page Object，用例 **`<JIRA_KEY>`** 仍缺以下页面/控件的定位器：
> - 完全缺失 `<页面 A>`（没有对应的 Page Object）：需要采集 `<控件 1>` / `<控件 2>` ...
> - 部分缺失 `<页面 B>`（有 `<XxxPage>` 但缺 `<控件 3>`）
>
> 用 `AskQuestion` 弹出两个选项：
> - **「现在连真机采集」**：请连接 iOS 真机，把 App 停在 `<页面 A>`，我会立即进入 `test-page-elements`（场景 A）attach 到当前前台并采集进 Page Object；采完一个页面再切下一个。
> - **「先占位，调试阶段再采」**：我继续用 `<to be confirmed>`/占位符生成 `pre_code` + `feature`，在缺口清单中标注这些缺口（注明「用户选择在调试阶段采集」），流程继续；真机调试走到这些页面/控件并失败时，`test-debug-script` 会提示你连真机并按需调用 `test-page-elements` 补齐。

**门禁约束**：
- 用户**选择「现在采集」**时 -> 按缺失页面逐页调用 `test-page-elements`（场景 A）持久化元素；每采完一个页面就回到本 Skill，**用新定位器回填对应的 `<to be confirmed>` 并刷新缺口清单**，直到缺口清零或用户中止。**如果是「知识库层缺口（page_doc 缺该页面）」的采集，采完还要按 `test-page-elements` 的约定补一份 page_doc 并在导航文档第 2/3 节登记。**
- 用户**选择「先占位，调试阶段再采」**时 -> 保留 `<to be confirmed>`/占位符并继续生成 `pre_code` + `feature`，并在缺口清单中**明确标注「用户选择在调试阶段采集，真机调试时按需补齐」**；让 `test-case-to-script` 对这些步骤套用完全缺失的占位逻辑，并把缺口信息带给 `test-debug-script` - **调试走到那些页面/控件并失败时，由 `test-debug-script` 再次提示用户、弹确认对话框，然后调用 `test-page-elements` 补齐**（见 `test-debug-script` 的「缺失元素自动采集分支」）。
- **只存在知识库层缺口（page_doc 缺该页面）而代码层完整**时，如果用户选择「暂时跳过知识库采集」-> 照常继续落地脚本（不阻塞），但在缺口清单中标注「该页面的知识库 page_doc 缺失，待后续采集」。
- **用户在对话框里做出选择之前，不要继续生成缺失的那部分，更不要进入 `test-case-to-script`。** 当已有 Page Object 已覆盖所有页面/控件且知识库 page_doc 没有缺页（缺口清单全是 ready）时，本门禁自动跳过，直接进入下面的「⛔ 确认门禁」。

## ⛔ 确认门禁（不可跳过）

输出伪代码 + feature 后**必须 STOP，不得在同一轮继续干活**；展示给用户并询问：

> 我从 Jira **`<JIRA_KEY>`** 拉取了用例并生成：
> - `tests/mobile/ios/pre_code/<JIRA_KEY>.md`
> - `tests/mobile/ios/features/.../<JIRA_KEY>.feature`
> 请检查步骤、预期结果与定位器（没有 Page Object 匹配的已标 `<to be confirmed>`）- **需要修改吗？**

**说完上面这段就结束本轮，原地等待用户回复；不要自行继续生成任何东西。**

- ⛔ **在用户明确确认之前，不要进入 `test-case-to-script`**，也不要生成/修改任何 step（`steps/*_steps.py`）、Page Object（`pages/*.py`）、`steps/__init__.py` 或 `plan/debug.py`。
- ⛔ **被委派的子 agent（例如 ai-test-agent）同样必须停在这里**：在 feature 处交还用户确认；严禁「一口气跑完整条生产主线」。违反本门禁需要回滚越界产物（并恢复被误改的项目历史文件）。
- 用户确认后，**自动接入 `test-case-to-script`**，把这条 `<JIRA_KEY>` 的伪代码落地成可执行代码 - 不需要用户再次点名，但仍要在每一步的确认门禁处停下来。


