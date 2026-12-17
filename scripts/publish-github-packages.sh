#!/usr/bin/env bash

set +e
set -uo pipefail
log=$(mktemp)
completed=$(mktemp)
verified=$(mktemp)
trap 'rm -f "$log" "$completed" "$verified"' EXIT

for delay in 15 45 90 0; do
  exclusions=()
  while IFS= read -r task; do
    exclusions+=(-x "$task")
  done < "$completed"

  ./gradlew --parallel --max-workers=2 --build-cache --no-configuration-cache --console=plain --continue \
    "-Dorg.gradle.internal.http.connectionTimeout=60000" \
    "-Dorg.gradle.internal.http.socketTimeout=180000" \
    publishAllPublicationsToGitHubPackagesRepository \
    "-PreleaseVersion=$RELEASE_VERSION" "${exclusions[@]}" 2>&1 | tee "$log"
  status=${PIPESTATUS[0]}
  if (( status == 0 )); then
    exit 0
  fi

  # Keep successful publication tasks out of subsequent attempts.
  sed -nE 's/^> Task (:[^[:space:]]*:publish[^[:space:]]*PublicationToGitHubPackagesRepository)( (UP-TO-DATE|FROM-CACHE))?$/\1/p' \
    "$log" >> "$completed"
  while IFS= read -r task; do
    if ! grep -Fqx "> Task $task FAILED" "$log"; then
      echo "$task"
    fi
  done < "$completed" | sort -u > "$verified"
  cp "$verified" "$completed"
  if (( delay == 0 )) || ! grep -Eiq \
    'read timed out|connect timed out|connection (reset|timed out)|remote host terminated the handshake|received status code (429|500|502|503|504)' "$log"; then
    exit "$status"
  fi
  echo "GitHub Packages unavailable. Retrying in $delay seconds." >&2
  sleep "$delay"
done

