import allure
import base64
import subprocess
import tempfile
import threading
from pathlib import Path
from typing import List, Optional

from pytest import Item

from tests.mobile.android.utils.generate_context import Context
from tests.utils.logger import logger


class AllureCaseRecord:
    """录屏管理：分段录制突破 Android 3 分钟限制，失败时 ffmpeg 拼接后挂到报告。"""

    # Android 硬限制 180s，留 10s buffer 防边界超时
    MAX_SEGMENT_DURATION = 170

    # ------------------------------------------------------------------
    # 录屏：setup 完成后开始
    # ------------------------------------------------------------------
    def allure_case_record_start(self, item: Item):
        driver = item.funcargs.get("driver")
        if not driver:
            logger.error("Obtain driver failed, Recording not started")
            item._recorder = None
            return

        recorder = _SegmentRecorder(driver, self.MAX_SEGMENT_DURATION)
        recorder.start()
        item._recorder = recorder

    # ------------------------------------------------------------------
    # 录屏：测试结束后停止，失败拼接挂报告，成功丢弃
    # ------------------------------------------------------------------
    def allure_case_record_attach_report(self, item: Item, report):
        recorder: Optional[_SegmentRecorder] = getattr(item, "_recorder", None)
        context = item.funcargs.get("context")
        if not recorder:
            return

        segments = recorder.stop()

        if not segments:
            logger.warning("No video segments captured")
            return

        if report.failed or context.need_record:
            video_bytes = self._merge_segments(segments, item.name)
            if video_bytes:
                allure.attach(
                    body=video_bytes,
                    name=f"{item.name}.mp4",
                    attachment_type=allure.attachment_type.MP4,
                )
                logger.info(f"Video attached: {item.name}.mp4 ({len(segments)} segment(s) merged)")
        else:
            logger.info("Test passed, video discarded")

    # ------------------------------------------------------------------
    # 失败截图
    # ------------------------------------------------------------------
    def allure_case_record_fail_picture(self, item: Item, report):
        driver = item.funcargs.get("driver")
        if not driver:
            logger.error("Obtain driver failed")
            return
        if report.failed:
            try:
                screenshot = driver.get_screenshot_as_png()
                allure.attach(
                    body=screenshot,
                    name=f"{item.name}",
                    attachment_type=allure.attachment_type.PNG,
                )
                logger.info("Test failed, Picture attached")
            except Exception as e:
                logger.warning(f"Screenshot failed: {e}")

    # ------------------------------------------------------------------
    # ffmpeg 拼接
    # ------------------------------------------------------------------
    def _merge_segments(self, segments: List[bytes], name: str) -> Optional[bytes]:
        """
        用 ffmpeg 把多段 mp4 拼接成一个文件。
        只有 1 段时直接返回，不调用 ffmpeg。
        """
        if len(segments) == 1:
            return segments[0]

        tmp_dir = Path(tempfile.mkdtemp(prefix="video_"))
        try:
            # 1. 把每段写成临时文件
            segment_files: List[Path] = []
            for i, data in enumerate(segments):
                seg_path = tmp_dir / f"seg_{i:03d}.mp4"
                seg_path.write_bytes(data)
                segment_files.append(seg_path)

            # 2. 生成 ffmpeg concat 清单
            list_file = tmp_dir / "filelist.txt"
            list_file.write_text(
                "\n".join(f"file '{f.name}'" for f in segment_files),
                encoding="utf-8",
            )

            # 3. 执行拼接
            output_file = tmp_dir / f"{name}.mp4"
            cmd = [
                "ffmpeg", "-y",
                "-f", "concat",
                "-safe", "0",
                "-i", str(list_file),
                "-c", "copy",           # 不重新编码，速度快
                str(output_file),
            ]

            result = subprocess.run(
                cmd,
                capture_output=True,
                timeout=60,
            )

            if result.returncode != 0:
                logger.error(f"ffmpeg merge failed: {result.stderr.decode()}")
                # 降级：返回最后一段（至少有失败现场）
                return segments[-1]

            return output_file.read_bytes()

        except FileNotFoundError:
            logger.error("ffmpeg not found, returning last segment only")
            return segments[-1]
        except subprocess.TimeoutExpired:
            logger.error("ffmpeg merge timeout, returning last segment only")
            return segments[-1]
        except Exception as e:
            logger.error(f"Video merge failed: {e}")
            return segments[-1]
        finally:
            # 清理临时文件
            import shutil
            shutil.rmtree(tmp_dir, ignore_errors=True)


# ==================================================================
# 分段录屏器（内部类）
# ==================================================================
class _SegmentRecorder:
    """后台定时分段录屏，突破 Android 3 分钟限制。"""

    def __init__(self, driver, max_duration: int):
        self._driver = driver
        self._max_duration = max_duration
        self._segments: List[bytes] = []
        self._timer: Optional[threading.Timer] = None
        self._running = False
        self._lock = threading.Lock()

    def start(self):
        self._segments = []
        self._running = True
        self._start_segment()
        logger.info("Screen recording started (segmented)")

    def stop(self) -> List[bytes]:
        """停止录制，返回所有视频片段的字节列表。"""
        self._running = False

        if self._timer:
            self._timer.cancel()
            self._timer = None

        with self._lock:
            try:
                video_b64 = self._driver.stop_recording_screen()
                if video_b64:
                    self._segments.append(base64.b64decode(video_b64))
            except Exception as e:
                logger.warning(f"Stop final segment failed: {e}")

        logger.info(f"Screen recording stopped, {len(self._segments)} segment(s) captured")
        return self._segments

    def _start_segment(self):
        """开始一个新的录制段。"""
        try:
            self._driver.start_recording_screen(
                timeLimit=self._max_duration,
                bitRate=4000000,
                forcedRestart=True,
            )
        except Exception as e:
            logger.warning(f"Start segment failed: {e}")
            return

        # 在到期前 5 秒触发轮转
        self._timer = threading.Timer(self._max_duration - 5, self._rotate)
        self._timer.daemon = True
        self._timer.start()

    def _rotate(self):
        """停止当前段 → 保存 → 开始新段。"""
        if not self._running:
            return

        with self._lock:
            try:
                video_b64 = self._driver.stop_recording_screen()
                if video_b64:
                    self._segments.append(base64.b64decode(video_b64))
                    logger.info(f"Segment {len(self._segments)} saved, rotating...")
            except Exception as e:
                logger.warning(f"Rotate recording failed: {e}")

        if self._running:
            self._start_segment()