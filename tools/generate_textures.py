#!/usr/bin/env python3
"""Launcher for the Lava Infused animated lava-vein texture generator."""

from __future__ import annotations

import sys
from pathlib import Path

if __package__ in (None, ""):
    sys.path.insert(0, str(Path(__file__).resolve().parent))

from lava_textures.cli import main

if __name__ == "__main__":
    raise SystemExit(main())
