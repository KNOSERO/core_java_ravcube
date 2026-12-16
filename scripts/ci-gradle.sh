#!/usr/bin/env bash

set -uo pipefail

log="$(mktemp)"
trap 'rm -f "$log"' EXIT

for delay in 10 30 60 0; do
  ./gradlew --no-daemon "$@" 2>&1 | tee "$log"
  status=${PIPESTATUS[0]}
  if (( status == 0 )); then
    exit 0
  fi

  if (( delay == 0 )) || ! grep -Eq 'Received status code (429|502|503|504) from server' "$log"; then
    exit "$status"
  fi

  echo "Gradle dependency server temporarily unavailable. Retrying in $delay seconds." >&2
  sleep "$delay"
done

exit 1
