# Contributing, Versioning, and Releases

## Before changing code

Read the [development guide](development.md) and the current [changelog](../CHANGELOG.md). Keep the README, user documentation, changelog policy, and development instructions synchronized with behavior that changes.

Do not describe planned content as already available. Player-facing documentation belongs in `docs/`; README links should make it discoverable without duplicating every detail.

## Branch and pull-request workflow

1. Create a `feature/<short-name>`, `fix/<short-name>`, or `chore/<short-name>` branch from `main`.
2. Keep changes focused and update affected documentation in the same change.
3. Run `clean build` with JDK 25 and all relevant headless tests before committing.
4. Open a pull request using a Conventional Commit title, for example `feat: add lava-infused copper tools`.
5. Complete the pull-request template with verification results and limitations.
6. Wait for the `build` and `pr-title` checks. `main` requires passing checks and linear, squash-merged history.

Normal development should not commit directly to `main`. Merged branches are deleted automatically. When all required CI checks pass on a pull request, merge it with `gh pr merge --squash` without asking for additional confirmation; stop only if a check fails or there is a merge conflict.

## Conventional Commit titles

The pull-request title becomes the squash commit and drives versioning:

| Change | PR title prefix | Release effect |
| --- | --- | --- |
| New backward-compatible feature or content | `feat:` | Minor version bump |
| Backward-compatible bug fix | `fix:` | Patch version bump |
| Performance improvement | `perf:` | Patch version bump |
| Incompatible change | Add `!`, such as `feat!:`, or include `BREAKING CHANGE:` | Major version bump |
| Documentation, tests, refactoring, CI, or maintenance | `docs:`, `test:`, `refactor:`, `ci:`, `chore:` | Categorized in release notes; does not independently require a feature release |

Use a concise lowercase summary after the prefix. Explain compatibility changes in the PR body and update the [compatibility guide](compatibility.md).

## Automated versioning and releases

`version.txt` is the canonical mod version. Release Please also maintains `.release-please-manifest.json` and `CHANGELOG.md`; do not manually bump these files for a normal release.

After a squash merge to `main`:

1. Release Please examines Conventional Commits since the previous release.
2. It creates or updates a release PR containing the next Semantic Version and generated changelog.
3. The release PR auto-merges after its required checks pass. Failed checks or a conflict stop the merge.
4. Merging the release PR creates a `vX.Y.Z` tag and GitHub Release.
5. The release workflow checks out that tag, verifies it against `version.txt`, runs a clean build, and attaches `lavainfused-X.Y.Z.jar` and `lavainfused-X.Y.Z.jar.sha256` to the release.

The repository's `RELEASE_PLEASE_TOKEN` secret allows release PRs to trigger checks and auto-merge. It must remain a repository secret and must never be printed or committed. Forks need their own appropriately scoped token for the same automation.

The initial `v1.0.0` release establishes the version baseline. Subsequent releases do not require manual version-file edits, tags, changelog generation, or asset uploads. If an asset upload fails, rerun the failed packaging job rather than creating a second version.

## CI and dependency automation

- The CI workflow builds and tests with JDK 25 on pull requests and pushes to `main`.
- Development jars are retained as GitHub Actions artifacts for 14 days.
- Release jars and checksums are attached permanently to their GitHub Releases.
- Dependabot opens weekly pull requests for GitHub Actions and Gradle dependency updates.
- CI does not replace relevant headless runtime tests or visual verification.

## Test and process requirements

Testing must be headless. Never launch a visible game client for development verification on the user's machine. Use Gradle tests, GameTests, a dedicated server, or genuinely headless automation as appropriate.

Stop every test server, launcher, watcher, and other process started for the change. Confirm that it exited, and stop any explicitly started Gradle daemon. A build reporting `NO-SOURCE` or a GameTest run with no tests must not be presented as a successful test suite.

AI-assisted contributions are covered by the [AI disclosure](../AI_DISCLOSURE.md) and must follow the same verification and documentation rules.
