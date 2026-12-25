#!/usr/bin/env bash
# Build the release JARs for a semantic-release version and write checksums.
# Usage: bash scripts/build-release.sh <semver-version>
set -euo pipefail

version="${1:-}"
semver_re='^(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)(-[0-9A-Za-z.-]+)?(\+[0-9A-Za-z.-]+)?$'
if [[ -z "$version" || ! "$version" =~ $semver_re ]]; then
  echo "build-release: invalid or missing semver version: '$version'" >&2
  exit 1
fi

cd "$(dirname "$0")/.."

prop_version="$(sed -nE 's/^mod_version=(.*)$/\1/p' gradle.properties | head -n 1)"
if [[ "$prop_version" != "$version" ]]; then
  echo "build-release: gradle.properties mod_version ($prop_version) does not match release version ($version)" >&2
  exit 1
fi

./gradlew clean build --console=plain --stacktrace

jar="build/libs/lavainfused-${version}.jar"
sources_jar="build/libs/lavainfused-${version}-sources.jar"

for artifact in "$jar" "$sources_jar"; do
  if [[ ! -f "$artifact" ]]; then
    echo "build-release: expected artifact is missing: $artifact" >&2
    exit 1
  fi
done

(
  cd build/libs
  sha256sum "lavainfused-${version}.jar" "lavainfused-${version}-sources.jar" > SHA256SUMS.txt
  cat SHA256SUMS.txt
)

echo "build-release: built $(basename "$jar") and $(basename "$sources_jar") for v${version}"
