from pydantic import BaseModel
from pathlib import Path


class PathSettings(BaseModel):
    project: Path = Path(__file__).parent.parent
    log: Path = project.joinpath('log')
    allure_result: Path = project.joinpath('allure-result')


class Settings(BaseModel):
    path: PathSettings = PathSettings()
    appium_server: str = "http://localhost:4723"


SETTINGS = Settings()

__all__ = ['SETTINGS']

