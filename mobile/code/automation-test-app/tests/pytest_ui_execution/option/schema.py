from pydantic import BaseModel, root_validator, model_validator, Field
from typing import Union


class OptionModel(BaseModel):
    app_name: str
    app_env: str
    app_platform: str
    trigger: str
    push_result_notification: Union[bool, str] = False
    include_domains: str = ""
    include_features: str = ""
    allure_report_dir: str
    loglevel: str

    @property
    def is_jenkins(self):
        return self.trigger.lower() == 'jenkins'

    @property
    def should_push_result_notification(self) -> bool:
        value = self.push_result_notification
        if isinstance(value, bool):
            return value
        return str(value).strip().lower() in {"1", "true", "yes", "y", "on"}

    @model_validator(mode='before')
    def str_strip(cls, values):
        for key, value in values.items():
            if isinstance(value, str):
                values[key] = value.strip()
        return values
