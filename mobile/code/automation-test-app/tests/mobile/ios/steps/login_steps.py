from pytest_bdd import given
from .base_steps import BaseSteps
from ..pages.login_page import LoginPage


@given("first time launch app and login as guest")
def first_time_launch_and_login_as_guest(driver):
    login_page = LoginPage(driver)
    login_page.from_grand_new_install_to_guest_home_page()


class LoginSteps(BaseSteps):
    def __init__(self, driver):
        super().__init__(driver)
