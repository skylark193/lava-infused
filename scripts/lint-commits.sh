#!/usr/bin/env bash
# Validate every non-merge commit in a range with the local commit-msg rules.
# Usage: bash scripts/lint-commits.sh <base-ref> [head-ref]
set -euo pipefail

cd "$(dirname "$0")/.."

base="${1:?usage: lint-commits.sh <base-ref> [head-ref]}"
head="${2:-HEAD}"

if ! git rev-parse --verify --quiet "${base}^{commit}" >/dev/null; then
  echo "lint-commits: base ref not found: $base" >&2
  exit 1
fi

tmp="$(mktemp)"
trap 'rm -f "$tmp"' EXIT
fail=0
count=0

while IFS= read -r sha; do
  [[ -z "$sha" ]] && continue
  count=$((count + 1))
  git log -1 --format=%B "$sha" > "$tmp"
  if ! .githooks/commit-msg "$tmp"; then
    echo "lint-commits: ${sha:0:12} failed validation" >&2
    fail=1
  fi
done < <(git rev-list --no-merges --reverse "${base}..${head}")

if [[ "$fail" -ne 0 ]]; then
  exit 1
fi

echo "lint-commits: validated ${count} commit(s) in ${base}..${head}"
