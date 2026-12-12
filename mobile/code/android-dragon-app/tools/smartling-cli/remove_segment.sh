#!/bin/bash
# This script uses the Translations Middleware to remove String resources from the English file in
# the translations CMS. This will remove the Key from the English file and all other language files.

# This script follows the below steps:
# 0 - Prepares script by initializing necessary variables, validating input parameters, and ensuring
# it's working out of the correct directory
# 1 - Authenticates with the Translations Middleware, receiving a bearer token needed to call the
# Download and Upload endpoints
# 2 - Uses the bearer token to call the Download endpoint to download the English translations file
# to a temporary directory
# 3 - Uses a python script (xmlparser.py) to modify the downloaded English file by removing
# the Key(s) provided as input from the user. This can be a single Key or a comma separated list.
# 4 - Uses the bearer token to call the Upload endpoint to upload the modified English translations
# file to the Translation CMS
# 5 - Cleans up by ensuring the temporary remove directory is deleted
#
# Full details about the Translations Middleware are available here:
# https://marriottcloud.atlassian.net/wiki/spaces/MDGX/pages/795640574/EXPERIENCE+Akana+Gateway+URL+for+Middleware+services+for+external+channels

# exit script after any error
set -e

# Call to delete the tempRemove folder that's used to temporarily hold the resource files
cleanupTempRemove() {
  # If the temp folder still exists from a previous run, remove it
  if [ -d "${DIR_TEMP_REMOVE}" ] ; then
    echo "Removing old tempRemove folder: ${DIR_TEMP_REMOVE}"
    rm -rf "${DIR_TEMP_REMOVE}"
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
# STRINGS_FILE_NAME - strings_10.xml or strings_plural_10.xml
# KEY_NAMES - The comma separated Keys for the String resources that should be removed (KEY_1,KEY_2, etc.).
while getopts t:k: flag; do
    case "${flag}" in
        t) STRINGS_FILE_NAME="${OPTARG}";;
        k) KEY_NAMES="${OPTARG}";;
    esac
done

# List of comma separated non-english locales the Android app requires translations for:
# de-DE,es,fr-FR,ja-JP,ko-KR,zh-CN
# Intentionally providing no locales here to avoid automatic Smartling job creation
TRANSLATION_LOCALES=""
TRANSLATION_CHANNEL_ID="mobile-android"
TRANSLATION_FILE_FORMAT="android"

API_AUTHENTICATE_ENDPOINT="https://gatewaydsapprd.marriott.com/v3/ent-auth/sso/token"
API_DOWNLOAD_ENDPOINT="https://gatewaydsapprd.marriott.com/translations-producer/v1/external/file/download"
API_UPLOAD_ENDPOINT="https://gatewaydsapprd.marriott.com/translations-consumer/v1/uploadFile"

API_RETRY_LIMIT=5
API_RETRY_DELAY_SECS=2
api_attempts=1

# Folder directories needed to download and modify Strings file
DIR_SCRIPT=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
DIR_TEMP_REMOVE="${DIR_SCRIPT}/tempRemove"
DIR_TEMP_EN_VALUES="${DIR_TEMP_REMOVE}/values"

# Ensure all arguments are present
if [ -z "${STRINGS_FILE_NAME}" ] || [ -z "${KEY_NAMES}" ] ; then
    echo "Usage: $0 -t <file_name> -k <key>"
    exit 1
fi

echo "FILE: ${STRINGS_FILE_NAME}"
if echo "${KEY_NAMES}" | grep -q ","; then
  echo "KEYS: ${KEY_NAMES}"
else
  echo "KEY: ${KEY_NAMES}"
fi

echo "Changing directory to: ${DIR_SCRIPT}"
cd "${DIR_SCRIPT}"
echo "New working directory: "$(pwd)
# if any temp remove files remain from a previous run, clean them up
cleanupTempRemove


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


echo "--- 2. Downloading & Validating English String File"
download_strings_file_path="${DIR_TEMP_EN_VALUES}/${STRINGS_FILE_NAME}"
api_attempts=1
while [ ${api_attempts} -le ${API_RETRY_LIMIT} ]; do
  (curl --location "${API_DOWNLOAD_ENDPOINT}?fileUri=${STRINGS_FILE_NAME}&locale=en-US" \
  --header "Content-Type: application/json" \
  --header "Authorization: Bearer ${access_token}" \
  --header "channel_id: ${TRANSLATION_CHANNEL_ID}" \
  --create-dirs --output "${download_strings_file_path}")

  # Validate that downloading the english file was successful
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


echo "--- 3. Removing Translations From File"
XML_OPERATION="r" # r = remove
python3 "xmlparser.py" "${download_strings_file_path}" "${STRINGS_FILE_NAME}" "${XML_OPERATION}" "${KEY_NAMES}" "" ""


echo "--- 4. Uploading Modified String File"
api_attempts=1
while [ ${api_attempts} -le ${API_RETRY_LIMIT} ]; do
  upload_api_response=$(curl --location "${API_UPLOAD_ENDPOINT}" \
  --header "Authorization: Bearer ${access_token}" \
  --header "channel_id: ${TRANSLATION_CHANNEL_ID}" \
  --form "file=@\"${download_strings_file_path}\"" \
  --form "fileUri=\"${STRINGS_FILE_NAME}\"" \
  --form "localeIdsToAuthorize[]=\"${TRANSLATION_LOCALES}\"" \
  --form "fileType=\"${TRANSLATION_FILE_FORMAT}\"" \
  --form "download_format=\"${TRANSLATION_FILE_FORMAT}\"")

  # Validate that the upload api call was successful
  upload_api_response_code=$(echo "${upload_api_response}" | grep -o '"code":"[^"]*"' | sed 's/"code":"\([^"]*\)"/\1/')
  if [ "$(echo "${upload_api_response_code}" | tr '[:upper:]' '[:lower:]')" == "success" ]; then
    echo "SUCCESS: uploading modified ${STRINGS_FILE_NAME} file was successful!"
    break
  else
    echo "Retrying because uploading modified ${STRINGS_FILE_NAME} file failed with response:"
    echo ${upload_api_response}
    prepareToRetryApiCall
  fi
done

if [ ${api_attempts} -gt ${API_RETRY_LIMIT} ]; then
  echo "ERROR: Strings upload failed too many times - exiting."
  cleanupTempDownloads
  exit 1
fi


echo "--- 5. Cleaning Up"
cleanupTempRemove
