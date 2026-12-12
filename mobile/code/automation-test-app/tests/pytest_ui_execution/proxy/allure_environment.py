import os
from typing import Dict, Union
from tests.utils.logger import logger
from pytest import Config
from ._proxy_base import ProxyBase


class AllureEnvironment:
    """
    this class only for make environment.properties of allure report
    """

    @property
    def allure_env_properties(self) -> Dict:  # noqa: F821
        key = '_properties'
        try:
            return getattr(self, key)
        except AttributeError:
            default = {}
            setattr(self, key, default)
            return default

    def _allure_env_add_app_name(self: Union["ProxyBase", "AllureEnvironment"]):
        self.allure_env_properties['AppName'] = self.option.app_name

    def _allure_env_add_app_env(self: Union["ProxyBase", "AllureEnvironment"]):
        self.allure_env_properties['Environment'] = self.option.app_env

    def _allure_env_add_app_platform(self: Union["ProxyBase", "AllureEnvironment"]):
        self.allure_env_properties['PLATFORM'] = self.option.app_platform

    def _allure_env_add_from_env(self: Union["ProxyBase", "AllureEnvironment"]):
        self.allure_env_properties['AppPackage'] = os.getenv("APP_PACKAGE")
        self.allure_env_properties['Device'] = os.getenv("DEVICE_ID")

    def _allure_env_assemble_properties(self):
        self._allure_env_add_app_name()
        self._allure_env_add_app_env()
        self._allure_env_add_app_platform()
        self._allure_env_add_from_env()

    def allure_env_generate(self: Union["ProxyBase", "AllureEnvironment"]):
        if not self.option.allure_report_dir:
            return
        logger.info('fill in allure report ENVIRONMENT module')
        self._allure_env_assemble_properties()
        environment_path = os.path.join(self.option.allure_report_dir, 'environment.properties')
        with open(environment_path, 'w') as fp:
            for k, v in self.allure_env_properties.items():
                fp.write(f'{k} = {v}\n')
