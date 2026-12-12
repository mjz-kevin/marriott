#!/bin/bash

GH_SCRIPTS_DIR=$(cd $(dirname "${BASH_SOURCE[0]}") && pwd)
INTERMEDIATE_DIR="${GH_SCRIPTS_DIR}/certs-intermediate"

#Create a temp folder to hold the individual certs
rm -rf "${INTERMEDIATE_DIR}"
mkdir -p "${INTERMEDIATE_DIR}"

caCertsPath="$JAVA_HOME/lib/security/cacerts"
echo "Update JDK cert at ${caCertsPath}"

#Extract all the aliases currently in cacerts file
IFS=$'\n'
aliasEntries=($(keytool -list -keystore "${caCertsPath}" -storepass changeit -v | grep -E 'Alias name:'))
declare -a existingAliases
for aliasNameEntry in "${aliasEntries[@]}"; do
    alias="${aliasNameEntry/Alias name: /}"
    alias="${alias/ [jdk/}"
    alias="${alias/]/}"
    existingAliases+=("$alias")
done

#Read all the certs out of marriott_cacerts.pem
CURR_CERT=""
CHAIN=()
while IFS=$'\n' read -r line; do
    if [ -z "${CURR_CERT}" ]; then
        CURR_CERT="$line"
    else
        CURR_CERT="${CURR_CERT}"$'\n'"${line}"
    fi
    if [[ "$line" == *"END CERTIFICATE"* ]] ; then
        CHAIN+=("${CURR_CERT}")
        CURR_CERT=""
    fi
done < "${GH_SCRIPTS_DIR}/marriott_cacerts.pem"

#For each cert that was extracted use openssl to pull out name and exp to concatenate for use as an alias
for cert in "${CHAIN[@]}" ; do
    NAME=`echo "$cert" | openssl x509 -noout -subject -inform pem | sed 's/.*CN=\([^/]*\).*/\1/g' | tr -d ' \",()\/'`
    EXPIRE=`echo "$cert" | openssl x509 -noout -enddate -inform pem | sed 's/notAfter=//g' | tr -d ' \",()\/'`
    #Note: Keytool seems to store alias in lower case regardless of case passed so we convert here for use in array lookup
    ALIAS=$(echo "${NAME}.${EXPIRE}" | tr '[:upper:]' '[:lower:]')
    echo "$cert" > "${INTERMEDIATE_DIR}/${ALIAS}"
    if [[ ! " ${existingAliases[@]} " =~ "$ALIAS" ]]; then
        echo "Keystore entry NOT found, adding alias ${ALIAS}"
        keytool -import -trustcacerts -noprompt -alias "${ALIAS}" -file "${INTERMEDIATE_DIR}/${ALIAS}"  -keystore "$caCertsPath" -storepass changeit
    fi
done

#Clean up temp directory
rm -rf "${INTERMEDIATE_DIR}"
