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

if ! command -v appcenter >/dev/null 2>&1 ; then
    #NOTE 1: Below the version of NPM installed via GHA only supports "i" and not "install"
    #NOTE 2: Attempting to install App Center CLI globablly w/o first installing locally fails
    #NOTE 3: Installing App Center CLI locally succeeds but calls to "appcenter" fail if not also installed installed globally
    npm i appcenter-cli
    npm i -g appcenter-cli
fi

appcenter distribute release --app "$app" --file "$file" --release-notes-file "$releaseNotes" --token "$token" --group "$group";


if [ -d "${dysmsPath}" ] ; then
    echo "$dysmsPath/dSYMs"
    FILES="$dysmsPath/dSYMs/*"

    for f in $FILES;
    do
        space=' '
        underscore='_'

if [[ "$f" == *"$space"* ]]; then
        newFileName=$(echo $f | sed "s/$space/$underscore/")
        mv "$f" "$newFileName"
else
        newFileName=$(echo $f)
fi
        echo "Uploading symbols: $newFileName"
        appcenter crashes upload-symbols --symbol "$newFileName" --token "$token" --app "$app";

    done
fi
