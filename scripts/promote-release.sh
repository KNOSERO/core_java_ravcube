#!/usr/bin/env bash

set -euo pipefail

archive="jcube-${RELEASE_TAG#v}.tar.gz"
ready=false
for attempt in $(seq 1 90); do
  if release=$(gh release view "$RELEASE_TAG" --json isDraft,assets 2>/dev/null) &&
    jq -e --arg archive "$archive" \
      '(.isDraft == false) and any(.assets[]; .name == $archive)' <<< "$release" > /dev/null; then
    ready=true
    break
  fi
  sleep 15
done
if [[ "$ready" != true ]]; then
  echo "Release publication did not finish. Check the release branch workflow." >&2
  exit 1
fi
latest=$(gh api --paginate --slurp "repos/$GITHUB_REPOSITORY/releases?per_page=100" |
  python3 scripts/release-version.py latest "$RELEASE_TAG")
gh release edit "$RELEASE_TAG" --prerelease=false --latest="$latest"
