from pathlib import Path
from tests.mobile.android.steps import *
from pytest_bdd import scenarios

feature_dir = Path(__file__).parent.parent / "features"
print(feature_dir)

for domain in feature_dir.glob('*'):
    domain_dir = feature_dir / domain

    for _path in domain_dir.glob("*.feature"):
        logger.info(_path)
        scenarios(_path.as_posix())
