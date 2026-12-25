# Releasing

Releases are fully automated by [semantic-release](https://semantic-release.gitbook.io/)
from [Conventional Commits](https://www.conventionalcommits.org/). There is no
manual version bump, changelog edit, or tag step.

## Version rules

| Commit type | SemVer effect |
| --- | --- |
| `feat` | minor (`1.0.0` → `1.1.0`) |
| `fix`, `perf`, `revert` | patch (`1.0.0` → `1.0.1`) |
| Any type with `!` or `BREAKING CHANGE:` footer | major (`1.0.0` → `2.0.0`) |
| `docs`, `style`, `refactor`, `test`, `build`, `ci`, `chore` | no release |

The first release-worthy commit on `main` triggers `v1.0.0`.

## What happens on a release

When a qualifying commit lands on `main` (for example, a merged `feat` or `fix`
PR), `.github/workflows/release.yml` runs:

1. Checks out full history and installs Java 25, Node 26, and npm dependencies.
2. Runs `npx semantic-release`, which:
   - determines the next version from commits since the last tag;
   - updates `CHANGELOG.md` (`@semantic-release/changelog`);
   - runs `node scripts/set-version.mjs <version>` to set `mod_version` in
     `gradle.properties`;
   - runs `bash scripts/build-release.sh <version>` which executes
     `./gradlew clean build`, verifies the JARs exist, and writes
     `build/libs/SHA256SUMS.txt`;
   - commits `CHANGELOG.md` and `gradle.properties` as
     `chore(release): v<version> [skip ci]` and pushes the commit and tags
     (`@semantic-release/git`);
   - creates the GitHub Release `v<version>` with generated release notes
     (`@semantic-release/github`);
   - uploads the release artifacts with
     `bash scripts/upload-release-assets.sh <version>`.

## Release assets

Each GitHub Release contains:

| Asset | Description |
| --- | --- |
| `lavainfused-<version>.jar` | Installable NeoForge mod JAR |
| `lavainfused-<version>-sources.jar` | Sources JAR |
| `SHA256SUMS.txt` | SHA-256 checksums for both JARs |

Downloads: <https://github.com/skylark193/lava-infused/releases/latest>

## Manual dry-run

The `Release` workflow supports manual dispatch with `dry_run: true`, which
runs semantic-release with `--dry-run` and does not commit, tag, or publish.
The dry-run log shows the version that would be released and the generated
notes.

Locally (with a configured `GITHUB_TOKEN` and git remote):

```bash
npm ci
npm run release:dry
```

## Concurrency and ordering

- The release workflow uses the concurrency group `release-main` with
  `cancel-in-progress: false`, so releases never overlap.
- Release commits are pushed by the GitHub Actions token and include
  `[skip ci]`; they do not trigger another CI or release run.
- The release commit is allowed through the `main` ruleset because the GitHub
  Actions integration is a pull-request-mode bypass actor for automated
  release commits.

## Troubleshooting

| Symptom | Cause and fix |
| --- | --- |
| Release workflow exits successfully without a release | No release-worthy commits since the last tag. Use `feat`/`fix`/breaking changes. |
| `build-release: gradle.properties mod_version (...) does not match` | `set-version.mjs` did not run or was skipped; re-run the workflow. |
| Verify JARs are missing | Inspect the `build` log in `scripts/build-release.sh`; the release stops before tagging if the build fails. |
| Tag or release already exists | semantic-release creates tags only once; delete the draft release/tag only as a last resort and re-run with full history. |
| Upload fails | Confirm `GITHUB_TOKEN` has `contents: write` and the release tag exists; re-run the workflow. |
