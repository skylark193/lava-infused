#!/usr/bin/env python3
"""Run the texture generator test suite, failing if zero tests were discovered.

``python -m unittest discover`` exits 0 when a broken path matches no tests;
this wrapper keeps CI and local runs from passing silently. Equivalent verbose
command: ``python -m unittest discover -s tools/lava_textures/tests -v``.
"""

from __future__ import annotations

import sys
import unittest
from pathlib import Path


def main() -> int:
    tests_dir = Path(__file__).resolve().parent / "lava_textures" / "tests"
    if not tests_dir.is_dir():
        print(f"error: test directory not found: {tests_dir}", file=sys.stderr)
        return 1
    loader = unittest.TestLoader()
    suite = loader.discover(str(tests_dir))
    for error in loader.errors:
        print(error, file=sys.stderr)
    if loader.errors:
        return 1
    result = unittest.TextTestRunner(verbosity=2).run(suite)
    if result.testsRun == 0:
        print("error: no texture generator tests were discovered", file=sys.stderr)
        return 1
    return 0 if result.wasSuccessful() else 1


if __name__ == "__main__":
    raise SystemExit(main())
