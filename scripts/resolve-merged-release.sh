#!/usr/bin/env bash

set -euo pipefail

pulls=$(gh api "repos/$GITHUB_REPOSITORY/commits/$GITHUB_SHA/pulls")
release=$(jq -c --arg sha "$GITHUB_SHA" --arg repo "$GITHUB_REPOSITORY" '
  [.[] | select(.merged_at != null and .base.ref == "master"
    and .merge_commit_sha == $sha and .head.repo.full_name == $repo
    and (.head.ref | startswith("release/")))] | first // empty
' <<< "$pulls")
if [[ -z "$release" ]]; then
  echo "No merged release pull request for this push."
  exit 0
fi
branch=$(jq -r '.head.ref' <<< "$release")
commit=$(jq -r '.head.sha' <<< "$release")
tag=$(python3 scripts/release-version.py resolve "$branch" "$commit")
echo "tag=$tag" >> "$GITHUB_OUTPUT"

