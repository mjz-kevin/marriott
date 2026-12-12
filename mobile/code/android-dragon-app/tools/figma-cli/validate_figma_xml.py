import json
import re
import xml.etree.ElementTree as ET
from pathlib import Path

# ------------------------------------------------------------------
# 1) LOAD AND PARSE THE JSON FILE
# ------------------------------------------------------------------
json_path = Path("appsColorsFile.json")
with open(json_path, "r", encoding="utf-8") as f:
    json_data = json.load(f)

# Expecting a structure like json_data["brands"] = { "de": { "roles": [...] }, ... }
brands_json = json_data.get("brands", {})


# ------------------------------------------------------------------
# 2) LOAD AND PARSE THE XML FILE
# ------------------------------------------------------------------
xml_path = Path("../../app/src/main/res/values/colors_3.xml")
tree = ET.parse(xml_path)
root = tree.getroot()  # <resources> ... </resources>


# ------------------------------------------------------------------
# 3) EXTRACT BRAND COLOR TOKENS FROM THE XML
#    We'll store them in a dictionary like:
#    {
#       "de_10": "#FF11159C",
#       "de_20": "#FF141C4C",
#       "de_30": "#FFB1D9E0",
#       ...
#       "ar_10": "#FF656B71",
#       ...
#    }
#
#    Where the key matches the naming pattern 2-letter + underscore + digits.
# ------------------------------------------------------------------

COLOR_NAME_PATTERN = re.compile(r"^[a-zA-Z]{2}_\d+$")  # e.g. "de_30", "cy_20"

xml_color_map = {}
for color_elem in root.findall("color"):
    name_attr = color_elem.get("name")
    text_val = (color_elem.text or "").strip()
    if not name_attr or not text_val:
        continue

    if COLOR_NAME_PATTERN.match(name_attr):
        # e.g. name="de_30", text="#FFB1D9E0"
        xml_color_map[name_attr] = text_val


def normalize_hex(hex_str: str) -> str:
    """
    Convert #AARRGGBB or #RRGGBB to the final 6-digit #RRGGBB form (uppercase).
    If it's 8 digits, we ignore the alpha.
    If it's only 6 digits, we use them as-is.
    Example:
        "#FFB1D9E0" -> "#B1D9E0"
        "#b1d9e0"   -> "#B1D9E0"
        "#51748B"   -> "#51748B" (unchanged except uppercase)
        "#FFFFFFFF" -> "#FFFFFF" (alpha dropped)
    """
    h = hex_str.strip().lstrip('#').upper()
    if len(h) == 8:
        h = h[2:]  # remove alpha
    # Now h should be exactly 6 hex digits
    return f"#{h}"


# Convert each color in xml_color_map to 6-digit form ignoring alpha
xml_color_map_normalized = {
    name: normalize_hex(val)
    for name, val in xml_color_map.items()
}


def dash_to_underscore(token_name: str) -> str:
    """Convert 'de-30' -> 'de_30'."""
    return token_name.replace("-", "_")


errors_found = False

# ------------------------------------------------------------------
# 4) FIRST PASS: VALIDATE THE JSON BRAND TOKENS MATCH THE XML
#    For each brand in the JSON (like "de", "rs", "cy", "fi", etc.),
#    we look at each role's colorModes array:
#
#    "brandActionBackground",
#    {
#       "colorModes": [
#          "darkMode",
#          { "tokenName": "de-30", "colorDef": "#b1d9e0" },
#          "lightMode",
#          { "colorDef": "#141c4c", "tokenName": "de-20" }
#       ]
#    },
#    "brandActionReverse", ...
# ------------------------------------------------------------------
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
            if (cm_index + 1 < len(color_modes) and
                isinstance(color_modes[cm_index + 1], dict)):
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

            # Compare the color in JSON vs what's in the XML (if present)
            xml_token_name = dash_to_underscore(token_name)  # "de-30" -> "de_30"
            json_normalized = normalize_hex(color_def)

            if xml_token_name not in xml_color_map_normalized:
                # The XML does not define that token, which is allowed
                # ("The XML does not have to contain everything in JSON").
                continue

            xml_color_val = xml_color_map_normalized[xml_token_name]
            if xml_color_val != json_normalized:
                print(
                    f"[ERROR] Color mismatch for token '{token_name}' "
                    f"(brand '{brand_code}', mode '{mode_name}', role '{role_name}'):\n"
                    f"       JSON says '{color_def}' -> normalized {json_normalized}\n"
                    f"       XML has '{xml_color_val}' "
                    f"(original: {xml_color_map[xml_token_name]})\n"
                )
                errors_found = True

# ------------------------------------------------------------------
# 5) SECOND PASS: VALIDATE THAT <color name="brand_XX_YYYY_light|dark">
#    references the correct tokenName from JSON for that brand + role + mode.
#    This ensures e.g. "brand_de_background_light" => "@color/de_20"
#    matches the "de-20" entry in the JSON for role "brandBackground" + "lightMode".
# ------------------------------------------------------------------

# Regex to catch color names like "brand_de_primary_button_light"
# Group 1: brand code, e.g. "de"
# Group 2: role label, e.g. "primary_button"
# Group 3: mode, e.g. "light" or "dark"
BRAND_COLOR_REF_PATTERN = re.compile(r"^brand_([a-zA-Z]{2})_([a-z0-9_]+)_(light|dark)$")

# A mapping from the middle piece in the XML to the actual JSON role name.
# E.g. "primary_button" -> "brandActionBackground", etc.
# Modify to match your naming. The keys must match what's in the XML after the brand code:
#   e.g. brand_de_primary_button_light => group(2)="primary_button"
# The values must match what's in the JSON roles array: "brandActionBackground", "brandIcon", etc.
ROLE_MAP = {
    "primary_button": "brandActionBackground",
    "icon": "brandIcon",
    "text_link": "brandTextLink",
    "background": "brandBackground",
    "action_reverse": "brandActionReverse",
}

# Helper function: find the 'tokenName' for a brand's given role + mode in the JSON
def find_token_for_brand_role_mode(brand_code: str, role_name: str, mode: str) -> str:
    """
    brand_code: e.g. "de"
    role_name: e.g. "brandBackground"
    mode: "light" or "dark"
    Returns the token name, e.g. "de-20" or None if not found.
    """
    brand_data = brands_json.get(brand_code, {})
    roles_array = brand_data.get("roles", [])

    # We search for the index in roles_array where roles_array[i] == role_name
    # and roles_array[i+1] is a dict with "colorModes".
    # Then find the matching "lightMode"/"darkMode".
    # roles_array is structured like [ "brandActionBackground", { "colorModes": [...] },
    #                                 "brandActionReverse",    { "colorModes": [...] }, ... ]

    for i in range(0, len(roles_array), 2):
        rname = roles_array[i]
        # roles[i+1] might not exist if out of bounds, so check carefully
        if i+1 >= len(roles_array):
            break
        cblock = roles_array[i+1]
        if rname == role_name and isinstance(cblock, dict):
            cmodes = cblock.get("colorModes", [])
            # e.g. ["darkMode", {"tokenName":"de-30"}, "lightMode", {"tokenName":"de-20"}]
            # parse in pairs
            json_mode_name = mode + "Mode"  # "lightMode" or "darkMode"
            for j in range(0, len(cmodes), 2):
                if j+1 >= len(cmodes):
                    break
                mode_name = cmodes[j]
                mode_dict = cmodes[j+1]
                if mode_name == json_mode_name:
                    return mode_dict.get("tokenName")
    return None  # not found

# Now let's scan for color names in the XML that match brand_xx_something_light/dark
for color_elem in root.findall("color"):
    color_name = color_elem.get("name") or ""
    text_val = (color_elem.text or "").strip()

    match = BRAND_COLOR_REF_PATTERN.match(color_name)
    if not match:
        continue  # skip anything that doesn't match brand_{xx}_{someRole}_{light|dark}

    brand_in_xml = match.group(1)    # e.g. "de"
    role_label   = match.group(2)    # e.g. "primary_button"
    mode_label   = match.group(3)    # e.g. "light" or "dark"

    # If the text is not an @color reference, skip or handle differently
    if not text_val.startswith("@color/"):
        print(f"[ERROR] Invalid color reference '{role_label}' in <color name=\"{color_name}\">. ")
        continue

    referenced_color_name = text_val[len("@color/"):]  # e.g. "de_20"

    # We need to see how role_label maps to the JSON role name.
    # e.g. "primary_button" -> "brandActionBackground"
    if role_label not in ROLE_MAP:
        print(f"[ERROR] Unexpected role label '{role_label}' in <color name=\"{color_name}\">. "
              f"Add it to ROLE_MAP if needed.")
        errors_found = True
        continue

    json_role_name = ROLE_MAP[role_label]  # e.g. "brandActionBackground"

    # Now let's see which tokenName the JSON says for that brand, that role, that mode (light/dark).
    expected_token_name = find_token_for_brand_role_mode(brand_in_xml, json_role_name, mode_label)
    if not expected_token_name:
        # If the JSON doesn't define it, we can call that an error or skip\
        # Currently the figma does not define brands sn, rn, and hv. For the time being, this has been commented out
        # print(f"[ERROR] No token found in JSON for brand='{brand_in_xml}', role='{json_role_name}', mode='{mode_label}', "
        #       f"but XML has <color name=\"{color_name}\">@color/{referenced_color_name}</color>")
        # errors_found = True
        continue

    # Convert e.g. "de-20" -> "de_20"
    expected_xml_token_name = dash_to_underscore(expected_token_name)
    # Compare it to the actual color reference we found in the XML
    if expected_xml_token_name != referenced_color_name:
        print(f"[ERROR] Brand reference mismatch in XML <color name=\"{color_name}\">:\n"
              f"       This is referencing '@color/{referenced_color_name}', but the JSON says\n"
              f"       for brand='{brand_in_xml}', role='{json_role_name}', mode='{mode_label}' => token='{expected_token_name}' => '{expected_xml_token_name}'.\n")
        errors_found = True

# Final result
if not errors_found:
    print("Validation completed successfully! No color mismatches found.")
else:
    raise SystemExit("Validation failed due to errors above.")
