import io
import re
import sys
from typing import Optional

import allure
from tests.utils.logger import logger
from pytest import Item

_ANSI_RE = re.compile(r"\x1b\[[0-9;]*m")
_LOG_FORMAT = "{time:YYYY-MM-DD HH:mm:ss.SSS} | {level: <8} | {name}:{function}:{line} - {message}"
_ITEM_BUFFER = "_allure_log_buffer"
_ITEM_SINK_ID = "_allure_log_sink_id"
_ITEM_STDOUT = "_allure_log_stdout"
_ITEM_STDERR = "_allure_log_stderr"


class _StreamTee:
    """Copy writes to a buffer while still sending them to the original stream."""

    def __init__(self, original, buffer: io.StringIO):
        self._original = original
        self._buffer = buffer

    def write(self, data):
        if data:
            try:
                self._original.write(data)
            except Exception:
                pass
            try:
                if isinstance(data, bytes):
                    data = data.decode("utf-8", errors="replace")
                self._buffer.write(data)
            except Exception:
                pass
        return len(data) if data is not None else 0

    def flush(self):
        try:
            self._original.flush()
        except Exception:
            pass

    def __getattr__(self, name):
        return getattr(self._original, name)


class AllureCaseLog:
    """Capture logs printed during a case and attach them to the Allure report."""

    def allure_case_log_start(self, item: Item):
        self.allure_case_log_stop(item)
        buffer = io.StringIO()
        sink_id = logger.add(
            buffer.write,
            format=_LOG_FORMAT,
            level="DEBUG",
            colorize=False,
            catch=True,
        )
        stdout_tee = _StreamTee(sys.stdout, buffer)
        stderr_tee = _StreamTee(sys.stderr, buffer)
        sys.stdout = stdout_tee
        sys.stderr = stderr_tee
        setattr(item, _ITEM_BUFFER, buffer)
        setattr(item, _ITEM_SINK_ID, sink_id)
        setattr(item, _ITEM_STDOUT, stdout_tee)
        setattr(item, _ITEM_STDERR, stderr_tee)

    def allure_case_log_stop(self, item: Item) -> str:
        sink_id: Optional[int] = getattr(item, _ITEM_SINK_ID, None)
        if sink_id is not None:
            try:
                logger.remove(sink_id)
            except ValueError:
                pass
            setattr(item, _ITEM_SINK_ID, None)

        stdout_tee = getattr(item, _ITEM_STDOUT, None)
        if stdout_tee is not None and sys.stdout is stdout_tee:
            sys.stdout = stdout_tee._original
            setattr(item, _ITEM_STDOUT, None)

        stderr_tee = getattr(item, _ITEM_STDERR, None)
        if stderr_tee is not None and sys.stderr is stderr_tee:
            sys.stderr = stderr_tee._original
            setattr(item, _ITEM_STDERR, None)

        buffer: Optional[io.StringIO] = getattr(item, _ITEM_BUFFER, None)
        if buffer is None:
            return ""
        setattr(item, _ITEM_BUFFER, None)
        return _ANSI_RE.sub("", buffer.getvalue())

    def allure_case_log_attach(self, item: Item):
        text = self.allure_case_log_stop(item).strip()
        if not text:
            return
        allure.attach(
            body=text,
            name="log",
            attachment_type=allure.attachment_type.TEXT,
        )
