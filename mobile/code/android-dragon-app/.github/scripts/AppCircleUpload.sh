#!/bin/bash
GH_SCRIPTS_DIR=$(cd $(dirname "${BASH_SOURCE[0]}") && pwd)

while getopts a:g:f:t:r:d: flag
do
    case "${flag}" in
        g) group="${OPTARG}";;
        a) app="${OPTARG}";;
        f) file="${OPTARG}";;
        t) token="${OPTARG}";;
        r) releaseNotes="${OPTARG}";;
        d) dysmsPath="${OPTARG}";;
    esac
done
echo "group: $group";
echo "app: $app";
echo "file: $file";
echo "token: $token";
echo "release notes: $releaseNotes";
echo "dsyms path: $dysmsPath";
#cat "$releaseNotes";

# abort if the first command failed
set -e

#Allow usage with Netskope CA
export NODE_EXTRA_CA_CERTS="${GH_SCRIPTS_DIR}/marriott_cacerts.pem"
#Ensure appcenter_cli is installed

if ! command -v appcircle-cli >/dev/null 2>&1 ; then
    #NOTE 1: Below the version of NPM installed via GHA only supports "i" and not "install"
    #NOTE 2: Attempting to install App Circle CLI globablly w/o first installing locally fails
    #NOTE 3: Installing App Circle CLI locally succeeds but calls to "appcircle" fail if not also installed installed globally
    npm i @appcircle/cli
    npm i -g @appcircle/cli
fi


echo "Distribution Profile Id: ${app}"
echo "App Circle Token: ${token}"
echo "Package: ${file}"
echo "Release Notes: ${releaseNotes}"
echo "Group: $group";
echo "Syms path: $dysmsPath";
message=$(cat "${releaseNotes}")
echo "Message: ${message}"

appcircle login --pat ${token}
appcircle testing-distribution upload --message "$message" --distProfileId ${app} --app "$file"

