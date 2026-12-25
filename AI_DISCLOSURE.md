# AI Disclosure

**Effective date:** 2026-12-25  
**Last updated:** 2026-12-25  
**Maintainer:** [skylark193](https://github.com/skylark193)

## Summary

Lava-Infused is developed with substantial assistance from artificial
intelligence (AI). Most source code, tests, documentation, CI/CD workflows,
release configuration, and commit/PR descriptions in this repository are
produced or co-produced by AI agents driven by **Claude Code** (Anthropic),
acting under the direction, review, and accountability of the human
maintainer.

This disclosure exists so users, contributors, and downstream packagers can
make informed decisions about the project. It is not a warranty of quality or
originality.

## How AI is used

- **Primary coding agent:** Claude Code (Anthropic) running the project's
  configured models through a local model gateway (`cc-workhorse` backing the
  main session and the `datagen-specialist`, `cc-architect` for deep analysis,
  `cc-subagent` for focused execution, and `cc-vision` for image inspection).
- **Specialized subagents:** project-defined Claude Code subagents in
  `.claude/agents/` handle texture inspection, Gradle runs, crash/architecture
  analysis, data generation, documentation maintenance, code review, and Git
  and release operations. Their routing rules are documented in
  [`CLAUDE.md`](https://github.com/skylark193/lava-infused/blob/main/CLAUDE.md).
- **Automated repository tooling:** GitHub Actions, semantic-release,
  Dependabot, CodeQL, and MkDocs automate checks, versioning, releases, and
  documentation deployment. Release notes and changelogs are generated from
  Conventional Commit messages, which are typically written with AI
  assistance.
- **Visual assets:** textures and other images are either created by hand or
  generated/edited with AI assistance. Every PNG texture is reviewed by the
  `texture-inspector` subagent before inclusion.

## Human oversight and accountability

- The maintainer defines requirements, makes architecture decisions, reviews
  changes, and is responsible for the contents of every release.
- AI agents operate under the guardrails in [`CLAUDE.md`](https://github.com/skylark193/lava-infused/blob/main/CLAUDE.md). Changes
  are expected to land on `main` through short-lived branches and pull
  requests gated by automated checks (build, tests, docs build, commit and PR
  linting, dependency review, and CodeQL).
- Automated release commits contain only the version bump and generated
  changelog derived from reviewed commits.
- AI systems can make mistakes, including plausible but incorrect code,
  hallucinated APIs, and insecure patterns. No AI-generated output should be
  treated as authoritative without review. Report problems through the issue
  tracker.

## Scope by component

| Area | AI involvement | Human involvement |
| --- | --- | --- |
| Java source code | Generated and edited with AI assistance | Requirements, design review, approval |
| Tests | Generated and edited with AI assistance | Review and sign-off |
| Build scripts and CI/CD | Generated and edited with AI assistance | Review and approval |
| Documentation and MkDocs site | Generated and edited with AI assistance | Review and approval |
| Release notes and changelog | Generated automatically from commit messages | Review of underlying commits and releases |
| Visual assets | Hand-made or AI-assisted; AI-inspected for PNG textures | Selection and approval |
| Commit and PR descriptions | Typically AI-written | Included in reviewed history |

## Licensing of AI-assisted contributions

- The project is released under the **MIT License**; see [`LICENSE`](https://github.com/skylark193/lava-infused/blob/main/LICENSE).
- To the extent that AI-assisted contributions are eligible for copyright,
  they are contributed under the MIT License. AI-generated material may not be
  copyrightable in some jurisdictions, and the maintainer makes no
  representation of authorship or originality beyond what applicable law
  provides.
- Third-party material retains its own license and attribution. In particular,
  conventions and files derived from the NeoForge MDK remain under the
  NeoForge project's MIT License; see [`TEMPLATE_LICENSE.txt`](https://github.com/skylark193/lava-infused/blob/main/TEMPLATE_LICENSE.txt)
  and [`NOTICE`](https://github.com/skylark193/lava-infused/blob/main/NOTICE).
- AI agents are instructed not to copy proprietary third-party code or assets.
  If you believe AI-assisted material infringes your rights, please open an
  issue or contact the maintainer.

## Minecraft, NeoForge, and third-party rights

Lava-Infused is an independent community project. It is not affiliated with,
sponsored by, or endorsed by Mojang Studios, Microsoft, or NeoForged.
"Minecraft" is a trademark of Mojang Synergies AB. Mod development uses
publicly available NeoForge APIs and the official Mojang mappings subject to
their respective licenses; no proprietary Mojang code or assets are
redistributed by this repository.

## Transparency and provenance

- Git history uses [Conventional Commits](https://www.conventionalcommits.org/)
  with descriptive bodies so changes and their rationale are inspectable.
- [`CLAUDE.md`](https://github.com/skylark193/lava-infused/blob/main/CLAUDE.md) records the agent routing rules, workflow
  conventions, and guardrails used during development.
- This AI Disclosure is updated whenever the project's use of AI materially
  changes.

## Reporting concerns

For bugs, unexpected AI-generated behavior, or licensing concerns, open an
issue at <https://github.com/skylark193/lava-infused/issues>. For security
issues, use GitHub's private vulnerability reporting.
