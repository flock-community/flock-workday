#!/usr/bin/env bash
# Sets up a browser service on Google Cloud, once per environment and before the first deploy that needs it. Run it
# as someone who may manage Cloud Run and service accounts of the project:
#
#   docker/browser/setup.sh workday-browser workday-app <service account of the GitHub deploy>
#   docker/browser/setup.sh workday-browser-develop workday-app-develop <service account of the GitHub deploy>
#
# The browser runs as a service account without any rights, and only the service account of the app may call it. The
# service starts with a placeholder image; the deploy puts the real one on it. Running it again changes nothing else.
set -euo pipefail

service="${1:?name of the browser service}"
app="${2:?name of the service of the app}"
deployer="${3:?email of the service account that deploys}"
project="${PROJECT:-flock-community}"
region="${REGION:-europe-west1}"
account="$service@$project.iam.gserviceaccount.com"

if ! gcloud iam service-accounts describe "$account" --project "$project" > /dev/null 2>&1; then
  gcloud iam service-accounts create "$service" --project "$project" --display-name "Browser service of Workday, without rights"
fi
gcloud iam service-accounts add-iam-policy-binding "$account" --project "$project" \
  --member "serviceAccount:$deployer" --role roles/iam.serviceAccountUser > /dev/null

if ! gcloud run services describe "$service" --project "$project" --region "$region" > /dev/null 2>&1; then
  # One session per container (concurrency 1): a session is one connection, with a Chrome of its own
  gcloud run deploy "$service" --project "$project" --region "$region" \
    --image us-docker.pkg.dev/cloudrun/container/hello \
    --service-account "$account" \
    --no-allow-unauthenticated \
    --execution-environment gen2 \
    --concurrency 1 --min-instances 0 --max-instances 3 \
    --cpu 2 --memory 2Gi \
    --timeout 900
fi

caller="$(gcloud run services describe "$app" --project "$project" --region "$region" --format 'value(spec.template.spec.serviceAccountName)')"
if [ -z "$caller" ]; then
  caller="$(gcloud projects describe "$project" --format 'value(projectNumber)')-compute@developer.gserviceaccount.com"
fi
gcloud run services add-iam-policy-binding "$service" --project "$project" --region "$region" \
  --member "serviceAccount:$caller" --role roles/run.invoker > /dev/null
echo "$service is ready: $caller may call it"
