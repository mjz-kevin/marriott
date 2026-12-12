#!/bin/bash

# Script to generate a java .properties file from an input name and content file
# (or explicit content string).
# Needed, hopefully just temporarily, by the appcenter jenkins plugin which
# can only input release notes from an environment variable, and the EnvInject
# plugin needs to read in environment variables from a .properties file.
#
# So, we need to escape any text in the files and generate them in .properties format.
#  

if [ "$1" = "-a" ]; then
   APPEND=true
   shift
fi

if [ $# -lt 3 ]; then
   NAME=`basename "$0"`
   echo "Usage: $NAME [-a] outfile env_name1 infile1 [env_name2 infile2 ...]"
   exit 3
fi

OUTFILE="$1"
shift

if [ "$APPEND" != true ] ; then
    echo -n "" > "$OUTFILE"
fi

# Escape backslashes in content with \\, and put "\n\" on the end of each line
# to force the newline, and escape the actual newline so it's a multiline .properties value
#
while [ -n "$2" ] ; do
    echo -n "$1""=" >> "$OUTFILE"
    if [ -f "$2" ] ; then
        cat "$2" | sed 's/\\/\\\\/g' | sed '$ ! s/.*/&\\n\\/g' >> "$OUTFILE"
    else
        echo -n "$2" | sed 's/\\/\\\\/g' | sed '$ ! s/.*/&\\n\\/g' >> "$OUTFILE"
    fi
    shift
    shift
done
