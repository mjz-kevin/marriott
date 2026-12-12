# tests/conftest.py
import pytest
import os
import shutil
import subprocess
from pathlib import Path
from dotenv import load_dotenv
from tests.utils.logger import logger
from pytest import Parser, PytestPluginManager
from .pytest_ui_execution.option import Option

pytest_plugins = ("tests.pytest_ui_execution.plugin",)


@pytest.fixture(autouse=True, scope="session")
def session_config_overall(request):
    logger.info("Begin overall session setup!")
    logger.info(
        "Running pytest_load_initial_conftests to load environment variables..."
    )
    yield
    allure_results_dir = Path("allure-results")
    logger.info("Begin overall session teardown!")
    # Session teardown: 生成 Allure HTML 报告
    logger.info("Generating Allure HTML report...")
    allure_html_report_dir = Path("allure_report")
    if not any(allure_results_dir.iterdir()):
        logger.warning("No Allure results found. Skipping report generation.")
    else:
        try:
            # 创建输出目录
            allure_html_report_dir.mkdir(parents=True, exist_ok=True)
            # 调用 allure generate 命令
            subprocess.run(
                [
                    "allure",
                    "generate",
                    str(allure_results_dir),  # 输入目录
                    "-o",
                    str(allure_html_report_dir),  # 输出目录
                    "--clean"  # overwrite
                ],
                check=True,
            )
            logger.info(f"Allure HTML report generated at: {allure_html_report_dir}")
        except (subprocess.CalledProcessError, FileNotFoundError) as e:
            logger.error(f"Failed to generate Allure report: {e}")

