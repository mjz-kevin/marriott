#!/bin/bash
# THIS SCRIPT CHECKS IF THERE ARE ANY CHANGES IN .graphql FILES after a given file was updated.

while getopts b:f:e: flag
do
    # shellcheck disable=SC2220
    case "${flag}" in
        b) BRANCH_NAME="${OPTARG}";;
        f) FILE_NAME="${OPTARG}";;
        e) EXIT="${OPTARG}";;
    esac
done

if command -v git >/dev/null 2>&1; then
    echo "Git exists"
else
    echo "Git does not exist"
    exit 1
fi
file=$( find . -type f -name "$FILE_NAME")
FORCE_EXIT=${EXIT-true}
if [ -z "$BRANCH_NAME" ]; then
  BRANCH_NAME=$(git rev-parse --abbrev-ref HEAD)
  git fetch origin "$BRANCH_NAME"
fi
GIVEN_REVISION=$(git log origin/"$BRANCH_NAME" -n 1 --pretty=format:%H -- "$file")
# Get the latest revision
LATEST_REVISION=$(git rev-parse "$BRANCH_NAME")
echo "Given Revision : $GIVEN_REVISION"
echo "Latest Revision : $LATEST_REVISION"

# List the files that have changed between the given revision and the latest revision
# and filter out files with the .graphql extension and then exclude DTT GraphQL files
result=$(git diff --name-only "$GIVEN_REVISION" "$LATEST_REVISION" | grep '\.graphql$' | grep -v '/graphql/dtt')
# If there are changes in .graphql files, throw an error
if [ -n "$result" ]; then
  echo "::warning::Graphql Files Modified:"
  for file in $result
    do
      echo "::warning::$file"
    done
  message="GQL Safelisting Required.Changes detected in .graphql files"
  if [ "$FORCE_EXIT" = "true" ]; then
    echo "::error::$message"
    echo "::error::Ending Job"
    exit 1
  fi
  echo "::warning::$message"
else
  echo "✅ Graphql Safelisting not required . No changes detected in Graphql files"
fi



