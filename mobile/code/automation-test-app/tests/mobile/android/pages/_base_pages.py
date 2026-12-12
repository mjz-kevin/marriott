import io
import re
import time
from typing import List, Optional, Tuple, Union
from PIL import Image, ImageFile
from appium.webdriver import WebElement
from selenium.webdriver.common.action_chains import ActionChains
from selenium.webdriver.common.actions import interaction
from selenium.webdriver.common.actions.action_builder import ActionBuilder
from selenium.webdriver.common.actions.pointer_input import PointerInput
from selenium.webdriver.remote.webdriver import WebDriver
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.support.ui import WebDriverWait
from selenium.common.exceptions import (
    TimeoutException,
    StaleElementReferenceException,
    ElementClickInterceptedException,
    WebDriverException,
)
from faker import Faker

from tests.utils.logger import logger
from tests.mobile.common.swipe_helper import SwipeHelper
from tests.mobile.common.locator import Locator, LOCATOR, as_tuple
from tests.mobile.android.pages._action import Action
from tests.utils.ocr_helper import ocr_service

LOCATOR_TYPE = Union[Tuple[str, str], LOCATOR]


class BasePages:
    BOTTOM_SHEET = LOCATOR.XPATH('//*[ends-with(@resource-id,"design_bottom_sheet")]')

    def __init__(self, driver):
        self.driver = driver  # type:WebDriver
        self.swipe = SwipeHelper(self.driver)
        self.locator = Locator('android')
        self.action = Action(self.driver)

    @property
    def page_name(self):
        name = self.__class__.__name__
        return re.sub(r'(?<=[a-z0-9])(?=[A-Z])|(?<=[A-Z])(?=[A-Z][a-z])', ' ', name)

    def deal_with_bottom_sheet(self, timeout: int = 5):
        if self._wait_until_displayed(self.BOTTOM_SHEET, timeout=timeout):
            close_buttons = [
                self.locator.acc_id('返回'),
                self.locator.acc_id('关闭'),
                self.locator.id('close'),
            ]
            for close_button in close_buttons:
                if self._wait_until_displayed(close_button, timeout=1):
                    self._click(close_button)
                    time.sleep(3)
                    self.deal_with_bottom_sheet()
                    return

            self.action.back()
            time.sleep(3)
            return

    def __desc(self, locator: LOCATOR_TYPE, name: Optional[str] = None):
        if name:
            return name
        if isinstance(locator, LOCATOR):
            return locator.value
        if isinstance(locator, (list, tuple)) and len(locator) > 1:
            return locator[1]
        return str(locator)

    def _click(self, locator: LOCATOR_TYPE, timeout: int = 30, name: Optional[str] = None,
               retries: int = 1):
        desc = self.__desc(locator, name)
        locator = as_tuple(locator)  # type:Tuple[str,str]
        attempt = 0
        while attempt <= retries:
            attempt += 1
            try:
                logger.debug(f"Click attempt {attempt}: waiting for {desc}")
                el = WebDriverWait(self.driver, timeout).until(
                    EC.element_to_be_clickable(locator)
                )
                el.click()
                logger.info(f"Clicked: {desc}")
                return True
            except (
                    StaleElementReferenceException,
                    ElementClickInterceptedException,
                    WebDriverException,
            ) as e:
                logger.warning(f"Click attempt {attempt} failed for {desc}: {e}")
                time.sleep(0.5)
                continue
            except TimeoutException as e:
                logger.error(f"Timeout waiting for clickable element {desc}: {e}")
                return False
        logger.error(f"Failed to click {desc} after {retries + 1} attempts")
        return False

    def _tap_by_x_y(self, x, y, duration=100):
        """坐标 tap"""
        actions = ActionChains(self.driver)
        actions.w3c_actions = ActionBuilder(
            self.driver,
            mouse=PointerInput(interaction.POINTER_TOUCH, "touch")
        )
        (
            actions.w3c_actions
            .pointer_action
            .move_to_location(x, y)
            .pointer_down()
            .pause(duration / 1000)
            .pointer_up()
        )
        actions.perform()

    def _tap_by_element(self, element, duration=100):
        """元素中心 tap"""
        rect = element.rect
        center_x = rect["x"] + rect["width"] // 2
        center_y = rect["y"] + rect["height"] // 2
        self._tap_by_x_y(center_x, center_y, duration)

    def _tap(self, locator: LOCATOR_TYPE, timeout: int = 30, name: Optional[str] = None, retries: int = 1):
        desc = self.__desc(locator, name)
        locator = as_tuple(locator)
        attempt = 0
        while attempt <= retries:
            attempt += 1
            try:
                logger.debug(f"Tap attempt {attempt}: waiting for {desc}")
                el = WebDriverWait(self.driver, timeout).until(
                    EC.presence_of_element_located(locator)
                )
                self._tap_by_element(el)
                logger.info(f"Taped: {desc}")
                return True
            except Exception as e:
                logger.warning(f"Tap attempt {attempt} failed for {desc}: {e}")
                time.sleep(0.5)
                continue
        logger.error(f"Failed to Tap {desc} after {retries + 1} attempts")
        return False

    def _input_text(self, locator: LOCATOR_TYPE, text, timeout=30, name=None):
        desc = self.__desc(locator, name)
        locator = as_tuple(locator)
        try:
            logger.debug(f"Waiting to input text into: {desc}")
            el = WebDriverWait(self.driver, timeout).until(
                EC.visibility_of_element_located(locator)
            )
            el.clear()
            el.send_keys(text)
            logger.info(f"Input text into: {desc}")
            return True
        except TimeoutException as e:
            logger.error(f"Timeout waiting for element to input text {desc}: {e}")
            return False

    def _clear(self, locator: LOCATOR_TYPE, timeout=30, name=None):
        desc = self.__desc(locator, name)
        locator = as_tuple(locator)
        try:
            logger.debug(f"Waiting to clear text into: {desc}")
            el = WebDriverWait(self.driver, timeout).until(
                EC.visibility_of_element_located(locator)
            )
            el.clear()
            logger.info(f"Clear text into: {desc}")
            return True
        except TimeoutException as e:
            logger.error(f"Timeout waiting for element to clear text {desc}: {e}")
            return False

    def _wait_until_clickable(self, locator: LOCATOR_TYPE, timeout=30, name=None):
        desc = self.__desc(locator, name)
        locator = as_tuple(locator)
        try:
            logger.debug(f"Waiting until clickable: {desc}")
            el = WebDriverWait(self.driver, timeout).until(
                EC.element_to_be_clickable(locator)
            )
            logger.info(f"Element is clickable: {desc}")
            return el
        except TimeoutException as e:
            logger.error(f"Timeout waiting for clickable element {desc}: {e}")
            return None

    def _is_element_displayed(self, locator: LOCATOR_TYPE, timeout=10, name=None):
        desc = self.__desc(locator, name)
        locator = as_tuple(locator)
        try:
            logger.debug(f"Checking if element is displayed: {desc}")
            el = WebDriverWait(self.driver, timeout).until(
                EC.visibility_of_element_located(locator)
            )
            displayed = el.is_displayed()
            logger.info(f"Element displayed status for {desc}: {displayed}")
            return displayed
        except TimeoutException:
            logger.info(f"Element not displayed within timeout: {desc}")
            return False

    def _wait_until_displayed(self, locator: LOCATOR_TYPE, timeout=30, name=None):
        desc = self.__desc(locator, name)
        locator = as_tuple(locator)
        try:
            logger.debug(f"Waiting until element is displayed: {desc}")
            el = WebDriverWait(self.driver, timeout).until(
                EC.visibility_of_element_located(locator)
            )
            logger.info(f"Element is displayed: {desc}")
            return el
        except Exception as e:
            logger.error(f"Timeout waiting for element to be displayed {desc}: {e}")
            return None

    def _find_elements(self, locator: LOCATOR_TYPE, timeout: int = 30, name: Optional[str] = None) -> List[
        WebElement]:
        desc = self.__desc(locator, name)
        locator = as_tuple(locator)
        try:
            logger.debug(f"Waiting for elements: {desc}")
            elements = WebDriverWait(self.driver, timeout).until(
                EC.presence_of_all_elements_located(locator)
            )
            logger.info(f"Found {len(elements)} element(s): {desc}")
            return elements
        except TimeoutException:
            logger.info(f"No elements found within timeout: {desc}")
            return []

    def _get_attribute(self, locator: LOCATOR_TYPE, *, attribute: str, timeout=30, name=None):
        desc = self.__desc(locator, name)
        ele = self._wait_until_displayed(locator, timeout, name)
        assert ele is not None
        res = ele.get_attribute(attribute)
        logger.debug(f'Get attribute: [{desc}][{attribute}] -> {res}')
        return res

    def _get_text(self, locator: LOCATOR_TYPE, *, timeout=30, name=None):
        if text := self._get_attribute(locator, attribute='text', timeout=timeout, name=name):
            return text
        if description := self._get_attribute(locator, attribute='content-desc', timeout=timeout, name=name):
            return description
        return None

    def _cost_to_float(self, content: str) -> float:
        match = re.search(r"[\d,]+\.?\d*", content)
        if not match:
            raise ValueError(f"Cannot parse amount from: {content}")
        return float(match.group().replace(",", ""))

    def _long_press_by_x_y(self, x: int, y: int, duration: int = 2000):
        """坐标长按 (duration 单位: 毫秒，默认 2000ms)"""
        actions = ActionChains(self.driver)
        actions.w3c_actions = ActionBuilder(
            self.driver, mouse=PointerInput(interaction.POINTER_TOUCH, "touch")
        )
        (
            actions.w3c_actions.pointer_action.move_to_location(x, y)
            .pointer_down()
            .pause(duration / 1000)  # 转换为秒
            .pointer_up()
        )
        actions.perform()

    def _long_press_by_element(self, element: WebElement, duration: int = 2000):
        """元素中心长按"""
        rect = element.rect
        center_x = rect["x"] + rect["width"] // 2
        center_y = rect["y"] + rect["height"] // 2
        self._long_press_by_x_y(center_x, center_y, duration)

    def _long_press(
            self,
            locator: LOCATOR_TYPE,
            duration: int = 2000,
            timeout: int = 30,
            name: Optional[str] = None,
            retries: int = 1,
    ) -> bool:
        """根据 Locator 查找元素并长按

        :param locator: 元素定位器 (Tuple 或 LOCATOR)
        :param duration: 长按时长 (毫秒，默认 2000ms)
        :param timeout: 等待超时时间 (秒)
        :param name: 日志描述别名
        :param retries: 失败重试次数
        """
        desc = self.__desc(locator, name)
        locator = as_tuple(locator)
        attempt = 0
        while attempt <= retries:
            attempt += 1
            try:
                logger.debug(
                    f"Long press attempt {attempt}: waiting for {desc} (duration: {duration}ms)"
                )
                el = WebDriverWait(self.driver, timeout).until(
                    EC.presence_of_element_located(locator)
                )
                self._long_press_by_element(el, duration=duration)
                logger.info(f"Long pressed: {desc}")
                return True
            except (
                    StaleElementReferenceException,
                    ElementClickInterceptedException,
                    WebDriverException,
            ) as e:
                logger.warning(
                    f"Long press attempt {attempt} failed for {desc}: {e}"
                )
                time.sleep(0.5)
                continue
            except TimeoutException as e:
                logger.error(f"Timeout waiting for element {desc}: {e}")
                return False
            except Exception as e:
                logger.warning(
                    f"Long press attempt {attempt} encountered unexpected error for {desc}: {e}"
                )
                time.sleep(0.5)
                continue

        logger.error(f"Failed to Long press {desc} after {retries + 1} attempts")
        return False

    def _get_ocr_target_coords(
            self,
            text: str,
            exact_match: bool = False,
            min_score: float = 0.6,
            min_x: Optional[int] = None,
            max_x: Optional[int] = None,
            min_y: Optional[int] = None,
            max_y: Optional[int] = None,
            index: int = 0
    ) -> Optional[Tuple[int, int]]:
        """
        截取当前屏幕，并通过 OCR 找到目标文案对应的 Appium 逻辑点击坐标（支持坐标范围过滤与 index 指定）
        """
        # 1. 内存直接获取截图字节流
        screenshot_bytes = self.driver.get_screenshot_as_png()

        # 2. 获取屏幕逻辑分辨率与截图真实物理分辨率，计算比例换算因子
        window_size = self.driver.get_window_size()
        screen_width = window_size['width']
        screen_height = window_size['height']

        with Image.open(io.BytesIO(screenshot_bytes)) as img:
            img_width, img_height = img.size

        scale_x = screen_width / img_width
        scale_y = screen_height / img_height

        # 3. 将调用方传入的屏幕逻辑坐标阈值转换为截图图片的真实物理像素阈值
        ocr_min_x = int(min_x / scale_x) if min_x is not None else None
        ocr_max_x = int(max_x / scale_x) if max_x is not None else None
        ocr_min_y = int(min_y / scale_y) if min_y is not None else None
        ocr_max_y = int(max_y / scale_y) if max_y is not None else None

        # 4. 调用 OCR 识别满足条件的物理中心点
        coords = ocr_service.find_text_coords(
            screenshot_bytes,
            target_text=text,
            exact_match=exact_match,
            min_score=min_score,
            min_x=ocr_min_x,
            max_x=ocr_max_x,
            min_y=ocr_min_y,
            max_y=ocr_max_y,
            index=index
        )
        if not coords:
            return None

        raw_x, raw_y = coords

        # 5. 还原转换为 Appium 实际点击的逻辑坐标
        actual_x = int(raw_x * scale_x)
        actual_y = int(raw_y * scale_y)

        logger.info(
            f"OCR 命中 '{text}' (index={index}) | 图像物理坐标: ({raw_x}, {raw_y}) -> 屏幕逻辑坐标: ({actual_x}, {actual_y})"
        )
        return actual_x, actual_y

    def _click_by_ocr(
            self,
            text: str,
            timeout: int = 15,
            poll_interval: float = 1.0,
            exact_match: bool = False,
            min_x: Optional[int] = None,
            max_x: Optional[int] = None,
            min_y: Optional[int] = None,
            max_y: Optional[int] = None,
            index: int = 0,
            duration: int = 100,
    ) -> bool:
        """
        通过 OCR 识别当前屏幕上的指定文字并直接点击

        :param text: 待识别的目标文字
        :param timeout: 超时时间（秒）
        :param poll_interval: 重试间隔（秒）
        :param exact_match: 是否全字精确匹配（默认 False，包含匹配）
        :param min_x: 过滤屏幕 x 坐标 >= min_x（逻辑像素）
        :param max_x: 过滤屏幕 x 坐标 <= max_x
        :param min_y: 过滤屏幕 y 坐标 >= min_y
        :param max_y: 过滤屏幕 y 坐标 <= max_y
        :param index: 命中多项时选择第几个（从 0 开始，-1 表示最后一个）
        :param duration: tap 按下时长（毫秒）
        """
        desc = text
        logger.info(f"等待并通过 OCR 点击文案: '{desc}' (timeout={timeout}s, index={index})")

        end_time = time.time() + timeout
        while time.time() < end_time:
            try:
                coords = self._get_ocr_target_coords(
                    text=text,
                    exact_match=exact_match,
                    min_x=min_x,
                    max_x=max_x,
                    min_y=min_y,
                    max_y=max_y,
                    index=index
                )
                if coords:
                    click_x, click_y = coords
                    self._tap_by_x_y(click_x, click_y, duration=duration)
                    logger.info(f"OCR 成功点击 '{desc}' 于坐标 ({click_x}, {click_y})")
                    return True
            except Exception as e:
                logger.warning(f"OCR 识别/点击过程异常: {e}")

            time.sleep(poll_interval)

        logger.error(f"OCR 点击失败：超时 {timeout}s 未在屏幕指定范围识别到 '{desc}'")
        return False

    def _display_by_ocr(
            self,
            text: str,
            timeout: int = 5,
            poll_interval: float = 1.0,
            exact_match: bool = False,
            min_x: Optional[int] = None,
            max_x: Optional[int] = None,
            min_y: Optional[int] = None,
            max_y: Optional[int] = None,
            index: int = 0
    ) -> bool:
        """
        通过 OCR 检查指定文字是否显示在当前屏幕（或指定范围内）

        :param text: 目标文字
        :param timeout: 超时时间（秒）
        :param poll_interval: 重试间隔
        :param exact_match: 是否全字匹配
        :param min_x: 过滤屏幕 x 坐标 >= min_x
        :param max_x: 过滤屏幕 x 坐标 <= max_x
        :param min_y: 过滤屏幕 y 坐标 >= min_y
        :param max_y: 过滤屏幕 y 坐标 <= max_y
        :param index: 命中第几个
        """
        logger.info(f"OCR 检查文案是否展示: '{text}' (timeout={timeout}s)")
        end_time = time.time() + timeout
        while time.time() < end_time:
            coords = self._get_ocr_target_coords(
                text=text,
                exact_match=exact_match,
                min_x=min_x,
                max_x=max_x,
                min_y=min_y,
                max_y=max_y,
                index=index
            )
            if coords:
                logger.info(f"OCR 确认文案展示: '{text}'")
                return True
            time.sleep(poll_interval)

        logger.info(f"OCR 未在规定时间内检测到文案: '{text}'")
        return False

    def generate_image(
            self, *,
            element: Optional[WebElement] = None,
            locator: Union[None, Tuple, LOCATOR] = None
    ) -> ImageFile.ImageFile:
        if element is None:
            assert locator is not None
            element = self._wait_until_displayed(locator)
            assert element, 'Generate image failed due to get element failed'
        file_path = f'/tmp/{int(time.time() * 1000)}.png'
        element.screenshot(file_path)
        return Image.open(file_path)

    @classmethod
    def faker_number(cls, length=3):
        return Faker().random_number(digits=length)
