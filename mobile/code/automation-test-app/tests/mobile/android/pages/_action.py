from typing import Optional, Union
from appium.webdriver.extensions.android.nativekey import AndroidKey
from tests.utils.logger import logger


class Action:
    """模拟 Android 系统按键与软键盘输入。"""

    def __init__(self, driver):
        self.driver = driver

    def press(self, key: Union[int, str], metastate: Optional[int] = None, flags: Optional[int] = None):
        """
        按下系统按键。
        :param key: Android keycode，或 AndroidKey 常量名（如 'BACK'、'HOME'、'POWER'）
        """
        keycode = self._to_keycode(key)
        logger.info(f"Press key: {key} ({keycode})")
        self.driver.press_keycode(keycode, metastate=metastate, flags=flags)

    def long_press(self, key: Union[int, str], metastate: Optional[int] = None, flags: Optional[int] = None):
        """长按系统按键。"""
        keycode = self._to_keycode(key)
        logger.info(f"Long press key: {key} ({keycode})")
        self.driver.long_press_keycode(keycode, metastate=metastate, flags=flags)

    # ── 系统导航 / 硬件键 ─────────────────────────────────

    def back(self):
        """返回键"""
        self.press(AndroidKey.BACK)

    def home(self):
        """主页键"""
        self.press(AndroidKey.HOME)

    def power(self):
        """开关 / 电源键"""
        self.press(AndroidKey.POWER)

    def app_switch(self):
        """最近任务 / 多任务键"""
        self.press(AndroidKey.APP_SWITCH)

    def menu(self):
        """菜单键"""
        self.press(AndroidKey.MENU)

    def search(self):
        """搜索键"""
        self.press(AndroidKey.SEARCH)

    def volume_up(self):
        """音量加"""
        self.press(AndroidKey.VOLUME_UP)

    def volume_down(self):
        """音量减"""
        self.press(AndroidKey.VOLUME_DOWN)

    def notification(self):
        """打开通知栏"""
        self.press(AndroidKey.NOTIFICATION)

    # ── 键盘 ──────────────────────────────────────────────

    def type_text(self, text: str):
        """向当前焦点输入框模拟键盘输入（支持中文等 Unicode）。"""
        logger.info(f"Type text: {text}")
        self.driver.execute_script("mobile: type", {"text": text})

    def enter(self):
        """键盘回车 / 确认"""
        self.press(AndroidKey.ENTER)

    def delete(self, times: int = 1):
        """键盘删除（退格）"""
        for _ in range(times):
            self.press(AndroidKey.DEL)

    def space(self):
        """空格键"""
        self.press(AndroidKey.SPACE)

    def tab(self):
        """Tab 键"""
        self.press(AndroidKey.TAB)

    def hide_keyboard(self):
        """收起软键盘"""
        if not self.is_keyboard_shown():
            logger.info("Keyboard is not shown, skip hide")
            return
        logger.info("Hide keyboard")
        self.driver.hide_keyboard()

    def is_keyboard_shown(self) -> bool:
        return bool(self.driver.is_keyboard_shown())

    @staticmethod
    def _to_keycode(key: Union[int, str]) -> int:
        if isinstance(key, int):
            return key
        keycode = getattr(AndroidKey, str(key).upper(), None)
        if not isinstance(keycode, int):
            raise ValueError(f"Unknown Android key: {key}")
        return keycode
