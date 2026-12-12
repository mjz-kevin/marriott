#!/bin/bash

# THIS SCRIPT GENERATES the JNI DEBUG SYMBOL FILE. THIS FILE IS REQUIRED FOR DEBUGGING NATIVE CODE IN THE PLAYSTORE.
# THIS SCRIPT ZIPS ALL .SO FILES IN A GIVEN DIRECTORY AND SAVES THE ZIP FILE TO A GIVEN PATH.

while getopts d:o: flag
do
    # shellcheck disable=SC2220
    case "${flag}" in
        d) DIRPATH="${OPTARG}";;
        o) OUTPUT_PATH="${OPTARG}";;
    esac
done
# Define the directory path
if [ -z "$DIRPATH" ]; then
  echo "Directory path is not provided. Exiting."
  exit 1
fi

if [ -z "$OUTPUT_PATH" ]; then
  echo "Output path is not provided. Exiting."
  exit 1
fi

# Navigate to the directory
cd "$DIRPATH" || exit

# Use the find command to select only .so files and then zip them, excluding certain files
find . -type f -name "*.so" -exec zip "$OUTPUT_PATH" {} +

# Print a success message
echo "::debug::Zipped all .so files in $DIRPATH to $OUTPUT_PATH"
