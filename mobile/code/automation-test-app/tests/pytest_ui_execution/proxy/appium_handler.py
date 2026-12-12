from tests.utils.logger import logger
import os
import shutil
import subprocess
import time
from urllib.error import URLError
from urllib.parse import urlparse
from urllib.request import urlopen
from pathlib import Path
from tests.settings import SETTINGS

APPIUM_LOG = SETTINGS.path.log / "appium_server.log"
APPIUM_STARTUP_TIMEOUT = 30
APPIUM_SHUTDOWN_TIMEOUT = 10


def _parse_appium_server_url(server_url: str) -> tuple[str, int]:
    parsed = urlparse(server_url)
    host = parsed.hostname or "127.0.0.1"
    port = parsed.port or 4723
    return host, port


def _is_appium_running(server_url: str, timeout: float = 2.0) -> bool:
    status_url = f"{server_url.rstrip('/')}/status"
    try:
        with urlopen(status_url, timeout=timeout) as response:
            return response.status == 200
    except (URLError, OSError, ValueError):
        return False


def _wait_appium_ready(server_url: str, timeout: float = APPIUM_STARTUP_TIMEOUT) -> None:
    deadline = time.time() + timeout
    while time.time() < deadline:
        if _is_appium_running(server_url, timeout=1.0):
            return
        time.sleep(0.5)
    raise RuntimeError(
        f"Appium server did not become ready within {timeout}s at {server_url}. "
        f"Check log: {APPIUM_LOG}"
    )


class AppiumHandler:
    def __init__(self):
        self._appium_proc: subprocess.Popen | None = None
        self._appium_log_file = None
        self._appium_started_by_plugin = False

    def _should_manage_appium(self) -> bool:
        return self.option.app_platform.lower() in ("android", "ios")

    def _ensure_appium_server(self) -> None:
        if not self._should_manage_appium():
            return

        server_url = os.getenv("APPIUM_SERVER_URL", SETTINGS.appium_server)
        if _is_appium_running(server_url):
            logger.info(f"Appium server already running at {server_url}")
            return

        if not shutil.which("appium"):
            raise FileNotFoundError(
                "Appium server is not running and 'appium' command was not found. "
                "Install with: npm install -g appium"
            )

        host, port = _parse_appium_server_url(server_url)
        APPIUM_LOG.parent.mkdir(parents=True, exist_ok=True)
        self._appium_log_file = open(APPIUM_LOG, "w", encoding="utf-8")
        self._appium_proc = subprocess.Popen(
            ["appium", "--address", host, "--port", str(port)],
            stdout=self._appium_log_file,
            stderr=self._appium_log_file,
        )
        self._appium_started_by_plugin = True

        if self._appium_proc.poll() is not None:
            raise RuntimeError(
                f"Appium failed to start, check log: {APPIUM_LOG}"
            )

        _wait_appium_ready(server_url)
        logger.info(f"Appium server auto-started at {server_url}")
        logger.info(f"Appium log: {APPIUM_LOG}")

    def _stop_appium_server_if_needed(self) -> None:
        if not self._appium_started_by_plugin:
            return

        if self._appium_proc and self._appium_proc.poll() is None:
            self._appium_proc.terminate()
            try:
                self._appium_proc.wait(timeout=APPIUM_SHUTDOWN_TIMEOUT)
            except subprocess.TimeoutExpired:
                self._appium_proc.kill()
            logger.info("Appium server stopped (auto-started by plugin)")

        if self._appium_log_file:
            self._appium_log_file.close()
            self._appium_log_file = None

        self._appium_proc = None
        self._appium_started_by_plugin = False
