from typing import Any
from pytest import Config
from tests.pytest_ui_execution.option.schema import OptionModel


class ProxyBase:
    """

    """

    def __init__(self, config: Config):
        self.config = config
        self.option = OptionModel(**config.option.__dict__)  # type:OptionModel
        self.context = {}
