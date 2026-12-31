#!/usr/bin/env bash
# Reads how flock-community is set up on Google Cloud, to write Terraform for it. It only reads (list and describe).
# Values of environment variables, arguments and headers are left out, as they can hold passwords: only their names, and
# whether they come from Secret Manager, are written. Look through the result before you share it.
#
#   bash export-gcp.sh > gcp.json        needs gcloud (logged in) and jq
set -euo pipefail
P=(--project "${PROJECT:-flock-community}")
R=(--region "${REGION:-europe-west1}")

# What cannot be read (no access, or an API that is off) is written as null; gcloud tells why on the screen
read_json() { gcloud "$@" "${P[@]}" --format json || echo null; }

services="$(read_json run services list | jq '[.[]? | . as $s | {
  name: .metadata.name,
  region: .metadata.labels["cloud.googleapis.com/location"],
  ingress: .metadata.annotations["run.googleapis.com/ingress"],
  scaling: ((.spec.template.metadata.annotations // {}) | with_entries(select(.key | test("maxScale|minScale|cloudsql|cpu-|execution-environment|vpc|network")))),
  account: .spec.template.spec.serviceAccountName,
  concurrency: .spec.template.spec.containerConcurrency,
  timeout: .spec.template.spec.timeoutSeconds,
  volumes: [.spec.template.spec.volumes[]? | {name, secret: .secret.secretName}],
  containers: [.spec.template.spec.containers[]? | {
    image, ports, resources, volumeMounts,
    has_args: (has("args") or has("command")),
    env: [.env[]? | {name, secret: .valueFrom.secretKeyRef.name, version: .valueFrom.secretKeyRef.key, plain: (.valueFrom == null)}]
  }]
}]')"

policies="$(jq -r '.[] | [.name, .region] | @tsv' <<< "$services" | while IFS=$'\t' read -r name region; do
  read_json run services get-iam-policy "$name" --region "$region" < /dev/null | jq --arg name "$name" '{name: $name, bindings: .bindings?}'
done | jq -s .)"

sql="$(read_json sql instances list | jq '[.[]? | {
  name, region, databaseVersion,
  settings: (.settings | if . then {tier, edition, availabilityType, dataDiskSizeGb, dataDiskType, storageAutoResize, deletionProtectionEnabled,
    backupConfiguration, maintenanceWindow, insightsConfig, databaseFlags,
    ipv4Enabled: .ipConfiguration.ipv4Enabled, sslMode: .ipConfiguration.sslMode, privateNetwork: .ipConfiguration.privateNetwork,
    authorizedNetworks: ((.ipConfiguration.authorizedNetworks // []) | length)} else null end)
}]')"

databases="$(jq -r '.[].name' <<< "$sql" | while read -r name; do
  read_json sql databases list --instance "$name" < /dev/null | jq --arg name "$name" '{instance: $name, databases: [.[]? | {name, charset, collation}]}'
done | jq -s .)"

jq -n \
  --argjson services "$services" --argjson policies "$policies" --argjson sql "$sql" --argjson databases "$databases" \
  --argjson domains "$(read_json beta run domain-mappings list "${R[@]}" | jq '[.[]? | {domain: .metadata.name, service: .spec.routeName}]')" \
  --argjson jobs "$(read_json scheduler jobs list --location "${REGION:-europe-west1}" | jq '[.[]? | {name, schedule, timeZone, state, attemptDeadline,
      uri: (.httpTarget.uri // "" | split("?")[0]), method: .httpTarget.httpMethod, headers: ((.httpTarget.headers // {}) | keys),
      account: (.httpTarget.oidcToken.serviceAccountEmail // .httpTarget.oauthToken.serviceAccountEmail)}]')" \
  --argjson secrets "$(read_json secrets list | jq '[.[]? | .name | split("/") | last]')" \
  --argjson buckets "$(read_json storage buckets list | jq '[.[]? | {name, location, class: .default_storage_class, uniform: .uniform_bucket_level_access, public_access_prevention, versioning: .versioning_enabled, lifecycle: .lifecycle_config, cors: .cors_config}]')" \
  --argjson accounts "$(read_json iam service-accounts list | jq '[.[]? | {email, disabled}]')" \
  --argjson roles "$((gcloud projects get-iam-policy "${P[1]}" --format json || echo null) | jq '[.bindings[]? | {role, accounts: [.members[] | select(startswith("serviceAccount:"))]} | select(.accounts != [])]')" \
  --argjson apis "$(read_json services list --enabled | jq '[.[]? | .config.name]')" \
  '{apis: $apis, roles: $roles, services: $services, policies: $policies, domains: $domains, sql: $sql, databases: $databases, jobs: $jobs, secrets: $secrets, buckets: $buckets, accounts: $accounts}'
