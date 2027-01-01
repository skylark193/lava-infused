# Contributing

## Development model

This project uses **trunk-based development**:

- `main` is the only long-lived branch and must always be buildable.
- Work happens on short-lived branches that are merged into `main` and deleted.
- Commits and pull request titles follow [Conventional Commits](https://www.conventionalcommits.org/).

## Branch naming

Use the format `<type>/<kebab-case-summary>`:

| Prefix | Use for |
|--------|---------|
| `feat/` | New features or gameplay content |
| `fix/` | Bug fixes |
| `docs/` | Documentation-only changes |
| `refactor/` | Code restructuring without behavior changes |
| `perf/` | Performance improvements |
| `test/` | Tests |
| `build/` | Build system or dependency changes |
| `ci/` | GitHub Actions and automation |
| `chore/` | Maintenance tasks |
| `revert/` | Reverts |

Examples: `feat/lava-core-blocks`, `fix/server-sync-crash`, `docs/installation-notes`.

## Commit messages

Every commit must include an informative description of what it contains:

```text
<type>(<optional scope>): <short summary>

<optional body explaining what changed and why>
```

Examples:

```text
feat(blocks): add lava-infused ore and deepslate variant

Adds the first two blocks, their block items, loot tables, and
data-generated models and recipes.
```

```text
fix: prevent null block entity when loading older saves
```

Types that trigger releases:

- `feat` → minor version bump
- `fix`, `perf`, `revert` → patch version bump
- A `!` after the type/scope or a `BREAKING CHANGE:` footer → major version bump
- `docs`, `chore`, `ci`, `build`, `refactor`, `test`, `style` → no release by themselves

## Pull requests

1. Create a short-lived branch using the naming convention above.
2. Commit with Conventional Commit messages.
3. Open a pull request with a Conventional Commit title.
4. CI builds the project and validates the pull request title and branch name.
5. Add the `automerge` label to squash-merge automatically once CI and validation pass. The auto-merge job also starts main-branch CI/release and docs deployment after merging.
6. Branches are deleted automatically after merge.

Dependabot pull requests use the same automatic merge path. You can also merge a pull request manually with `gh pr merge --squash`; direct pushes to `main` by the maintainer trigger CI, release, and docs automation normally.

## Releases

Releases are fully automated on `main`:

1. CI verifies the build.
2. The release job inspects Conventional Commits since the last `vX.Y.Z` tag and determines the next version (the first release publishes the declared `0.1.0`).
3. It updates `gradle.properties` (`mod_version`) and `CHANGELOG.md`, builds the mod JAR, commits with `chore(release): vX.Y.Z [skip ci]`, and pushes the commit and tag atomically (retrying if `main` advanced concurrently).
4. It publishes a GitHub Release with the JAR attached and triggers a docs rebuild.
5. Auto-merged pull requests dispatch the main-branch CI/release and docs workflows explicitly, because merges performed with `GITHUB_TOKEN` do not emit `push` events to other workflows.

To see the current automation status, check the [Actions tab](https://github.com/skylark193/lava-infused/actions). See the [Automation Reference](automation.md) for workflow details, repository settings, and recovery commands.

## Documentation

- Update `docs/` whenever user-facing behavior, setup, or development steps change.
- Preview locally with `mkdocs serve`; verify with `mkdocs build --strict`.
- Documentation deploys automatically to GitHub Pages after changes land on `main`.

## License and AI disclosure

By contributing, you agree that your contributions are licensed under the [MIT License](license.md). See the [AI Disclosure](ai-disclosure.md) for how AI-assisted contributions are handled.
