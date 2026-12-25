# Repository Automation

Lava-Infused is designed for **trunk-based development** with automated checks,
merges, releases, and documentation deployment. Human interaction with GitHub
is only required for decisions that cannot be automated.

## Branching model

```text
main ──●───────────────●──────────────●─────────────●──►  (protected, always releasable)
        \             / \            / \           /
         ●───●───●───●   ●───●──●───●   ●───●───●        short-lived branches
         feat/...        fix/...         chore/...
```

- `main` is the only long-lived branch and is protected by a repository ruleset.
- Work happens on short-lived branches named
  `<type>/<short-kebab-slug>` (for example `feat/lava-vein-blocks`,
  `fix/dedicated-server-crash`, `chore/bump-gradle`).
- Pull requests are merged with **squash** merges, giving a linear history on
  `main`. Head branches are deleted after merge.
- Direct pushes to `main` are blocked for the maintainer. Only the automated
  release commit (pushed by semantic-release through the repository's release
  deploy key, a `DeployKey` bypass actor) may bypass the pull-request rule.

## Commit and PR conventions

Commits follow [Conventional Commits](https://www.conventionalcommits.org/):

```text
<type>(<optional-scope>)!: <imperative summary ≤ 72 chars>

What changed, why it changed, and how it was verified.
```

- Allowed types: `feat`, `fix`, `docs`, `style`, `refactor`, `perf`, `test`,
  `build`, `ci`, `chore`, `revert`.
- A non-empty, informative body is mandatory for every commit.
- PR titles follow the same Conventional Commit format because squash commits
  use the PR title as their subject.
- Local rules live in `.githooks/commit-msg`; CI enforces them with
  `scripts/lint-commits.sh` and validates PR titles in `pr-lint.yml`.

## Workflows

| Workflow | Trigger | Purpose |
| --- | --- | --- |
| `ci.yml` | `pull_request` → `main`, `push` → `main`, manual | Required `build` job (Java 25, `./gradlew build`, release tooling `npm audit`), required `docs-build` job (`mkdocs build --strict`), dependency review on PRs, wrapper validation |
| `pr-lint.yml` | `pull_request` events | Validates PR title and every commit message in the PR |
| `codeql.yml` | `push`/`pull_request` → `main`, weekly schedule | CodeQL analysis for Java |
| `scorecard.yml` | weekly schedule, `push` → `main` | OpenSSF Scorecard supply-chain analysis |
| `auto-merge.yml` | `pull_request`, `pull_request_review`, `workflow_run`, manual | Arms auto-merge and squash-merges trusted PRs when required checks pass; dispatches Docs and Release after merges performed with `GITHUB_TOKEN` |
| `release.yml` | `push` → `main`, `workflow_dispatch`, manual (with dry-run option) | Runs semantic-release: version, changelog, tag, GitHub Release, JAR upload; dispatches Docs after a release commit |
| `docs.yml` | `push` → `main`, `workflow_dispatch`, manual | Builds MkDocs Material and deploys to GitHub Pages |
| `labeler.yml` | `pull_request_target` events | Applies path-based labels from `.github/labeler.yml` (requires the repository Actions policy below) |
| Dependabot | schedule | Weekly updates for GitHub Actions, Gradle dependencies, pip docs requirements, and npm release tooling |

## Required checks and ruleset

The `main` branch ruleset enforces:

- Pull request before merging (0 required human approvals; squash merges only)
- Required status checks: `build`, `docs-build`, `lint`, `dependency-review`
- Linear history, no force pushes, no branch deletion
- Bypass: the repository's release deploy key (`DeployKey` bypass, used by
  `release.yml` for the automated release commit and tag) and repository
  admins, who must still use pull requests (bypass mode `pull_request`)

> GitHub does not allow the GitHub Actions app to be a ruleset bypass actor on
> repositories owned by a personal account (the API rejects it with a 422
> error). The release workflow therefore pushes the release commit and tag
> over SSH with a dedicated write deploy key stored as the
> `RELEASE_DEPLOY_KEY` Actions secret, and `DeployKey` is the bypass actor.

> GitHub also blocks `pull_request_target` by default on public repositories
> (`startup_failure` with a policy annotation). An active repository Actions
> policy allows the event only for `.github/workflows/labeler.yml`, which
> never checks out pull request code.

All of these repository settings, rulesets, the Actions policy, labels,
topics, Pages, security features, and the release deploy key/secret are
applied by the idempotent [`scripts/configure-github.sh`](https://github.com/skylark193/lava-infused/blob/main/scripts/configure-github.sh)
script through the GitHub API.

> Required check names match the job names in the workflow files. If a job is
> renamed, update the ruleset in the same change.

## Automated merge policy

The `auto-merge.yml` workflow merges PRs with a **squash** merge as soon as
the ruleset requirements are met, only for PRs that meet all of these
conditions:

- The PR is not a draft.
- The head branch lives in this repository (not a fork).
- The PR targets `main`.
- The author is one of the trusted accounts: the repository owner, the release
  automation bot (`github-actions[bot]`), `dependabot[bot]`, or `release-please[bot]`.
- The PR carries the `automerge` label, or was opened by the owner,
  `github-actions[bot]`, `dependabot[bot]`, or `release-please[bot]`.

Untrusted or fork PRs never auto-merge; they wait for human review.

When a PR matches, the workflow arms GitHub auto-merge, tries to merge it
immediately, and polls until the remaining required checks finish (a later
`workflow_run` event starts a fresh attempt if it times out). After a
successful merge it deletes the head branch (for same-repository branches)
and ensures the post-merge workflows run.

Merges performed with the repository `GITHUB_TOKEN` do not emit `push`
events, so the push-triggered Docs and Release workflows would not start.
The auto-merge workflow therefore dispatches `docs.yml` and `release.yml`
with `workflow_dispatch` after such merges, skipping a workflow when a
non-pull-request run already exists for the merge commit (for example, a
merge performed by the maintainer). `workflow_dispatch` runs always start,
even when triggered with `GITHUB_TOKEN`.

## Release automation

Releases are produced by [semantic-release](https://semantic-release.gitbook.io/)
on every push to `main` (see [Releasing](releasing.md) for details):

1. Analyze commits since the last tag and choose the next SemVer version.
2. Update `CHANGELOG.md` and `gradle.properties` (`mod_version`).
3. Build and test the mod JARs (`./gradlew clean build`), then write
   `build/libs/SHA256SUMS.txt`.
4. Push the release commit (`chore(release): vX.Y.Z [skip ci]`) and tags.
5. Create a GitHub Release with generated notes.
6. Upload `lavainfused-X.Y.Z.jar`, `lavainfused-X.Y.Z-sources.jar`, and
   `SHA256SUMS.txt` to the release.
7. Dispatch `docs.yml` so the site reflects the release commit's updated
   changelog and version.

Commits that do not warrant a release (`docs`, `ci`, `chore`, `test`, `build`,
`style`, `refactor`) produce no tag and no release.

## Documentation automation

- `docs.yml` builds the MkDocs Material site with `mkdocs build --strict` and
  deploys it through GitHub Pages Actions artifacts on every push to `main`,
  and when dispatched by `auto-merge.yml` or `release.yml` (merges and release
  commits made with `GITHUB_TOKEN` / `[skip ci]` do not trigger `push`
  workflows).
- The site is dark-mode aware (follows the visitor's system preference) with a
  manual toggle.
- Documentation pages that mirror repository files use the
  `mkdocs-include-markdown-plugin`, keeping `CHANGELOG.md`, `AI_DISCLOSURE.md`,
  `LICENSE`, `CONTRIBUTING.md`, `SECURITY.md`, and `CODE_OF_CONDUCT.md` in sync
  automatically.
- PRs that change behavior, configuration, commands, or structure must update
  the relevant `docs/` page in the same PR; CI fails on broken links or
  warnings.

## Security automation

- **CodeQL** scans Java on pushes, pull requests, and a weekly schedule.
- **OpenSSF Scorecard** runs weekly and publishes results to code scanning.
- **Dependabot** keeps GitHub Actions, Gradle, pip, and npm dependencies fresh; CI audits the npm release tooling so advisories fail the required `build` check.
- **Dependency review** blocks PRs that introduce known-vulnerable dependencies.
- **Private vulnerability reporting** is enabled for this repository; see
  [Security](security.md).

## What still needs a human

The pipeline is designed so that routine development needs no GitHub UI work:
Claude Code (or a developer) creates a branch, commits, pushes, opens a PR,
and merging/releases/docs happen automatically. Human action is only needed
for:

- Approving architectural direction or product decisions.
- Reviewing fork PRs or security reports.
- Rotating secrets or changing repository administration settings that the
  automation token cannot change.

## Claude Code routing

AI agents follow the mandatory rules in
[`CLAUDE.md`](https://github.com/skylark193/lava-infused/blob/main/CLAUDE.md):

| Task | Subagent | Model alias |
| --- | --- | --- |
| PNG texture visual inspection | `texture-inspector` | `cc-vision` |
| Gradle builds, tests, and noisy CLI logs | `build-runner` | `cc-subagent` |
| Complex multi-file architecture and repeated-failure diagnosis (>2 attempts) | `crash-architect` | `cc-architect` |
| Documentation (`docs`/MkDocs/README/changelog) updates | `docs-maintainer` | `cc-subagent` |
| Trunk-based Git, informative commits, SemVer tagging, PRs, gh CI/release status | `git-release-manager` | `cc-subagent` |
| DataGen providers/generated JSON assets | `datagen-specialist` | `cc-workhorse` |
| Milestone/pre-release read-only audits only at milestone boundaries | `code-reviewer` | `cc-architect` |
