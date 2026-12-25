#!/usr/bin/env bash
# Upload the built release artifacts to the GitHub Release created by semantic-release.
# Usage: bash scripts/upload-release-assets.sh <semver-version>
# Requires the `gh` CLI and a token with contents:write (GH_TOKEN or GITHUB_TOKEN).
set -euo pipefail

version="${1:-}"
semver_re='^(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)(-[0-9A-Za-z.-]+)?(\+[0-9A-Za-z.-]+)?$'
if [[ -z "$version" || ! "$version" =~ $semver_re ]]; then
  echo "upload-release-assets: invalid or missing semver version: '$version'" >&2
  exit 1
fi

cd "$(dirname "$0")/.."

tag="v${version}"
jar="build/libs/lavainfused-${version}.jar"
sources_jar="build/libs/lavainfused-${version}-sources.jar"
sums="build/libs/SHA256SUMS.txt"

for artifact in "$jar" "$sources_jar" "$sums"; do
  if [[ ! -f "$artifact" ]]; then
    echo "upload-release-assets: expected artifact is missing: $artifact" >&2
    exit 1
  fi
done

gh release upload "$tag" "$jar" "$sources_jar" "$sums" --clobber
echo "upload-release-assets: uploaded $(basename "$jar"), $(basename "$sources_jar"), and SHA256SUMS.txt to release ${tag}"
