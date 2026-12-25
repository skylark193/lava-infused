# Development Setup

## Prerequisites

- **Git**
- **JDK 25** (Temurin recommended; Gradle can also auto-provision it)
- **Python 3.11+** for the documentation site (optional)
- **Node.js 26.13+** for semantic-release tooling (optional; needed for local release dry-runs)

The NeoForge toolchain is downloaded automatically by Gradle through
`net.neoforged.moddev`.

## Clone and build

```bash
git clone https://github.com/skylark193/lava-infused.git
cd lava-infused
git config core.hooksPath .githooks   # enable local commit and pre-commit checks
./gradlew build
```

The Gradle wrapper (`./gradlew`) provisions Gradle 9.2.1.

## Common Gradle tasks

| Command | Purpose |
| --- | --- |
| `./gradlew build` | Compile, run JUnit tests, and build the mod JARs |
| `./gradlew test` | Run unit tests only |
| `./gradlew runClient` | Launch a development Minecraft client |
| `./gradlew runServer` | Launch a development dedicated server (`--nogui`) |
| `./gradlew runData` | Run NeoForge data generation into `src/generated/resources` |
| `./gradlew runGameTestServer` | Run registered NeoForge game tests, then exit |
| `./gradlew clean` | Delete build outputs |

Build outputs:

| Path | Description |
| --- | --- |
| `build/libs/lavainfused-<version>.jar` | Mod JAR |
| `build/libs/lavainfused-<version>-sources.jar` | Sources JAR |
| `build/generated/sources/modMetadata/` | Expanded `META-INF/neoforge.mods.toml` |

## Git hooks

After cloning, enable the repository hooks once:

```bash
git config core.hooksPath .githooks
```

- `pre-commit` blocks direct commits to `main` and refuses likely secret
  files. Use a short-lived branch instead of committing to `main`.
- `commit-msg` validates the Conventional Commit header and requires an
  informative body (at least 20 characters).
- CI re-validates every PR commit with `scripts/lint-commits.sh`.

## Documentation preview

```bash
python3 -m venv .venv
. .venv/bin/activate
pip install -r requirements-docs.txt
mkdocs serve
```

Open <http://127.0.0.1:8000/>. Use `mkdocs build --strict` to reproduce the CI
documentation check exactly.

## Release tooling

```bash
npm ci
npm run release:dry   # semantic-release dry run; needs a configured git remote/token
```

See [Releasing](../project/releasing.md) for the complete release workflow.

## IDE tips

- **IntelliJ IDEA:** import the Gradle project (`build.gradle`); the ModDevGradle
  plugin generates run configurations after a Gradle sync.
- **VS Code:** open the repository and import the Gradle project with the
  Java/Gradle extension. ModDevGradle run configurations can be launched from
  Gradle or recreated in `.vscode/launch.json` (ignored by Git).

## Claude Code agents

When using Claude Code, follow the mandatory subagent routing in
[`CLAUDE.md`](https://github.com/skylark193/lava-infused/blob/main/CLAUDE.md):
delegate builds (`build-runner`), textures (`texture-inspector`), crash/architecture
diagnosis (`crash-architect`), documentation updates (`docs-maintainer`),
Git/release operations (`git-release-manager`), data generation
(`datagen-specialist`), and milestone code reviews (`code-reviewer`).
