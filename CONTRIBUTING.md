# Contributing to Lava Infused

Thanks for your interest in Lava Infused! This guide explains how the project is
developed and how the GitHub automation works. You do not need to open or merge
pull requests manually during normal development — pushing a branch does it for
you.

By participating, you agree to follow the [Code of Conduct](CODE_OF_CONDUCT.md).
Please report security issues privately as described in [SECURITY.md](SECURITY.md).

## Prerequisites

- **JDK 25** — Minecraft 26.1.2 / NeoForge 26.1.2.130 requires Java 25.
- **Python 3.14** with the optional dependencies for what you are changing:
  docs: `python -m pip install -r requirements-docs.txt`; texture generator:
  `python -m pip install -r requirements-textures.txt`
- **Git** and the [GitHub CLI](https://cli.github.com/) (`gh auth login`) if you
  want to inspect runs locally.

On the maintainer's Windows machine the default `JAVA_HOME` is JDK 11 and
`java` on `PATH` is JDK 16, which break Gradle. Set JDK 25 first:

```sh
# Git Bash
export JAVA_HOME="C:/Program Files/Microsoft/jdk-25.0.5.103-hotspot"
export PATH="$JAVA_HOME/bin:$PATH"
```

```powershell
# PowerShell
$env:JAVA_HOME = 'C:\Program Files\Microsoft\jdk-25.0.5.103-hotspot'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

## Automation at a glance

```
push to feat/*, fix/*, docs/*, chore/* (any branch except main)
  └─ Branch Pipeline: build + gametest + docs (required checks) + textures (gate)
        └─ publish: create/update PR → wait for checks → squash-merge into main
              └─ dispatch Main Pipeline for the merge commit
                    ├─ build + gametest + docs + textures
                    ├─ release: compute next SemVer from Conventional Commits
                    │     ├─ release branch/PR + required checks + squash-merge
                    │     ├─ build jar from merged main
                    │     └─ GitHub Release with the jar attached (tag vX.Y.Z)
                    └─ deploy-docs: MkDocs Material → GitHub Pages
```

- **Never push directly to `main`.** A ruleset requires a pull request and the
  `build`, `gametest`, and `docs` status checks.
- The `publish` job uses the workflow's `GITHUB_TOKEN` to open/update the PR,
  wait for checks, and squash-merge. Pushes/merges made with `GITHUB_TOKEN` do
  not trigger other workflows, so the pipeline explicitly dispatches the Main
  Pipeline after merging.
- Only `build`, `gametest`, and `docs` are ruleset-required checks; the
  `textures` job runs in both pipelines and gates `publish`/`release` through
  job dependencies. `runtime-test.yml` (`Runtime Test (Headless Client)`) is
  an additional non-blocking smoke test.

## Day-to-day workflow

1. **Create a branch** from `main`:
   - `feat/<short-name>` — new content or capability (minor release)
   - `fix/<short-name>` — bug fix (patch release)
   - `docs/<short-name>`, `chore/<short-name>`, `ci/<short-name>`, etc. — no
     release unless marked breaking
   - `release/vX.Y.Z` — reserved for the release pipeline; the Branch Pipeline
     skips auto-publish for `release/` branches.
2. **Make the change** in small, focused commits.
3. **Use [Conventional Commits](https://www.conventionalcommits.org/)** for
   commit subjects:
   - `feat: ...` → minor bump
   - `fix: ...`, `perf: ...`, `revert: ...` → patch bump
   - `feat!: ...` or a `BREAKING CHANGE:` footer → major bump
   - `docs: ...`, `refactor: ...`, `test: ...`, `build: ...`, `ci: ...`,
     `chore: ...` → included in history, no version bump
   - Scopes are welcome: `feat(block): add infused furnace`.
   - The PR title is the newest Conventional Commit subject on the branch; the
     PR body lists every commit subject so the release script sees all commit
     types after the squash merge.
4. **Update documentation in the same change**:
   - New or changed content → `docs/content.md` (entry, counts, status).
   - New docs page → add it to the `nav:` list in `mkdocs.yml`.
   - Structure, commands, testing, or conventions → the matching `docs/` page
     and `CLAUDE.md` (see the matrix in `docs/README.md`).
   - `CHANGELOG.md`: the release pipeline generates the dated release section
     from commit messages, so you do **not** need to edit `CHANGELOG.md` by
     hand. If you add a manual note under `[Unreleased]`, the release step will
     reset that section when it writes the new version.
5. **Verify locally (headless only)** — see below.
6. **Push the branch**:
   ```sh
   git push -u origin feat/your-branch
   ```
   The Branch Pipeline runs the checks, opens (or updates) a PR titled from your
   commit, waits for required checks, squash-merges it, deletes the branch, and
   dispatches the Main Pipeline. Watch progress with
   `gh run list --limit 5` or on the repository's **Actions** tab.

If anything fails, fix it on the branch and push again; the existing PR is
updated and re-merged automatically.

## Verification (headless only)

All automated and manual testing must be **headless**. Never run
`./gradlew runClient`, the IDE client launch configuration, or a windowed
HeadlessMc launch to verify a change.

| Command | What it checks |
|---------|----------------|
| `./gradlew --console=plain build` | Compile, metadata expansion, jar packaging |
| `./gradlew --console=plain runGameTestServer` | Headless GameTests (`--tests lavainfused:*`, report `run/gametest-report.xml`) |
| `./gradlew --console=plain runData` | Headless datagen → `src/generated/resources` (review and commit output) |
| `python tools/run_texture_tests.py` | Texture generator tests (seed/variation, tile seams, loops, item alpha masking, `.mcmeta`, manifests, CLI; fails if zero tests run) |
| `NO_MKDOCS_2_WARNING=1 python -m mkdocs build --strict` | Documentation site builds without warnings |

- Every new gameplay behavior or bug fix needs at least one GameTest with a
  stable `lavainfused:<id>`. Pure Python tooling changes (for example
  `tools/lava_textures/`) are covered by the texture generator unit/CLI tests
  instead, plus the Gradle build/GameTest checks still required above.
- Never claim rendering, textures, models, GUI layout, or other visual results
  (including generated texture appearance/animation in Minecraft) were verified
  by a headless run — mark them "not verified headlessly" and add the
  non-visual checks that do apply.
- More detail: [docs/testing.md](docs/testing.md) and [CLAUDE.md](CLAUDE.md).

## Releases (fully automated)

- When the Main Pipeline runs, `.github/scripts/release.py plan` inspects the
  commits since the latest `v*` tag:
  - breaking change → major
  - `feat` → minor
  - `fix`, `perf`, `revert` → patch
  - anything else → no release
- For a release, the pipeline applies the bump:
  - updates `mod_version` in `gradle.properties`
  - inserts a dated `## [X.Y.Z] - YYYY-MM-DD` section into `CHANGELOG.md` and
    resets `[Unreleased]`
  - pushes a `release/vX.Y.Z` branch and opens a `chore(release): vX.Y.Z` PR
    labelled `release`
  - dispatches the Branch Pipeline on the release branch so the required checks
    run, waits for them, and squash-merges the PR
  - builds `build/libs/lavainfused-X.Y.Z.jar` from the merged `main`
  - creates the `vX.Y.Z` tag and a GitHub Release with the jar attached
- If no `v*` tag exists yet (first run), the pipeline publishes the current
  `mod_version` as the initial release.
- Releases are idempotent: if the GitHub Release for the tag already exists, it
  is left in place.

Do not bump `mod_version` or create release tags/releases manually unless
recovering from a failure.

## Documentation site (MkDocs Material)

- Source: `mkdocs.yml`, `requirements-docs.txt`, and `docs/`.
- `docs/index.md` is the landing page and is not part of the in-repo
  documentation index (`docs/README.md`).
- `docs/changelog.md`, `docs/ai_disclosure.md`, and `docs/license.md` use
  `pymdownx.snippets` to include root files (`CHANGELOG.md`,
  `AI_DISCLOSURE.md`, `LICENSE`); edit the root files, not those wrappers.
- `docs/README.md` is excluded from the published site.
- Preview locally with `python -m mkdocs serve` (docs preview only — not the
  Minecraft client) or build with
  `NO_MKDOCS_2_WARNING=1 python -m mkdocs build --strict`.
- The `docs` job builds strictly on every branch and `main`; `deploy-docs`
  publishes `site/` to GitHub Pages from `main`.

## Dependencies

Dependabot opens pull requests for GitHub Actions, Gradle, and Python
dependencies (`requirements-docs.txt` and `requirements-textures.txt`). Because
they are ordinary branches, the same Branch Pipeline merges them automatically
once checks pass. Keep dependency pins explicit (`gradle.properties`,
`requirements-docs.txt`, `requirements-textures.txt`). Workflow actions must be pinned
to a full 40-character commit SHA with a trailing version comment, for example
`uses: actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1 # v7.0.1`;
never use floating tags such as `@v7` or `@main`. Dependabot updates the pins.

## Reporting bugs and requesting features

- Search existing issues first, then use the issue templates on GitHub.
- Include the mod version (from Releases), Minecraft/NeoForge/Java versions,
  steps to reproduce, and relevant `run/logs/latest.log` lines.
- Questions and ideas are welcome in
  [Discussions](https://github.com/skylark193/lava-infused/discussions).
- Security vulnerabilities: follow [SECURITY.md](SECURITY.md) — do not open a
  public issue.

## License and AI disclosure

By contributing, you agree that your contributions are licensed under the
project's [MIT License](LICENSE). AI-assisted contributions are permitted and
disclosed in [AI_DISCLOSURE.md](AI_DISCLOSURE.md).
