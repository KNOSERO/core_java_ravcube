#!/usr/bin/env bash

set -euo pipefail

version=${RELEASE_TAG#v}
archive="jcube-$version.tar.gz"
if release=$(gh release view "$RELEASE_TAG" --json assets); then
  jq -e --arg archive "$archive" 'any(.assets[]; .name == $archive)' <<< "$release" > /dev/null || {
    echo "Existing release is missing $archive; recover the partial release first." >&2
    exit 1
  }
  gh release edit "$RELEASE_TAG" --prerelease=false
  echo "GitHub Release already exists."
  exit 0
fi

cd source
export RELEASE_VERSION="$version"
bash "$GITHUB_WORKSPACE/scripts/ci-gradle.sh" assemble "-PreleaseVersion=$version"
bash "$GITHUB_WORKSPACE/scripts/publish-github-packages.sh"

mkdir -p dist
while IFS= read -r -d '' jar; do
  module="${jar%/build/libs/*}"
  name="${module//\//-}"
  cp "$jar" "dist/${name}-${version}.jar"
done < <(find lib test -type f -path "*/build/libs/*-${version}.jar" -print0)
test -n "$(find dist -name '*.jar' -print -quit)"
tar -czf "$archive" -C dist .
gh release create "$RELEASE_TAG" "$archive" --verify-tag --title "$RELEASE_TAG" --generate-notes
