import os
import time
from dataclasses import dataclass, field
from datetime import datetime, timezone, timedelta

import requests

from tests.utils.logger import logger

MAX_FAILED_NAMES = 8
REQUEST_TIMEOUT = 15
CST = timezone(timedelta(hours=8))


@dataclass
class CaseResult:
    name: str
    outcome: str
    duration: float = 0.0


@dataclass
class SessionSummary:
    platform: str = ""
    app_env: str = ""
    device_id: str = ""
    duration_seconds: float = 0.0
    results: list[CaseResult] = field(default_factory=list)

    @property
    def passed(self) -> int:
        return sum(1 for item in self.results if item.outcome == "passed")

    @property
    def failed(self) -> int:
        return sum(1 for item in self.results if item.outcome in {"failed", "error"})

    @property
    def skipped(self) -> int:
        return sum(1 for item in self.results if item.outcome == "skipped")

    @property
    def total(self) -> int:
        return len(self.results)

    @property
    def failed_names(self) -> list[str]:
        return [item.name for item in self.results if item.outcome in {"failed", "error"}]


def webhook_url() -> str:
    return (os.getenv("TEAMS_WEBHOOK_URL") or "").strip()


def _as_bool(value) -> bool:
    if isinstance(value, bool):
        return value
    return str(value).strip().lower() in {"1", "true", "yes", "y", "on"}


def should_push_result_notification(option=None) -> bool:
    if option is not None and hasattr(option, "should_push_result_notification"):
        return bool(option.should_push_result_notification)
    if option is not None:
        return _as_bool(getattr(option, "push_result_notification", False))
    return _as_bool(os.getenv("PUSH_RESULT_NOTIFICATION", "false"))


def notify_enabled(option=None) -> bool:
    return bool(webhook_url()) and should_push_result_notification(option)


def _display_name(item) -> str:
    name = getattr(item, "name", "") or getattr(item, "nodeid", "unknown")
    return name.replace("tests/mobile/", "")


def collect_session_results(session, started_at: float | None = None) -> SessionSummary:
    results: list[CaseResult] = []
    for item in getattr(session, "items", []) or []:
        rep = getattr(item, "_teams_rep", None)
        if rep is None:
            continue
        results.append(
            CaseResult(
                name=_display_name(item),
                outcome=getattr(rep, "outcome", "unknown"),
                duration=float(getattr(rep, "duration", 0) or 0),
            )
        )
    duration = 0.0
    if started_at:
        duration = max(0.0, time.time() - started_at)
    return SessionSummary(
        platform=os.getenv("PLATFORM") or "",
        app_env=os.getenv("APP_ENV") or "",
        device_id=os.getenv("DEVICE_ID") or "",
        duration_seconds=duration,
        results=results,
    )


def merge_case_report(item, rep) -> None:
    """保留最差结果：failed > skipped > passed。"""
    rank = {"failed": 3, "error": 3, "skipped": 2, "passed": 1}
    current = getattr(item, "_teams_rep", None)
    if current is None or rank.get(rep.outcome, 0) >= rank.get(current.outcome, 0):
        item._teams_rep = rep


def _format_duration(seconds: float) -> str:
    total = int(seconds)
    minutes, secs = divmod(total, 60)
    hours, minutes = divmod(minutes, 60)
    if hours:
        return f"{hours}h {minutes}m {secs}s"
    if minutes:
        return f"{minutes}m {secs}s"
    return f"{secs}s"


def build_adaptive_card(summary: SessionSummary) -> dict:
    ok = summary.failed == 0 and summary.total > 0
    title = "✅ CN App 自动化通过" if ok else "❌ CN App 自动化失败"
    color = "good" if ok else "attention"
    if summary.total == 0:
        title = "⚪ CN App 自动化无结果"
        color = "warning"

    facts = [
        {"title": "时间", "value": datetime.now(CST).strftime("%Y-%m-%d %H:%M:%S")},
        {"title": "平台", "value": summary.platform or "-"},
        {"title": "环境", "value": summary.app_env or "-"},
        {"title": "设备", "value": summary.device_id or "-"},
        {"title": "耗时", "value": _format_duration(summary.duration_seconds)},
        {
            "title": "结果",
            "value": (
                f"总计 {summary.total} ｜ 通过 {summary.passed} ｜ "
                f"失败 {summary.failed} ｜ 跳过 {summary.skipped}"
            ),
        },
    ]

    body: list[dict] = [
        {"type": "TextBlock", "text": title, "weight": "Bolder", "size": "Large", "color": color, "wrap": True},
        {"type": "FactSet", "facts": facts},
    ]

    failed_names = summary.failed_names
    if failed_names:
        shown = failed_names[:MAX_FAILED_NAMES]
        extra = len(failed_names) - len(shown)
        lines = "\n".join(f"• {name}" for name in shown)
        if extra > 0:
            lines += f"\n• … 另有 {extra} 条失败未列出"
        body.append({"type": "TextBlock", "text": "失败用例", "weight": "Bolder", "spacing": "Medium"})
        body.append({"type": "TextBlock", "text": lines, "wrap": True})

    return {
        "type": "message",
        "attachments": [
            {
                "contentType": "application/vnd.microsoft.card.adaptive",
                "contentUrl": None,
                "content": {
                    "$schema": "http://adaptivecards.io/schemas/adaptive-card.json",
                    "type": "AdaptiveCard",
                    "version": "1.4",
                    "body": body,
                },
            }
        ],
    }


def post_teams_card(payload: dict, url: str | None = None) -> bool:
    target = (url or webhook_url()).strip()
    if not target:
        logger.info("TEAMS_WEBHOOK_URL 未配置，跳过 Teams 推送")
        return False
    response = requests.post(target, json=payload, timeout=REQUEST_TIMEOUT)
    response.raise_for_status()
    logger.info(f"已推送测试结果到 Teams，HTTP {response.status_code}")
    return True


def notify_test_session(summary: SessionSummary, option=None) -> bool:
    if not should_push_result_notification(option):
        logger.info("pushResultNotification=false，跳过 Teams 推送")
        return False
    if not webhook_url():
        logger.info("TEAMS_WEBHOOK_URL 未配置，跳过 Teams 推送")
        return False
    try:
        return post_teams_card(build_adaptive_card(summary))
    except Exception as exc:
        logger.error(f"推送 Teams 失败（不影响测试结果）: {exc}")
        return False


def notify_pytest_session(session, option=None, started_at: float | None = None) -> bool:
    summary = collect_session_results(session, started_at=started_at)
    if option is not None:
        summary.platform = getattr(option, "app_platform", "") or summary.platform
        summary.app_env = getattr(option, "app_env", "") or summary.app_env
    return notify_test_session(summary, option=option)
