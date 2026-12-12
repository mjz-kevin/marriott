# ai_locator_vision.py
import os
import base64
import tempfile
import requests
from typing import Tuple, Optional

from tests.utils.adb_utils import run_adb_command


class AILocatorVision:
    def __init__(self, model="llava", base_url="http://localhost:11434"):
        self.model = model
        self.base_url = base_url
        self.adb_path = os.getenv("ADB_PATH", "adb")  # 允许自定义 adb 路径

    def _encode_image(self, image_path: str) -> str:
        """将图片文件编码为 base64"""
        with open(image_path, "rb") as image_file:
            return base64.b64encode(image_file.read()).decode("utf-8")

    def _get_device_screenshot(self, device_id: Optional[str] = None) -> str:
        """使用 ADB 获取设备截图并保存到临时文件"""
        with tempfile.NamedTemporaryFile(suffix=".png", delete=False) as tmp_file:
            screenshot_path = tmp_file.name

        try:
            adb_cmd = ["exec-out", "screencap", "-p"]
            if device_id:
                adb_cmd = ["-s", device_id, "exec-out", "screencap", "-p"]

            result = run_adb_command(adb_cmd, text=False)
            if not result["success"]:
                err = result["stderr"]
                if isinstance(err, bytes):
                    err = err.decode("utf-8", errors="replace")
                raise Exception(f"Failed to take screenshot: {err}")

            # 修复 PNG 格式问题（Windows ADB 输出的 PNG 需要修复）
            png_data = result["stdout"].replace(b"\r\n", b"\n")

            with open(screenshot_path, "wb") as f:
                f.write(png_data)

            return screenshot_path
        except Exception:
            if os.path.exists(screenshot_path):
                os.unlink(screenshot_path)
            raise

    def _get_llm_coordinates(self, description: str, image_path: str) -> str:
        """调用 LLaVA 模型获取坐标"""
        encoded_image = self._encode_image(image_path)

        prompt = (
            f"TASK: Find the element '{description}' in this Android screenshot.\n"
            "OUTPUT RULES:\n"
            "1. Output ONLY two integers: x,y (e.g., 540,1200).\n"
            "2. NO text, NO explanations, NO apologies, NO markdown.\n"
            "3. If not found, output EXACTLY: 0,0 and give out reason.\n"
            "4. Coordinates are based on the image pixel size.\n"
            "\n"
            "Coordinates:"
        )

        response = requests.post(
            f"{self.base_url}/api/generate",
            json={
                "model": self.model,
                "prompt": prompt,
                "images": [encoded_image],
                "stream": False,
                "options": {
                    "temperature": 0.0,
                    "top_p": 0.9,
                    "repeat_penalty": 1.0,
                    "num_predict": 300,  # 坐标很短，不需要太多 token
                },
            },
            timeout=120,
        )
        response.raise_for_status()
        data = response.json()
        if "error" in data:
            raise Exception(f"LLM error: {data['error']}")
        return data["response"].strip()

    def _parse_coordinates(self, raw_output: str) -> Optional[Tuple[int, int]]:
        """解析模型返回的坐标字符串"""
        if not raw_output:
            return None

        # 清理输出
        output = raw_output.strip().replace(" ", "")

        # 处理常见错误格式
        if output.lower() in {"0,0", "null", "none", ""}:
            return None

        # 尝试解析坐标
        try:
            if "," in output:
                parts = output.split(",")
                if len(parts) == 2:
                    x = int("".join(filter(str.isdigit, parts[0])))
                    y = int("".join(filter(str.isdigit, parts[1])))
                    if x > 0 and y > 0:
                        return (x, y)
        except (ValueError, IndexError):
            pass

        return None

    def _execute_adb_tap(self, x: int, y: int, device_id: Optional[str] = None) -> bool:
        """执行 ADB 点击命令"""
        adb_cmd = ["shell", "input", "tap", str(x), str(y)]
        if device_id:
            adb_cmd = ["-s", device_id, "shell", "input", "tap", str(x), str(y)]
        result = run_adb_command(adb_cmd)
        if not result["success"]:
            print(f"ADB tap failed: {result['stderr']}")
            return False
        return True

    def find_and_tap_element(
        self, description: str, device_id: Optional[str] = None
    ) -> bool:
        """
        主入口：通过描述找到元素并点击

        Args:
            description: 元素描述，如 "查找酒店按钮"
            device_id: ADB 设备 ID（可选）

        Returns:
            bool: 是否成功点击
        """
        # 1. 获取设备截图
        screenshot_path = None
        try:
            # screenshot_path = self._get_device_screenshot(device_id)
            screenshot_path = "/Users/wzhen105/Downloads/test.png"

            # 2. 调用 LLaVA 模型获取坐标
            raw_output = self._get_llm_coordinates(description, screenshot_path)

            # 3. 解析坐标
            coordinates = self._parse_coordinates(raw_output)
            if not coordinates:
                print(f"Could not locate element: {description}")
                return False

            x, y = coordinates
            print(f"Found element '{description}' at coordinates: ({x}, {y})")

            # 4. 执行 ADB 点击
            return self._execute_adb_tap(x, y, device_id)

        finally:
            # 清理临时截图文件
            if screenshot_path and os.path.exists(screenshot_path):
                os.unlink(screenshot_path)

    def get_element_coordinates(
        self, description: str, device_id: Optional[str] = None
    ) -> Optional[Tuple[int, int]]:
        """
        获取元素坐标（不执行点击）

        Returns:
            tuple: (x, y) 坐标，如果未找到返回 None
        """
        screenshot_path = None
        try:
            screenshot_path = self._get_device_screenshot(device_id)
            raw_output = self._get_llm_coordinates(description, screenshot_path)
            return self._parse_coordinates(raw_output)
        finally:
            if screenshot_path and os.path.exists(screenshot_path):
                os.unlink(screenshot_path)


# 使用示例
if __name__ == "__main__":
    # 初始化视觉定位器
    locator = AILocatorVision(model="llava")

    # 查找并点击"查找酒店"按钮
    success = locator.find_and_tap_element("一个名字叫‘筛选条件’的下拉框")

    if success:
        print("✅ Successfully tapped the element!")
    else:
        print("❌ Failed to locate or tap the element.")
