import json
import re
from pathlib import Path

# ------------------------------------------------------------------
# 1) LOAD AND PARSE THE JSON FILE
# ------------------------------------------------------------------
json_path = Path("appsColorsFile.json")
with open(json_path, "r", encoding="utf-8") as f:
    json_data = json.load(f)

brands_json = json_data.get("brands", {})

# ------------------------------------------------------------------
# 2) LOAD (AS TEXT) AND PARSE THE KOTLIN COMPOSE FILE
# ------------------------------------------------------------------
kotlin_path = Path("../../bonvoy-components/src/main/java/com/marriott/mrt/bonvoy_components/theme/brand/BrandColors.kt")
compose_lines = []
with open(kotlin_path, "r", encoding="utf-8") as f:
    compose_lines = f.readlines()

# ------------------------------------------------------------------
# 3) EXTRACT BRAND TOKEN DEFINITIONS FROM KOTLIN
#    e.g. private val de_10 = Color(0xFF11159C)
#
#    We'll store them in a dict:
#    {
#       "de_10": "#11159C",
#       "de_20": "#141C4C",
#       "de_30": "#B1D9E0",
#       ...
#    }
# ------------------------------------------------------------------
TOKEN_DEF_PATTERN = re.compile(
    r"^\s*private\s+val\s+([a-zA-Z]{2}_\d+)\s*=\s*Color\(0xFF([0-9A-Fa-f]{6})\)\s*$"
)
# Explanation:
#   ^\s*               -> start of line, optional whitespace
#   private\s+val\s+   -> match "private val "
#   ([a-zA-Z]{2}_\d+)  -> capture group for token name, e.g. "de_10"
#   \s*=\s*            -> match the equals with optional spaces
#   Color\(0xFF([0-9A-Fa-f]{6})\)\s*$ -> capture the 6-hex-digits after 0xFF

compose_token_map = {}  # e.g. "de_10" -> "#11159C"
for line in compose_lines:
    m = TOKEN_DEF_PATTERN.match(line.strip())
    if not m:
        continue
    token_name = m.group(1)  # "de_10"
    hex_digits = m.group(2)  # "11159C"
    # store as #RRGGBB in uppercase
    color_hex = f"#{hex_digits.upper()}"
    compose_token_map[token_name] = color_hex


def normalize_hex(hex_str: str) -> str:
    """
    Convert #AARRGGBB or #RRGGBB to 6-digit #RRGGBB form (uppercase).
    If it's 8 digits, we ignore alpha.
    """
    h = hex_str.strip().lstrip('#').upper()
    if len(h) == 8:
        h = h[2:]  # drop alpha
    return f"#{h}"

# ------------------------------------------------------------------
# 4) FIRST PASS: VALIDATE THE JSON BRAND TOKENS MATCH THE COMPOSE TOKENS
#
#    For each brand in JSON (like "de", "rs", etc.), for each role's colorModes,
#    we check if "de-30" => "#b1d9e0" matches "private val de_30 = Color(0xFFB1D9E0)" in Compose
# ------------------------------------------------------------------
errors_found = False

def dash_to_underscore(token_name: str) -> str:
    return token_name.replace("-", "_")

for brand_code, brand_obj in brands_json.items():
    roles = brand_obj.get("roles", [])
    i = 0
    while i < len(roles):
        role_name = roles[i]
        if i + 1 < len(roles) and isinstance(roles[i+1], dict):
            color_block = roles[i+1]
            i += 2
        else:
            i += 1
            continue

        color_modes = color_block.get("colorModes", [])
        cm_index = 0
        while cm_index < len(color_modes):
            mode_name = color_modes[cm_index]
            if (cm_index + 1 < len(color_modes)
                    and isinstance(color_modes[cm_index + 1], dict)):
                mode_dict = color_modes[cm_index + 1]
                cm_index += 2
            else:
                cm_index += 1
                continue

            token_name = mode_dict.get("tokenName")
            color_def = mode_dict.get("colorDef")
            if not token_name or not color_def:
                continue

            # e.g. brand_code="de", token_name="de-30"
            if not token_name.startswith(f"{brand_code}-"):
                print(f"[ERROR] Brand mismatch: brand '{brand_code}' has token '{token_name}' which doesn't start with '{brand_code}-'.")
                errors_found = True
                continue

            # Compare the color in JSON vs what's in the Compose tokens
            compose_token_key = dash_to_underscore(token_name)  # "de-30" -> "de_30"
            json_normalized = normalize_hex(color_def)          # "#b1d9e0" -> "#B1D9E0"

            if compose_token_key not in compose_token_map:
                # The Compose file does not define that token (allowed if not all tokens are present)
                # For strictness, you could treat it as an error, or just skip
                # print(f"[WARNING] Compose file does not define token '{compose_token_key}'.")
                continue

            compose_color_val = compose_token_map[compose_token_key]
            if compose_color_val != json_normalized:
                print(
                    f"[ERROR] Color mismatch for token '{token_name}' "
                    f"(brand '{brand_code}', mode '{mode_name}', role '{role_name}'):\n"
                    f"       JSON says '{color_def}' -> normalized {json_normalized}\n"
                    f"       Compose file has '{compose_color_val}'\n"
                )
                errors_found = True

# ------------------------------------------------------------------
# 5) SECOND PASS (OPTIONAL): VALIDATE brand_{xx}_{someRole}_{light|dark} => references the correct token
#
#    In XML, you were looking for <color name="brand_de_primary_button_light">@color/de_20</color>.
#    Now, in Compose, we have lines like:
#       val brand_de_primary_button_light = de_20
#    We'll parse them out with a regex, then see if that lines up with the JSON brand role & mode definitions.
# ------------------------------------------------------------------

# This pattern matches lines like:
#   val brand_de_primary_button_light = de_20
BRAND_REF_PATTERN = re.compile(
    r"^\s*val\s+(brand_([a-zA-Z]{2})_([a-z0-9_]+)_(light|dark))\s*=\s*([a-zA-Z]{2}_\d+)\s*$"
)
# capturing groups:
#   1: the entire LHS identifier, e.g. "brand_de_primary_button_light"
#   2: brand code, e.g. "de"
#   3: role label, e.g. "primary_button"
#   4: mode ("light" or "dark")
#   5: the token reference on RHS, e.g. "de_20"
ROLE_MAP = {
    "primary_button": "brandActionBackground",
    "icon": "brandIcon",
    "text_link": "brandTextLink",
    "background": "brandBackground",
    "action_reverse": "brandActionReverse",
}

def find_token_for_brand_role_mode(brand_code: str, role_name: str, mode: str) -> str:
    """
    brand_code: e.g. "de"
    role_name:  e.g. "brandActionBackground"
    mode:       "light" or "dark"
    Returns the token name, e.g. "de-20" or None if not found.
    """
    brand_data = brands_json.get(brand_code, {})
    roles_array = brand_data.get("roles", [])

    for i in range(0, len(roles_array), 2):
        rname = roles_array[i]
        if i+1 >= len(roles_array):
            break
        cblock = roles_array[i+1]
        if rname == role_name and isinstance(cblock, dict):
            cmodes = cblock.get("colorModes", [])
            json_mode_name = mode + "Mode"  # "lightMode" or "darkMode"
            for j in range(0, len(cmodes), 2):
                if j+1 >= len(cmodes):
                    break
                mname = cmodes[j]
                mdict = cmodes[j+1]
                if mname == json_mode_name:
                    return mdict.get("tokenName")
    return None

for line in compose_lines:
    m = BRAND_REF_PATTERN.match(line.strip())
    if not m:
        continue
    full_name = m.group(1)          # "brand_de_primary_button_light"
    brand_in_compose = m.group(2)   # "de"
    role_label = m.group(3)         # "primary_button"
    mode_label = m.group(4)         # "light" or "dark"
    referenced_token = m.group(5)   # e.g. "de_20"

    # Is role_label in ROLE_MAP?
    if role_label not in ROLE_MAP:
        # Possibly skip if not strictly defined, or treat as an error
        # print(f"[ERROR] Unexpected role label '{role_label}' in '{full_name}'. Add to ROLE_MAP if needed.")
        # errors_found = True
        continue

    json_role_name = ROLE_MAP[role_label]
    expected_token_name = find_token_for_brand_role_mode(
        brand_in_compose, json_role_name, mode_label
    )
    if not expected_token_name:
        # The JSON might not define it; up to you if that’s an error
        # print(f"[ERROR] No token found in JSON for brand='{brand_in_compose}', "
        #       f"role='{json_role_name}', mode='{mode_label}' "
        #       f"but Compose has '{full_name} = {referenced_token}'")
        # errors_found = True
        continue

    # Convert "de-20" -> "de_20"
    expected_compose_token = dash_to_underscore(expected_token_name)
    # Compare
    if referenced_token != expected_compose_token:
        print(
            f"[ERROR] Brand reference mismatch in Compose for '{full_name}':\n"
            f"       This references token '{referenced_token}', but JSON says for "
            f"       brand='{brand_in_compose}', role='{json_role_name}', mode='{mode_label}' => '{expected_token_name}' => '{expected_compose_token}'.\n"
        )
        errors_found = True


# Final result
if not errors_found:
    print("Validation completed successfully! No color mismatches found.")
else:
    raise SystemExit("Validation failed due to errors above.")
