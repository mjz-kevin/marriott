from pathlib import Path
from tests.mobile.android.steps import *
from pytest_bdd import scenarios

feature_dir = Path(__file__).parent.parent / "features"
print(feature_dir)
register_domain = [
    "commerce",
    "content",
]


for domain in register_domain:
    domain_dir = feature_dir / domain

    for _path in domain_dir.glob("*.feature"):
        logger.info(_path)
        scenarios(_path.as_posix())


