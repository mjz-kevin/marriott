#!/bin/bash

while getopts b:p:e: flag
do
    # shellcheck disable=SC2220
    case "${flag}" in
        b) BASE_BRANCH="${OPTARG}";;
        p) PR_BRANCH="${OPTARG}";;
        e) EXTENSIONS="${OPTARG}";;
    esac
done

echo "Base Branch : $BASE_BRANCH"
echo "PR Branch : $PR_BRANCH"
result=$(git diff --name-only "$BASE_BRANCH"..."$PR_BRANCH" | grep -E "\.($(echo "$EXTENSIONS" | tr ',' '|'))$")
if [ -n "$result" ]; then
  echo "::group::Files Changed"
   for file in $result
      do
        echo "$file"
      done
   echo "::endgroup::"
  echo "validated=true" >> $GITHUB_OUTPUT
else
    echo "::notice title=File Checks::The job will be terminated because the required files for pull request validation were not found."
    echo "validated=false" >> $GITHUB_OUTPUT

fi
