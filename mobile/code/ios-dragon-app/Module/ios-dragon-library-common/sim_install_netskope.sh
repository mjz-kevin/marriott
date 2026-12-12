#!/bin/bash

# Sometimes we may need to install and trust the Netskope certificate in simulators.
# Charles and Proxyman have features to install their certs, but Netskope sometimes
# seems to be required.  One situation which needs it is running Adobe Assurance in
# a simulator.  We have also seen it when fetching images from cache.marriott.com (!!)
# but not sure that happens always.
#
# We have an option to restrict to the preview simulators, which can be running
# in parallel with the regular ones.
#
# Unfortunately, these can only be installed on "booted" simulators, which is not
# most of them.  So this will need to be re-run any time you switch simulators,
# which includes switching the device type in Previews.
#

# The --set previews option restricts to simulators in this dir:
#PREVIEW_DEVICE_DIR="$HOME/Library/Developer/Xcode/UserData/Previews/Simulator\ Devices"

NETSKOPE_CERT="/Library/Application Support/Netskope/STAgent/data/nscacert.pem"


usage()
{
    echo "Usage: $0 [-P] [booted] [<UUID>...]"
    exit $1
}

SIMCTL_ARGS=()
while getopts Ph flag
do
    case "${flag}" in
        P) SIMCTL_ARGS+=("--set" "previews");;
        h) usage 0;;
        *) usage 11;;
    esac
done

shift "$((OPTIND-1))"

DEVICES=("$@")

if [ ${#DEVICES[@]} -eq 0 ] ; then
    DEVICE_STR=$(xcrun simctl "${SIMCTL_ARGS[@]}" list | grep '(Booted)' | grep -E -o -i "[0-9a-f]{8}-([0-9a-f]{4}-){3}[0-9a-f]{12}" )
    DEVICES=($DEVICE_STR)
fi

for device in "${DEVICES[@]}" ; do
    echo "Installing for $device"
    xcrun simctl "${SIMCTL_ARGS[@]}" keychain booted add-root-cert "${NETSKOPE_CERT}"
done
