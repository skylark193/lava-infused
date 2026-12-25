# Security Policy

## Supported versions

Security fixes are provided for the latest release line of Lava-Infused. Older
releases may not receive fixes.

| Version | Supported |
| --- | --- |
| Latest `v1.x` (and newer) | Yes |
| Older releases | No |

## Reporting a vulnerability

Please **do not** report security vulnerabilities through public issues,
pull requests, or discussions.

Use GitHub's private vulnerability reporting for this repository:

1. Go to the [Security tab](https://github.com/skylark193/lava-infused/security).
2. Click **Report a vulnerability**.
3. Provide a description, affected versions, reproduction steps, and impact.

If private reporting is unavailable, contact the maintainer
[@skylark193](https://github.com/skylark193) through GitHub to arrange a
private channel.

## What to expect

- Acknowledgement as soon as practical.
- An initial assessment and, where possible, a fix and coordinated disclosure
  timeline.
- Credit in the release notes unless you prefer to remain anonymous.

## Scope

In scope:

- Code in this repository and the released mod JARs.
- Build, release, and CI/CD configuration that could affect release integrity.
- Dependency or supply-chain issues affecting this project.

Out of scope:

- Vulnerabilities in Minecraft, NeoForge, or third-party mods (report those to
  their respective projects).
- Issues requiring a malicious local environment, modified game files, or
  exploiting the Minecraft launcher itself.
- Social engineering.

## Automated security tooling

This repository runs CodeQL, OpenSSF Scorecard, Dependabot, dependency
review, and commit/PR linting. The build publishes SHA-256 checksums for every
release artifact so users can verify downloads.
