#!/usr/bin/env bash
# Puts an image on a browser service that Terraform made (terraform/browser), and prints the address of the service for
# BROWSER_URL of the app. It does not make the service: that would run with the default service account and its rights.
set -euo pipefail

service="${1:?name of the browser service}"
image="${2:?image}"
target=(--project flock-community --region europe-west1)

if ! gcloud run services describe "$service" "${target[@]}" > /dev/null; then
  echo "::error::There is no Cloud Run service $service (or it cannot be read). Apply terraform/browser first, see readme.md" >&2
  exit 1
fi
gcloud run services update "$service" "${target[@]}" --image "$image" >&2
gcloud run services describe "$service" "${target[@]}" --format 'value(status.url)'
