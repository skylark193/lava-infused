"""Shared synthetic base textures and helpers for the texture generator tests."""

from __future__ import annotations

import math
import sys
from pathlib import Path

import numpy as np
from PIL import Image

TOOLS_DIR = Path(__file__).resolve().parents[2]
if str(TOOLS_DIR) not in sys.path:
    sys.path.insert(0, str(TOOLS_DIR))


def make_stone(width: int = 16, height: int = 16, seed: int = 1) -> Image.Image:
    """Smooth mottled stone-like opaque base texture."""
    rng = np.random.default_rng(seed)
    base = np.full((height, width), 0.46, dtype=np.float32)
    coarse = rng.normal(0, 0.07, (4, 4)).astype(np.float32)
    low = np.asarray(
        Image.fromarray(coarse, mode="F").resize((width, height), Image.Resampling.BICUBIC)
    )
    base += low
    for _ in range(max(1, width * height // 25)):
        y = int(rng.integers(0, height))
        x = int(rng.integers(0, width))
        base[y, x] += float(rng.choice([-0.10, 0.09]))
    base = np.clip(base, 0.15, 0.8)
    rgb = np.stack([base, base * 0.99, base * 0.94], axis=-1)
    rgba = np.concatenate([rgb, np.ones((height, width, 1), dtype=np.float32)], axis=-1)
    return Image.fromarray(np.clip(rgba * 255.0 + 0.5, 0, 255).astype(np.uint8), "RGBA")


def make_solid(size: int = 16, color: tuple[int, int, int] = (110, 110, 105)) -> Image.Image:
    """Uniform opaque texture; isolates the generated vein layer in seam tests."""
    return Image.new("RGBA", (size, size), color + (255,))


def make_pickaxe() -> Image.Image:
    """Pickaxe-like RGBA item silhouette with transparent background."""
    width = height = 16
    pixels = np.zeros((height, width, 4), dtype=np.uint8)
    points = {
        (2, 12), (3, 12), (3, 11), (4, 11), (4, 10), (5, 10), (5, 9), (6, 9), (6, 8),
        (7, 8), (7, 7), (8, 7), (8, 6), (9, 6), (9, 5), (10, 5), (10, 4), (11, 4), (11, 3),
    }
    for x in range(5, 15):
        y = int(round(1.5 + 0.5 * ((x - 10) ** 2) / 10.0))
        for yy in range(max(0, y), min(height, y + 2)):
            points.add((x, yy))
    for x, y in points:
        if 0 <= x < width and 0 <= y < height:
            shade = 150 + int(30 * math.sin(x * 1.7 + y))
            pixels[y, x] = (shade, shade - 10, shade - 25, 255)
    return Image.fromarray(pixels, "RGBA")


def make_sword() -> Image.Image:
    """Sword-like RGBA item silhouette for a second item-shape test."""
    pixels = np.zeros((16, 16, 4), dtype=np.uint8)
    for step in range(2, 13):
        x = 14 - step
        y = step
        for offset in (0, 1):
            if 0 <= y + offset < 16 and 0 <= x + offset < 16:
                shade = 155 + (step % 3) * 12
                pixels[y + offset, x + offset] = (shade, shade, shade + 8, 255)
    for step in range(0, 3):
        x = 1 + step
        y = 14 - step
        for offset in (-1, 0, 1):
            yy = max(0, min(15, y + offset))
            pixels[yy, x] = (95, 70, 45, 255)
    return Image.fromarray(pixels, "RGBA")


def make_semi_transparent_item() -> Image.Image:
    """Small item with partially transparent edge pixels and empty corners."""
    image = make_pickaxe()
    pixels = np.asarray(image).copy()
    opaque = np.argwhere(pixels[..., 3] > 0)
    # Fade a handful of silhouette pixels without making them invisible.
    for y, x in opaque[::7]:
        pixels[y, x, 3] = 128
    return Image.fromarray(pixels, "RGBA")


def strip_frames(image: Image.Image, frames: int) -> np.ndarray:
    """Split a vertical animation strip into ``(frames, height, width, 4)``."""
    array = np.asarray(image)
    height = array.shape[0] // frames
    return array.reshape(frames, height, array.shape[1], 4)
