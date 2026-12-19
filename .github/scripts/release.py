#!/usr/bin/env python3
"""Release automation for Lava Infused.

Versioning follows Conventional Commits:

  * ``!`` or a ``BREAKING CHANGE:`` footer -> major bump
  * ``feat``                                -> minor bump
  * ``fix``, ``perf``, ``revert``           -> patch bump
  * everything else                         -> no release

Commands:
  plan   Compute the next release and write release notes/plan files.
  apply  Update gradle.properties and CHANGELOG.md from a plan file.

The script uses only the Python standard library and git history.
"""

from __future__ import annotations

import argparse
import datetime as dt
import json
import os
import re
import subprocess
import sys
from pathlib import Path

CONVENTIONAL_RE = re.compile(
    r"^(?P<type>feat|fix|perf|refactor|docs|style|test|build|ci|chore|revert)"
    r"(?:\((?P<scope>[^)]+)\))?(?P<breaking>!)?:\s+(?P<description>.+)$"
)
BREAKING_FOOTER_RE = re.compile(r"^BREAKING(?: |-)?CHANGE:\s*(?P<text>.+)$", re.MULTILINE)
TRAILING_PR_RE = re.compile(r"\s*\(#\d+\)$")
VERSION_TAG_RE = re.compile(r"^v(?P<major>\d+)\.(?P<minor>\d+)\.(?P<patch>\d+)$")
GRADLE_VERSION_RE = re.compile(r"^mod_version=(?P<version>.*)$", re.MULTILINE)
SECTION_FOR_TYPE = {
    "feat": "Added",
    "fix": "Fixed",
    "perf": "Changed",
    "refactor": "Changed",
    "docs": "Documentation",
    "revert": "Reverted",
}
BUMP_FOR_TYPE = {"feat": "minor", "fix": "patch", "perf": "patch", "revert": "patch"}
BUMP_ORDER = {"none": 0, "patch": 1, "minor": 2, "major": 3}
SECTION_ORDER = ["Breaking Changes", "Added", "Fixed", "Changed", "Documentation", "Reverted"]
DEFAULT_REPO = "skylark193/lava-infused"


def run_git(*args: str) -> str:
    result = subprocess.run(
        ["git", *args], check=True, capture_output=True, text=True, encoding="utf-8"
    )
    return result.stdout


def parse_version(text: str) -> tuple[int, int, int]:
    match = re.match(r"^v?(\d+)\.(\d+)\.(\d+)$", text.strip())
    if not match:
        raise ValueError(f"Invalid semantic version: {text!r}")
    return int(match.group(1)), int(match.group(2)), int(match.group(3))


def format_version(version: tuple[int, int, int]) -> str:
    return ".".join(str(part) for part in version)


def current_gradle_version() -> str:
    props = Path("gradle.properties").read_text(encoding="utf-8")
    match = GRADLE_VERSION_RE.search(props)
    if not match:
        raise RuntimeError("Could not find mod_version in gradle.properties")
    return match.group("version").strip()


def latest_tag() -> tuple[str | None, tuple[int, int, int] | None]:
    tags = run_git("tag", "--merged", "HEAD", "--list", "v*").splitlines()
    best: tuple[str, tuple[int, int, int]] | None = None
    for tag in tags:
        tag = tag.strip()
        if not VERSION_TAG_RE.match(tag):
            continue
        version = parse_version(tag)
        if best is None or version > best[1]:
            best = (tag, version)
    if best is None:
        return None, None
    return best


def collect_entries(commit_range: str) -> list[dict]:
    """Parse conventional-commit entries from git history in *commit_range*."""
    log = run_git("log", "--format=%B%x00", commit_range)
    entries: list[dict] = []
    seen: set[tuple[str, str, str]] = set()

    for raw in log.split("\x00"):
        message = raw.strip("\n")
        if not message.strip():
            continue
        breaking_footer = bool(BREAKING_FOOTER_RE.search(message))
        primary_seen = False
        for line in message.splitlines():
            candidate = line.strip()
            if candidate.startswith(("* ", "- ", "+ ")):
                candidate = candidate[2:].strip()
            match = CONVENTIONAL_RE.match(candidate)
            if not match:
                continue
            commit_type = match.group("type")
            scope = (match.group("scope") or "").strip()
            description = TRAILING_PR_RE.sub("", match.group("description")).strip()
            if commit_type == "chore" and scope == "release":
                continue
            # A BREAKING CHANGE footer describes the commit itself, not every
            # bullet in a squashed PR body, so only the first parsed entry of
            # the message inherits it. Individual bullets can still opt in
            # with the conventional ``!`` marker.
            is_primary = not primary_seen
            primary_seen = True
            breaking = bool(match.group("breaking")) or (breaking_footer and is_primary)
            key = (commit_type, scope, description)
            if key in seen:
                continue
            seen.add(key)
            entries.append(
                {
                    "type": commit_type,
                    "scope": scope,
                    "breaking": breaking,
                    "description": description,
                }
            )
    return entries


def determine_bump(entries: list[dict]) -> str:
    bump = "none"
    for entry in entries:
        candidate = "major" if entry["breaking"] else BUMP_FOR_TYPE.get(entry["type"], "none")
        if BUMP_ORDER[candidate] > BUMP_ORDER[bump]:
            bump = candidate
    return bump


def bump_version(version: tuple[int, int, int], bump: str) -> tuple[int, int, int]:
    major, minor, patch = version
    if bump == "major":
        return major + 1, 0, 0
    if bump == "minor":
        return major, minor + 1, 0
    if bump == "patch":
        return major, minor, patch + 1
    return version


def render_sections(entries: list[dict]) -> tuple[str, list[str]]:
    """Render changelog sections from entries. Returns (markdown, sections used)."""
    grouped: dict[str, list[str]] = {}
    for entry in entries:
        if entry["type"] in {"chore", "ci", "build", "style", "test"} and not entry["breaking"]:
            continue
        if entry["breaking"]:
            section = "Breaking Changes"
        else:
            section = SECTION_FOR_TYPE.get(entry["type"])
            if section is None:
                continue
        text = entry["description"]
        if entry["scope"]:
            text = f"**{entry['scope']}:** {text}"
        grouped.setdefault(section, []).append(f"- {text}")

    blocks: list[str] = []
    used: list[str] = []
    for section in SECTION_ORDER:
        if section not in grouped:
            continue
        used.append(section)
        lines = [f"### {section}", ""]
        lines.extend(grouped[section])
        blocks.append("\n".join(lines))
    return "\n\n".join(blocks), used


def set_output(key: str, value: str) -> None:
    output_path = os.environ.get("GITHUB_OUTPUT")
    if output_path:
        with open(output_path, "a", encoding="utf-8") as handle:
            handle.write(f"{key}={value}\n")


def command_plan(args: argparse.Namespace) -> int:
    tag, tag_version = latest_tag()
    gradle_version = current_gradle_version()
    repo = os.environ.get("GITHUB_REPOSITORY", DEFAULT_REPO)

    if tag is None or tag_version is None:
        bootstrap = True
        current_version = parse_version(gradle_version)
        bump = "initial"
        new_version = current_version
        commit_range = "HEAD"
        should_release = True
    else:
        bootstrap = False
        current_version = tag_version
        entries = collect_entries(f"{tag}..HEAD")
        bump = determine_bump(entries)
        if bump == "none":
            print(f"No release-worthy commits since {tag}; skipping release.")
            set_output("should_release", "false")
            set_output("bootstrap", "false")
            set_output("bump", "none")
            set_output("version", format_version(current_version))
            set_output("tag", tag)
            if args.plan_file:
                Path(args.plan_file).write_text(
                    json.dumps(
                        {
                            "version": format_version(current_version),
                            "tag": tag,
                            "bump": "none",
                            "bootstrap": False,
                            "entries": [],
                        },
                        indent=2,
                    ),
                    encoding="utf-8",
                )
            if args.notes_file:
                Path(args.notes_file).write_text("", encoding="utf-8")
            return 0
        new_version = bump_version(current_version, bump)
        commit_range = f"{tag}..HEAD"

    entries = collect_entries(commit_range)
    version_str = format_version(new_version)
    tag_str = f"v{version_str}"
    sections_md, used_sections = render_sections(entries)

    notes_parts: list[str] = []
    if sections_md:
        notes_parts.append(f"## What's Changed\n\n{sections_md}")
    elif bootstrap:
        notes_parts.append("Initial release of Lava Infused.")
    else:
        notes_parts.append("Maintenance release.")
    if not bootstrap and tag:
        notes_parts.append(
            f"**Full Changelog**: https://github.com/{repo}/compare/{tag}...{tag_str}"
        )
    notes = "\n\n".join(notes_parts) + "\n"

    plan = {
        "version": version_str,
        "tag": tag_str,
        "bump": bump,
        "bootstrap": bootstrap,
        "previous_tag": tag,
        "previous_version": format_version(current_version),
        "entries": entries,
        "sections_md": sections_md,
        "sections": used_sections,
    }

    if args.plan_file:
        Path(args.plan_file).write_text(json.dumps(plan, indent=2), encoding="utf-8")
    if args.notes_file:
        Path(args.notes_file).write_text(notes, encoding="utf-8")

    set_output("should_release", "true")
    set_output("bootstrap", "true" if bootstrap else "false")
    set_output("bump", bump)
    set_output("version", version_str)
    set_output("tag", tag_str)
    set_output("previous_tag", tag or "")
    print(
        f"Planned release {tag_str} (bump={bump}, bootstrap={bootstrap}, "
        f"entries={len(entries)})"
    )
    return 0


def command_apply(args: argparse.Namespace) -> int:
    if args.plan_file:
        plan = json.loads(Path(args.plan_file).read_text(encoding="utf-8"))
        version = plan["version"]
        sections_md = plan.get("sections_md", "")
        bump = plan.get("bump", "")
    else:
        version = args.version
        bump = ""
        # Recompute entries from the latest tag for standalone usage.
        tag, _ = latest_tag()
        entries = collect_entries(f"{tag}..HEAD") if tag else collect_entries("HEAD")
        sections_md, _ = render_sections(entries)
    if not version:
        raise SystemExit("apply requires --version or --plan-file")

    # Update gradle.properties.
    props_path = Path("gradle.properties")
    props_text = props_path.read_text(encoding="utf-8")
    if not GRADLE_VERSION_RE.search(props_text):
        raise SystemExit("Could not find mod_version in gradle.properties")
    props_text = GRADLE_VERSION_RE.sub(f"mod_version={version}", props_text, count=1)
    props_path.write_text(props_text, encoding="utf-8")

    # Update CHANGELOG.md: reset [Unreleased] and insert the new version section.
    changelog_path = Path("CHANGELOG.md")
    changelog = changelog_path.read_text(encoding="utf-8")
    date_str = args.date or dt.date.today().isoformat()
    body = sections_md.strip() or "- Maintenance release."
    new_block = (
        "## [Unreleased]\n\n"
        "_No changes yet._\n\n"
        f"## [{version}] - {date_str}\n\n"
        f"{body}\n"
    )
    unreleased_pattern = re.compile(r"## \[Unreleased\][^\n]*\n.*?(?=\n## \[)", re.DOTALL)
    if unreleased_pattern.search(changelog):
        changelog = unreleased_pattern.sub(new_block, changelog, count=1)
    else:
        heading = f"## [{version}] - {date_str}\n\n{body}\n\n"
        first_section = re.search(r"^## \[", changelog, re.MULTILINE)
        if first_section:
            index = first_section.start()
            changelog = changelog[:index] + heading + changelog[index:]
        else:
            changelog = changelog.rstrip() + "\n\n" + heading
    changelog_path.write_text(changelog, encoding="utf-8")

    print(f"Applied version {version} to gradle.properties and CHANGELOG.md ({bump}).")
    return 0


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    subparsers = parser.add_subparsers(dest="command", required=True)

    plan_parser = subparsers.add_parser("plan", help="Compute the next release")
    plan_parser.add_argument("--notes-file", help="Write release notes markdown here")
    plan_parser.add_argument("--plan-file", help="Write the JSON release plan here")
    plan_parser.set_defaults(func=command_plan)

    apply_parser = subparsers.add_parser("apply", help="Apply a release to repository files")
    apply_parser.add_argument("--version", help="Version to write (without leading v)")
    apply_parser.add_argument("--plan-file", help="JSON plan file produced by plan")
    apply_parser.add_argument("--date", help="Release date (YYYY-MM-DD); defaults to today")
    apply_parser.set_defaults(func=command_apply)

    args = parser.parse_args(argv)
    return args.func(args)


if __name__ == "__main__":
    sys.exit(main())
