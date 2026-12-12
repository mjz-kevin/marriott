#!/bin/bash
# This script uses the Translations Middleware to download all translated files from the translation
# CMS and replaces the files used by the app with the newly downloaded versions. This can be used as
# part of a Github Action to create a pull request with these changes so new translations can be
# merged into the codebase.
#
# This script follows the below steps:
# 0 - Prepares script by initializing necessary variables and ensuring it's working out of the
# correct directory
# 1 - Authenticates with the Translations Middleware, receiving a bearer token needed to call the
# Download endpoint
# 2 - Uses the bearer token to call the Download endpoint. Downloads all non-English translated
# files to a temporary directory so they can be validated before continuing.
# 3 - Replaces the apps translation files with the newly downloaded versions
# 4 - Cleans up by ensuring the temporary download directory is deleted
#
# Full details about the Translations Middleware are available here:
# https://marriottcloud.atlassian.net/wiki/spaces/MDGX/pages/795640574/EXPERIENCE+Akana+Gateway+URL+for+Middleware+services+for+external+channels

# exit script after any error
set -e

# Call to delete the tempDownloads folder that's used to temporarily hold the resource files
cleanupTempDownloads() {
  # If the temp folder still exists from a previous run, remove it
  if [ -d "${DIR_TEMP_DOWNLOAD}" ] ; then
    echo "Removing old temp download folder: ${DIR_TEMP_DOWNLOAD}"
    rm -rf "${DIR_TEMP_DOWNLOAD}"
  fi
}

# Call after an API failure to increment the number of attempts made, wait before retrying, and
# increase retry delay to avoid overloading api
prepareToRetryApiCall() {
  api_attempts=$((api_attempts + 1))
  sleep ${API_RETRY_DELAY_SECS}
  API_RETRY_DELAY_SECS=$((API_RETRY_DELAY_SECS + 2))
}

echo "--- 0. Preparing Script"
# List of supported locales - each contains both the Translation identifier and Android folder qualifier
# before comma = Translation identifier, after comma = Android folder qualifier
SUPPORTED_LOCALES=("de-DE,de" "es,es" "fr-FR,fr" "ja-JP,ja" "ko-KR,ko-rKR" "zh-CN,zh")

# File names used for our String resources
STRINGS_FILE_NAME="strings_10.xml"
STRINGS_PLURAL_FILE_NAME="strings_plural_10.xml"

# Folder directories needed to download and move files
DIR_SCRIPT=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
DIR_TEMP_DOWNLOAD="${DIR_SCRIPT}/tempDownload"
DIR_ANDROID_TRINITY_RES="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)/app/src/main/res"

API_AUTHENTICATE_ENDPOINT="https://gatewaydsapprd.marriott.com/v3/ent-auth/sso/token"
API_DOWNLOAD_ENDPOINT="https://gatewaydsapprd.marriott.com/translations-producer/v1/external/file/download"

API_RETRY_LIMIT=5
API_RETRY_DELAY_SECS=2
api_attempts=1

# Change to the script's current directory
echo "Changing directory to: ${DIR_SCRIPT}"
cd "${DIR_SCRIPT}"
echo "New working directory: "$(pwd)
# if any temp downloads remain from a previous run, clean them up
cleanupTempDownloads


echo "--- 1. Authenticating With Translation API"
api_attempts=1
while [ ${api_attempts} -le ${API_RETRY_LIMIT} ]; do
  response=$(curl --location ${API_AUTHENTICATE_ENDPOINT} \
  --header "Authorization: Basic $TRANSLATIONS_TOKEN" \
  --header 'Content-Type: application/x-www-form-urlencoded' \
  --data-urlencode 'grant_type=client_credentials' \
  --data-urlencode 'scope=openid')

  # Parse the access token from the response and verify it was found
  access_token=$(echo "$response" | grep -o '"access_token": *"[^"]*"' | sed 's/"access_token": *"\([^"]*\)"/\1/')
  if [ -z "${access_token}" ]; then
    echo "RETRYING because authentication failed with response:"
    echo ${response}
    prepareToRetryApiCall
  else
    break
  fi
done

if [ ${api_attempts} -gt ${API_RETRY_LIMIT} ]; then
  echo "ERROR: Authentication failed too many times - exiting."
  cleanupTempDownloads
  exit 1
fi


echo "--- 2. Downloading & Validating String Files"
for locale in "${SUPPORTED_LOCALES[@]}"; do
  echo "Requesting data for locale - $locale:"

  # separate locale details into Translation ID and Android folder qualifier
  IFS=','
  read -r translation_id android_qualifier <<< "$locale"
  echo "Translation ID = ${translation_id} | Android Qualifier = ${android_qualifier}"

  # requesting strings_10.xml
  download_strings_file_path="${DIR_TEMP_DOWNLOAD}/values-${android_qualifier}/${STRINGS_FILE_NAME}"
  api_attempts=1
  while [ ${api_attempts} -le ${API_RETRY_LIMIT} ]; do
    (curl --location "${API_DOWNLOAD_ENDPOINT}?fileUri=${STRINGS_FILE_NAME}&locale=${translation_id}" \
    --header "Content-Type: application/json" \
    --header "Authorization: Bearer ${access_token}" \
    --header "channel_id: mobile-android" \
    --create-dirs --output "${download_strings_file_path}")

    # validating strings_10.xml
    if ! grep -q "<resources>" "${download_strings_file_path}"; then
      echo "RETRYING because this failed to download a valid resource file for:"
      echo "${download_strings_file_path}"
      prepareToRetryApiCall
    else
      break
    fi
  done

  if [ ${api_attempts} -gt ${API_RETRY_LIMIT} ]; then
    echo "ERROR: Strings download failed too many times - exiting."
    cleanupTempDownloads
    exit 1
  fi

  # requesting strings_plural_10.xml
  download_strings_plural_file_path="${DIR_TEMP_DOWNLOAD}/values-${android_qualifier}/${STRINGS_PLURAL_FILE_NAME}"
  api_attempts=1
  while [ ${api_attempts} -le ${API_RETRY_LIMIT} ]; do
    (curl --location "${API_DOWNLOAD_ENDPOINT}?fileUri=${STRINGS_PLURAL_FILE_NAME}&locale=${translation_id}" \
    --header "Content-Type: application/json" \
    --header "Authorization: Bearer ${access_token}" \
    --header "channel_id: mobile-android" \
    --create-dirs --output "${download_strings_plural_file_path}")

    # validating strings_plural_10.xml
    if ! grep -q "<resources>" "${download_strings_plural_file_path}"; then
      echo "RETRYING because this failed to download a valid resource file for:"
      echo "${download_strings_plural_file_path}"
      prepareToRetryApiCall
    else
      break
    fi
  done

  if [ ${api_attempts} -gt ${API_RETRY_LIMIT} ]; then
    echo "ERROR: Strings plural download failed too many times - exiting."
    cleanupTempDownloads
    exit 1
  fi
done


echo "--- 3. Moving Downloaded String Files to App"
for dir_values in $DIR_TEMP_DOWNLOAD/*; do
  # parse the last path segment/values folder name from the full values directory path
  values_folder_name=$(basename "${dir_values}")

  echo "Moving: ${values_folder_name}"
  cp "${dir_values}/${STRINGS_FILE_NAME}" "${DIR_ANDROID_TRINITY_RES}/${values_folder_name}/${STRINGS_FILE_NAME}"
  cp "${dir_values}/${STRINGS_PLURAL_FILE_NAME}" "${DIR_ANDROID_TRINITY_RES}/${values_folder_name}/${STRINGS_PLURAL_FILE_NAME}"
done


echo "--- 4. Cleaning Up"
cleanupTempDownloads
