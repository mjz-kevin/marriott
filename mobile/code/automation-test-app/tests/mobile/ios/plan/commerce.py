from pathlib import Path
from tests.mobile.ios.steps import *
from pytest_bdd import scenarios

feature_dir = Path(__file__).parent.parent / "features" / "commerce"
for feature_file in sorted(feature_dir.glob("CNAPP-*.feature")):
    scenarios(feature_file.as_posix())
