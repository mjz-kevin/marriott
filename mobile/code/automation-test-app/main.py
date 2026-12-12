import os

import pytest

if __name__ == "__main__":
    os.environ['PYTHONIOENCODING'] = 'utf-8'
    pytest.main([
        'tests/mobile/android/plan/poc.py',
        '--trigger=debug',
        '--app-env=lle',
    ])
