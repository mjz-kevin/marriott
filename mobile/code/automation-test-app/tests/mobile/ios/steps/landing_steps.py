from pytest_bdd import given
from .base_steps import BaseSteps
from ..pages.landing_page import LandingPage


@given("first time launch app and login as guest")
def first_time_launch_and_login_as_guest(driver):
    landing_page = LandingPage(driver)
    landing_page.from_grand_new_install_to_guest_home_page()


class LandingSteps(BaseSteps):
    def __init__(self):
        super().__init__()
