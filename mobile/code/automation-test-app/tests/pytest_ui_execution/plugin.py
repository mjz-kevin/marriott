import pytest
from tests.utils.logger import logger
from pytest import Parser, PytestPluginManager, Config, Session
from .option import Option
from .plugin_listen import PluginListen


def pytest_addoption(parser: Parser, pluginmanager: PytestPluginManager):
    """
    register custom params
    """
    logger.info('>>> pytest_addoption ')
    Option().register(parser)

def pytest_cmdline_main(config: Config):
    logger.info('>>> pytest_cmdline_main')
    logger.info(config.option)


def pytest_configure(config: Config):
    logger.info('register plugin')
    listen = PluginListen(config)
    config.pluginmanager.register(listen)
