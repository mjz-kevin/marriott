# mitmproxy_manager.py
import subprocess
import time
import socket
from pathlib import Path
from contextlib import contextmanager
from tests.settings import SETTINGS
from tests.utils.logger import logger

# mitmproxy 自身日志文件（区别于 mock_api.log）
PROXY_LOG = SETTINGS.path.log / "mitmproxy_proxy.log"

DEFAULT_ALLOW_HOSTS = [
    "interceptor-stg.csh.marriott.com.cn",
    "gatewaydsapstg1.marriott.com",
]


def _to_allow_host_pattern(host: str) -> str:
    """将普通域名转为 mitmproxy allow-hosts 所需的正则（`.` -> `\.`）。"""
    return host.replace(".", r"\.")


@contextmanager
def start_mitmproxy(
        script_path: str | Path,
        port: int = 8080,
        host: str = "0.0.0.0",
        allow_hosts: list[str] | None = None,
):
    proc = None
    log_file = None
    try:
        hosts = DEFAULT_ALLOW_HOSTS if allow_hosts is None else allow_hosts
        if not hosts:
            raise ValueError("allow_hosts must not be empty")

        # ✅ 日志写入文件，避免管道阻塞
        log_file = open(PROXY_LOG, "w", encoding="utf-8")

        cmd = [
            "mitmdump",
            "-s", str(script_path),
            "--listen-port", str(port),
            "--listen-host", host,
            "--set", "confdir=/tmp/mitmproxy",
            "--ssl-insecure",  # ✅ 不验证上游证书
            # ✅ 关键：只拦截需要 mock 的域名，其余全部透传
            "--allow-hosts",
            "|".join(_to_allow_host_pattern(h) for h in hosts),
        ]

        proc = subprocess.Popen(
            cmd,
            stdout=log_file,  # ✅ 写文件，不堵管道
            stderr=log_file,  # ✅ 写文件，不堵管道
            cwd=Path(script_path).parent,
        )

        time.sleep(2)
        if proc.poll() is not None:
            raise RuntimeError(
                f"mitmdump failed to start, check log: {PROXY_LOG}"
            )

        with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as s:
            s.connect(("8.8.8.8", 80))
            local_ip = s.getsockname()[0]

        proxy_info = {
            "host": local_ip,
            "port": port,
            "url": f"http://{local_ip}:{port}",
            "process": proc,
        }

        logger.info(f"✅ mitmproxy started at {proxy_info['url']}")
        logger.info(f"📄 mitmproxy log: {PROXY_LOG}")
        yield proxy_info

    finally:
        if proc and proc.poll() is None:
            proc.terminate()
            try:
                proc.wait(timeout=5)
            except subprocess.TimeoutExpired:
                proc.kill()
            logger.info("🧹 mitmproxy stopped")
        if log_file:
            log_file.close()
