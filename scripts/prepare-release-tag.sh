#!/usr/bin/env bash

set -euo pipefail

if [[ -n "${REQUESTED_TAG:-}" ]]; then
  if [[ ! "$REQUESTED_TAG" =~ ^v[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
    echo "Invalid release tag: $REQUESTED_TAG" >&2
    exit 1
  fi
  if ! git rev-parse --verify "refs/tags/$REQUESTED_TAG^{commit}" > /dev/null; then
    echo "Release tag does not exist: $REQUESTED_TAG" >&2
    exit 1
  fi
  echo "tag=$REQUESTED_TAG" >> "$GITHUB_OUTPUT"
  echo "commit=$(git rev-parse "refs/tags/$REQUESTED_TAG^{commit}")" >> "$GITHUB_OUTPUT"
  exit 0
fi

branch=${GITHUB_REF_NAME:-}
if [[ ! "$branch" =~ ^release/[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
  echo "Invalid release branch: $branch" >&2
  exit 1
fi

tag=$(python3 scripts/release-version.py create "$branch")
echo "tag=$tag" >> "$GITHUB_OUTPUT"
echo "commit=$(git rev-parse "refs/tags/$tag^{commit}")" >> "$GITHUB_OUTPUT"
