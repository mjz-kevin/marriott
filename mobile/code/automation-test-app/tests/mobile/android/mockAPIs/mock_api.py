# mock_api.py
from mitmproxy import http
import json
import os
import time
from tests.utils.logger import logger
from tests.settings import SETTINGS

# ─── 日志配置 ───
SCRIPT_DIR = os.path.dirname(__file__)
LOG_FILE = SETTINGS.path.log / 'mock_api.log'

logger.remove()
logger.add(
    LOG_FILE,
    rotation="5 MB",
    retention="3 days",
    encoding="utf-8",
    format="{time:HH:mm:ss.SSS} | {level:<7} | {message}",
    level="DEBUG",  # ✅ 排查期间用 DEBUG，稳定后改 INFO
)

# ─── 加载 mock 规则集 ───
RULES_FILE = os.path.join(SCRIPT_DIR, "all_mock_rules.json")

try:
    with open(RULES_FILE, "r", encoding="utf-8") as f:
        MOCK_RULE_SETS = json.load(f)
    logger.info(f"Mock rules loaded: {len(MOCK_RULE_SETS)} rule sets")
except Exception as e:
    logger.error(f"Failed to load mock rules: {e}")
    MOCK_RULE_SETS = {}

CONTROL_FILE = os.path.join(SCRIPT_DIR, ".current_mock_rules.json")

# ─── 统计计数（排查用）───
_stats = {"total": 0, "mocked": 0, "passed": 0, "errors": 0}


def response(flow: http.HTTPFlow) -> None:
    """顶层入口，保证任何异常都不会导致 mitmproxy 崩溃。"""
    try:
        _handle_response(flow)
    except Exception as e:
        _stats["errors"] += 1
        logger.error(
            f"Unhandled error: {e} | {flow.request.method} {flow.request.url}"
        )
        # 不修改 flow.response → 原样转发，不影响手机正常使用


def _handle_response(flow: http.HTTPFlow) -> None:
    _stats["total"] += 1

    # 每 50 个请求打一次统计
    if _stats["total"] % 50 == 0:
        logger.info(f"📊 Stats: {_stats}")

    # 1. 读取当前激活的规则名称
    active_rules = []
    try:
        if os.path.exists(CONTROL_FILE):
            with open(CONTROL_FILE, "r", encoding="utf-8") as f:
                config = json.load(f)
                active_rules = config.get("rules", [])
    except Exception as e:
        logger.warning(f"Failed to read control file: {e}")
        return

    if not active_rules:
        _stats["passed"] += 1
        return  # 无激活规则，透明转发

    # 2. 收集所有激活的规则
    all_patterns = []
    for rule_name in active_rules:
        if rule_name in MOCK_RULE_SETS:
            all_patterns.extend(MOCK_RULE_SETS[rule_name])
        else:
            logger.warning(f"Unknown rule: {rule_name}")

    # 3. 匹配请求
    path_without_query = flow.request.path.split("?")[0]
    request_line = f"{flow.request.method} {path_without_query}"
    matched_file = None
    for rule in all_patterns:
        pattern = f"{rule['method']} {rule['path']}"
        if pattern in request_line:
            matched_file = rule["response_file"]
            break

    if not matched_file:
        _stats["passed"] += 1
        logger.debug(f"Pass through: {request_line}")
        return

    # 4. 返回 mock 响应
    response_path = os.path.join(SCRIPT_DIR, "response_json", matched_file)
    try:
        with open(response_path, "r", encoding="utf-8") as f:
            data = json.load(f)
        flow.response = http.Response.make(
            200,
            json.dumps(data, ensure_ascii=False),
            {"Content-Type": "application/json; charset=utf-8"},
        )
        _stats["mocked"] += 1
        logger.success(f"Mocked: {request_line} → {matched_file}")
    except FileNotFoundError:
        _stats["errors"] += 1
        logger.error(f"Response file not found: {response_path}")
    except Exception as e:
        _stats["errors"] += 1
        logger.error(f"Mock error for {matched_file}: {e}")
