#!/usr/bin/env bash
set -euo pipefail

: "${RELEASE_TAG:?Missing release tag}"
: "${SIGNING_KEY:?Missing signing key}"
: "${CENTRAL_USERNAME:?Missing Central username}"
: "${CENTRAL_PASSWORD:?Missing Central password}"

umask 077
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
export GNUPGHOME="$work/gnupg"
mkdir -p "$GNUPGHOME"
printf '%s' "$SIGNING_KEY" | gpg --batch --import
if [[ $(gpg --batch --with-colons --list-secret-keys | grep -c '^sec:') != 1 ]]; then
  echo "Expected exactly one signing key." >&2
  exit 1
fi

python3 scripts/central-bundle.py sign central-input/central-staging.zip "${RELEASE_TAG#v}" "$work/bundle.zip"
token=$(printf '%s:%s' "$CENTRAL_USERNAME" "$CENTRAL_PASSWORD" | base64 -w 0)
echo "::add-mask::$token"
deployment=$(curl --fail-with-body --silent --show-error \
  --header "Authorization: Bearer $token" \
  --form "bundle=@$work/bundle.zip;type=application/octet-stream" \
  "https://central.sonatype.com/api/v1/publisher/upload?name=$RELEASE_TAG&publishingType=AUTOMATIC")
if [[ ! "$deployment" =~ ^[0-9a-fA-F-]{36}$ ]]; then
  echo "Unexpected response from Central: $deployment" >&2
  exit 1
fi
echo "Central deployment: $deployment"
for attempt in {1..120}; do
  status=$(curl --fail-with-body --silent --show-error --request POST \
    --header "Authorization: Bearer $token" \
    "https://central.sonatype.com/api/v1/publisher/status?id=$deployment")
  state=$(jq -r '.deploymentState' <<< "$status")
  echo "Central deployment state: $state"
  case "$state" in
    PUBLISHED) exit 0 ;;
    FAILED) jq '.errors' <<< "$status" >&2; exit 1 ;;
    PENDING|VALIDATING|VALIDATED|PUBLISHING) sleep 15 ;;
    *) echo "Unexpected deployment status." >&2; exit 1 ;;
  esac
done
echo "Deployment still pending. Check Central Portal before retrying." >&2
exit 1
