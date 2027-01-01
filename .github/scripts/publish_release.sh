#!/usr/bin/env bash
# Publish an automated release on main.
#
# Recomputes the next version from the latest origin/main on every attempt so
# that concurrent merges cannot leave the release commit/tag stale. The version
# commit and tag are pushed atomically, then a GitHub Release is created with
# the built JAR attached. Exits 0 without building when there is nothing to
# release.
set -euo pipefail

ATTEMPTS="${RELEASE_ATTEMPTS:-3}"

for ((attempt = 1; attempt <= ATTEMPTS; attempt++)); do
  echo "Release attempt ${attempt}/${ATTEMPTS}"

  git fetch --force --tags origin main
  git reset --hard origin/main

  output_file="$(mktemp)"
  GITHUB_OUTPUT="$output_file" python3 .github/scripts/prepare_release.py

  release="$(grep -E '^release=' "$output_file" | tail -1 | cut -d= -f2-)"
  version="$(grep -E '^version=' "$output_file" | tail -1 | cut -d= -f2-)"
  tag="$(grep -E '^tag=' "$output_file" | tail -1 | cut -d= -f2-)"
  rm -f "$output_file"

  if [[ "$release" != "true" ]]; then
    echo "No release required."
    exit 0
  fi

  ./gradlew build --no-daemon

  jar="build/libs/lavainfused-${version}.jar"
  if [[ ! -f "$jar" ]]; then
    echo "::error::Expected release JAR not found: ${jar}"
    exit 1
  fi

  git config user.name "github-actions[bot]"
  git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
  git add gradle.properties CHANGELOG.md

  if ! git diff --cached --quiet; then
    git commit -m "chore(release): v${version} [skip ci]" \
      -m "Automated release: updated mod_version in gradle.properties and CHANGELOG.md for v${version}."
  fi

  git tag -a "$tag" -m "Lava-Infused ${tag}"

  if git push --atomic origin "HEAD:main" "refs/tags/${tag}"; then
    gh release create "$tag" "$jar" \
      --title "Lava-Infused ${tag}" \
      --generate-notes \
      --verify-tag
    gh workflow run docs.yml --ref main
    echo "Published Lava-Infused ${tag} from ${tag}"
    exit 0
  fi

  echo "Push raced with new commits on main; retrying."
  git tag -d "$tag" >/dev/null 2>&1 || true
  git reset --hard origin/main
  sleep 2
done

echo "::error::Unable to publish release after ${ATTEMPTS} attempts."
exit 1
