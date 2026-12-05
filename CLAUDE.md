# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project scope

Lava Infused is a single-module NeoForge mod for Minecraft 26.1.2, using Java 25 and Mojang mappings. The current implementation registers an empty Lava Infused creative tab; it does not yet contain modded items, blocks, recipes, configuration, mixins, or a client entry point. Do not describe planned upgrades as implemented features.

## Commands

Use the Gradle wrapper with JDK 25 selected. The machine's default `JAVA_HOME` may point to an older JDK, so verify the Java version before diagnosing build failures.

On Windows:

```powershell
.\gradlew.bat clean build
.\gradlew.bat test
.\gradlew.bat test --tests "com.skylark193.lavainfused.SomeTest.testMethod"
.\gradlew.bat generateModMetadata
.\gradlew.bat runServer
.\gradlew.bat runGameTestServer
.\gradlew.bat --stop
```

On macOS/Linux, replace `.\gradlew.bat` with `./gradlew`.

- `clean build` compiles the mod, processes generated metadata and resources, runs Gradle tests, and creates `build/libs/lavainfused-<version>.jar`.
- There are currently no Gradle test sources. `test` reporting `NO-SOURCE` is not a successful test run.
- The single-test syntax above applies to standard JUnit tests once they exist.
- `runGameTestServer` is headless and exits after registered GameTests, but the current project has none; this configuration fails when no GameTests are provided.
- `runServer` starts a dedicated server without its GUI. Use it only with a controlled way to issue `stop`, and wait for the process to exit.
- Gradle daemons are disabled in `gradle.properties`. If a daemon is used explicitly, stop it with the same JDK before finishing.

## Architecture

- `LavaInfused.java` is the common `@Mod` entry point. `MOD_ID` must remain `lavainfused` and agree with `mod_id` in `gradle.properties`.
- Creative tabs use NeoForge `DeferredRegister`. The tab icon supplier is evaluated lazily; preserve lazy item-stack creation when changing it.
- `gradle.properties` is the source of truth for Minecraft, NeoForge, mod ID, license, and artifact metadata. `version.txt` is the canonical mod version and is managed by Release Please; the Java toolchain is configured in `build.gradle`.
- ModDevGradle supplies development runs and Minecraft artifacts. `build.gradle` reads `version.txt` and expands `src/main/templates/META-INF/neoforge.mods.toml` into generated metadata; edit the template, not generated output.
- `src/main/resources` contains runtime assets. Translation keys must match registered content.
- GitHub Actions CI uses JDK 25, validates Conventional Commit PR titles, and uploads development jars. Release Please manages release PRs, versions, and changelogs; release packaging attaches jars and SHA-256 checksums to GitHub Releases.

## Headless testing and process cleanup

Do not launch a visible or interactive Minecraft client, including `runClient`, during development or verification. Testing must remain headless: Gradle tests, a dedicated server, GameTests, or genuinely headless automation are allowed.

Ensure nothing is left running in the background. Before finishing, stop every server, test launcher, watcher, or other process started for the task and confirm that it exited. Never terminate unrelated user processes. Do not claim client-side rendering or visual behavior was verified by a headless test.

## Documentation maintenance

Keep documentation in the same change as the code it describes:

- `README.md`: a short, user-friendly entry point covering current features, requirements, installation, and documentation links.
- `docs/`: detailed player guidance, compatibility, troubleshooting, development, and contribution information.
- `CLAUDE.md`: specific build commands, architecture, development constraints, and workflow rules.

Update the relevant files whenever features, requirements, commands, configuration, compatibility, or project policies change. Clearly distinguish current behavior from planned features; do not add documentation for unimplemented functionality as though it exists.

## Branches, verification, and releases

- Use `main` as the trunk. Develop on `feature/<short-name>`, `fix/<short-name>`, or `chore/<short-name>` branches rather than committing directly to `main`.
- Before committing, run `clean build` with JDK 25 and all relevant headless tests. Report missing tests honestly. Update affected documentation in the same change.
- PR titles must follow Conventional Commits because squash commits drive releases: `feat:` bumps MINOR, `fix:`/`perf:` bumps PATCH, and `!` or `BREAKING CHANGE:` bumps MAJOR. See `docs/contributing.md` for the complete mapping.
- `version.txt`, `.release-please-manifest.json`, and `CHANGELOG.md` are managed by Release Please. Do not manually bump them for a normal release.
- Release Please creates or updates a release PR after eligible commits reach `main`. Release PRs auto-merge after required checks pass; the release workflow then creates `vX.Y.Z`, builds from that tag, and attaches the jar and SHA-256 checksum to the GitHub Release.
- The required checks are `build` and `pr-title`. Dependabot maintains GitHub Actions and Gradle dependencies through weekly PRs.
- `RELEASE_PLEASE_TOKEN` is a repository secret used so release PRs trigger CI and auto-merge. Never print or commit it.
- When all required CI checks pass on a pull request, merge it with `gh pr merge --squash` without asking for additional confirmation. Stop only if a check fails or there is a merge conflict.

## Tools

Use relevant skills, plan mode, and available tools when they materially help with the task. Prefer the Minecraft modding and HeadlessMc guidance for loader work and automated headless testing. Useful Python helpers may be installed with `pip` when needed; prefer an isolated environment and avoid unrelated dependency changes.
