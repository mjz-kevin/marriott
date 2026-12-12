import time
from appium.webdriver.common.appiumby import AppiumBy
from tests.utils.logger import logger
from ._base_pages import BasePages
from tests.mobile.common.locator import LOCATOR


class PropertyFilterPage(BasePages):
    TITLE = LOCATOR.ANDROID_ID('pageTitle')
    BACK_BUTTON = LOCATOR(value='关闭')
    CLEAR_ALL_BUTTON = LOCATOR.ANDROID_ID('dropDownText')
    BRAND_EXPAND_BUTTON = LOCATOR.ANDROID_TEXT('品牌')

    def __init__(self, driver):
        super().__init__(driver)

    def is_in_page(self) -> bool:
        try:
            assert self._wait_until_displayed(self.TITLE)
            assert self._get_text(self.TITLE) == '筛选'
            assert self._wait_until_displayed(self.BACK_BUTTON)
            assert self._wait_until_displayed(self.CLEAR_ALL_BUTTON)
            return True
        except AssertionError as e:
            logger.error(f'Not in Page [{self.page_name}]: {e}')
            return False

    def expand_brand(self):
        self.swipe.swipe_to_element(self.BRAND_EXPAND_BUTTON)
        self._click(self.BRAND_EXPAND_BUTTON, name='click brand expand button')

    def get_brand_locator(self, brand):
        brands = [
            # 奢华
            '艾迪逊酒店', 'JW万豪酒店', '瑞吉酒店及度假村',
            '豪华精选酒店及度假村', '丽思卡尔顿酒店', 'W酒店',

            # 高端
            '傲途格精选酒店', '德尔塔酒店', 'Design Hotels™ 成员',
            '盖洛德酒店', '艾美酒店及度假村', '万豪酒店',
            '万豪度假会', 'MGM Collection with Marriott Bonvoy', '万丽酒店',
            '喜来登酒店', '臻品之选酒店', '威斯汀酒店及度假村',
            'Outdoor Collection by Marriott Bonvoy',

            # 精选
            'AC酒店', '雅乐轩酒店', '万怡酒店',
            '万枫酒店', '福朋喜来登酒店', 'MOXY酒店',
            '普罗提亚酒店', 'SpringHill Suites 酒店', 'citizenM',

            # 中端
            '万豪 City Express', 'Four Points Flex by Sheraton', 'Series by Marriott',

            # 长住
            '万豪旅享家公寓', '源宿酒店', '万豪行政公寓',
            'Residence Inn酒店', 'StudioRes', 'TownePlace Suites',
        ]
        assert brand in brands, 'Invalid brand name'
        return self.locator(AppiumBy.XPATH, f'//android.view.View[ends-with(@content-desc,"{brand}")]')

    def select_brand(self, brand):
        """
        pre-condition:expand_brand
        :param brand:
        :return:
        """
        brand_locator = self.get_brand_locator(brand)
        self.swipe.swipe_to_element(brand_locator)
        if self._get_attribute(brand_locator, attribute='content-desc') == f'未选中, {brand}':
            self._click(brand_locator, name=f'click brand {brand}')
            time.sleep(1)
        _text = self._get_attribute(brand_locator, attribute='content-desc')
        assert _text == f'已选中, {brand}', f'Brand text is : {_text}'

    def unselect_brand(self, brand):
        """
        pre-condition:expand_brand
        :param brand:
        :return:
        """
        brand_locator = self.get_brand_locator(brand)
        self.swipe.swipe_to_element(brand_locator)
        if self._get_attribute(brand_locator, attribute='content-desc') == f'已选中, {brand}':
            self._click(brand_locator, name=f'click brand {brand}')
            time.sleep(1)
        _text = self._get_attribute(brand_locator, attribute='content-desc')
        assert _text == f'未选中, {brand}', f'Brand text is : {_text}'

    def done(self):
        cta_locator = LOCATOR(
            AppiumBy.XPATH,
            "//android.widget.TextView[@text='未找到结果' or (starts-with(@text, '显示') and contains(@text, '个结果'))]"
            "/following-sibling::android.widget.Button"
        )
        self._click(cta_locator, name='click CTA button')
