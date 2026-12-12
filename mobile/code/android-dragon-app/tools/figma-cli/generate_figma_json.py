#!/usr/bin/env python3
"""
Fetch design tokens from the Figma API and generate application color definitions.
"""

import os
import sys
import socket
import re
import requests
import json

# -----------------------------------------------------------------------------
# Configuration: environment variables must be set before running this script
# -----------------------------------------------------------------------------
FIGMA_TOKEN = os.environ.get("FIGMA_TOKEN")
FILE_KEY    = "6ZjdLDIEbfhpPpWTXi3nLS"
NODE_IDS    = "18161-10266"

if not (FIGMA_TOKEN):
    sys.stderr.write(
        "error: set FIGMA_TOKEN\n"
        "  export FIGMA_TOKEN=...\n"
    )
    sys.exit(1)

# Set a global timeout for socket operations
socket.setdefaulttimeout(10)

# -----------------------------------------------------------------------------
# Helper functions
# -----------------------------------------------------------------------------

def prune(node: dict) -> dict:
    """
    Keep only the essential properties from a Figma node:
    - id, name, characters
    - recursively pruned children
    """
    return {
        "id":         node.get("id"),
        "name":       node.get("name"),
        "characters": node.get("characters"),
        "children":   [prune(c) for c in node.get("children", [])]
    }


def find_light_dark(node: dict) -> list[dict]:
    """
    Recursively collect any subtree whose name is "Light" or "Dark",
    returning pruned versions of those subtrees.
    """
    found = []
    if node.get("name") in ("Light", "Dark"):
        found.append(prune(node))
    for child in node.get("children", []):
        found.extend(find_light_dark(child))
    return found


def contains_token(node: dict, prefix: str) -> bool:
    """
    Return True if any node in this subtree has characters that start with "{prefix}-".
    """
    char = node.get("characters") or ""
    if char.startswith(f"{prefix}-"):
        return True
    return any(contains_token(c, prefix) for c in node.get("children", []))


def build_brands(pruned: dict) -> dict:
    """
    Transform the pruned Figma data into a brands JSON structure:
    - Extract two-letter prefixes from component names like "Brand=[xx]"
    - For each prefix, locate matching Light/Dark frames containing tokens
    - Build a mapping of roles to light/dark token names and color definitions
    """
    brands: dict = {}

    for page in pruned.values():
        # Extract all two-letter brand prefixes from component names
        prefixes = [
            m.group(1)
            for comp_name in page.get("components", {}).values()
            if (m := re.match(r"Brand=\[([a-z]{2})\]", comp_name))
        ]
        frames = page.get("children", [])

        for prefix in prefixes:
            # Find the Light frame containing this prefix token
            light_frame = next(
                (f for f in frames
                 if f.get("name") == "Light" and contains_token(f, prefix)),
                None
            )
            if not light_frame:
                continue

            # Locate the Dark frame immediately after the matched Light frame
            dark_frame = None
            seen_light = False
            for f in frames:
                if not seen_light:
                    if f is light_frame:
                        seen_light = True
                    continue
                if f.get("name") == "Dark":
                    dark_frame = f
                    break
            if not dark_frame:
                continue

            roles: list = []
            # Extract roles from the Light frame's Color palette > Content
            for palette in light_frame.get("children", []):
                if palette.get("name") != "Color palette":
                    continue
                content = next(
                    (c for c in palette.get("children", []) if c.get("name") == "Content"),
                    None
                )
                if not content:
                    continue

                for node in content.get("children", []):
                    char = node.get("characters") or ""
                    # Skip tokens and empty entries
                    if not char or char.startswith(f"{prefix}-"):
                        continue
                    role_name = char

                    # Find the corresponding light token entry
                    lt = next(
                        (c for c in content.get("children", [])
                         if (t := c.get("characters") or "").startswith(f"{prefix}-")),
                        None
                    )
                    if not lt or not (m1 := re.match(r"([^()]+)\((#[0-9A-Fa-f]+)\)", lt["characters"])):
                        continue
                    tok_light, col_light = m1.groups()

                    # Locate the same role in the Dark frame
                    dark_content = None
                    for dp in dark_frame.get("children", []):
                        if dp.get("name") != "Color palette":
                            continue
                        dc = next(
                            (c for c in dp.get("children", []) if c.get("name") == "Content"),
                            None
                        )
                        if dc and any((c.get("characters") or "") == role_name for c in dc.get("children", [])):
                            dark_content = dc
                            break
                    if not dark_content:
                        continue

                    # Find the dark token entry
                    dt = next(
                        (c for c in dark_content.get("children", [])
                         if (t := c.get("characters") or "").startswith(f"{prefix}-")),
                        None
                    )
                    if not dt or not (m2 := re.match(r"([^()]+)\((#[0-9A-Fa-f]+)\)", dt["characters"])):
                        continue
                    tok_dark, col_dark = m2.groups()

                    # Append role configuration
                    roles.append(role_name)
                    roles.append({
                        "colorModes": [
                            "lightMode", {"tokenName": tok_light, "colorDef": col_light},
                            "darkMode",  {"tokenName": tok_dark,  "colorDef": col_dark},
                        ]
                    })

            if roles:
                brands[prefix] = {"roles": roles}

    return {"brands": brands}


# -----------------------------------------------------------------------------
# Main execution flow
# -----------------------------------------------------------------------------


def main():
    """
    Execute the data fetch, transformation pipeline, and write the output file.
    """
    # Construct the Figma API request
    api_url = f"https://api.figma.com/v1/files/{FILE_KEY}/nodes"
    headers = {"X-Figma-Token": FIGMA_TOKEN, "Accept": "application/json"}
    params = {"ids": NODE_IDS}

    # Perform the HTTP GET request to Figma
    try:
        response = requests.get(api_url, headers=headers, params=params, timeout=(5, 15))
        response.raise_for_status()
    except requests.exceptions.RequestException as e:
        sys.stderr.write(f"Request failed: {e}\n")
        sys.exit(1)

    # Parse the JSON payload
    try:
        data = response.json()
    except json.JSONDecodeError as e:
        sys.stderr.write(f"Error parsing JSON response: {e}\n")
        sys.exit(1)

    # Prune and filter the raw nodes
    pruned: dict = {}
    for node_id, info in data.get("nodes", {}).items():
        document = info.get("document", {})
        kept = find_light_dark(document)
        components = info.get("components", {})
        brand_components = {
            cid: comp_info.get("name")
            for cid, comp_info in components.items()
            if re.match(r"^Brand=", comp_info.get("name", ""))
        }

        entry: dict = {}
        if kept:
            entry["children"] = kept
        if brand_components:
            entry["components"] = brand_components
        if entry:
            pruned[node_id] = entry

    # Transform pruned data into the final brands structure
    result = build_brands(pruned)

    # Write the resulting JSON to the output file
    output_file = "appsColorsFile.json"
    with open(output_file, "w") as f:
        json.dump(result, f, indent=2)

    print(f"Wrote color definitions to '{output_file}'")


if __name__ == "__main__":
    main()
