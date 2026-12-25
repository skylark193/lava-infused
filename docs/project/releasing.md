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
PR), `.github/workflows/release.yml` runs from the push event, or is dispatched
by `auto-merge.yml` when the merge itself was performed with `GITHUB_TOKEN`
(such merges do not emit `push` events):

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
     (`@semantic-release/git`) over SSH using the release deploy key
     (`RELEASE_DEPLOY_KEY` secret, a `DeployKey` bypass actor on the `main`
     and tag rulesets);
   - creates the GitHub Release `v<version>` with generated release notes
     (`@semantic-release/github`);
   - uploads the release artifacts with
     `bash scripts/upload-release-assets.sh <version>`.
3. Dispatches `docs.yml` when the release commit is tagged, so the published
   site picks up the new `CHANGELOG.md` and version even though the release
   commit carries `[skip ci]`.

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

## Release tooling dependencies

The private npm package in `package.json` exists only for semantic-release.
`@semantic-release/npm` is not configured in `.releaserc.json`: the mod is not
published to npm, and releases are built and attached to GitHub Releases by
`@semantic-release/exec`. semantic-release nevertheless declares
`@semantic-release/npm` as a dependency, which would install the full npm CLI
and its bundled packages (flagged by `npm audit`, including packages with no
patched release yet).

To keep the release toolchain free of those vulnerabilities without forking
semantic-release, `devDependencies` points `@semantic-release/npm` at the
local no-op stub in
[`vendor/semantic-release-npm-stub/`](https://github.com/skylark193/lava-infused/tree/main/vendor/semantic-release-npm-stub).
Its version matches semantic-release's dependency range (`^14.0.0`) so npm
deduplicates it in place of the registry package. If a semantic-release update
raises that range, bump the stub version to match; otherwise npm installs the
registry plugin alongside the stub and the CI audit fails. The stub throws if
it is ever imported, so adding the npm plugin to `.releaserc.json` fails loudly
instead of silently doing nothing.

`npm ci && npm audit --audit-level=moderate` (also enforced by CI) must stay
clean. Remove the stub and the `devDependencies` entry only when
semantic-release stops depending on `@semantic-release/npm`, or if this
project starts publishing to npm.

## Concurrency and ordering

- The release workflow uses the concurrency group `release-main` with
  `cancel-in-progress: false`, so releases never overlap.
- Release commits are pushed with the repository's SSH deploy key and include
  `[skip ci]`; they do not trigger another CI or release run.
- The release commit and tag are allowed through the rulesets because the
  deploy key is a `DeployKey` bypass actor. GitHub does not allow the GitHub
  Actions app as a bypass actor on personal-account repositories, so a plain
  `GITHUB_TOKEN` push would be rejected by the `main` ruleset.
- The deploy key is created once during repository setup with write access and
  its private half is stored only as the `RELEASE_DEPLOY_KEY` Actions secret.
  Rotate it by adding a new deploy key and secret, then deleting the old key.

## Troubleshooting

| Symptom | Cause and fix |
| --- | --- |
| Release workflow exits successfully without a release | No release-worthy commits since the last tag. Use `feat`/`fix`/breaking changes. |
| `build-release: gradle.properties mod_version (...) does not match` | `set-version.mjs` did not run or was skipped; re-run the workflow. |
| Verify JARs are missing | Inspect the `build` log in `scripts/build-release.sh`; the release stops before tagging if the build fails. |
| Tag or release already exists | semantic-release creates tags only once; delete the draft release/tag only as a last resort and re-run with full history. |
| Push rejected by ruleset (`GH013` / protected branch) | The checkout is not using the deploy key; confirm the `RELEASE_DEPLOY_KEY` secret exists and matches a write deploy key on the repository (`scripts/configure-github.sh` restores missing setup). |
| Upload fails | Confirm `GITHUB_TOKEN` has `contents: write` and the release tag exists; re-run the workflow. |
