"""Animated lava-vein texture renderer.

The renderer layers a slowly flowing, branching lava vein network over a base
block or item texture and produces a vertical Minecraft animation strip.

Design goals
------------
* **Seamless blocks:** every spatial field is periodic over the unit tile, and
  the Voronoi feature points live on a torus, so veins leaving one edge re-enter
  at the opposite edge. Adjacent instances of the same block connect naturally.
* **Seamless loops:** all time dependence is periodic over one animation loop
  (orbit motion, noise evolution, traveling pulses), so the last frame flows
  into the first and ``interpolate: true`` has no discontinuity to blend.
* **Item silhouette safety:** for items the vein layers are restricted to the
  base alpha mask; fully transparent pixels are copied back byte-for-byte and
  the alpha channel is never altered.
* **Per-texture variation:** layout seeds are derived deterministically from a
  master seed plus the input key (and optional variant index), and item
  textures pick the best-looking candidate layout from a small deterministic
  candidate set so veins reliably cross the occupied silhouette.
"""

from __future__ import annotations

import hashlib
import math
from dataclasses import dataclass
from functools import lru_cache
from typing import Literal

import numpy as np
from PIL import Image

from .noise import fbm3, mix_ramp, smoothstep

TextureKind = Literal["block", "item"]

RAMP_STOPS: list[tuple[float, tuple[int, int, int]]] = [
    (0.0, (45, 7, 3)),
    (0.20, (110, 18, 5)),
    (0.42, (205, 45, 4)),
    (0.62, (255, 110, 10)),
    (0.80, (255, 185, 45)),
    (1.0, (255, 244, 180)),
]

HALO_COLOR = np.array([255, 82, 10], dtype=np.float32) / np.float32(255.0)

# Integer toroidal wave vectors keep the traveling pulse periodic in X and Y.
FLOW_DIRECTIONS: tuple[tuple[int, int], ...] = (
    (1, 0), (0, 1), (-1, 0), (0, -1),
    (1, 1), (1, -1), (-1, 1), (-1, -1),
)

PROBE_FRAMES: tuple[float, ...] = (0.0, 0.5)
PROBE_TARGET_COVERAGE = 0.16


@dataclass(frozen=True)
class VeinSettings:
    """Tunable generation settings with conservative defaults."""

    frames: int = 24
    frametime: int = 5
    interpolate: bool = True
    supersample: int = 4
    veins: int = 5
    min_point_distance: float = 0.20
    warp: float = 0.12
    point_motion: float = 0.04
    core_width: float = 0.045
    filament_width: float = 0.36
    glow_width: float = 0.085
    glow_strength: float = 0.22
    halo_strength: float = 0.16
    char_strength: float = 0.50
    flow_cycles: int = 1
    item_seed_attempts: int = 16

    def validate(self) -> None:
        """Raise :class:`ValueError` if any setting is outside safe bounds."""
        if not isinstance(self.frames, int) or isinstance(self.frames, bool) or not 2 <= self.frames <= 256:
            raise ValueError("frames must be an integer between 2 and 256")
        if not isinstance(self.frametime, int) or isinstance(self.frametime, bool) or not 1 <= self.frametime <= 1000:
            raise ValueError("frametime must be an integer between 1 and 1000")
        if not isinstance(self.interpolate, bool):
            raise ValueError("interpolate must be a boolean")
        if not isinstance(self.supersample, int) or isinstance(self.supersample, bool) or not 1 <= self.supersample <= 8:
            raise ValueError("supersample must be an integer between 1 and 8")
        if not isinstance(self.veins, int) or isinstance(self.veins, bool) or not 3 <= self.veins <= 12:
            raise ValueError("veins must be an integer between 3 and 12")
        if not 0.05 <= self.min_point_distance <= 0.45:
            raise ValueError("min_point_distance must be between 0.05 and 0.45")
        if not 0.0 <= self.warp <= 0.35:
            raise ValueError("warp must be between 0.0 and 0.35")
        if not 0.0 <= self.point_motion <= 0.15:
            raise ValueError("point_motion must be between 0.0 and 0.15")
        if not 0.005 <= self.core_width <= 0.20:
            raise ValueError("core_width must be between 0.005 and 0.20")
        if not 0.20 <= self.filament_width <= 0.95:
            raise ValueError("filament_width must be between 0.20 and 0.95")
        if not self.core_width <= self.glow_width <= 0.35:
            raise ValueError("glow_width must be >= core_width and <= 0.35")
        if not 0.0 <= self.glow_strength <= 0.60:
            raise ValueError("glow_strength must be between 0.0 and 0.60")
        if not 0.0 <= self.halo_strength <= 0.50:
            raise ValueError("halo_strength must be between 0.0 and 0.50")
        if not 0.0 <= self.char_strength <= 0.95:
            raise ValueError("char_strength must be between 0.0 and 0.95")
        if not isinstance(self.flow_cycles, int) or isinstance(self.flow_cycles, bool) or not 1 <= self.flow_cycles <= 8:
            raise ValueError("flow_cycles must be an integer between 1 and 8")
        if not isinstance(self.item_seed_attempts, int) or isinstance(self.item_seed_attempts, bool) or not 1 <= self.item_seed_attempts <= 64:
            raise ValueError("item_seed_attempts must be an integer between 1 and 64")


@dataclass(frozen=True)
class LayoutProbe:
    """Quality measurements used to choose an item layout candidate."""

    core_coverage: float
    min_frame_coverage: float
    quadrants: float
    score: float


@dataclass(frozen=True)
class RenderResult:
    """Rendered animation strip plus reproducibility metadata."""

    image: Image.Image
    seed: int
    attempt: int
    width: int
    height: int
    frames: int
    settings: VeinSettings
    probe: LayoutProbe | None = None


def derive_seed(master_seed: str, key: str, variant: int = 0) -> int:
    """Derive a stable 64-bit layout seed from a master seed and input key."""
    if variant < 0:
        raise ValueError("variant must be >= 0")
    payload = f"{master_seed}\0{key}\0{int(variant)}".encode("utf-8")
    return int.from_bytes(hashlib.sha256(payload).digest()[:8], "big")


def candidate_seed(base_seed: int, attempt: int) -> int:
    """Deterministically derive the layout seed for candidate ``attempt``."""
    if not isinstance(base_seed, int) or isinstance(base_seed, bool) or not 0 <= base_seed < (1 << 64):
        raise ValueError("base_seed must be a 64-bit non-negative integer")
    if attempt < 0:
        raise ValueError("attempt must be >= 0")
    if attempt == 0:
        return base_seed
    digest = hashlib.sha256(f"{base_seed}:{attempt}".encode("ascii")).digest()
    return int.from_bytes(digest[:8], "big")


def _validate_kind(kind: str) -> None:
    if kind not in ("block", "item"):
        raise ValueError("kind must be 'block' or 'item'")


def _validate_seed(seed: int) -> None:
    if not isinstance(seed, int) or isinstance(seed, bool) or not 0 <= seed < (1 << 64):
        raise ValueError("seed must be a 64-bit non-negative integer")


def _torus_distance(a: tuple[float, float], b: tuple[float, float]) -> float:
    dx = abs(a[0] - b[0])
    dx = min(dx, 1.0 - dx)
    dy = abs(a[1] - b[1])
    dy = min(dy, 1.0 - dy)
    return math.hypot(dx, dy)


@lru_cache(maxsize=256)
def _base_points(seed: int, count: int, min_distance: float) -> tuple[tuple[float, float], ...]:
    """Place ``count`` points on the unit torus with best-effort spacing."""
    for relax in range(10):
        threshold = min_distance * (0.88 ** relax)
        rng = np.random.default_rng(seed + 1009 * relax)
        points: list[tuple[float, float]] = []
        attempts = 0
        while len(points) < count and attempts < 30000:
            attempts += 1
            candidate = (float(rng.random()), float(rng.random()))
            if all(_torus_distance(candidate, existing) >= threshold for existing in points):
                points.append(candidate)
        if len(points) == count:
            return tuple(points)
    raise ValueError(
        f"could not place {count} vein points with minimum distance {min_distance}; "
        "reduce the vein count or minimum point distance"
    )


def _animated_points(seed: int, t: float, settings: VeinSettings) -> list[tuple[float, float]]:
    rng = np.random.default_rng(seed + 500)
    points: list[tuple[float, float]] = []
    motion = settings.point_motion
    for bx, by in _base_points(seed, settings.veins, settings.min_point_distance):
        phase_x = float(rng.random()) * 2.0 * math.pi
        phase_y = float(rng.random()) * 2.0 * math.pi
        points.append((
            (bx + motion * math.sin(2.0 * math.pi * t + phase_x)) % 1.0,
            (by + motion * math.cos(2.0 * math.pi * t + phase_y)) % 1.0,
        ))
    return points


def _worley(x: np.ndarray, y: np.ndarray, points: list[tuple[float, float]]) -> tuple[np.ndarray, np.ndarray]:
    """Toroidal F1/F2 distances; the F2-F1 band forms the vein network."""
    f1 = np.full(x.shape, np.inf, dtype=np.float32)
    f2 = np.full(x.shape, np.inf, dtype=np.float32)
    for px, py in points:
        dx = x - px
        dx -= np.round(dx)
        dy = y - py
        dy -= np.round(dy)
        d2 = dx * dx + dy * dy
        closer = d2 < f1
        f2 = np.where(closer, f1, np.minimum(f2, d2))
        f1 = np.where(closer, d2, f1)
    return np.sqrt(f1), np.sqrt(f2)


def _grid(width: int, height: int, scale: int) -> tuple[np.ndarray, np.ndarray]:
    wi, hi = width * scale, height * scale
    xs = (np.arange(wi, dtype=np.float32) + np.float32(0.5)) / np.float32(wi)
    ys = (np.arange(hi, dtype=np.float32) + np.float32(0.5)) / np.float32(hi)
    return np.meshgrid(xs, ys)


def _downsample_mean(arr: np.ndarray, scale: int) -> np.ndarray:
    if scale == 1:
        return arr
    height = arr.shape[0] // scale
    width = arr.shape[1] // scale
    if arr.ndim == 2:
        return arr.reshape(height, scale, width, scale).mean(axis=(1, 3))
    return arr.reshape(height, scale, width, scale, arr.shape[2]).mean(axis=(1, 3))


def _compute_masks(
    x: np.ndarray,
    y: np.ndarray,
    t: float,
    seed: int,
    settings: VeinSettings,
) -> tuple[np.ndarray, np.ndarray, np.ndarray]:
    """Return ``(core, filament, glow)`` masks for one animation frame."""
    z = np.full_like(x, np.float32(t))
    w1 = fbm3(x, y, z, 2, 2, seed + 11, time_period=1, persistence=0.4)
    w2 = fbm3(x, y, z, 2, 2, seed + 22, time_period=1, persistence=0.4)
    w3 = fbm3(x, y, z, 5, 2, seed + 33, time_period=2, persistence=0.4)
    w4 = fbm3(x, y, z, 5, 2, seed + 44, time_period=2, persistence=0.4)
    amp = settings.warp
    qx = (x + amp * w1 + amp * 0.22 * w3) % 1.0
    qy = (y + amp * w2 + amp * 0.22 * w4) % 1.0

    points = _animated_points(seed, t, settings)
    f1, f2 = _worley(qx, qy, points)
    edge = f2 - f1

    width_mod = fbm3(x, y, z, 4, 2, seed + 3000, time_period=1, persistence=0.4)
    wmod = np.clip(0.9 + 0.55 * width_mod, 0.35, 1.65)
    vis_noise = fbm3(x, y, z, 3, 2, seed + 5000, time_period=1, persistence=0.4)
    vis = smoothstep(-0.45, 0.02, vis_noise)
    effective = edge / (wmod * (0.28 + 0.72 * vis))

    core = 1.0 - smoothstep(0.35, 1.0, effective / settings.core_width)
    filament = 1.0 - smoothstep(
        0.15, 0.9, effective / (settings.core_width * settings.filament_width)
    )
    glow = np.exp(-((effective / settings.glow_width) ** 2)) * (0.5 + 0.5 * vis)
    return core.astype(np.float32), filament.astype(np.float32), glow.astype(np.float32)


def _flow_direction(seed: int) -> tuple[int, int]:
    rng = np.random.default_rng(seed + 800)
    return FLOW_DIRECTIONS[int(rng.integers(0, len(FLOW_DIRECTIONS)))]


def _render_frame(
    base_native: np.ndarray,
    base_rgb: np.ndarray,
    mask_internal: np.ndarray,
    x: np.ndarray,
    y: np.ndarray,
    t: float,
    seed: int,
    settings: VeinSettings,
) -> np.ndarray:
    """Render one native-resolution RGBA frame as uint8."""
    z = np.full_like(x, np.float32(t))
    core, filament, glow = _compute_masks(x, y, t, seed, settings)

    kx, ky = _flow_direction(seed)
    phase_noise = fbm3(x, y, z, 2, 2, seed + 6000, time_period=1, persistence=0.4)
    flow = 0.5 + 0.5 * np.sin(
        2.0 * math.pi * (kx * x + ky * y + settings.flow_cycles * t) + 2.0 * phase_noise
    )
    pulse = 0.22 + 0.78 * (flow ** 1.35)
    mottle = fbm3(x, y, z, 9, 2, seed + 6500, time_period=2, persistence=0.45)
    fine = fbm3(x, y, z, 12, 2, seed + 7000, time_period=2, persistence=0.45)
    spark = smoothstep(0.55, 0.9, 0.5 + 0.5 * fine)

    heat = np.clip(
        core * (0.30 + 0.30 * pulse) * (0.84 + 0.16 * (0.5 + 0.5 * mottle))
        + filament * (0.16 + 0.56 * pulse)
        + 0.12 * spark * core,
        0.0,
        1.0,
    )
    color = mix_ramp(heat, RAMP_STOPS)
    alpha = np.clip(
        core * 0.98 + glow * settings.glow_strength * (1.0 - core), 0.0, 1.0
    )
    over = color * alpha[..., None]
    rim = np.clip(core * 0.22 + glow * (1.0 - core) * 0.9, 0.0, 1.0)

    mask = mask_internal
    alpha *= mask
    over *= mask[..., None]
    rim *= mask
    glow = glow * mask

    scale = settings.supersample
    alpha_low = np.clip(_downsample_mean(alpha, scale), 0.0, 1.0)
    over_low = _downsample_mean(over, scale)
    rim_low = np.clip(_downsample_mean(rim, scale), 0.0, 1.0)
    base_adjusted = base_rgb * (1.0 - settings.char_strength * rim_low[..., None])
    halo_low = _downsample_mean(
        glow[..., None] * (1.0 - core[..., None]) * HALO_COLOR[None, None, :]
        * settings.halo_strength,
        scale,
    )
    out_rgb = np.clip(
        base_adjusted * (1.0 - alpha_low[..., None]) + over_low + halo_low, 0.0, 1.0
    )

    out = np.empty(base_native.shape, dtype=np.uint8)
    out[..., :3] = np.clip(out_rgb * 255.0 + 0.5, 0.0, 255.0).astype(np.uint8)
    out[..., 3] = base_native[..., 3]
    transparent = base_native[..., 3] == 0
    out[transparent] = base_native[transparent]
    return out


def _prepare_base(base_image: Image.Image, kind: str) -> tuple[np.ndarray, np.ndarray, np.ndarray]:
    rgba = base_image.convert("RGBA")
    native = np.asarray(rgba, dtype=np.uint8)
    if not (native[..., 3] > 0).any():
        raise ValueError(f"{kind} texture has no opaque or semi-transparent pixels to draw on")
    return native, native.astype(np.float32) / np.float32(255.0), native[..., 3] > 0


def _render_strip(
    base_native: np.ndarray,
    base_arr: np.ndarray,
    mask_native: np.ndarray,
    seed: int,
    settings: VeinSettings,
) -> Image.Image:
    height, width = base_native.shape[:2]
    scale = settings.supersample
    x, y = _grid(width, height, scale)
    mask_internal = np.repeat(
        np.repeat(mask_native.astype(np.float32), scale, axis=0), scale, axis=1
    )
    base_rgb = base_arr[..., :3]
    frames = []
    for index in range(settings.frames):
        t = index / settings.frames
        frames.append(
            _render_frame(
                base_native, base_rgb, mask_internal, x, y, t, seed, settings
            )
        )
    strip = np.concatenate(frames, axis=0)
    return Image.fromarray(strip, mode="RGBA")


def render_direct(
    base_image: Image.Image,
    kind: str,
    seed: int,
    settings: VeinSettings | None = None,
) -> Image.Image:
    """Render an animation strip using ``seed`` exactly (no item search)."""
    settings = settings or VeinSettings()
    settings.validate()
    _validate_kind(kind)
    _validate_seed(seed)
    base_native, base_arr, mask_native = _prepare_base(base_image, kind)
    return _render_strip(base_native, base_arr, mask_native, seed, settings)


def _probe_layout(mask_native: np.ndarray, seed: int, settings: VeinSettings) -> LayoutProbe:
    """Score how well a candidate layout covers an item silhouette."""
    height, width = mask_native.shape
    scale = min(2, settings.supersample)
    x, y = _grid(width, height, scale)
    mask_float = mask_native.astype(np.float32)
    mask_sum = float(mask_float.sum())
    coverages: list[float] = []
    quadrants: list[int] = []
    half_h = height // 2
    half_w = width // 2
    for t in PROBE_FRAMES:
        core, _filament, _glow = _compute_masks(x, y, t, seed, settings)
        core_low = _downsample_mean(core * np.repeat(
            np.repeat(mask_float, scale, axis=0), scale, axis=1
        ), scale)
        coverages.append(float(core_low.sum() / mask_sum))
        touched = 0
        for y_slice in (slice(0, half_h), slice(half_h, height)):
            for x_slice in (slice(0, half_w), slice(half_w, width)):
                sub_mask = mask_native[y_slice, x_slice]
                sub_core = core_low[y_slice, x_slice]
                if int(np.count_nonzero(sub_mask & (sub_core > 0.15))) >= 2:
                    touched += 1
        quadrants.append(touched)

    average_coverage = float(np.mean(coverages))
    min_coverage = float(np.min(coverages))
    average_quadrants = float(np.mean(quadrants))
    coverage_score = 1.0 - min(
        abs(average_coverage - PROBE_TARGET_COVERAGE) / PROBE_TARGET_COVERAGE, 1.5
    )
    if average_coverage < 0.05:
        coverage_score -= 1.5 * (0.05 - average_coverage) / 0.05
    stability = min(1.0, min_coverage / max(average_coverage, 1e-6))
    score = coverage_score + 0.35 * stability + 0.55 * (average_quadrants / 4.0)
    return LayoutProbe(
        core_coverage=average_coverage,
        min_frame_coverage=min_coverage,
        quadrants=average_quadrants,
        score=score,
    )


def render_animated(
    base_image: Image.Image,
    kind: str,
    base_seed: int,
    settings: VeinSettings | None = None,
) -> RenderResult:
    """Render an animation strip, choosing a strong layout for item textures."""
    settings = settings or VeinSettings()
    settings.validate()
    _validate_kind(kind)
    _validate_seed(base_seed)
    rgba = base_image.convert("RGBA")
    base_native, base_arr, mask_native = _prepare_base(rgba, kind)
    height, width = base_native.shape[:2]

    chosen_seed = base_seed
    chosen_attempt = 0
    chosen_probe: LayoutProbe | None = None
    if kind == "item":
        best: tuple[LayoutProbe, int, int] | None = None
        for attempt in range(settings.item_seed_attempts):
            seed = candidate_seed(base_seed, attempt)
            probe = _probe_layout(mask_native, seed, settings)
            if best is None or probe.score > best[0].score:
                best = (probe, seed, attempt)
        assert best is not None
        chosen_probe, chosen_seed, chosen_attempt = best

    strip = _render_strip(base_native, base_arr, mask_native, chosen_seed, settings)
    return RenderResult(
        image=strip,
        seed=chosen_seed,
        attempt=chosen_attempt,
        width=width,
        height=height,
        frames=settings.frames,
        settings=settings,
        probe=chosen_probe,
    )
