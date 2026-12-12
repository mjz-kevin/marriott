from typing import Literal, Tuple, Union

from appium.webdriver.common.appiumby import AppiumBy


class _Locator:
    def __init__(self, by=AppiumBy.ACCESSIBILITY_ID, value=None):
        self.by = by
        assert value is not None, 'value cannot be None'
        self.value = value

    def join(self, value):
        assert self.by == AppiumBy.XPATH, 'The function only support XPATH'
        return _Locator(self.by, self.value + value)

    @property
    def parent(self):
        assert self.by == AppiumBy.XPATH, 'The function only support XPATH'
        return _Locator(self.by, self.value + '/..')

    def index(self, idx=1):
        assert self.by == AppiumBy.XPATH, 'The function only support XPATH'
        return _Locator(self.by, f'({self.value})[{idx}]')

    def to_tuple(self) -> Tuple[str, str]:
        return self.by, self.value

    def __iter__(self):
        yield self.by
        yield self.value

    def __getitem__(self, index):
        return (self.by, self.value)[index]

    def __len__(self):
        return 2

    def __repr__(self):
        return f"LOCATOR({self.by!r}, {self.value!r})"

    @classmethod
    def XPATH(cls, value):
        return cls(AppiumBy.XPATH, value)

    @classmethod
    def CLASS(cls, value):
        return cls(AppiumBy.CLASS_NAME, value)

    @classmethod
    def ANDROID_ID(cls, value):
        return cls(AppiumBy.XPATH, f'//*[@resource-id="{value}"]')

    @classmethod
    def ANDROID_TEXT(cls, value):
        return cls(AppiumBy.XPATH, f'//android.widget.TextView[@text="{value}"]')


class Locator:

    def __init__(self, platform: Literal["android", "ios"]):
        self.platform = platform

    def __call__(self, by, value):
        return _Locator(by, value)

    def acc_id(self, content) -> _Locator:
        return _Locator(value=content)

    def id(self, content) -> Tuple[str, str]:
        if self.platform == "android":
            return AppiumBy.XPATH, f'//*[@resource-id="{content}"]'
        return AppiumBy.XPATH, ''

    def text(self, content) -> Tuple[str, str]:
        if self.platform == "android":
            return AppiumBy.XPATH, f'//android.widget.TextView[@text="{content}"]'
        return (
            AppiumBy.IOS_PREDICATE,
            f'label == "{content}" OR name == "{content}"',
        )

    def xpath(self, value):
        return _Locator(AppiumBy.XPATH, value)


LOCATOR = _Locator


def as_tuple(locator: Union[Tuple[str, str], LOCATOR]) -> Tuple[str, str]:
    if isinstance(locator, tuple):
        return locator
    if isinstance(locator, LOCATOR):
        return locator.to_tuple()
    raise TypeError(f"locator must be tuple, not {type(locator)}")
