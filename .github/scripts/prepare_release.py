#!/usr/bin/env python3
"""Prepare an automated release from Conventional Commits.

Reads the latest vX.Y.Z git tag and commits since then, determines the next
Semantic Version, updates gradle.properties and CHANGELOG.md, and writes
`release`, `version`, and `tag` outputs to $GITHUB_OUTPUT when available.

No third-party Python packages are required.
"""

from __future__ import annotations

import datetime as dt
import os
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
GRADLE_PROPERTIES = ROOT / "gradle.properties"
CHANGELOG = ROOT / "CHANGELOG.md"
SEMVER_TAG_RE = re.compile(r"^v(\d+)\.(\d+)\.(\d+)$")
CONVENTIONAL_RE = re.compile(
    r"^(?P<type>[a-zA-Z]+)(?:\((?P<scope>[^)\r\n]+)\))?(?P<breaking>!)?: (?P<desc>.+)$"
)
BREAKING_FOOTER_RE = re.compile(r"(?m)^BREAKING[ -]CHANGE:\s*")

CATEGORY_ORDER = [
    ("breaking", "Breaking Changes"),
    ("feat", "Added"),
    ("fix", "Fixed"),
    ("perf", "Performance"),
    ("revert", "Reverted"),
    ("docs", "Documentation"),
    ("refactor", "Refactored"),
    ("build", "Build"),
    ("ci", "Continuous Integration"),
    ("test", "Tests"),
    ("style", "Style"),
    ("chore", "Chores"),
    ("other", "Other Changes"),
]
CATEGORY_TITLES = dict(CATEGORY_ORDER)
RELEASE_TYPES = {"feat", "fix", "perf", "revert"}


def run_git(*args: str) -> str:
    result = subprocess.run(
        ["git", *args], cwd=ROOT, text=True, capture_output=True, check=False
    )
    if result.returncode != 0:
        raise RuntimeError(f"git {' '.join(args)} failed: {result.stderr.strip()}")
    return result.stdout


def read_current_version() -> str:
    content = GRADLE_PROPERTIES.read_text(encoding="utf-8")
    match = re.search(r"(?m)^mod_version=(.+?)\s*$", content)
    if not match:
        raise RuntimeError("mod_version not found in gradle.properties")
    version = match.group(1).strip()
    if not re.fullmatch(r"\d+\.\d+\.\d+", version):
        raise RuntimeError(f"Invalid mod_version in gradle.properties: {version!r}")
    return version


def write_gradle_version(version: str) -> None:
    content = GRADLE_PROPERTIES.read_text(encoding="utf-8")
    updated, count = re.subn(
        r"(?m)^mod_version=.*$", f"mod_version={version}", content
    )
    if count != 1:
        raise RuntimeError("Expected exactly one mod_version line in gradle.properties")
    GRADLE_PROPERTIES.write_text(updated, encoding="utf-8")


def latest_release_tag() -> tuple[str, tuple[int, int, int]] | None:
    tags = run_git("tag", "--merged", "HEAD", "--list", "v*", "--sort=-v:refname")
    for tag in tags.splitlines():
        tag = tag.strip()
        match = SEMVER_TAG_RE.match(tag)
        if match:
            return tag, tuple(int(part) for part in match.groups())
    return None


def commits_in_range(revision_range: str | None) -> list[dict[str, str]]:
    args = ["log", "--format=%H%x1f%s%x1f%b%x1e"]
    args.append(f"{revision_range}..HEAD" if revision_range else "HEAD")
    output = run_git(*args)
    commits = []
    for entry in output.split("\x1e"):
        entry = entry.strip("\n")
        if not entry:
            continue
        parts = entry.split("\x1f")
        if len(parts) < 3:
            continue
        sha, subject, body = parts[0].strip(), parts[1].strip(), parts[2]
        commits.append({"sha": sha, "subject": subject, "body": body})
    return commits


def classify(commit: dict[str, str]) -> dict[str, str]:
    match = CONVENTIONAL_RE.match(commit["subject"])
    breaking = bool(BREAKING_FOOTER_RE.search(commit["body"]))
    if match:
        commit_type = match.group("type").lower()
        scope = (match.group("scope") or "").strip()
        description = match.group("desc").strip()
        breaking = breaking or bool(match.group("breaking"))
        if breaking:
            category = "breaking"
        elif commit_type in CATEGORY_TITLES and commit_type != "breaking":
            category = commit_type
        else:
            category = "other"
        return {
            "sha": commit["sha"],
            "type": commit_type,
            "scope": scope,
            "description": description,
            "breaking": "true" if breaking else "false",
            "category": category,
        }
    return {
        "sha": commit["sha"],
        "type": "other",
        "scope": "",
        "description": commit["subject"],
        "breaking": "true" if breaking else "false",
        "category": "breaking" if breaking else "other",
    }


def determine_bump(classified: list[dict[str, str]]) -> str | None:
    bump_rank = {"none": 0, "patch": 1, "minor": 2, "major": 3}
    bump = "none"
    for commit in classified:
        if commit["breaking"] == "true":
            candidate = "major"
        elif commit["type"] == "feat":
            candidate = "minor"
        elif commit["type"] in ("fix", "perf", "revert"):
            candidate = "patch"
        else:
            candidate = "none"
        if bump_rank[candidate] > bump_rank[bump]:
            bump = candidate
    return None if bump == "none" else bump


def apply_bump(version: tuple[int, int, int], bump: str) -> str:
    major, minor, patch = version
    if bump == "major":
        major, minor, patch = major + 1, 0, 0
    elif bump == "minor":
        minor, patch = minor + 1, 0
    elif bump == "patch":
        patch += 1
    else:
        raise ValueError(f"Unknown bump: {bump}")
    return f"{major}.{minor}.{patch}"


def render_changelog_section(
    version: str, date: str, classified: list[dict[str, str]], repo: str
) -> str:
    grouped: dict[str, list[dict[str, str]]] = {}
    for commit in classified:
        grouped.setdefault(commit["category"], []).append(commit)

    lines = [f"## [{version}] - {date}", ""]
    for category, title in CATEGORY_ORDER:
        entries = grouped.get(category)
        if not entries:
            continue
        lines.append(f"### {title}")
        lines.append("")
        for commit in entries:
            prefix = f"**{commit['scope']}:** " if commit["scope"] else ""
            short_sha = commit["sha"][:7]
            link = f"https://github.com/{repo}/commit/{commit['sha']}"
            lines.append(f"- {prefix}{commit['description']} ([{short_sha}]({link}))")
        lines.append("")
    return "\n".join(lines).rstrip() + "\n"


def update_changelog(version: str, section: str) -> None:
    content = CHANGELOG.read_text(encoding="utf-8")
    if re.search(rf"(?m)^## \[{re.escape(version)}\](?:\s|$)", content):
        return
    marker = re.search(r"(?m)^## \[Unreleased\]\s*$", content)
    if not marker:
        raise RuntimeError("CHANGELOG.md is missing the '## [Unreleased]' heading")
    before = content[: marker.end()].rstrip() + "\n"
    remainder = content[marker.end() :].lstrip("\n")
    updated = f"{before}\n{section}"
    if remainder:
        updated += f"\n{remainder}"
    CHANGELOG.write_text(updated, encoding="utf-8")


def set_output(key: str, value: str) -> None:
    output_path = os.environ.get("GITHUB_OUTPUT")
    if output_path:
        with open(output_path, "a", encoding="utf-8") as handle:
            handle.write(f"{key}={value}\n")
    print(f"{key}={value}")


def main() -> int:
    repo = os.environ.get("GITHUB_REPOSITORY", "skylark193/lava-infused")
    current_version = read_current_version()
    latest = latest_release_tag()

    if latest is None:
        # First release: publish the version already declared in gradle.properties.
        next_version = current_version
        commit_range: str | None = None
        reason = "initial release"
    else:
        tag, tag_version = latest
        commits = commits_in_range(tag)
        if not commits:
            print(f"No commits since {tag}; nothing to release.")
            set_output("release", "false")
            set_output("version", current_version)
            set_output("tag", tag)
            return 0
        classified_all = [classify(commit) for commit in commits]
        bump = determine_bump(classified_all)
        if bump is None:
            print(f"No releasable Conventional Commits since {tag}; skipping release.")
            set_output("release", "false")
            set_output("version", current_version)
            set_output("tag", tag)
            return 0
        next_version = apply_bump(tag_version, bump)
        commit_range = tag
        reason = f"{bump} bump from {tag}"

    commits = commits_in_range(commit_range)
    classified = [classify(commit) for commit in commits]
    date = dt.datetime.now(dt.timezone.utc).strftime("%Y-%m-%d")

    section = render_changelog_section(next_version, date, classified, repo)
    write_gradle_version(next_version)
    update_changelog(next_version, section)

    print(f"Prepared release v{next_version} ({reason})")
    print(section)
    set_output("release", "true")
    set_output("version", next_version)
    set_output("tag", f"v{next_version}")
    return 0


if __name__ == "__main__":
    try:
        sys.exit(main())
    except Exception as exc:  # noqa: BLE001 - surface a clear CI failure
        print(f"error: {exc}", file=sys.stderr)
        sys.exit(1)
