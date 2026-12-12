# 🤖 Marriott CN App Automation Testing Project

This project is a **Python-based mobile automation test framework** built with **pytest**, designed for Android apps. It supports **BDD-style testing** (inspired by Cucumber), integrates **Appium** for device control, uses **mitmproxy** for API mocking/interception, and generates rich reports with **Allure**.

## 👤 Author & Version

- **Author**: [wei.zheng@marriott.com](mailto:wei.zheng@marriott.com)
- **Maintainer**: CN APP QA Team 
- **Version**: v0.0.3  
- **Last Updated**: Feb 2026

## 🔑 Keywords & Technologies

- **pytest**: Core test runner and assertion engine  
- **Cucumber-style BDD**: Behavior-driven development using Gherkin (`.feature` files) via `pytest-bdd`  
- **Appium**: Cross-platform mobile automation backend for real devices and emulators  
- **mitmproxy**: Lightweight interactive proxy for intercepting, inspecting, and mocking HTTP(S) traffic  
- **Allure**: Advanced test reporting with screenshots, logs, and historical trends  
- **Page Object Model (POM)**: Maintainable UI abstraction layer

## 🛠️ Environment Preparation

1. **Install Android Studio and set up an Android Emulator**
  - Download and install [Android Studio](https://developer.android.com/studio)
  - Launch Android Studio → Open **AVD Manager** → Create a new virtual device (e.g., Pixel 9 Pro, API 36)
  - Install our APP to this emulator
  - Make sure ADB is installed and configured in your PATH
2. **Install Node.js 3.13**
  - Download **Node.js v22 LTS** from [https://nodejs.org/en/download](https://nodejs.org/en/download).
  - npm is included automatically with Node.js — no separate installation needed.
  - Verify installation:
3. **Install Python 3.13 (includes npm)**
  - Download and install **Python v3.13** from [https://www.python.org/downloads/release/python-31313/](https://www.python.org/downloads/release/python-31313/).
  - Verify installation:
4. **Install Appium globally**
  ```bash
   npm install -g appium
  ```
  - Verify:
5. **Install driver**
  ```bash
   appium driver install uiautomator2
   appium driver install xcuitest
  ```
6. **Install Appium Inspector (optional but recommended)**
  - Download the latest release from [https://github.com/appium/appium-inspector/releases](https://github.com/appium/appium-inspector/releases)
  - Appium Inspector provides a GUI to inspect app elements and generate locators.
7. **Set Up mitmproxy for API Mocking**
  - Install mitmproxy, refer to [https://docs.mitmproxy.org/stable/overview/installation/](https://docs.mitmproxy.org/stable/overview/installation/)
  - Import mitmproxy certification into your emulator, refer to [https://docs.mitmproxy.org/stable/concepts/certificates/](https://docs.mitmproxy.org/stable/concepts/certificates/)

## 🚀 Project Setup

1. Download and install Visual Studio Code (VSC): [https://code.visualstudio.com/Download](https://code.visualstudio.com/Download)
2. Unzip the package to a folder, the path should NOT have blank or special char (later will be replaced by git clone)
3. Prepare python virtual environment
  ```bash
    # Navigate to your project directory
    cd /path/to/your/project

    # Create and activate virtual environment
    python3 -m venv .venv
    source .venv/bin/activate      # macOS / Linux
    # .venv\Scripts\activate        # Windows (uncomment if needed)
  ```
4. Open this folder from VSC, make sure the active Python environment is the virtual environment (your terminal prompt will show (.venv))
5. Install dependency
  ```bash
    pip install -r requirements.txt
  ```
6. Configure Test Environment
  - check the content in config/.env.android.lle, especially the DEVICE_ID should be your emulator ID
7. Set emulator proxy to 10.0.2.2, port 8080 (if manual testing, just disable this proxy)

## ▶️ Run test

1. Start Appium by execute command
  ```bash
    appium
  ```
2. 运行测试 (debug) by clicking the "Run and Debug" icon from VSC
3. 生成报告
  - A test report will be automatically generated after case execution
  - report.xml

### 🔁 精准重跑失败用例 (Rerun Failed Cases)

项目根目录提供了 `rerun_failed_test_case.py`，专门适配 **`pytest-bdd`** 架构与 Allure 报告，支持扫描并精准重跑 `failed` / `broken` 用例，并在重跑完成后自动更新 Allure 报告（原有失败记录会自动转入 Retries 标签）。

#### 常用命令

1. **查看爬取到的全部用例（仅查看，不重跑）**
   扫描 Allure 结果目录，完整打印所有已执行的 Feature、Scenario、执行状态及对应 Pytest NodeID：
   ```bash
   python rerun_failed_test_case.py --list-only
   ```

2. **默认精准重跑失败用例**
   自动提取 `failed` 和 `broken` 用例进行重跑，并刷新 Allure 报告：
   ```bash
   python rerun_failed_test_case.py
   ```

3. **指定自定义目录**
   若你的 Allure 结果或输出报告路径不同：
   ```bash
   python rerun_failed_test_case.py -d ./allure-results -o ./allure-report
   ```

4. **传递额外 pytest 参数**
   重跑时如需指定运行级别、标签或并发：
   ```bash
   python rerun_failed_test_case.py -a -s --tb=short
   ```

5. **常用参数说明**
   - `-d, --results-dir`: Allure 原始结果目录（默认 `./allure-results`）
   - `-o, --report-dir`: Allure HTML 报告生成目录（默认 `./allure-report`）
   - `--list-only`: 仅扫描并输出所有用例清单和汇总统计，不执行重跑
   - `--no-report`: 重跑后不重新构建 Allure HTML 报告
   - `-a, --pytest-args`: 传递给 pytest 的额外参数（放在命令末尾）

---

### iOS 真机测试

1. 配置 `config/env/.env.ios.lle`（`DEVICE_ID`、`BUNDLE_ID`、`XCODE_ORG_ID`、`WDA_BUNDLE_ID`）
2. 启动 Appium 后，在 VSC 中选择 **Debug auto_test**（`launch.json` 中 `PLATFORM=ios`）
3. 或命令行运行：
  ```bash
  PLATFORM=ios pytest tests/mobile/ios/plan/debug.py -v -m debug
  ```

> **说明**：被测 App 可通过 TestFlight 安装，无需 Xcode 编译。Appium 控制真机需要额外安装 **WebDriverAgent (WDA)**，见下文。
>
> **@resetAPP 注意**：iOS **真机**无法像 Android 那样 `pm clear` 清数据。带 `@resetAPP` 的用例需在 `.env.ios.lle` 配置 `APP_PATH` 指向本地 `.ipa`，框架会卸载后重装；**模拟器**则自动使用 `clearApp`。

## 📱 iOS WebDriverAgent (WDA) 维护

使用 **Personal Team** 签名 WDA 时，开发证书约 **7 天**过期。过期后 Appium 会报 `Unable to launch WebDriverAgent` 或 `xcodebuild failed with code 65`。

**不影响**：TestFlight 安装的万豪 App、`.env` 配置、测试代码。  
**需要重做**：仅 WDA 的编译安装（约每周一次）。

### 首次配置 WDA（一次性）

1. Xcode → **Settings → Accounts** → 登录 Apple ID
2. 打开 WDA 工程：
  ```bash
   appium driver run xcuitest open-wda
  ```
3. 在 Xcode 中分别配置 **WebDriverAgentLib** 和 **WebDriverAgentRunner** 两个 Target：
  - **Signing & Capabilities** → 勾选 **Automatically manage signing**
  - **Team** → 选择 **Personal Team**
  - **WebDriverAgentRunner** 的 Bundle Identifier 设为唯一值，例如：`com.wzhen105.WebDriverAgentRunner`
4. 将 Team ID 写入 `config/env/.env.ios.lle`：
  ```bash
   XCODE_ORG_ID="Z5TQD9Q84T"                          # Personal Team ID（10 位）
   WDA_BUNDLE_ID="com.wzhen105.WebDriverAgentRunner"  # 与 Xcode 中 Bundle ID 一致
  ```
   查询 Team ID：
5. 顶部 Scheme 选 **WebDriverAgentRunner**（不是 IntegrationApp），设备选你的 iPhone
6. **Product → Test**（`⌘ + U`）编译并安装到手机
7. iPhone：**设置 → 通用 → VPN 与设备管理** → 信任开发者证书

### 每周重装 WDA（证书过期时）

当出现 WDA 启动失败时，按以下步骤操作（约 5 分钟）：

1. **连接 iPhone**
  - 数据线连接 Mac，手机解锁
  - 确认 Xcode 顶部设备列表中能看到你的 iPhone
2. **打开 WDA 工程**
  ```bash
   appium driver run xcuitest open-wda
  ```
3. **确认签名配置未变**
  - Target：**WebDriverAgentRunner** 和 **WebDriverAgentLib**
  - Team：**Personal Team**
  - Bundle ID：`com.wzhen105.WebDriverAgentRunner`（与 `.env` 中 `WDA_BUNDLE_ID` 一致）
  - 无需修改 `config/env/.env.ios.lle` 中的 `XCODE_ORG_ID`
4. **重新编译安装**
  - 顶部 Scheme 选 **WebDriverAgentRunner**
  - 设备选你的 iPhone
  - **Product → Test**（`⌘ + U`）
   或使用终端：
5. **信任开发者（如手机提示）**
  - **设置 → 通用 → VPN 与设备管理** → 信任开发者
6. **重启 Appium 并跑测试**
  ```bash
   appium
  ```
   然后在 VSC 中 Debug，或：

### WDA 过期时的常见报错

- `Unable to launch WebDriverAgent`
- `xcodebuild failed with code 65`
- `The application could not be verified`

以上均通过 **每周重装 WDA** 解决，无需重装 TestFlight App。

### 使用公司 Team（可选，更省心）

若能在 Xcode Signing 中选择 **Shanghai Gingerroot Hotel Management Co., Ltd.**，证书有效期约 **1 年**，维护频率更低。需要公司管理员将你的设备 UDID 加入 Provisioning Profile。

## Note

1. Install software with homebrew but without admin permission:
  ```bash
    cd ~
    mkdir -p ~/usr/local
    git clone https://github.com/Homebrew/brew homebrew
    echo "export HOMEBREW_PREFIX=~/usr/local" >> ~/.zshrc
    echo "export PATH=$PATH:~/homebrew/bin:HOMEBREW_PREFIX/bin" >> ~/.zshrc
    source ~/.zshrc
    brew --version
  ```
2. Re-generate requirements.txt
  ```bash
    pip freeze > requirements.txt
  ```
