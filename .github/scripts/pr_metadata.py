#!/usr/bin/env python3
"""Build pull-request title/body metadata from a branch's commits.

Writes:
  * ``title`` to ``$GITHUB_OUTPUT`` (multiline-safe)
  * ``pr-body.md`` in ``--output-dir``

The title is the newest Conventional Commit subject on the branch; if there is
none, a ``chore:`` title derived from the branch name is used. The body lists
every commit subject so the release script can see all commit types after a
squash merge.
"""

from __future__ import annotations

import argparse
import os
import re
import subprocess
import sys
from pathlib import Path

CONVENTIONAL_RE = re.compile(
    r"^(feat|fix|perf|refactor|docs|style|test|build|ci|chore|revert)"
    r"(\([^)]+\))?!?:\s+.+$"
)
BRANCH_PREFIX_RE = re.compile(r"^(feat|fix|docs|chore|refactor|test|perf|ci|build)/", re.IGNORECASE)


def run_git(*args: str) -> str:
    result = subprocess.run(
        ["git", *args], check=True, capture_output=True, text=True, encoding="utf-8"
    )
    return result.stdout


def parse_commits(base: str) -> list[tuple[str, str]]:
    log = run_git("log", "--reverse", "--format=%H%x1f%s%x1e", f"{base}..HEAD")
    commits: list[tuple[str, str]] = []
    for record in log.split("\x1e"):
        record = record.strip("\n")
        if not record:
            continue
        parts = record.split("\x1f", 1)
        if len(parts) == 2:
            commits.append((parts[0].strip(), parts[1].strip()))
    return commits


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--base", default="origin/main", help="Base ref to diff against")
    parser.add_argument("--output-dir", default=os.environ.get("RUNNER_TEMP", "."))
    args = parser.parse_args(argv)

    commits = parse_commits(args.base)
    branch = os.environ.get("GITHUB_REF_NAME", "").strip()
    if not branch:
        branch = run_git("rev-parse", "--abbrev-ref", "HEAD").strip()

    title = ""
    for _sha, subject in reversed(commits):
        candidate = re.sub(r"\s*\(#\d+\)$", "", subject).strip()
        if CONVENTIONAL_RE.match(candidate):
            title = candidate
            break
    if not title:
        slug = BRANCH_PREFIX_RE.sub("", branch)
        title = f"chore: merge {slug}" if slug else "chore: update branch"
    title = " ".join(title.split())
    if len(title) > 120:
        title = title[:117].rstrip() + "..."

    lines = ["## Summary", "", f"Automated pull request for `{branch}`.", "", "### Commits", ""]
    if commits:
        for _sha, subject in commits:
            lines.append(f"* {subject}")
    else:
        lines.append("* No commits found.")
    lines += ["", "---", "Created automatically by the branch pipeline.", ""]
    body = "\n".join(lines)

    output_dir = Path(args.output_dir)
    output_dir.mkdir(parents=True, exist_ok=True)
    (output_dir / "pr-body.md").write_text(body, encoding="utf-8")

    output_path = os.environ.get("GITHUB_OUTPUT")
    if output_path:
        with open(output_path, "a", encoding="utf-8") as handle:
            handle.write("title<<__PR_TITLE_EOF__\n")
            handle.write(f"{title}\n")
            handle.write("__PR_TITLE_EOF__\n")
    print(f"PR title: {title}")
    print(f"Commits: {len(commits)}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
