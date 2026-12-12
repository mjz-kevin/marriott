from pathlib import Path
from typing import Dict
from pytest import Parser
import yaml


class Option:
    __slots__ = [
        'app_name',
        'app_env',
        'app_platform',
    ]

    def __getattr__(self, item: str):
        return item.replace('_', '-')

    def register(self, parser: Parser):
        yaml_path = Path(__file__).parent.joinpath('option.yaml').absolute()
        with open(yaml_path, 'r') as f:
            data = yaml.safe_load(f)
        for name_or_flags, kwargs in data.items():  # type: str, Dict
            kwargs['action'] = kwargs.get('action', 'store')
            _help = kwargs['help']
            default = kwargs.get('default', None)
            required = kwargs.get('required', None)
            # update help:
            if required:
                help_msg = ['required \n', _help]
            else:
                help_msg = [_help, f'default: {default}']
            kwargs['help'] = ''.join(help_msg)
            name_or_flags = name_or_flags.replace('_', '-')
            name_or_flags = f'--{name_or_flags}'
            parser.addoption(name_or_flags, **kwargs)
