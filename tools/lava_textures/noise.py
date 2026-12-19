"""Seamlessly tileable periodic noise primitives.

All noise in this package is periodic on the unit square in X and Y, and
periodic in the animation parameter ``t`` when sampled over one loop. That is
what lets generated block textures wrap across adjacent block faces and lets
the frame sequence loop without a visible jump.
"""

from __future__ import annotations

from functools import lru_cache

import numpy as np


def fade(t: np.ndarray) -> np.ndarray:
    """Quintic Perlin fade curve."""
    return t * t * t * (t * (t * 6.0 - 15.0) + 10.0)


def smoothstep(edge0: float, edge1: float, x: np.ndarray) -> np.ndarray:
    """Smooth Hermite step from ``edge0`` to ``edge1``."""
    t = np.clip((x - edge0) / (edge1 - edge0), 0.0, 1.0)
    return t * t * (3.0 - 2.0 * t)


def mix_ramp(heat: np.ndarray, stops: list[tuple[float, tuple[int, int, int]]]) -> np.ndarray:
    """Map scalar ``heat`` values in 0..1 through a color ramp (0..1 floats)."""
    heat = np.clip(heat, 0.0, 1.0)
    out = np.zeros(heat.shape + (3,), dtype=np.float32)
    positions = np.array([stop[0] for stop in stops], dtype=np.float32)
    colors = np.array([stop[1] for stop in stops], dtype=np.float32) / 255.0
    for channel in range(3):
        out[..., channel] = np.interp(heat, positions, colors[:, channel])
    return out


@lru_cache(maxsize=512)
def _gradient_table(seed: int, px: int, py: int, pz: int) -> np.ndarray:
    rng = np.random.default_rng(seed)
    gradients = rng.normal(size=(px, py, pz, 3)).astype(np.float32)
    gradients /= np.linalg.norm(gradients, axis=-1, keepdims=True)
    gradients.flags.writeable = False
    return gradients


class PeriodicPerlin:
    """3D gradient noise with independent integer periods on each axis."""

    def __init__(self, seed: int, px: int, py: int, pz: int) -> None:
        self.gradients = _gradient_table(seed, px, py, pz)
        self.px, self.py, self.pz = px, py, pz

    def __call__(self, x: np.ndarray, y: np.ndarray, z: np.ndarray) -> np.ndarray:
        px, py, pz = self.px, self.py, self.pz
        xi = np.floor(x).astype(np.int64)
        yi = np.floor(y).astype(np.int64)
        zi = np.floor(z).astype(np.int64)
        xf = (x - xi).astype(np.float32)
        yf = (y - yi).astype(np.float32)
        zf = (z - zi).astype(np.float32)
        x0 = xi % px
        y0 = yi % py
        z0 = zi % pz
        x1 = (x0 + 1) % px
        y1 = (y0 + 1) % py
        z1 = (z0 + 1) % pz
        gradients = self.gradients

        def corner(ix: np.ndarray, iy: np.ndarray, iz: np.ndarray,
                   dx: np.ndarray, dy: np.ndarray, dz: np.ndarray) -> np.ndarray:
            g = gradients[ix, iy, iz]
            return g[..., 0] * dx + g[..., 1] * dy + g[..., 2] * dz

        n000 = corner(x0, y0, z0, xf, yf, zf)
        n100 = corner(x1, y0, z0, xf - 1.0, yf, zf)
        n010 = corner(x0, y1, z0, xf, yf - 1.0, zf)
        n110 = corner(x1, y1, z0, xf - 1.0, yf - 1.0, zf)
        n001 = corner(x0, y0, z1, xf, yf, zf - 1.0)
        n101 = corner(x1, y0, z1, xf - 1.0, yf, zf - 1.0)
        n011 = corner(x0, y1, z1, xf, yf - 1.0, zf - 1.0)
        n111 = corner(x1, y1, z1, xf - 1.0, yf - 1.0, zf - 1.0)
        u = fade(xf)
        v = fade(yf)
        w = fade(zf)
        nx00 = n000 + (n100 - n000) * u
        nx10 = n010 + (n110 - n010) * u
        nx01 = n001 + (n101 - n001) * u
        nx11 = n011 + (n111 - n011) * u
        nxy0 = nx00 + (nx10 - nx00) * v
        nxy1 = nx01 + (nx11 - nx01) * v
        return (nxy0 + (nxy1 - nxy0) * w) * np.float32(1.45)


def fbm3(
    x: np.ndarray,
    y: np.ndarray,
    z: np.ndarray,
    base_period: int,
    octaves: int,
    seed: int,
    *,
    time_period: int = 1,
    persistence: float = 0.5,
    lacunarity: float = 2.0,
) -> np.ndarray:
    """Periodic fractal Brownian motion built from :class:`PeriodicPerlin`.

    ``x`` and ``y`` are normalized tile coordinates; ``z`` is the animation
    phase (normally the loop progress ``t`` in ``[0, 1)``). Spatial and
    temporal periods stay integral at every octave so the result tiles across
    block edges and loops seamlessly.
    """
    total = np.zeros_like(x, dtype=np.float32)
    amplitude = 1.0
    norm = 0.0
    period = float(base_period)
    temporal = int(round(time_period))
    for octave in range(octaves):
        p = max(1, int(round(period)))
        pz = max(1, int(round(temporal)))
        noise = PeriodicPerlin(seed + octave * 7919, p, p, pz)(x * p, y * p, z * pz)
        total += amplitude * noise
        norm += amplitude
        amplitude *= persistence
        period *= lacunarity
        temporal = min(64, max(1, int(round(temporal * lacunarity)))) if temporal >= 1 else 1
    return total / norm
