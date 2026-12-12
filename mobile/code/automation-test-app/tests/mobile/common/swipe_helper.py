# utils/swipe.py
import time
from typing import Tuple, Optional, Literal, Union

from appium.webdriver.common.appiumby import AppiumBy
from selenium.webdriver.common.action_chains import ActionChains
from selenium.webdriver.common.actions import interaction
from selenium.webdriver.common.actions.action_builder import ActionBuilder
from selenium.webdriver.common.actions.pointer_input import PointerInput
from appium.webdriver.webelement import WebElement
from tests.mobile.common.locator import LOCATOR, as_tuple
from tests.utils.logger import logger


class SwipeHelper:
    def __init__(self, driver):
        self.driver = driver
        self.size = driver.get_window_size()
        self.width = self.size["width"]
        self.height = self.size["height"]

    def swipe(self, start_x, start_y, end_x, end_y, duration=300):
        """
        基础滑动：从 (start_x, start_y) 滑动到 (end_x, end_y)
        :param duration: 滑动时长(ms)，越小越快
        """
        logger.debug(f'Start swipe ({start_x}, {start_y}) to ({end_x}, {end_y}) duration={duration}')
        actions = ActionChains(self.driver)
        actions.w3c_actions = ActionBuilder(
            self.driver,
            mouse=PointerInput(interaction.POINTER_TOUCH, "touch")
        )
        (
            actions.w3c_actions
            .pointer_action
            .move_to_location(start_x, start_y)
            .pointer_down()
            .pause(duration / 1000)
            .move_to_location(end_x, end_y)
            .pointer_up()
        )
        actions.perform()

    # ── 方向封装 ──────────────────────────────────────────

    def swipe_up(self, distance=0.3, duration=300):
        """向上滑动（页面向下滚动，查看更多数据）"""
        start_x = self.width // 2
        start_y = int(self.height * 0.7)
        end_y = int(self.height * (0.7 - distance))
        self.swipe(start_x, start_y, start_x, end_y, duration)
        logger.info('Swiped up')

    def swipe_down(self, distance=0.3, duration=300):
        """向下滑动（页面向上滚动 / 下拉刷新）"""
        start_x = self.width // 2
        start_y = int(self.height * 0.3)
        end_y = int(self.height * (0.3 + distance))
        self.swipe(start_x, start_y, start_x, end_y, duration)
        logger.info('Swiped down')

    def swipe_left(self, distance=0.3, duration=300):
        """向左滑动（轮播图下一张）"""
        start_x = int(self.width * 0.8)
        start_y = self.height // 2
        end_x = int(self.width * (0.8 - distance))
        self.swipe(start_x, start_y, end_x, start_y, duration)
        logger.info('Swiped left')

    def swipe_right(self, distance=0.3, duration=300):
        """向右滑动（轮播图上一张 / 返回）"""
        start_x = int(self.width * 0.2)
        start_y = self.height // 2
        end_x = int(self.width * (0.2 + distance))
        self.swipe(start_x, start_y, end_x, start_y, duration)
        logger.info('Swiped right')

    # ── 滑动到元素可见 ────────────────────────────────────

    def swipe_to_element(
            self, locator: Union[Tuple[str, str], LOCATOR],
            direction: Literal['up', 'down', 'left', 'right'] = "up",
            max_swipes=20,
            distance: float = 0.3
    ) -> Optional[WebElement]:
        """
        滑动直到目标元素出现。
        每次滑动后对比 page_source，若完全一致则认为已滑到边界，提前返回 None。
        :param locator: 元素定位表达式
        :param direction: 滑动方向 up/down/left/right
        :param max_swipes: 最大滑动次数，防止死循环
        :param distance: 每次滑动距离
        """
        swipe_fn = {
            "up": self.swipe_up,
            "down": self.swipe_down,
            "left": self.swipe_left,
            "right": self.swipe_right,
        }[direction]

        locator = as_tuple(locator)
        for i in range(max_swipes):
            logger.info(f'Swipe to Element attempt {i + 1}: {locator[1]}')
            elements = self.driver.find_elements(*locator)
            if elements and elements[0].is_displayed():
                return elements[0]

            source_before = self.driver.page_source
            swipe_fn(distance=distance)
            logger.info(f'Swiped {direction} to Element')
            time.sleep(1)
            if source_before == self.driver.page_source:
                logger.error(f'Not found element {locator[1]}')
                return None

        logger.error(f'Not found element {locator[1]}')
        return None

    def swipe_in_element(
            self,
            locator: Union[Tuple, LOCATOR],
            direction: Literal["up", "down", "left", "right"] = "up",
            distance=0.3,
            duration=300,
    ):
        """
        在指定容器内滑动（如 ScrollView、列表区域、轮播图）
        :param locator: 容器元素定位表达式
        :param direction: 滑动方向 up/down/left/right
        :param distance: 滑动距离占容器对应边长的比例
        """
        locator = as_tuple(locator)
        element = self.driver.find_element(*locator)
        rect = element.rect
        center_x = rect["x"] + rect["width"] // 2
        center_y = rect["y"] + rect["height"] // 2

        if direction in ("up", "down"):
            offset = int(rect["height"] * distance)
            if direction == "up":
                self.swipe(center_x, center_y + offset // 2,
                           center_x, center_y - offset // 2, duration)
            else:
                self.swipe(center_x, center_y - offset // 2,
                           center_x, center_y + offset // 2, duration)
        elif direction in ("left", "right"):
            offset = int(rect["width"] * distance)
            if direction == "left":
                self.swipe(center_x + offset // 2, center_y,
                           center_x - offset // 2, center_y, duration)
            else:
                self.swipe(center_x - offset // 2, center_y,
                           center_x + offset // 2, center_y, duration)
        else:
            raise ValueError(f"Unsupported direction: {direction}")

    def swipe_from_element(
            self,
            locator: Union[Tuple, LOCATOR],
            direction: Literal["up", "down", "left", "right"] = "up",
            duration=300,
    ):
        """
        以element为起点开始滑动
        :param locator: 元素定位表达式
        :param direction: 滑动方向 up/down/left/right
        """
        locator = as_tuple(locator)
        element = self.driver.find_element(*locator)
        rect = element.rect
        center_x = rect["x"] + rect["width"] // 2
        center_y = rect["y"] + rect["height"] // 2

        if direction in ("up", "down"):
            if direction == "up":
                self.swipe(center_x, center_y, center_x, 0, duration)
            else:
                self.swipe(center_x, center_y, center_x, self.height, duration)
        elif direction in ("left", "right"):
            if direction == "left":
                self.swipe(center_x, center_y, 0, center_y, duration)
            else:
                self.swipe(center_x, center_y, self.width, center_y, duration)
        else:
            raise ValueError(f"Unsupported direction: {direction}")

    def swipe_to_top(self, distance=0.3, duration=300, max_swipes=20):
        """
        向下滑动直到页面到达顶部。
        每次滑动后对比 page_source，若完全一致则认为已滑到顶部。
        :param distance: 单次滑动距离占屏幕高度的比例
        :param duration: 单次滑动时长(ms)
        :param max_swipes: 最大滑动次数，防止死循环
        """
        for _ in range(max_swipes):
            source_before = self.driver.page_source
            self.swipe_down(distance=distance, duration=duration)
            time.sleep(1)
            if source_before == self.driver.page_source:
                return

    def swipe_to_bottom(self, distance=0.3, duration=300, max_swipes=20):
        """
        向上滑动直到页面到达底部。
        每次滑动后对比 page_source，若完全一致则认为已滑到底部。
        :param distance: 单次滑动距离占屏幕高度的比例
        :param duration: 单次滑动时长(ms)
        :param max_swipes: 最大滑动次数，防止死循环
        """
        for _ in range(max_swipes):
            source_before = self.driver.page_source
            self.swipe_up(distance=distance, duration=duration)
            time.sleep(1)
            if source_before == self.driver.page_source:
                return
