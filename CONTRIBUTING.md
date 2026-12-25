# Contributing to Lava-Infused

Thanks for considering a contribution! This project uses trunk-based
development, Conventional Commits, and a fully automated CI/release pipeline.

## Ground rules

- Be respectful and follow the [Code of Conduct](https://github.com/skylark193/lava-infused/blob/main/CODE_OF_CONDUCT.md).
- Never commit secrets, tokens, or credentials.
- By contributing, you agree that your contributions are licensed under the
  project's [MIT License](https://github.com/skylark193/lava-infused/blob/main/LICENSE).
- Disclose substantial AI assistance in your PR description; see the
  [AI Disclosure](https://github.com/skylark193/lava-infused/blob/main/AI_DISCLOSURE.md) for how this project handles AI-generated
  work.

## Workflow

1. **Fork or branch.** Use a short-lived branch from `main`, named
   `<type>/<short-kebab-slug>`:
   - `feat/lava-vein-blocks`
   - `fix/server-side-config-crash`
   - `docs/installation-troubleshooting`
   - `chore/update-neoforge`
2. **Enable local hooks once:** `git config core.hooksPath .githooks`.
   The hooks block direct commits to `main` and validate commit messages.
3. **Make focused commits** using Conventional Commits. Every commit needs a
   clear subject and an informative body describing what changed, why, and how
   it was verified.
4. **Run checks locally:**
   ```bash
   ./gradlew build
   mkdocs build --strict        # if you changed docs
   bash scripts/lint-commits.sh origin/main HEAD
   ```
5. **Open a pull request** against `main`. PR titles must use the Conventional
   Commit format because squash merges reuse the PR title as the commit
   subject.
6. **Wait for checks.** Required checks are `build`, `docs-build`, `lint`, and
   `dependency-review` (plus CodeQL when applicable). Trusted, non-draft PRs
   merge automatically once green.

## Commit format

```text
<type>(<optional-scope>)!: <imperative summary ≤ 72 characters>

Explain what changed, why it changed, and how it was verified.
```

| Type | Use for |
| --- | --- |
| `feat` | New user-facing feature (minor release) |
| `fix` | Bug fix (patch release) |
| `perf` | Performance improvement (patch release) |
| `refactor` | Code restructuring without behavior change |
| `docs` | Documentation only |
| `test` | Tests only |
| `build` | Build system or dependency changes |
| `ci` | CI/CD workflow changes |
| `chore` | Maintenance, tooling, or housekeeping |
| `style` | Formatting only |
| `revert` | Reverting a previous commit |

Add `!` after the type/scope (and a `BREAKING CHANGE:` footer) for breaking
changes.

## What to include in a PR

- A summary of the change and the motivation.
- Linked issues (`Closes #123`) where applicable.
- Testing performed (`./gradlew build`, `runClient`, `runServer`, docs build,
  etc.).
- Notes for reviewers: risks, follow-ups, or AI assistance details.
- Documentation updates in the same PR when behavior, commands, configuration,
  or structure change.
- For texture changes: confirm the PNGs were reviewed with the
  `texture-inspector` subagent or by a human.

## Code expectations

- Target **Java 25** and **NeoForge 26.1.2.130** APIs; avoid deprecated APIs.
- Keep common code side-safe for dedicated servers; never reference
  client-only classes from common code.
- Prefer NeoForge events, data attachments, capabilities, and data generation
  over mixins.
- Add JUnit 5 tests for pure logic under `src/test/java`.
- Do not edit `mod_version` in `gradle.properties` or `CHANGELOG.md`; both are
  managed by the release workflow.
- Keep `docs/` and `README.md` accurate.

## AI-assisted development

This repository is developed with Claude Code and project subagents. If you
use AI tools for a contribution:

- Follow the rules in [`CLAUDE.md`](https://github.com/skylark193/lava-infused/blob/main/CLAUDE.md), including mandatory subagent
  routing for builds, textures, complex diagnosis, documentation, Git/release
  operations, data generation, and milestone code reviews.
- Review all generated code and tests yourself.
- Mention substantial AI assistance in the PR description.

## Security

Do not report security vulnerabilities through public issues. See
[SECURITY.md](https://github.com/skylark193/lava-infused/blob/main/SECURITY.md).
