#!/bin/bash
# https://confluence.marriott.com/display/DBU4/Developer+Qordoba+Process+On-Boarding

# Use:
#  ~/<git-android-project-folder>/tools/qordoba-cli/download-resource.sh

# Installation guide:
# install python; provide instructions for both Windows & Mac
# Export the python path $> export PATH=$PATH:~/Library/Python/3.8/bin 

# Path variables
#  Current path where the script is running at "<git-android-project-folder>/tools/qordoba-cli/"
path="."
#  Gives project directory to "<git-android-project-folder>/tools/qordoba-cli/"
project_directory="${path}"

ignore_qordoba="${5:-normal}"
app_resource_folder="../../app/src/main/res"

# Map of String Files for languages on Writer(Workspace):Android (project) 
file_mapping=( "es-es:es"
    "fr-fr:fr"
    "zh-chs:zh"
    "de-de:de"
    "ko-kr:ko-rKR"
    "ja-jp:ja" )

# initializing qor loading the workspace identified by "qordoba.yml"
# echo "Initializing QOR..."
# qor init --force --project-id 34183 --access-token eyJhbGciOiJIUzI1NiJ9.eyJyc2giOjE2MTQ3ODc2ODQyNzYsImNpZCI6IjMxMTYwIiwidHRwIjoicHVibGljIiwib3JnbSI6Il4oMzE1MykkIiwiZXhwIjoxNjQ1ODIzMjU2LCJuYmYiOjE2MTQ3ODc2MjQsImlhdCI6MTYxNDc4NzYyNCwiYXVkIjoiYXBwLndyaXRlci5jb20iLCJpc3MiOiJhdXRoQHFvcmRvYmEuY29tIn0.1PeS7Z6BPuXP0XEI04uBtEyyuMdtbdLF6Ktb4uSN9lE --organization-id 3153

# Pull String files from Writer workspace
qor pull -wa "Review" -b -f --replace

# BulkDownload folder where qor command downloads into
bulkDownload_folder="bulkDownload"

# # Moving ENGLISH LANGUAGE File to Values
# echo "moving ${bulkDownload_folder}/en-us/strings_10.xml ${app_resource_folder}/values/strings_10.xml"
# mv "${bulkDownload_folder}/en-us/strings_10.xml" "${app_resource_folder}/values/strings_10.xml"
for translation in "${file_mapping[@]}" ; do
    key="${translation%%:*}"
    value="${translation##*:}"

    # Moving Language Strings file from builkDownload into app_resource_folder/values-{Lang}/strings_10.xml
    echo "moving ${bulkDownload_folder}/${key}/strings_10-${key}.xml ${app_resource_folder}/values-${value}/strings_10.xml"
    mv "${bulkDownload_folder}/${key}/strings_10-${key}.xml" "${app_resource_folder}/values-${value}/strings_10.xml"

    # Moving Language Plural-Strings file from builkDownload into app_resource_folder/values-{Lang}/strings_10.xml
    echo "moving ${bulkDownload_folder}/${key}/strings_plural_10-${key}.xml ${app_resource_folder}/values-${value}/strings_plural_10.xml"
    mv "${bulkDownload_folder}/${key}/strings_plural_10-${key}.xml" "${app_resource_folder}/values-${value}/strings_plural_10.xml"
done

# Cleanup the builkDownload folder where the Writer string files are downloaded into
echo "cleaning up"
if [ -d "${bulkDownload_folder}" ]
then
    rm -rf "${bulkDownload_folder}"
fi

# TODO: Run the String processor for furtehr analysis...
# Update branches before running localizer
#echo "Moving to ${project_directory}. Stashing changes, fetching origin & pull latest."
#cd $project_directory && git stash && git fetch origin && git checkout ${branch} && git pull origin ${branch}
