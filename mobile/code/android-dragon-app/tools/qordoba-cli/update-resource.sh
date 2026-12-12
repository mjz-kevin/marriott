#!/bin/bash
# https://confluence.marriott.com/display/DBU4/Developer+Qordoba+Process+On-Boarding

# Purpose:
# Run this bash script to update the Strings resource file on Writer workspace

# Use:
#  ~/<git-android-project-folder>/tools/qordoba-cli/update-resource.sh

# Installation guide:
# install python; provide instructions for both Windows & Mac
# Export the python path $> export PATH=$PATH:~/Library/Python/3.8/bin 

# Path variables
#  Current path where the script is running at "<git-android-project-folder>/tools/qordoba-cli/"
path="."
#  Gives project directory to "<git-android-project-folder>/tools/qordoba-cli/"
project_directory="${path}"
#  Values folder - En-US folder for Strings
values_folder="../../app/src/main/res/values"
#  Plural strings file
plural_strings_resource="strings_plural_10.xml"

# initializing qor, to load Workspace identified by the Config "qordoba.yml"
    #echo "Initializing QOR..."
    #qor init --force --project-id 34183 --access-token eyJhbGciOiJIUzI1NiJ9.eyJyc2giOjE2MTQ3ODc2ODQyNzYsImNpZCI6IjMxMTYwIiwidHRwIjoicHVibGljIiwib3JnbSI6Il4oMzE1MykkIiwiZXhwIjoxNjQ1ODIzMjU2LCJuYmYiOjE2MTQ3ODc2MjQsImlhdCI6MTYxNDc4NzYyNCwiYXVkIjoiYXBwLndyaXRlci5jb20iLCJpc3MiOiJhdXRoQHFvcmRvYmEuY29tIn0.1PeS7Z6BPuXP0XEI04uBtEyyuMdtbdLF6Ktb4uSN9lE --organization-id 3153

# Push resource to Writer workspace
qor push --update "${values_folder}/${plural_strings_resource}"
