from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.utils.ai_locator_xpath import AILocatorXPATH
from tests.mobile.common.locator import LOCATOR
from tests.mobile.common.user_type import UserType


class HomePage(BasePages):
    HOME_HERO_IMAGE = LOCATOR.ANDROID_ID('logoImage').join('/preceding-sibling::android.widget.ImageView')
    FIND_HOTEL_BUTTON = LOCATOR.XPATH(
        '//android.view.View[@resource-id="findHotelButton"]/android.widget.Button',
    )
    JOIN_MARRIOTT_BUTTON = LOCATOR.ANDROID_ID('joinMarriottButton')
    LOCATION_TEXT = LOCATOR.XPATH(
        '//*[@resource-id="location" or @resource-id="tooltipLocation" ]'
    )
    DATE_TEXT = LOCATOR.XPATH(
        '//android.widget.TextView[@resource-id="startDate" or @resource-id="tooltipStartDate"]/..'
    )
    TOOLTIP_EXPAND_BUTTON = LOCATOR.XPATH(
        '//*[@resource-id="tooltipExpandCollapseButton"]'
    )
    ROOM_ADB_GUEST_TEXT = LOCATOR.XPATH(
        '//*[@resource-id="tooltipRoomAndGuest"]'
    )
    SPECIAL_RATE_TEXT = LOCATOR.XPATH(
        '//android.view.View[@resource-id="tooltipSpecialRate"]'
    )
    USE_POINT_TEXT = LOCATOR.XPATH(
        '//android.view.View[@resource-id="tooltipUsePoints"]'
    )
    MEMBER_BANNER_VIEW = LOCATOR.ANDROID_ID('userGreeting').join('/..')
    MEMBER_BANNER_USER_GREETING_TEXT = LOCATOR.ANDROID_ID('userGreeting')
    MEMBER_BANNER_MEMBER_STATUS_TEXT = LOCATOR.ANDROID_ID('memberStatus')
    MEMBER_BANNER_POINTS_TEXT = LOCATOR.ANDROID_ID('points')
    MEMBER_BANNER_NUMBER_OF_NIGHTS_TEXT = LOCATOR.ANDROID_ID('numberOfNights')
    MEMBER_BANNER_NEXT_MEMBER_LEVEL_TEXT = LOCATOR.ANDROID_ID('nextMemberLevel')

    def __init__(self, driver):
        super().__init__(driver)
        self.ai_locator = AILocatorXPATH()

    def is_in_page(self, timeout=15, times=1):
        self.deal_with_bottom_sheet()
        try:
            assert self._wait_until_displayed(self.FIND_HOTEL_BUTTON, timeout=timeout)
            return True
        except AssertionError as e:
            if times < 3:
                logger.debug(f'Not in Page [{self.page_name}] , trying again')
                return self.is_in_page(timeout=timeout, times=times + 1)
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def go_to_join_marriott_view(self):
        assert self._click(self.JOIN_MARRIOTT_BUTTON, name="click Join Marriott Button")

    def click_find_hotel_button(self):
        assert self._click(self.FIND_HOTEL_BUTTON, name="click Find Hotel Button")

    def go_to_location_view(self):
        assert self._click(self.LOCATION_TEXT, name="click Location text")

    def go_to_date_view(self):
        assert self._click(self.DATE_TEXT, name="go to Date text")

    def go_to_room_and_guest_view(self):
        if not self._wait_until_displayed(self.ROOM_ADB_GUEST_TEXT, timeout=5):
            self._click(self.TOOLTIP_EXPAND_BUTTON)
        assert self._click(self.ROOM_ADB_GUEST_TEXT, name="click Room&Guest text")

    def go_to_special_rate_view(self):
        if not self._wait_until_displayed(self.SPECIAL_RATE_TEXT, timeout=5):
            self._click(self.TOOLTIP_EXPAND_BUTTON)
        assert self._click(self.SPECIAL_RATE_TEXT, name="click Special Rate text")

    def click_use_point_text(self):
        if not self._wait_until_displayed(self.USE_POINT_TEXT, timeout=5):
            self._click(self.TOOLTIP_EXPAND_BUTTON)
        assert self._click(self.USE_POINT_TEXT, name="click use point text")

    def is_notification_nudge_prompt_appear(self):
        try:
            assert self._wait_until_displayed(self.locator.id('notificationTitle'))
            assert self._wait_until_displayed(self.locator.id('notificationSubTitle'))
            assert self._wait_until_displayed(self.locator.id('checkboxText'))
            assert self._wait_until_displayed(self.locator.id('notificationCTA'))
            assert self._wait_until_displayed(self.locator.id('close'))
            page_source = self.driver.page_source
            assert '及时获悉前沿资讯' in page_source
            assert '启动账户更新和行程提醒的通知功能，接收包括客房备妥等相关信息。' in page_source
            assert '获取前沿资讯和优惠。' in page_source
            assert '获得通知' in page_source
            return True
        except AssertionError as e:
            logger.error(f'Notification nudge prompt not appear [{self.page_name}]: {e}')
            return False

    def check_member_info_banner(self, member_type: UserType):
        user_greeting = self._get_text(self.MEMBER_BANNER_USER_GREETING_TEXT)
        assert user_greeting.startswith('您好，')
        assert len(user_greeting) > len('您好，')
        check_data = {
            UserType.member_user: {
                'member_status': '会员',
                'number_of_nights': '/10晚',
                'next_member_level': '升级银卡会员',
            },
            UserType.silver_user: {
                'member_status': '尊贵银卡会员',
                'number_of_nights': '/25晚',
                'next_member_level': '升级金卡会员',
            },
            UserType.gold_user: {
                'member_status': '尊贵金卡会员',
                'number_of_nights': '/50晚',
                'next_member_level': '升级白金会员',
            },
            UserType.platinum_user: {
                'member_status': '尊贵白金卡会员',
                'number_of_nights': '/75晚',
                'next_member_level': '升级钛金会员',
            },
            UserType.titanium_user: {
                'member_status': '尊贵钛金卡会员',
                'number_of_nights': '/100晚',
                'next_member_level': '升级大使会员',
            },
            UserType.ambassador_user: {
                'member_status': '尊贵大使会员',
                'number_of_nights': '晚',
                'next_member_level': None,
            },
        }
        cur_check_data = check_data[member_type]
        assert cur_check_data['member_status'] == self._get_text(self.MEMBER_BANNER_MEMBER_STATUS_TEXT)
        assert cur_check_data['number_of_nights'] in self._get_text(self.MEMBER_BANNER_NUMBER_OF_NIGHTS_TEXT)
        if cur_check_data['next_member_level']:
            assert cur_check_data['next_member_level'] == self._get_text(self.MEMBER_BANNER_NEXT_MEMBER_LEVEL_TEXT)

    def get_member_banner_image(self):
        return self.generate_image(locator=self.MEMBER_BANNER_VIEW)

    def get_home_hero_image(self):
        return self.generate_image(locator=self.HOME_HERO_IMAGE)

    def is_notification_fullscreen_prompt_displayed(self):
        try:
            assert self._wait_until_displayed(self.locator.text('跳过'))
            assert self._wait_until_displayed(self.locator.text('及时获悉前沿资讯'))
            assert self._wait_until_displayed(
                self.locator.text('启动账户更新和行程提醒的通知功能，接收包括客房备妥等相关信息。'))
            assert self._wait_until_displayed(self.locator.text('开启通知'))
            return True
        except AssertionError as e:
            logger.error(f'Notification prompt display not appear [{self.page_name}]: {e}')
            return False

    def is_explore_more_banner_displayed(self):
        """探索更多精彩"""
        try:
            assert self._wait_until_displayed(self.locator.text('探索更多精彩'))

            return True
        except AssertionError as e:
            logger.error(f'Explore more banner display not appear [{self.page_name}]: {e}')
            return False

    def click_explore_more_banner_card_1(self):
        assert self._wait_until_displayed(self.locator.text('下次想去哪儿'))
        assert self._click(self.locator.text('探索近期热门目的地'))

    def click_explore_more_banner_card_2(self):
        assert self._wait_until_displayed(self.locator.text('现在出发'))
        assert self._click(self.locator.text('今天的专属旅途灵感'))

    def click_explore_more_banner_card_3(self):
        assert self._wait_until_displayed(self.locator.text('满足各种旅行需求'))
        assert self._click(self.locator.text('30+酒店品牌供您选择'))
