#!/bin/bash
GH_SCRIPTS_DIR=$(cd $(dirname "${BASH_SOURCE[0]}") && pwd)
PEM_FILE_NAME="${GH_SCRIPTS_DIR}/marriott_cacerts.pem"

adb push $PEM_FILE_NAME ./storage/emulated/0/Download
adb shell am start -n com.android.certinstaller/.CertInstallerMain -a android.intent.action.VIEW -d file://"./storage/emulated/0/Download/$PEM_FILE_NAME"
