# AI Disclosure

Last updated: 2026-12-19

This disclosure applies to the Lava Infused source code, resources, tests, build
configuration, and documentation unless stated otherwise.

## Summary

Lava Infused is developed with the assistance of AI coding tools, primarily
Anthropic's Claude (Claude Code), for tasks such as code generation and
refactoring, test authoring, data and asset scaffolding, build and metadata
edits, and documentation.

## What AI is used for

AI tools may write, modify, or review Java source code, resources and data
files, Gradle build configuration, metadata templates, documentation, changelog
entries, and commit or pull-request text. A given change may be fully
AI-written, AI-modified, or human-written.

## Human oversight

The project maintainer, skylark193, sets the design direction, reviews
AI-assisted changes and test results, and approves commits and releases. Builds
and headless tests are run locally (including by AI agents under review) and in
CI. AI tools do not publish or release the mod.

## Responsibility

The maintainer accepts responsibility for the final mod. If you find a bug or a
mistake in AI-assisted content, please report it through the project's
[issue tracker](https://github.com/skylark193/lava-infused/issues) or privately
as described in `SECURITY.md`.

## License

All AI-assisted contributions are released under the project's MIT License
(see `LICENSE`), with no additional restrictions or separate terms. The
maintainer is credited as the project author and copyright holder; AI tools are
used as tools and are not credited as authors. This is a transparency statement,
not a legal conclusion about authorship in any particular jurisdiction.

## Provenance

Git history in the public repository
(<https://github.com/skylark193/lava-infused>) is the detailed record of
provenance, and commits may include `Co-Authored-By: Claude ...` trailers. The
`LICENSE`, `TEMPLATE_LICENSE.txt`, and this disclosure are bundled in the mod
jar.

## No warranty

The software is provided "AS IS", without warranty of any kind, express or
implied, matching the MIT License. AI-assisted output may contain errors.

## What is not covered

- The NeoForged MDK template files are upstream, human-authored files covered
  by `TEMPLATE_LICENSE.txt` (MIT, Copyright (c) 2023 NeoForged project).
- Minecraft, NeoForge, and Mojang code and assets remain under their own
  licenses.
- No third-party copyrighted assets are generated for this project.

## Questions and updates

This file is a transparency statement, not legal advice. Update it (and the
"Last updated" date above) if the AI tooling or the development process
materially changes.
