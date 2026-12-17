#!/usr/bin/env bash

set -euo pipefail

if [[ -n "${REQUESTED_TAG:-}" ]]; then
  if [[ ! "$REQUESTED_TAG" =~ ^v[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
    echo "Invalid release tag: $REQUESTED_TAG" >&2
    exit 1
  fi
  commit=$(git rev-parse --verify "refs/tags/$REQUESTED_TAG^{commit}")
  if ! git merge-base --is-ancestor "$commit" HEAD; then
    echo "Tag $REQUESTED_TAG is not merged into master." >&2
    exit 1
  fi
  echo "tag=$REQUESTED_TAG" >> "$GITHUB_OUTPUT"
  exit 0
fi

pulls=$(gh api "repos/$GITHUB_REPOSITORY/commits/$GITHUB_SHA/pulls")
branch=$(jq -r --arg sha "$GITHUB_SHA" --arg repo "$GITHUB_REPOSITORY" '
  [.[] | select(.merged_at != null and .base.ref == "master"
    and .merge_commit_sha == $sha and .head.repo.full_name == $repo
    and (.head.ref | startswith("release/")))] | first | .head.ref // empty
' <<< "$pulls")

if [[ -z "$branch" ]]; then
  echo "No release branch merged into master."
  exit 0
fi

tag=$(python3 scripts/release-version.py create "$branch")
echo "tag=$tag" >> "$GITHUB_OUTPUT"
