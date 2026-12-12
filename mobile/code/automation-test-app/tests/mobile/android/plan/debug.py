from pathlib import Path
from tests.mobile.android.steps import *
from pytest_bdd import scenarios

feature_dir = Path(__file__).parent.parent / "features"

# scenarios(feature_dir.joinpath("commerce", "CNAPP-322.feature").as_posix())
# scenarios(feature_dir.joinpath("98_demo", "CNAPP-003.feature").as_posix())
# scenarios(feature_dir.joinpath("content", "CNAPP-2300.feature").as_posix())
scenarios(feature_dir.joinpath("loyalty", "CNAPP-314.feature").as_posix())
