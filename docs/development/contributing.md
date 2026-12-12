# Contributing

## Branching Model

| Branch Type | Prefix | Purpose |
|-------------|--------|---------|
| Feature | `feat/` | New gameplay content, systems |
| Bug Fix | `fix/` | Bug fixes, regressions |
| Documentation | `docs/` | Documentation-only changes |
| Refactor | `refactor/` | Code restructuring, no behavior change |
| Chore | `chore/` | Build, deps, tooling, CI |

**Branch naming**: `<type>/<short-description>` (kebab-case)

Examples:
- `feat/lava-infused-sword`
- `fix/creative-tab-position`
- `docs/architecture-overview`

## Commit Convention

**Conventional Commits** (strict):

```
<type>(<scope>): <subject>

<body>

<footer>
```

### Types

| Type | Description |
|------|-------------|
| `feat` | New feature for users |
| `fix` | Bug fix for users |
| `docs` | Documentation only |
| `refactor` | Code change, no behavior change |
| `perf` | Performance improvement |
| `test` | Adding/updating tests |
| `chore` | Build, deps, tooling |
| `style` | Formatting, no logic change |
| `ci` | CI/CD changes |

### Scope

Use the module or system affected: `creative-tab`, `build`, `datagen`, `docs`, `ci`, `deps`.

### Examples

```
feat(creative-tab): add lava-infused sword to tab

Adds LavaInfusedSword item and registers it in the creative tab displayItems callback.

Closes #12
```

```
fix(build): update ModDevGradle to 2.0.149

Resolves compatibility issue with NeoForge 26.1.2.130.
```

```
docs(architecture): document creative tab registration flow
```

## Pull Requests

### Before Opening

1. **Sync with main** — Rebase or merge latest `main`
2. **Run checks** — `./gradlew check --no-daemon` passes
3. **Update docs** — If behavior changes, update relevant `.md` files
4. **Update nav** — If adding/removing doc pages, update `mkdocs.yml` nav
5. **Update CLAUDE.md** — If project facts change, update memory

### PR Requirements

- **Title**: Conventional Commit format (matches first commit or squash summary)
- **Description**: What, why, testing done
- **Linked Issue**: `Closes #<num>` or `Refs #<num>`
- **No merge commits** — Squash and merge only

### Review Checklist

- [ ] Code compiles (`./gradlew compileJava --no-daemon`)
- [ ] Tests pass (`./gradlew test --no-daemon`)
- [ ] Docs updated (nav, content, CLAUDE.md if needed)
- [ ] No unintended files (`.class`, `build/`, `run/`, IDE files)
- [ ] Commit history clean (squash fixups)

## Documentation Standards

### When to Update Docs

| Change | Docs to Update |
|--------|----------------|
| New block/item | `features/overview.md`, `getting-started/installation.md` |
| New config option | `getting-started/configuration.md` |
| New data generation | `development/building.md`, `development/architecture.md` |
| New dependency | `development/building.md`, `architecture.md` |
| Version bump | `index.md`, `mkdocs.yml` (if version in nav) |
| New doc page | `mkdocs.yml` nav, index.md quick links |

### Writing Style

- **Truthful & specific** — No placeholder/TODO content in merged docs
- **Version-specific** — Reference MC 26.1.2, NeoForge 26.1.2.130, Java 25
- **No invented gameplay** — Document only what exists in code
- **Admonitions** — Use `!!! info/warning/danger` for notable states

### Regenerating Content

After doc changes:

```bash
# Verify MkDocs build (Windows)
.venv/Scripts/mkdocs build --strict --quiet

# Verify MkDocs build (POSIX: Git Bash, WSL, Linux, macOS)
.venv/bin/mkdocs build --strict --quiet
```

## Code Style

- **Java**: Standard Java conventions (no formatter plugin configured)
- **Gradle**: Kotlin DSL (`.gradle.kts`) preferred for new files
- **TOML**: `neoforge.mods.toml` template only
- **JSON**: 2-space indent, trailing commas not allowed

## Testing

- **Unit tests**: Place in `src/test/java/...`
- **GameTest**: Use `gameTestServer` run config
- **Run single test**: `./gradlew test --tests com.skylark193.lavainfused.MyTest --no-daemon`

## Releases

See [Releases](releases.md) for versioning, tagging, and publishing process.

## Deleting Merged Branches

After PR merged and deployed:

```bash
git branch -d <branch-name>        # Local
git push origin --delete <branch-name>  # Remote
```

## Code of Conduct

Be respectful, constructive, and inclusive. Follow the [Contributor Covenant](https://www.contributor-covenant.org/).