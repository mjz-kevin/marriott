import time
from ._base_pages import BasePages
from ...common.locator import LOCATOR


class NavPage(BasePages):

    def _get_locator(self, nav_name):
        return LOCATOR.XPATH(
            f'//android.view.ViewGroup[ends-with(@resource-id,"marriott_bottom_navigation_view")]'
            f'//android.widget.TextView[@text="{nav_name}"]/..'
        )

    def _to_do(self, nav_name, times=0):
        if times > 10:
            raise Exception('Can not Nav to Target Page')
        self.deal_with_bottom_sheet(timeout=1)
        nav_locator = self._get_locator(nav_name)
        if not self._wait_until_displayed(nav_locator, timeout=3):
            self.action.back()
        else:
            self._click(nav_locator, timeout=3, name=f'Nav to {nav_name} Page')
            return
        time.sleep(1)
        self._to_do(nav_name, times=times + 1)

    def to_home(self):
        self._to_do('首页')

    def to_discover(self):
        self._to_do('探索')

    def to_trips(self):
        self._to_do('行程')

    def to_account(self):
        self._to_do('账户')

    def get_home_image(self):
        return self.generate_image(locator=self._get_locator('首页'))

    def get_discover_image(self):
        return self.generate_image(locator=self._get_locator('探索'))

    def get_trips_image(self):
        return self.generate_image(locator=self._get_locator('行程'))

    def get_account_image(self):
        return self.generate_image(locator=self._get_locator('账户'))
