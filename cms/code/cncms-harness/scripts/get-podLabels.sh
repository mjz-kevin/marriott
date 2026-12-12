#!/usr/bin/env bash

set -euo pipefail

project_name=$1

domain_data=$(
  curl \
    -k -s \
    "https://domain-registry.cld.marriott.com/v1/domains?name=$project_name" \
    --header "x-api-key: $MARRIOTT_DOMAIN_REGISTRY_API_KEY" \
  | tee /dev/stderr \
  | jq '.data[0]'
)

cat <<EOF
podLabels:
  enabled: true
  app: APM0016441
  Environment: "<+env.name>"
  Team: "CNCMS_Team"
  Owner: "$(jq -r .applications[0].owner[0].eid <<< "$domain_data")"
  Project: "<+project.name>"
  DUD: "$(jq -r .dud <<< "$domain_data")"
  ContactInfo: "CN_CMS_Support.AT.marriott.com"
  DomainCollection: "<+org.name>"
  Domain: "<+project.name>"
EOF
