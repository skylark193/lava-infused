# Development

## Prerequisites

- JDK 25
- The Gradle wrapper included with the project; a separate Gradle installation is not required

Verify that the command prompt uses JDK 25. Selecting the correct Java installation is especially important on machines where `JAVA_HOME` defaults to an older JDK.

Use `.\gradlew.bat` in Windows commands below; on macOS/Linux, use `./gradlew` instead.

## Build the mod

```powershell
.\gradlew.bat clean build
```

The main artifact is written to `build/libs/lavainfused-<version>.jar`. `version.txt` supplies the mod version to Gradle. `generateModMetadata` runs as part of resource processing and expands values from `gradle.properties` and the project version into the mod metadata template.

There is no separate lint task configured at present. Compilation, resource processing, and available tests run through the Gradle build.

## Run tests and headless checks

All development verification must be headless. Do **not** launch `runClient` or another visible/interactive Minecraft client on the development machine.

### Gradle tests

```powershell
.\gradlew.bat test
.\gradlew.bat test --tests "com.skylark193.lavainfused.SomeTest.testMethod"
```

The second command illustrates how to run one JUnit test after test sources exist. There are currently no Gradle test sources, so `NO-SOURCE` does not count as a passing test suite.

### GameTests

```powershell
.\gradlew.bat runGameTestServer
```

This run is headless and exits after registered GameTests. The project currently has no GameTests, and the configured GameTest server fails when none are provided. Add tests before treating this as a verification command.

### Dedicated-server smoke test

```powershell
.\gradlew.bat runServer
```

The server run uses `--nogui`. Its working directory is `run/` by default. Review the generated EULA file and accept it only if you agree before running a full server test.

`runServer` does not automatically stop after a successful boot. Run it with a controlled way to issue the server `stop` command, confirm that `Done` appears without mod-loading errors, and then stop it. Never leave the server or an associated Java process running after the task.

Gradle daemons are disabled in `gradle.properties`. If a daemon is explicitly started, stop it afterward:

```powershell
.\gradlew.bat --stop
```

Use the same JDK when stopping it. Do not terminate unrelated Java or Gradle processes belonging to the user.

A clean compile, a server reaching `Done`, and in-game behavior are separate checks. Headless verification does not establish that visual rendering works correctly.

## Project structure

- `src/main/java/com/skylark193/lavainfused/LavaInfused.java`: common NeoForge entry point and creative-tab registration.
- `src/main/resources/assets/lavainfused/lang/`: translations for registered content.
- `src/main/templates/META-INF/neoforge.mods.toml`: source template for generated mod metadata.
- `gradle.properties`: Minecraft, NeoForge, mod ID, license, and artifact coordinates.
- `version.txt`: canonical mod version, maintained by Release Please.
- `build.gradle`: Java toolchain, NeoForge runs, resource generation, and packaging.
- `.github/workflows/build.yml`: JDK 25 CI, PR-title validation, and development artifacts.
- `.github/workflows/release.yml`: semantic release PRs, auto-merge, tags, GitHub Releases, and release assets.
- `.github/dependabot.yml`: weekly GitHub Actions and Gradle update PRs.

The project currently has no configuration system, mixins, client entry point, data generators, or gameplay content classes. Add these only when needed rather than restoring empty MDK examples.

## Repository automation

`main` is protected with required `build` and `pr-title` checks, linear history, and squash merges. Release PRs use auto-merge, and merged branches are deleted. Releases attach their jar and SHA-256 checksum automatically through GitHub Actions.

Release automation requires a repository secret named `RELEASE_PLEASE_TOKEN` with permission to manage contents and pull requests so that release PRs trigger checks. Never print or commit the token. Forks must configure their own secret before using the same release workflow.

See [Contributing, versioning, and releases](contributing.md) before preparing a change for integration.
