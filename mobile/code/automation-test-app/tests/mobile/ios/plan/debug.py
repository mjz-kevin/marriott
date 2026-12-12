from pathlib import Path
from tests.mobile.ios.steps import *
from pytest_bdd import scenarios

feature_dir = Path(__file__).parent.parent / "features"
for feature_file in feature_dir.glob("*.feature"):
    scenarios(str(feature_file))
