#!/usr/bin/env python3
"""Generate the reusable grayscale dust icon used by auto-generated ore dusts.

The icon is intentionally near-white with shading so that Minecraft item tinting
(a constant per-material color in the dynamic item model definition) produces a
distinct colored dust for every detected raw ore while sharing one texture.
"""

from __future__ import annotations

import math
from pathlib import Path

import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
DEFAULT_OUTPUT = ROOT / "src/main/resources/assets/lavainfused/textures/item/generic_dust.png"


def _smoothstep(edge0: float, edge1: float, x: np.ndarray) -> np.ndarray:
    t = np.clip((x - edge0) / (edge1 - edge0), 0.0, 1.0)
    return t * t * (3.0 - 2.0 * t)


def generate_dust_icon(size: int = 16) -> Image.Image:
    factor = 8
    resolution = size * factor
    yy, xx = np.mgrid[0:resolution, 0:resolution].astype(np.float32)
    u = (xx + 0.5) / resolution
    v = (yy + 0.5) / resolution

    # Dust mound silhouette: a main pile plus a smaller upper mound and scattered grains.
    def ellipse(cx: float, cy: float, rx: float, ry: float) -> np.ndarray:
        return np.sqrt(((u - cx) / rx) ** 2 + ((v - cy) / ry) ** 2)

    main = 1.0 - _smoothstep(0.88, 1.0, ellipse(0.50, 0.66, 0.36, 0.22))
    upper = 1.0 - _smoothstep(0.86, 1.0, ellipse(0.47, 0.50, 0.25, 0.19))
    side_left = 1.0 - _smoothstep(0.86, 1.0, ellipse(0.30, 0.68, 0.16, 0.13))
    side_right = 1.0 - _smoothstep(0.86, 1.0, ellipse(0.70, 0.66, 0.17, 0.14))
    grains = np.zeros_like(u)
    for gx, gy, gr in (
        (0.16, 0.80, 0.045),
        (0.84, 0.80, 0.05),
        (0.24, 0.36, 0.04),
        (0.76, 0.40, 0.035),
        (0.52, 0.22, 0.04),
        (0.88, 0.58, 0.03),
        (0.12, 0.60, 0.03),
    ):
        grains = np.maximum(grains, 1.0 - _smoothstep(gr * 0.8, gr * 1.15, np.hypot(u - gx, v - gy)))

    alpha = np.clip(np.maximum.reduce([main, upper, side_left, side_right, grains]), 0.0, 1.0)

    # Grayscale shading: light from upper-left, darker toward the bottom/right edge, with
    # fine speckles so distinct dust grains remain visible after tinting.
    height = np.clip((0.82 - v) / 0.42, 0.0, 1.0)
    light = np.clip(0.55 + 0.45 * ((0.5 - u) * 0.8 + (0.5 - v) * 0.9) / 0.45, 0.0, 1.0)
    shade = 0.60 + 0.32 * height + 0.16 * light
    rng = np.random.default_rng(20270102)
    speckle = rng.normal(0.0, 0.055, size=(resolution, resolution)).astype(np.float32)
    shade = np.clip(shade + speckle, 0.0, 1.0)
    rgb = np.clip(0.78 + 0.22 * shade, 0.0, 1.0)

    # Darken the bottom rim slightly for depth.
    rim = _smoothstep(0.72, 0.92, ellipse(0.50, 0.68, 0.38, 0.24))
    rgb = rgb * (1.0 - 0.30 * rim)

    premultiplied = np.stack([rgb, rgb, rgb, alpha], axis=-1)
    premultiplied[..., :3] *= alpha[..., None]
    pooled = premultiplied.reshape(size, factor, size, factor, 4).mean(axis=(1, 3))
    out_alpha = pooled[..., 3]
    out_rgb = np.where(out_alpha[..., None] > 1e-4, pooled[..., :3] / np.maximum(out_alpha[..., None], 1e-4), 0.0)
    rgba = np.concatenate([np.clip(out_rgb, 0.0, 1.0), out_alpha[..., None]], axis=-1)
    # Quantize alpha to crisp pixel-art edges.
    rgba[..., 3] = np.where(rgba[..., 3] >= 0.25, 1.0, 0.0)
    return Image.fromarray((rgba * 255.0 + 0.5).astype(np.uint8), mode="RGBA")


def main() -> int:
    image = generate_dust_icon(16)
    DEFAULT_OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    image.save(DEFAULT_OUTPUT, format="PNG", optimize=True)
    print(f"Wrote {DEFAULT_OUTPUT}")


if __name__ == "__main__":
    raise SystemExit(main())
