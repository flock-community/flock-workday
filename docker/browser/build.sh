#!/usr/bin/env bash
# Builds and pushes the base image of the browser service (docker/browser/Dockerfile) when the registry does not hold it yet, and
# prints its name for -Djib.from.image. The tag is the hash of the Dockerfile and the month: a changed Dockerfile or
# a new month builds a new image, with the Chrome of that month.
set -euo pipefail

repository="${1:-eu.gcr.io/flock-community/flock-eco-workday-base}"
dir="$(cd "$(dirname "$0")" && pwd)"
image="$repository:$(sha256sum "$dir/Dockerfile" | cut -c1-12)-$(date -u +%Y%m)"

if ! docker manifest inspect "$image" > /dev/null 2>&1; then
  docker build --pull --platform linux/amd64 --tag "$image" "$dir" >&2
  docker push "$image" >&2
fi
echo "$image"
