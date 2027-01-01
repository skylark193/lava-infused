# Automation Reference

This repository aims to run its GitHub workflow with minimal manual input. The tables below describe what happens automatically and how to recover if something needs a nudge.

## Workflows

| Workflow | File | Triggers | What it does |
|----------|------|----------|--------------|
| CI | `.github/workflows/ci.yml` | Push to `main`, pull requests, manual dispatch | Builds the mod headlessly, validates PR titles/branches, auto-merges eligible PRs, and publishes releases |
| Docs | `.github/workflows/docs.yml` | Docs-related pushes/PRs, manual dispatch | Builds MkDocs in strict mode on PRs; deploys GitHub Pages from `main` |
| Dependabot | `.github/dependabot.yml` | Weekly | Opens grouped GitHub Actions updates and Gradle dependency/wrapper updates |

## Pull request flow

1. `build` compiles the mod (`./gradlew build --no-daemon`) and uploads the JAR artifact.
2. `pr-meta` verifies the PR title uses Conventional Commits and the branch matches `<type>/<kebab-case-summary>` (Dependabot branches are exempt).
3. When the PR has the `automerge` label (or was opened by Dependabot), `auto-merge` waits for both jobs above, squash-merges the PR through the GitHub API, and dispatches `ci.yml` and `docs.yml` on `main`.
   - GitHub suppresses `push` events from merges performed with `GITHUB_TOKEN`, so these explicit dispatches are required for post-merge automation.
4. The auto-merge job deletes the merged head branch after merging (manual UI merges use the repository's delete-branch-on-merge setting).

## Main-branch release flow

On every push to `main`, release workflow dispatch, or completed auto-merge:

1. `build` verifies the head commit.
2. `release` runs `prepare_release.py`:
   - First release publishes the declared `mod_version` (`0.1.0`).
   - Later releases compute the next Semantic Version from Conventional Commits since the latest `vX.Y.Z` tag: breaking → major, `feat` → minor, `fix`/`perf`/`revert` → patch. Docs/CI/chore commits alone do not create a release.
3. If a release is due, `publish_release.sh` refreshes `origin/main`, rebuilds the JAR, updates `gradle.properties` and `CHANGELOG.md`, commits `chore(release): vX.Y.Z [skip ci]`, and pushes the commit and tag atomically (up to three attempts if `main` moves concurrently).
4. A GitHub Release is created with the JAR attached and generated notes; the docs workflow is dispatched so the changelog page updates.

## Documentation flow

- On pull requests touching docs sources, MkDocs runs `mkdocs build --strict` — warnings fail the check.
- On `main`, the built site is uploaded as a Pages artifact and deployed to <https://skylark193.github.io/lava-infused/>.
- The changelog, AI disclosure, and license pages include the repository root files via MkDocs snippets, so they stay in sync with `CHANGELOG.md`, `AI_DISCLOSURE.md`, and `LICENSE`.

## Manual recovery commands

All recovery commands can be run with the [`gh` CLI](https://cli.github.com/) from this repository:

```bash
# Re-run main build + release automation (safe if no release is due)
gh workflow run ci.yml --ref main

# Rebuild and redeploy the documentation site
gh workflow run docs.yml --ref main

# Inspect recent runs and failures
gh run list --limit 10
gh run view <run-id> --log-failed

# Check the latest release and assets
gh release view --repo skylark193/lava-infused

# Manually merge a PR (prefer the automerge label so post-merge dispatches run)
gh pr merge --squash <pr-number>
```

After merging a PR manually with your own GitHub token, `push` events trigger the regular workflows automatically. Only merges made with `GITHUB_TOKEN` need explicit workflow dispatches.

## Repository settings expected by automation

- Squash merges only; merge commits and rebase merges disabled.
- Auto-merge and "automatically delete head branches" enabled.
- `main` protected against force pushes and deletions, with linear history required.
- GitHub Pages configured with `build_type=workflow`.
- Actions workflow permissions set to read/write with PR approval allowed (workflows still declare least-privilege `permissions` per job).
- Labels: `automerge` (opt-in automatic squash merge) and `dependencies` (Dependabot).
