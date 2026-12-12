# Building

## Prerequisites

- **JDK 25** (Oracle, Eclipse Temurin, or Microsoft Build of OpenJDK)
- **Git** (for cloning)
- No global Gradle install needed — wrapper provided

> **Windows vs POSIX**: Use `gradlew.bat` in PowerShell/cmd; use `./gradlew` in Git Bash, WSL, Linux, macOS. All examples below use POSIX `./gradlew` syntax.

## Quick Start

```bash
git clone https://github.com/Skylark193/lava-infused.git
cd lava-infused
./gradlew build --no-daemon
```

## Build Commands

| Command | Description |
|---------|-------------|
| `./gradlew build --no-daemon` | Full build: compile, test, jar, sources jar |
| `./gradlew check --no-daemon` | Compile + test (no jar) |
| `./gradlew jar --no-daemon` | Compile + jar only |
| `./gradlew runData --no-daemon` | Run data generators |
| `./gradlew test --no-daemon` | Run all tests |
| `./gradlew test --tests <ClassName> --no-daemon` | Run single test class |
| `./gradlew --stop` | Stop all Gradle daemons |

## Output Artifacts

After `./gradlew build --no-daemon`:

| Artifact | Location | Purpose |
|----------|----------|---------|
| `lavainfused-1.0.0.jar` | `build/libs/` | Main mod JAR (reobfuscated) |
| `lavainfused-1.0.0-sources.jar` | `build/libs/` | Sources JAR for Maven publishing |
| `neoforge.mods.toml` | Inside JAR | Mod metadata |

## Data Generation

```bash
# Generate all data (block models, item models, recipes, tags, lang)
./gradlew runData --no-daemon
```

**Current output**: Zero files generated — no data provider implementations exist yet.

To add data generation, implement providers in `src/main/java/.../datagen/` and register via `GatherDataEvent`.

## Development Workflow

### IDE Setup (IntelliJ IDEA)

```bash
./gradlew genIntellijRuns --no-daemon
```

Then open the project in IntelliJ. The `idea` plugin configures:
- Module SDK: JDK 25
- Run configurations: `Client`, `Server`, `GameTestServer`, `Data`
- Source/download attachments for dependencies

### Running the Client (Manual Testing Only)

!!! warning "Human Maintainer Only"
    `runClient` is for **manual testing by human maintainers only**. Do not use in automated workflows, CI, or headless environments.

```bash
./gradlew runClient --no-daemon
```

### Running the Data Generator

```bash
./gradlew runData --no-daemon
```

Outputs to `src/generated/resources/` (included in `sourceSets.main.resources`).

## Gradle Properties

Key properties in `gradle.properties`:

```properties
minecraft_version=26.1.2
neo_version=26.1.2.130
mod_id=lavainfused
mod_version=1.0.0
mod_group_id=com.skylark193.lavainfused
```

Java toolchain is configured in `build.gradle`:

```groovy
java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
    withSourcesJar()
}
```

## Wrapper

Gradle Wrapper version: **9.2.1** (binary distribution)

```bash
# Update wrapper (if needed)
./gradlew wrapper --gradle-version=9.2.1 --distribution-type=BIN
```

## CI Build Notes

The GitHub Actions workflows:

- **ci.yml** (pull_request, push to main): runs `./gradlew runData --no-daemon` then `./gradlew check --no-daemon`
- **release.yml** (tag push `v*`): runs `./gradlew build --no-daemon` and uploads `build/libs/*.jar` as release assets

Always use `--no-daemon` in CI to avoid daemon persistence issues.

## Troubleshooting Build

### "Could not find JDK 25"

Install JDK 25 and ensure `JAVA_HOME` points to it, or let Gradle toolchain auto-detect.

### "ModDevGradle plugin not found"

Check `settings.gradle` includes `pluginManagement` with `gradlePluginPortal()`.

### Daemon issues

```bash
./gradlew --stop
# Then re-run your command
```

### Out of memory

Increase in `gradle.properties`:
```properties
org.gradle.jvmargs=-Xmx2G
```

## Local Maven Publication

The `maven-publish` plugin is configured with a project-local `file://${projectDir}/repo` repository. No remote Maven repository or signing configuration is present.