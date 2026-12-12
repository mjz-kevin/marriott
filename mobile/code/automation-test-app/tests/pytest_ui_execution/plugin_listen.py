from pathlib import Path
import time
import pytest
from dotenv import load_dotenv
from tests.utils.logger import logger
from tests.utils.teams_notifier import merge_case_report, notify_pytest_session
from pytest import Config, Item, Session


def _csv_values(raw) -> list[str]:
    if not raw:
        return []
    return [part.strip() for part in str(raw).split(",") if part.strip()]


def _feature_path(item: Item) -> Path | None:
    scenario = getattr(getattr(item, "obj", None), "__scenario__", None)
    filename = getattr(getattr(scenario, "feature", None), "filename", None)
    return Path(filename) if filename else None


def _feature_matches(feature_path: Path, selectors: list[str]) -> bool:
    posix = feature_path.as_posix().replace("\\", "/")
    name = feature_path.name
    for raw in selectors:
        selector = raw.replace("\\", "/").strip()
        if not selector:
            continue
        if selector == name or posix == selector or posix.endswith("/" + selector):
            return True
    return False


from .proxy._proxy_base import ProxyBase
from .proxy.allure_case_log import AllureCaseLog
from .proxy.allure_case_record import AllureCaseRecord
from .proxy.allure_environment import AllureEnvironment
from .proxy.bdd_plugin import BDDSteps
from .proxy.appium_handler import AppiumHandler


class PluginListen(
    ProxyBase,
    AllureEnvironment,
    AllureCaseRecord,
    AllureCaseLog,
    BDDSteps,
    AppiumHandler,
):
    """
    this class only define which hook functions will be rewrote
    """

    def __init__(self, config: Config):
        ProxyBase.__init__(self,config)
        AppiumHandler.__init__(self)
        self._session_started_at = None

    def pytest_configure(self):
        logger.info('>>> Pytest configuration')

        env_file = Path("config/env") / f".env.{self.option.app_platform}.{self.option.app_env}"
        if not env_file.exists():
            raise FileNotFoundError(f"Environment file {env_file} not found!")
        load_dotenv(dotenv_path=env_file, override=True)
        logger.info(f"Loaded env file: {env_file}")

    @pytest.hookimpl(hookwrapper=True)
    def pytest_runtest_protocol(self, item: Item, nextitem):
        try:
            yield
        finally:
            # 兜底还原 stdout/stderr，避免异常中断时泄漏
            self.allure_case_log_stop(item)

    @pytest.hookimpl(hookwrapper=True)
    def pytest_runtest_setup(self, item: Item):
        self.allure_case_log_start(item)
        yield
        self.allure_case_record_start(item)

    @pytest.hookimpl(hookwrapper=True)
    def pytest_runtest_makereport(self, item: Item, call):
        outcome = yield
        rep = outcome.get_result()
        # 只在 call 阶段结束后处理录屏 / 失败截图
        if rep.when == "call":
            self.allure_case_record_attach_report(item, rep)
            self.allure_case_record_fail_picture(item, rep)
        # teardown 结束后挂本 case 日志（含 setup / call / teardown）
        elif rep.when == "teardown":
            self.allure_case_log_attach(item)
        merge_case_report(item, rep)

    def pytest_collection_modifyitems(self, config: Config, items: list[Item]):
        domains = _csv_values(getattr(self.option, "include_domains", ""))
        features = _csv_values(getattr(self.option, "include_features", ""))
        if not domains and not features:
            return

        selected = []
        deselected = []
        for item in items:
            feature_path = _feature_path(item)
            keep = True
            if domains:
                keep = bool(feature_path) and feature_path.parent.name in domains
            if keep and features:
                keep = bool(feature_path) and _feature_matches(feature_path, features)
            (selected if keep else deselected).append(item)

        if deselected:
            config.hook.pytest_deselected(items=deselected)
            items[:] = selected
        logger.info(
            f"selected {len(selected)} cases "
            f"(domains={domains or 'all'}, features={features or 'all'})"
        )

    def pytest_sessionstart(self, session: Session):
        logger.info('>>> Pytest session start')
        self._session_started_at = time.time()
        self._ensure_appium_server()

    def pytest_sessionfinish(self, session: Session, exitstatus):
        logger.info('>>> Pytest session finish')
        self._stop_appium_server_if_needed()
        self.allure_env_generate()
        notify_pytest_session(
            session,
            option=self.option,
            started_at=self._session_started_at,
        )
