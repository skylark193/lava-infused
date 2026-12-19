# Security Policy

## Supported versions

Security fixes are applied to the latest released version of Lava Infused. Older
releases are not maintained. See the
[Releases page](https://github.com/skylark193/lava-infused/releases) for the
latest version.

## Reporting a vulnerability

Please **do not open a public issue** for security problems.

Report vulnerabilities privately using GitHub's private vulnerability reporting:

1. Go to the [Security tab](https://github.com/skylark193/lava-infused/security)
   of the repository.
2. Click **Report a vulnerability** and fill in the advisory form.

Please include, as far as you can:

- a description of the vulnerability and its impact;
- the affected mod version(s), Minecraft/NeoForge/Java versions, and whether it
  affects the client, a dedicated server, or both;
- step-by-step reproduction instructions or a minimal proof of concept;
- any relevant crash reports or log excerpts;
- a suggested fix or mitigation, if you have one.

Reports are reviewed as soon as possible. You will receive a response through the
advisory thread, and a fix and disclosure timeline will be coordinated with you.

## Scope

Lava Infused is a Minecraft mod that ships no services and collects no data.
Issues in Minecraft, NeoForge, or other mods should be reported to their
respective projects. When in doubt, report privately here and it will be
redirected if needed.

## Automated security

The repository enables Dependabot alerts, Dependabot security updates, secret
scanning with push protection, CodeQL code scanning (default setup for
Java/Kotlin), and CodeQL analysis of workflows.
