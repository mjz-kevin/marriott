import time
from typing import Optional
from appium.webdriver.webelement import WebElement
from appium.webdriver.common.appiumby import AppiumBy
from selenium.common import StaleElementReferenceException, NoSuchElementException

from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR
from ..steps import rate_list_steps


class RateListPage(BasePages):
    PROPERTY_DETAIL_BUTTON = LOCATOR.XPATH(
        '//android.widget.TextView[@text="酒店详情"]',
    )
    BACK_BUTTON = LOCATOR.XPATH(
        '//android.view.View[@content-desc="按键"]',
    )
    USE_POINT_BUTTON = (  # 使用积分
        AppiumBy.XPATH,
        # '//android.widget.TextView[@text="使用积分"]',
        '//android.widget.Button[@content-desc="包含税费"]',  # onepage
    )
    RATE_ROOM_BUTTON = (  # 特别房价
        AppiumBy.XPATH,
        '//android.widget.Button[@content-desc="特别房价"]',  # onepage
    )

    TAX_AND_FEE_BUTTON = (  # 包含税费
        AppiumBy.XPATH,
        '//android.widget.Button[@content-desc="包含税费"]',  # onepage
    )

    def __init__(self, driver):
        super().__init__(driver)

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.PROPERTY_DETAIL_BUTTON)
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.USE_POINT_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def is_in_page_by_name(self, name: str) -> bool:
        locator = (AppiumBy.XPATH, f'//android.widget.TextView[@text="{name}"]')
        try:
            assert self._wait_until_displayed(locator)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def go_to_room_rate_list_page(self):
        locator = (AppiumBy.XPATH, f'//android.widget.TextView[@text="查看价格"]')
        assert self._click(locator)

    def select_rate(self, room_name, rate_name='会员房价 灵活退改，'):
        """Two pages"""
        room_locator = (
            AppiumBy.XPATH,
            f'//android.widget.TextView[@text="{room_name}"]/..//android.widget.TextView[@text="查看价格"]'
        )
        rate_locator = (
            AppiumBy.XPATH,
            f'//android.widget.TextView[@text="{rate_name}"]/..//android.widget.TextView[@text="选择"]'
        )
        assert self.swipe.swipe_to_element(room_locator, direction="up")
        self._tap(room_locator)
        assert self.swipe.swipe_to_element(rate_locator, direction="up")
        self._click(rate_locator)

    def _select_rate_one_page(self, room_card_locator, rate_name):
        rate_text_locator = self.locator.xpath(f'//android.widget.TextView[starts-with(@text,"{rate_name}")]')
        # 看是否只有一个rate
        if self.swipe.swipe_to_element(
                room_card_locator.join('//android.widget.TextView[@text="预订"]'), max_swipes=1):
            # 1个rate
            if rate_name:
                assert self._wait_until_displayed(
                    rate_text_locator,
                    timeout=3
                ), f'Not found rate {rate_name}'
            self._click(room_card_locator.join('//android.widget.TextView[@text="预订"]'))
        else:
            self.swipe.swipe_down()
            # 多个rate，需要展开rate
            expand_locator = room_card_locator.join('//android.widget.TextView[ends-with(@text,"晚起")]')
            loop_times = 1
            assert self.swipe.swipe_to_element(expand_locator, max_swipes=1), f'Not found expand button'
            while self._wait_until_displayed(expand_locator, timeout=5):
                assert self._click(expand_locator)
                time.sleep(1)
                if loop_times >= 5:
                    raise AssertionError(f'Can not expand room rate')
                loop_times += 1
            if rate_name:
                assert self.swipe.swipe_to_element(rate_text_locator, max_swipes=3), f'Not found rate {rate_name}'
                reservation_button = rate_text_locator.join(
                    '/following-sibling::android.view.View[1]//android.widget.TextView[@text="预订"]')
                assert self.swipe.swipe_to_element(reservation_button, max_swipes=1), 'Not found reservation button'
                assert self._click(reservation_button, timeout=5)
            else:  # no rate name ,select first rate-name
                assert self._click(
                    room_card_locator.join('//android.widget.TextView[@text="预订"]').index(1)
                )

    def assert_room_displayed(self):
        room_card_locator = LOCATOR(
            AppiumBy.XPATH,
            f'(//android.widget.TextView[@text="客房详情"]/../..)[1]'
        )
        assert self._wait_until_displayed(room_card_locator), f'No room displayed'
        time.sleep(1)

    def select_rate_one_page(self, room_name=None, rate_name=None):
        """One page"""
        self.assert_room_displayed()
        if room_name:
            room_card_locator = LOCATOR(
                AppiumBy.XPATH,
                f'//android.widget.TextView[@text="{room_name}"]/../..'
            )
            assert self.swipe.swipe_to_element(room_card_locator, direction="up"), f'Not found room{room_name}'
        else:  # no room name ,select first room
            room_card_locator = LOCATOR(
                AppiumBy.XPATH,
                f'(//android.widget.TextView[@text="客房详情"]/../..)[1]'
            )
        self._select_rate_one_page(room_card_locator, rate_name)

    def select_rate_by_special_code(self, special_code_name, rate_name, ):
        """One page"""
        self.assert_room_displayed()
        room_card_locator = LOCATOR(
            AppiumBy.XPATH,
            f'//android.widget.TextView[@text="{special_code_name} 奖励可用"]/..'
        )
        assert self.swipe.swipe_to_element(
            room_card_locator, direction="up"), f'Not found special code{special_code_name}'
        self._select_rate_one_page(room_card_locator, rate_name)

    def check_rate_order(self, max_swipes=20):
        """
        获取所有rate，并判断是否按升序排列
        :param max_swipes:
        :return:
        """
        room_rate_locator = LOCATOR(
            AppiumBy.XPATH,
            '//android.widget.TextView[@text="客房详情"]/../..//android.widget.TextView[starts-with(@text,"¥")]'
        )
        assert self._wait_until_displayed(room_rate_locator), 'No room rate found'

        collected_texts = []
        for _ in range(max_swipes):
            current_texts = []
            for el in self.driver.find_elements(*room_rate_locator):
                try:
                    if el.is_displayed() and el.text:
                        current_texts.append((el.rect['y'], el.text))
                except StaleElementReferenceException:
                    continue
            current_texts.sort(key=lambda item: item[0])
            current_texts = [text for _, text in current_texts]

            if not collected_texts:
                collected_texts = current_texts
            elif current_texts:
                merged = False
                for overlap in range(min(len(collected_texts), len(current_texts)), 0, -1):
                    if collected_texts[-overlap:] == current_texts[:overlap]:
                        collected_texts.extend(current_texts[overlap:])
                        merged = True
                        break
                if not merged:
                    collected_texts.extend(current_texts)

            source_before = self.driver.page_source
            self.swipe.swipe_up(distance=0.3)
            time.sleep(1)
            if source_before == self.driver.page_source:
                break

        rates = [self._cost_to_float(text) for text in collected_texts]
        logger.info(f'Collected room rates: {rates}')
        assert rates, 'No room rates found'
        assert rates == sorted(rates), f'Rates are not in ascending order: {rates}'

        self.swipe.swipe_to_top()

    def is_guest_to_login_displayed(self):
        try:
            assert self._wait_until_displayed(self.locator.text('登录可享会员专属房价'))
            assert self._wait_until_displayed(self.locator.text('加入万豪旅享家'))
            assert self._wait_until_displayed(self.locator.text('登录'))
            return True
        except AssertionError as e:
            logger.error(e)
            return False
