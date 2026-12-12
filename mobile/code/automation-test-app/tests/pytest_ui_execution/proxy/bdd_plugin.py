import os
import ast
import allure
from tests.utils.logger import logger
from ._proxy_base import ProxyBase


class BDDSteps:
    STEP_CONTENT = {}

    # 记录当前 scenario 的 [Setup] background 父级 step 上下文
    BG_PARENT_STEP = {}

    def pytest_bdd_before_scenario(self, request, feature, scenario):
        # ── 1. 执行前打印 File / Feature / Scenario ──────────────────
        parent_suite_name, suite_name = self._allure_suite_from_feature(feature.filename)
        logger.info(
            f"====== [START SCENARIO] "
            f"Feature: {suite_name} | {feature.name} | Scenario: {scenario.name} ======"
        )
        allure.dynamic.parent_suite(parent_suite_name)
        allure.dynamic.suite(suite_name)
        self._set_allure_title_path(request, [parent_suite_name, suite_name])
        allure.dynamic.feature(feature.name)
        allure.dynamic.story(scenario.name)

        # ── 2. 给 Allure Case 名称加上 suite_name 前缀 ───────────────
        allure.dynamic.title(f"[{suite_name}] {scenario.name}")

        # ── 3. 统一拼装 description ────────────────────────────────
        parts = []
        parts.append(f"**Feature** : {feature.name}")
        if feature.description:
            parts.append(feature.description)
        login_info = getattr(request.node, "_login_info", {})
        if login_info:
            parts.append(self._format_login_info(login_info))
        example = self._extract_bdd_example(request)
        if example:
            lines = "\n\n".join(f"**{k}** : {v}" for k, v in example.items())
            parts.append(lines)
        if parts:
            allure.dynamic.description("\n\n---\n\n".join(parts))

    def pytest_bdd_after_scenario(self, request, feature, scenario):
        """BDD scenario 结束 → 确保未关闭的 Background 父 step 安全退出"""
        nodeid = request.node.nodeid
        bg_parent = self.BG_PARENT_STEP.pop(nodeid, None)
        if bg_parent:
            bg_parent.__exit__(None, None, None)

        parent_suite_name, suite_name = self._allure_suite_from_feature(feature.filename)
        logger.info(
            f"====== [END SCENARIO] | "
            f"Feature: {suite_name} | {feature.name} | Scenario: {scenario.name} ======"
        )

    # ── Step 钩子 ───────────────────────────────────────────────────────

    def pytest_bdd_before_step(self, request, feature, scenario, step, step_func):
        """BDD step 开始 → 判断是否为 Background step 并处理 [Setup] background 嵌套"""
        nodeid = request.node.nodeid
        is_bg = self._is_background_step(feature, step)

        if is_bg:
            # 如果是 Background 步骤且尚未开启父 step，先开启 [Setup] background 父级 step
            if nodeid not in self.BG_PARENT_STEP:
                bg_title = (
                    f"[Setup] {feature.background.name}"
                    if getattr(feature.background, "name", None)
                    else "[Setup] background"
                )
                bg_parent_ctx = allure.step(bg_title)
                bg_parent_ctx.__enter__()
                self.BG_PARENT_STEP[nodeid] = bg_parent_ctx
        else:
            # 离开 Background 进入 Scenario 正式步骤时，关闭 Background 父级 step
            bg_parent_ctx = self.BG_PARENT_STEP.pop(nodeid, None)
            if bg_parent_ctx:
                bg_parent_ctx.__exit__(None, None, None)

        # 正常进入当前 step
        step_title = f"[{step.keyword}] {step.name}"
        ctx = allure.step(step_title)
        ctx.__enter__()
        self.STEP_CONTENT[nodeid] = ctx

    def pytest_bdd_after_step(self, request, feature, scenario, step, step_func, step_func_args):
        """BDD step 结束 → 退出 allure step（成功）"""
        nodeid = request.node.nodeid
        ctx = self.STEP_CONTENT.pop(nodeid, None)
        if ctx:
            ctx.__exit__(None, None, None)

    def pytest_bdd_step_error(self, request, feature, scenario, step, step_func, step_func_args, exception):
        """BDD step 失败 → 退出 allure step（带异常）"""
        nodeid = request.node.nodeid
        ctx = self.STEP_CONTENT.pop(nodeid, None)
        if ctx:
            ctx.__exit__(type(exception), exception, exception.__traceback__)

        # 如果在 Background 中发生异常，关闭 Background 父级 step 并同步传入异常
        if self._is_background_step(feature, step):
            bg_parent_ctx = self.BG_PARENT_STEP.pop(nodeid, None)
            if bg_parent_ctx:
                bg_parent_ctx.__exit__(type(exception), exception, exception.__traceback__)

    @staticmethod
    def _is_background_step(feature, step) -> bool:
        """判断当前 step 是否属于 Gherkin Background"""
        if not getattr(feature, "background", None):
            return False
        if getattr(step, "background", False):
            return True
        if hasattr(feature.background, "steps") and step in feature.background.steps:
            return True
        bg_lines = {
            s.line_number
            for s in getattr(feature.background, "steps", [])
            if hasattr(s, "line_number")
        }
        if hasattr(step, "line_number") and step.line_number in bg_lines:
            return True
        return False

    # ── 内部工具方法 ─────────────────────────────────────────────────────

    @staticmethod
    def _allure_suite_from_feature(filename: str) -> tuple:
        """Suites 树：上级文件夹 / feature 文件名（无后缀），替换 pytest 模块路径。"""
        suite_name = os.path.splitext(os.path.basename(filename))[0]
        folder = os.path.basename(os.path.dirname(filename))
        parent_suite_name = folder[:1].upper() + folder[1:] if folder else folder
        return parent_suite_name, suite_name

    @staticmethod
    def _set_allure_title_path(request, title_path: list):
        """Allure 3 Suites 树走 titlePath，覆盖 pytest 模块路径。"""
        listener = request.config.pluginmanager.getplugin("allure_listener")
        if listener is None:
            return
        test_result = listener.allure_logger.get_test(None)
        if test_result is not None:
            test_result.titlePath = title_path

    @staticmethod
    def _format_login_info(login_info: dict) -> str:
        """格式化登录信息。guest 只显示 user_type。"""
        user_type = login_info.get("user_type", "unknown")
        lines = [f"**user_type** : {user_type}"]
        if user_type != "guest":
            user_id = login_info.get("user_id")
            user_pwd = login_info.get("user_pwd")
            lines.append(f"**user_id** : {user_id or 'N/A'}")
            lines.append(f"**password** : {user_pwd}")
        return "\n\n".join(lines)

    @staticmethod
    def _extract_bdd_example(request) -> dict:
        """从 callspec 里安全地提取 _pytest_bdd_example 字典。"""
        callspec = getattr(request.node, "callspec", None)
        if not callspec:
            return {}

        example = callspec.params.get("_pytest_bdd_example")
        if not example:
            return {}

        if isinstance(example, str):
            try:
                example = ast.literal_eval(example)
            except (ValueError, SyntaxError):
                return {}

        return example if isinstance(example, dict) else {}