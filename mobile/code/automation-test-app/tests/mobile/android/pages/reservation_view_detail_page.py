from tests.mobile.common.locator import LOCATOR
from tests.utils.logger import logger
from ._base_pages import BasePages


class ReservationViewDetailPage(BasePages):
    TITLE = LOCATOR.XPATH(
        '//android.widget.TextView[@text="预订详情"]'
    )
    STAY_INFO_TITLE = LOCATOR.XPATH(
        '//android.widget.TextView[@text="住宿信息"]'
    )
    STAY_INFO_NIGHT_TEXT = LOCATOR.XPATH(
        '//*[ends-with(@resource-id,"reservation_details_number_of_nights_text")]'
    )
    STAY_INFO_ROOM_TEXT = LOCATOR.XPATH(
        '//*[ends-with(@resource-id,"reservation_details_number_of_rooms_text")]'
    )
    STAY_INFO_ROOM_TYPE_TEXT = LOCATOR.XPATH(
        '//*[ends-with(@resource-id,"reservation_details_room_type_text")]'
    )
    RATE_INFO_TITLE = LOCATOR.XPATH(
        '//android.widget.TextView[@text="房价详情"]'
    )
    CANCEL_BUTTON = LOCATOR.XPATH(
        '//*[ends-with(@resource-id,"reservation_details_cancel_reservation_text")]'
    )
    CANCEL_SOME_BUTTON = LOCATOR.XPATH(
        '//*[ends-with(@resource-id,"reservation_details_cancel_some_room")]'
    )
    MODIFY_BUTTON = LOCATOR.XPATH(
        '//*[ends-with(@resource-id,"reservation_details_modify_reservation_text")]'
    )
    BOOK_ANOTHER_BUTTON = LOCATOR.XPATH(
        '//*[ends-with(@resource-id,"reservation_details_book_another_room_text")]'
    )
    CANCEL_ALERT_TITLE = LOCATOR.XPATH(
        '//android.widget.TextView[@text="取消您的预订？"]'
    )

    def __init__(self, driver):
        super().__init__(driver)

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._wait_until_displayed(self.STAY_INFO_TITLE)
            assert self._wait_until_displayed(self.RATE_INFO_TITLE)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def is_in_page_by_keys(self, *keys) -> bool:
        """
        include property_name,confirm_number,room_name,rate_name,rate_total and others
        Args:
            *keys: property_name,confirm_number,room_name,rate_name,rate_total

        Returns:

        """
        for key in keys:
            _locator = LOCATOR.XPATH(f'//android.widget.TextView[@text="{key}"]')
            try:
                assert self._wait_until_displayed(_locator)

            except AssertionError as e:
                logger.error(f'Not in Page [{self.page_name}]: {e}')
                return False
        return True

    def cancel_reservation(self):
        assert self.swipe.swipe_to_element(self.CANCEL_BUTTON)
        assert self._click(self.CANCEL_BUTTON)
        assert self._click(self.locator.id('android:id/button1'), name='Click 继续')
        if self._wait_until_displayed(self.locator.text('是否接受取消费用？'), timeout=10):
            assert self._click(self.locator.id('android:id/button1'), name='Click 接受')

    def cancel_some_room(self, username, password):
        assert self.swipe.swipe_to_element(self.CANCEL_SOME_BUTTON)
        assert self._click(self.CANCEL_SOME_BUTTON)
        assert self._click(self.locator.id('android:id/button1'), name='Click 继续')
        if self._wait_until_displayed(self.locator.id('onetrust-policy-text'), timeout=15):
            assert self._click(self.locator.id('onetrust-accept-btn-handler'))
        self._input_text(self.locator.id(':Rrad6H1:-email'), username)
        self._input_text(self.locator.id(':Rrad6H1:-password'), password)
        assert self._click(self.locator.acc_id('登录'))

    def is_modify_pop_up_display(self) -> bool:
        assert self.swipe.swipe_to_element(self.STAY_INFO_TITLE, direction='down')
        for locator in [self.STAY_INFO_NIGHT_TEXT, self.STAY_INFO_ROOM_TEXT, self.STAY_INFO_ROOM_TYPE_TEXT]:
            self._click(locator)
            if self._wait_until_displayed(self.locator.text('修改您的预订？'), timeout=3):
                return True
        return False

    def is_modify_text_display(self) -> bool:
        if self.swipe.swipe_to_element(self.MODIFY_BUTTON):
            return True
        return False
