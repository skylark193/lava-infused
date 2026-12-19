## Summary

<!-- What does this pull request change and why? -->

## Changes

-

## Verification (headless only)

- [ ] `./gradlew --console=plain build`
- [ ] `./gradlew --console=plain runGameTestServer`
- [ ] `NO_MKDOCS_2_WARNING=1 python -m mkdocs build --strict` (if documentation changed)
- [ ] Rendering/visual changes are marked "not verified headlessly"; no GUI client was launched

## Documentation and tests

- [ ] New behavior has at least one GameTest (`lavainfused:<id>`), if applicable
- [ ] `docs/content.md` updated for content changes
- [ ] New docs pages added to the `nav:` list in `mkdocs.yml`
- [ ] `CLAUDE.md` / relevant `docs/` pages updated if commands, structure, testing, or gotchas changed

<!--
Note: branches are normally auto-published by the Branch Pipeline, which fills in
this description and merges automatically once required checks pass. The release
pipeline updates CHANGELOG.md and mod_version, so manual edits are not required.
-->
