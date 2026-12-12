# Releases

## Versioning

**Semantic Versioning** (SemVer) derived from **Conventional Commits** since the last `v*` tag.

- **Initial version**: `v1.0.0`
- **Format**: `v<major>.<minor>.<patch>`
- **Computed by**: Automated GitHub Actions workflow on `main`

### Version Bump Rules

| Commit Type | Version Bump |
|-------------|--------------|
| `feat:` | Minor (`1.0.0` → `1.1.0`) |
| `fix:` | Patch (`1.0.0` → `1.0.1`) |
| `BREAKING CHANGE:` footer | Major (`1.0.0` → `2.0.0`) |
| `docs:`, `chore:`, `refactor:`, `style:`, `test:`, `ci:` | No bump (unless combined with feat/fix) |

## Release Workflow

### Automated (GitHub Actions)

Trigger: Push to `main` (or merge PR to `main`)

1. **Compute version** — Analyze commits since last `v*` tag
2. **Guard** — Skip if tag already exists for computed version
3. **Generate notes** — GitHub automatically generates release notes from commit history
4. **Create tag** — `v<version>` (lightweight)
5. **Bot commit** — `[skip ci]` version bump in `gradle.properties`:
   ```properties
   mod_version=1.0.1
   ```
6. **Build** — `./gradlew build --no-daemon`
7. **Artifacts** — Upload `lavainfused-<version>.jar` and `-sources.jar`
8. **GitHub Release** — Create release with auto-generated notes and artifacts

### Manual Override (Maintainers Only)

```bash
# Tag manually (bypasses automation)
git tag v1.2.0
git push origin v1.2.0
```

Workflow will detect existing tag and skip automated release.

## Release Artifacts

| Artifact | Classifier | Use Case |
|----------|------------|----------|
| `lavainfused-<version>.jar` | (none) | Main mod JAR (reobfuscated, production) |
| `lavainfused-<version>-sources.jar` | `sources` | Maven publishing, IDE attachment |

Both built by `./gradlew build --no-daemon` via `java.withSourcesJar()`.

## Changelog / Release Notes

GitHub automatically generates release notes from merged pull requests and commit history. Conventional Commit formatting (`feat:`, `fix:`, `BREAKING CHANGE:`) determines the version bump and keeps the history readable; it does not control GitHub's note grouping.

## Documentation-Only Changes

Paths ignored by the release workflow:

```
docs/**
mkdocs.yml
**.md
```

Commits touching **only** these paths:
- Do not trigger a version bump
- Do not create a release
- Do not change `mod_version`

## Publishing Target

GitHub Releases is the only configured publication target. The workflow attaches the main and sources JARs; no remote Maven or mod-host publication is configured.

## Rollback / Hotfix

### Patch Release (Hotfix)

```bash
git checkout main
git pull
git checkout -b fix/critical-bug
# Make fix
git commit -m "fix(core): resolve critical crash"
git push origin fix/critical-bug
# Open PR → merge to main → auto patch release
```

### Reverting a Release

1. Revert the problematic change through a reviewed `fix/<topic>` pull request.
2. Merge after CI passes so the workflow publishes a corrective patch release.

Do not delete a public tag as a routine rollback. Deleting a tag does not delete its GitHub Release, and deleting a GitHub Release does not delete its tag. Any manual withdrawal of a published release or tag is a separate maintainer action.

## Release Checklist (Pre-Merge)

- [ ] All CI checks pass on PR
- [ ] `./gradlew build --no-daemon` succeeds locally
- [ ] `./gradlew runData --no-daemon` produces expected output
- [ ] Conventional Commits match the intended SemVer bump
- [ ] No `BREAKING CHANGE` without major version intent
- [ ] Documentation updated for user-facing changes