#!/usr/bin/env python3
"""Reusable animated lava-vein texture generator.

Applies slow-flowing, glowing lava veins to a base block or item texture and
writes a vertically stacked animated texture strip plus its Minecraft
`.png.mcmeta` animation descriptor.

Design highlights:
- Block mode generates a toroidal (wrap-around) vein network with periodic
  domain warping and periodic flow waves. Copying the texture across a tile
  boundary stays seamless, and every frame loops back to frame 0, so adjacent
  copies of the same block connect and flow into each other.
- Item mode preserves the source alpha channel and never paints veins onto
  transparent pixels, so veins stay inside the actual item silhouette.
- Presets control the vein network (cell count, width, warp, anisotropy, flow
  directions, heat, glow, charring, seed), giving each block or item unique
  veins while sharing one generator.

Requires: Python 3.10+, Pillow, NumPy.
"""

from __future__ import annotations

import argparse
import io
import json
import math
import os
import sys
import zipfile
from pathlib import Path
from typing import Any, Iterable

import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
DEFAULT_PRESETS_FILE = Path(__file__).with_name("lava_texture_presets.json")
DEFAULT_CLIENT_JAR_CANDIDATES = (
    Path.home() / ".gradle/caches/neoformruntime/artifacts/minecraft_26.1.2_client.jar",
    Path.home() / ".local/share/PrismLauncher/libraries/com/mojang/minecraft/26.1.2/minecraft-26.1.2-client.jar",
)

# Lava temperature palette: dark crust red -> deep red -> orange -> yellow -> white-hot.
PALETTE_TEMPERATURES = np.array([0.0, 0.20, 0.40, 0.58, 0.75, 0.88, 1.0], dtype=np.float32)
PALETTE_COLORS = np.array(
    [
        [0.10, 0.010, 0.000],
        [0.44, 0.038, 0.000],
        [0.90, 0.155, 0.008],
        [1.00, 0.350, 0.020],
        [1.00, 0.620, 0.080],
        [1.00, 0.850, 0.300],
        [1.00, 0.980, 0.800],
    ],
    dtype=np.float32,
)

GLOW_COLOR = np.array([1.0, 0.33, 0.045], dtype=np.float32)


class TextureGeneratorError(Exception):
    """Raised for invalid inputs or configuration."""


def _smoothstep(edge0: float, edge1: float, x: np.ndarray) -> np.ndarray:
    t = np.clip((x - edge0) / (edge1 - edge0), 0.0, 1.0)
    return t * t * (3.0 - 2.0 * t)


def _lava_palette(temperature: np.ndarray) -> np.ndarray:
    t = np.clip(temperature, 0.0, 1.0)
    return np.stack(
        [np.interp(t, PALETTE_TEMPERATURES, PALETTE_COLORS[:, channel]) for channel in range(3)],
        axis=-1,
    ).astype(np.float32)


def _toroidal_distance(
    px: np.ndarray, py: np.ndarray, sites: np.ndarray, stretch: tuple[float, float]
) -> np.ndarray:
    dx = np.abs(px[None, :, :] - sites[:, 0, None, None])
    dx = np.minimum(dx, 1.0 - dx) * stretch[0]
    dy = np.abs(py[None, :, :] - sites[:, 1, None, None])
    dy = np.minimum(dy, 1.0 - dy) * stretch[1]
    return np.sqrt(dx * dx + dy * dy)


def _generate_sites(rng: np.random.Generator, count: int, stretch: tuple[float, float]) -> np.ndarray:
    """Best-candidate sampling on the torus for evenly spread, irregular plates."""
    sites: list[tuple[float, float]] = []
    for _ in range(count):
        best_candidate: tuple[float, float] | None = None
        best_distance = -1.0
        for _candidate in range(16):
            cand = rng.random(2)
            if not sites:
                best_candidate = (float(cand[0]), float(cand[1]))
                break
            dx = np.abs(cand[0] - np.array([s[0] for s in sites]))
            dx = np.minimum(dx, 1.0 - dx) * stretch[0]
            dy = np.abs(cand[1] - np.array([s[1] for s in sites]))
            dy = np.minimum(dy, 1.0 - dy) * stretch[1]
            distance = float(np.sqrt((dx * dx + dy * dy).min()))
            if distance > best_distance:
                best_distance = distance
                best_candidate = (float(cand[0]), float(cand[1]))
        assert best_candidate is not None
        sites.append(best_candidate)
    return np.array(sites, dtype=np.float32)


def _pool2d(values: np.ndarray, size: int, factor: int) -> np.ndarray:
    """Area-average a (size*factor, size*factor, ...) array down to (size, size, ...)."""
    if values.ndim == 2:
        return values.reshape(size, factor, size, factor).mean(axis=(1, 3))
    channels = values.shape[-1]
    return values.reshape(size, factor, size, factor, channels).mean(axis=(1, 3))


def _render_frame(
    frame_index: int,
    frames: int,
    resolution: int,
    settings: dict[str, Any],
    sites: np.ndarray,
    phases: dict[str, float],
) -> dict[str, np.ndarray]:
    size = resolution
    yy, xx = np.mgrid[0:size, 0:size].astype(np.float32)
    x = (xx + 0.5) / size
    y = (yy + 0.5) / size
    theta = 2.0 * math.pi * frame_index / frames

    two_pi = 2.0 * math.pi
    warp = float(settings["warp"])
    warp_x = warp * (
        0.46 * np.sin(two_pi * (1.0 * x + 2.0 * y) + phases["wx1"] + theta)
        + 0.34 * np.sin(two_pi * (2.0 * x - 1.0 * y) + phases["wx2"] - theta)
        + 0.20 * np.sin(two_pi * (-1.0 * x + 3.0 * y) + phases["wx3"])
    )
    warp_y = warp * (
        0.46 * np.sin(two_pi * (2.0 * x - 1.0 * y) + phases["wy1"] - theta)
        + 0.34 * np.sin(two_pi * (-1.0 * x + 1.0 * y) + phases["wy2"] + theta)
        + 0.20 * np.sin(two_pi * (3.0 * x + 1.0 * y) + phases["wy3"])
    )
    px = np.mod(x + warp_x, 1.0)
    py = np.mod(y + warp_y, 1.0)

    stretch = (float(settings["stretch"][0]), float(settings["stretch"][1]))
    distances = _toroidal_distance(px, py, sites, stretch)
    distances.sort(axis=0)
    edge = distances[1] - distances[0]
    junction = np.zeros_like(edge)
    if distances.shape[0] >= 3:
        junction = _smoothstep(0.10, 0.025, distances[2] - distances[0])

    width_mod = (
        1.0
        + 0.26 * np.sin(two_pi * (2.0 * x + 1.0 * y) + phases["w1"])
        + 0.14 * np.sin(two_pi * (1.0 * x - 2.0 * y) + phases["w2"] - theta)
    )
    half_width = max(0.005, float(settings["width"])) * np.clip(width_mod, 0.55, 1.45)
    half_width = half_width * (1.0 + 0.38 * junction)

    q = edge / half_width
    core = 1.0 - _smoothstep(0.50, 1.0, q)
    edge_heat = np.clip(1.0 - q, 0.0, 1.0)

    flow = settings["flow"]
    if len(flow) < 2:
        raise TextureGeneratorError("flow must contain at least two [fx, fy] wave vectors")
    f1, f2 = flow[0], flow[1]
    phase_warp = 1.35 * np.sin(two_pi * (1.0 * x + 1.0 * y) + phases["flow_warp"])
    flow_a = np.sin(
        two_pi * (float(f1[0]) * x + float(f1[1]) * y) + phases["flow_a"] + theta + phase_warp
    )
    flow_b = np.sin(
        two_pi * (float(f2[0]) * x + float(f2[1]) * y) + phases["flow_b"] - theta - phase_warp
    )
    pulse = 0.5 + 0.5 * np.clip(0.62 * flow_a + 0.38 * flow_b, -1.0, 1.0)
    hot = _smoothstep(0.55, 0.92, pulse)

    static_var = 0.5 + 0.5 * np.sin(
        two_pi * (2.0 * x - 3.0 * y) + phases["static"] + 0.8 * np.sin(two_pi * (x + y) + phases["static2"])
    )
    temperature = (
        float(settings["heat_bias"])
        + 0.24 * edge_heat
        + 0.10 * static_var
        + 0.50 * pulse
        + 0.08 * junction
        + 0.10 * hot
    )
    lava_rgb = _lava_palette(temperature)

    opacity = np.clip(float(settings["opacity"]) * (0.90 + 0.10 * pulse), 0.0, 1.0)
    vein_alpha = np.clip(core * opacity, 0.0, 1.0)

    halo = np.exp(-np.maximum(edge - half_width, 0.0) / (half_width * 0.95))
    glow = float(settings["glow"]) * halo * (1.0 - core)
    glow_premul = GLOW_COLOR[None, None, :] * glow[:, :, None]

    crust = np.exp(-((edge - half_width * 1.15) / (half_width * 0.38)) ** 2)
    crust = crust * (1.0 - core)

    return {
        "alpha": vein_alpha,
        "lava_premul": lava_rgb * vein_alpha[:, :, None],
        "glow_premul": glow_premul,
        "crust": crust,
    }


def generate_animated_texture(
    base_image: Image.Image,
    settings: dict[str, Any],
) -> tuple[Image.Image, dict[str, Any]]:
    """Generate an animated RGBA strip and its `.mcmeta` metadata for a base texture.

    The returned image has dimensions `(size, size * frames)` where `size` is the
    base texture width (textures must be square). `settings` must contain all
    generator parameters (merged preset + defaults).
    """
    if base_image.width != base_image.height:
        raise TextureGeneratorError(
            f"Base texture must be square, got {base_image.width}x{base_image.height}"
        )
    size = base_image.width
    if size < 4:
        raise TextureGeneratorError(f"Base texture is too small: {size}x{size}")

    frames = int(settings["frames"])
    if frames < 2:
        raise TextureGeneratorError("Animated textures require at least 2 frames")
    supersample = int(settings["supersample"])
    if supersample < 1:
        raise TextureGeneratorError("supersample must be >= 1")
    resolution = size * supersample

    mode = str(settings.get("mode", "block")).lower()
    if mode not in ("block", "item"):
        raise TextureGeneratorError(f"Unsupported mode: {mode!r} (expected 'block' or 'item')")
    if mode == "item":
        settings = dict(settings)
        settings.setdefault("_mask_alpha", True)

    seed = int(settings["seed"])
    rng = np.random.default_rng(seed)
    cells = int(settings["cells"])
    if cells < 2:
        raise TextureGeneratorError("cells must be >= 2")
    stretch = (float(settings["stretch"][0]), float(settings["stretch"][1]))
    if stretch[0] <= 0 or stretch[1] <= 0:
        raise TextureGeneratorError("stretch values must be > 0")
    sites = _generate_sites(rng, cells, stretch)
    phases = {
        key: float(rng.uniform(0.0, 2.0 * math.pi))
        for key in (
            "wx1",
            "wx2",
            "wx3",
            "wy1",
            "wy2",
            "wy3",
            "w1",
            "w2",
            "flow_warp",
            "flow_a",
            "flow_b",
            "static",
            "static2",
        )
    }

    base_rgba = np.asarray(base_image.convert("RGBA"), dtype=np.float32) / 255.0
    base_rgb = base_rgba[..., :3]
    base_alpha = base_rgba[..., 3]
    luminance = (
        0.299 * base_rgb[..., 0] + 0.587 * base_rgb[..., 1] + 0.114 * base_rgb[..., 2]
    )
    mask = base_alpha > 0.0  # item silhouette mask; blocks are fully opaque
    base_darken = float(settings.get("base_darken", 1.0))
    char_strength = float(settings.get("char", 0.45))
    lum_influence = float(settings.get("base_luminance_influence", 0.30))

    output_frames: list[np.ndarray] = []
    for frame_index in range(frames):
        layers = _render_frame(frame_index, frames, resolution, settings, sites, phases)
        alpha = _pool2d(layers["alpha"], size, supersample)[..., None]
        lava_premul = _pool2d(layers["lava_premul"], size, supersample)
        glow_premul = _pool2d(layers["glow_premul"], size, supersample)
        crust = _pool2d(layers["crust"], size, supersample)[..., None]

        base_shaded = base_rgb * base_darken * (1.0 - np.clip(crust * char_strength, 0.0, 1.0))
        lava_shaded = lava_premul * ((1.0 - lum_influence) + lum_influence * 2.0 * luminance[..., None])
        composed = base_shaded * (1.0 - alpha) + lava_shaded + glow_premul
        composed = np.clip(composed, 0.0, 1.0)

        if mode == "item":
            # Never paint outside the item silhouette: preserve transparent pixels verbatim.
            composed = np.where(mask[..., None], composed, base_rgb)

        frame_rgba = np.concatenate([composed, base_alpha[..., None]], axis=-1)
        output_frames.append((frame_rgba * 255.0 + 0.5).astype(np.uint8))

    strip = np.concatenate(output_frames, axis=0)
    image = Image.fromarray(strip, mode="RGBA")
    mcmeta = {
        "animation": {
            "frametime": int(settings["frametime"]),
            "interpolate": bool(settings.get("interpolate", True)),
        }
    }
    return image, mcmeta


def load_presets(path: Path) -> dict[str, Any]:
    if not path.exists():
        raise TextureGeneratorError(f"Preset file not found: {path}")
    with path.open(encoding="utf-8") as handle:
        data = json.load(handle)
    if "presets" not in data or not isinstance(data["presets"], dict):
        raise TextureGeneratorError(f"Preset file {path} must contain a 'presets' object")
    return data


def resolve_settings(preset_name: str, preset_data: dict[str, Any], overrides: dict[str, Any]) -> dict[str, Any]:
    if preset_name not in preset_data["presets"]:
        available = ", ".join(sorted(preset_data["presets"]))
        raise TextureGeneratorError(f"Unknown preset {preset_name!r}. Available: {available}")
    settings: dict[str, Any] = {}
    settings.update(preset_data.get("defaults", {}))
    settings.update(preset_data["presets"][preset_name])
    for key, value in overrides.items():
        if value is not None:
            settings[key] = value
    settings["name"] = preset_name
    if "seed" not in settings:
        raise TextureGeneratorError(f"Preset {preset_name!r} is missing 'seed'")
    if "source" not in settings and "base_layers" not in settings:
        raise TextureGeneratorError(f"Preset {preset_name!r} is missing 'source' or 'base_layers'")
    return settings


def resolve_client_jar(explicit: Path | None) -> Path:
    candidates: list[Path] = []
    if explicit is not None:
        candidates.append(explicit)
    env_jar = os.environ.get("MINECRAFT_CLIENT_JAR")
    if env_jar:
        candidates.append(Path(env_jar))
    candidates.extend(DEFAULT_CLIENT_JAR_CANDIDATES)
    for candidate in candidates:
        if candidate.exists():
            return candidate
    raise TextureGeneratorError(
        "Could not find the Minecraft client JAR. Pass --client-jar or --base, or set MINECRAFT_CLIENT_JAR. "
        "Checked: " + ", ".join(str(c) for c in candidates)
    )


def _read_jar_texture(archive: zipfile.ZipFile, source: str, jar: Path) -> Image.Image:
    try:
        payload = archive.read(source)
    except KeyError as exc:
        raise TextureGeneratorError(f"Texture {source!r} not found in {jar}") from exc
    return Image.open(io.BytesIO(payload)).convert("RGBA")


def _composite_layers(layers: list[Any], jar: Path) -> Image.Image:
    """Compose a base texture from vanilla/source layers.

    Supported blends:
    - normal: replace with the overlay (scaled by opacity).
    - luminance: multiply the current base by the overlay luminance normalized to
      its mean, tinting furnace/panel detail into the underlying block texture.
    - difference: apply the overlay only where it differs from `reference`
      (useful for overlaying the lit furnace opening on a tier block).
    - screen: brighten the base with the overlay.
    """
    if not layers:
        raise TextureGeneratorError("base_layers must contain at least one layer")
    with zipfile.ZipFile(jar) as archive:
        base_image: Image.Image | None = None
        for raw_layer in layers:
            layer = {"source": raw_layer} if isinstance(raw_layer, str) else dict(raw_layer)
            if "source" not in layer:
                raise TextureGeneratorError("Each base_layers entry requires a 'source'")
            overlay_image = _read_jar_texture(archive, str(layer["source"]), jar)
            if base_image is None:
                base_image = overlay_image
                continue
            if base_image.size != overlay_image.size:
                raise TextureGeneratorError(
                    f"Base layer sizes differ: {base_image.size} vs {overlay_image.size}"
                )
            base = np.asarray(base_image, dtype=np.float32) / 255.0
            overlay = np.asarray(overlay_image, dtype=np.float32) / 255.0
            base_rgb = base[..., :3]
            overlay_rgb = overlay[..., :3]
            opacity = float(np.clip(float(layer.get("opacity", 1.0)), 0.0, 1.0))
            blend = str(layer.get("blend", "normal")).lower()
            if blend == "normal":
                out_rgb = base_rgb * (1.0 - opacity) + overlay_rgb * opacity
            elif blend == "luminance":
                overlay_lum = (
                    0.299 * overlay_rgb[..., 0]
                    + 0.587 * overlay_rgb[..., 1]
                    + 0.114 * overlay_rgb[..., 2]
                )
                mean_lum = float(overlay_lum.mean())
                gamma = float(layer.get("gamma", 1.0))
                if mean_lum <= 1e-5:
                    factor = np.ones_like(overlay_lum)
                else:
                    factor = (overlay_lum / mean_lum) ** gamma
                out_rgb = base_rgb * ((1.0 - opacity) + opacity * factor[:, :, None])
            elif blend == "screen":
                out_rgb = 1.0 - (1.0 - base_rgb) * (1.0 - overlay_rgb * opacity)
            elif blend == "difference":
                reference = str(layer.get("reference", ""))
                if not reference:
                    raise TextureGeneratorError("difference layer requires a 'reference' source")
                ref_rgb = np.asarray(_read_jar_texture(archive, reference, jar), dtype=np.float32)[..., :3] / 255.0
                threshold = float(layer.get("threshold", 0.04))
                mask = (np.abs(overlay_rgb - ref_rgb).sum(axis=-1) > threshold).astype(np.float32)
                mix = (mask * opacity)[:, :, None]
                out_rgb = base_rgb * (1.0 - mix) + overlay_rgb * mix
            else:
                raise TextureGeneratorError(f"Unknown base layer blend: {blend!r}")
            out_rgb = np.clip(out_rgb, 0.0, 1.0)
            composed = np.concatenate([out_rgb, base[..., 3:4]], axis=-1)
            base_image = Image.fromarray((composed * 255.0 + 0.5).astype(np.uint8), mode="RGBA")
    assert base_image is not None
    return base_image


def load_base_image(
    settings: dict[str, Any], base_override: Path | None, client_jar: Path | None
) -> Image.Image:
    if base_override is not None:
        if not base_override.exists():
            raise TextureGeneratorError(f"Base texture not found: {base_override}")
        return Image.open(base_override)
    jar = resolve_client_jar(client_jar)
    if "base_layers" in settings:
        return _composite_layers(settings["base_layers"], jar)
    source = str(settings["source"])
    with zipfile.ZipFile(jar) as archive:
        return _read_jar_texture(archive, source, jar)


def write_texture(image: Image.Image, mcmeta: dict[str, Any], output_path: Path) -> tuple[Path, Path]:
    output_path.parent.mkdir(parents=True, exist_ok=True)
    image.save(output_path, format="PNG", optimize=True)
    mcmeta_path = output_path.with_name(output_path.name + ".mcmeta")
    mcmeta_path.write_text(json.dumps(mcmeta, indent=2) + "\n", encoding="utf-8")
    return output_path, mcmeta_path


def default_output_path(preset_name: str, settings: dict[str, Any], output_dir: Path | None) -> Path:
    stem = str(settings.get("output", preset_name))
    if output_dir is not None:
        return output_dir / f"{stem}.png"
    default_dir = ROOT / "src/main/resources/assets/lavainfused/textures"
    subdir = "block" if settings.get("mode", "block") == "block" else "item"
    return default_dir / subdir / f"{stem}.png"


def _parse_flow(value: str) -> list[list[int]]:
    vectors: list[list[int]] = []
    for part in value.split(";"):
        part = part.strip()
        if not part:
            continue
        fx_str, fy_str = part.split(",", 1)
        vectors.append([int(fx_str.strip()), int(fy_str.strip())])
    if len(vectors) < 2:
        raise argparse.ArgumentTypeError("flow must be 'fx,fy;fx,fy' with at least two vectors")
    return vectors


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(
        description="Generate animated lava-vein block/item textures.",
        formatter_class=argparse.ArgumentDefaultsHelpFormatter,
    )
    parser.add_argument("--presets", type=Path, default=DEFAULT_PRESETS_FILE, help="Preset JSON file")
    parser.add_argument("--preset", help="Generate one named preset")
    parser.add_argument("--all", action="store_true", help="Generate every preset in the preset file")
    parser.add_argument("--list-presets", action="store_true", help="List available presets and exit")
    parser.add_argument("--base", type=Path, help="Override base texture path (for single preset/base)")
    parser.add_argument("--output", type=Path, help="Output PNG path (single preset/base)")
    parser.add_argument("--output-dir", type=Path, help="Output directory for generated PNGs")
    parser.add_argument("--client-jar", type=Path, help="Minecraft client JAR to read vanilla textures from")
    parser.add_argument("--mode", choices=["block", "item"], help="Override texture mode")
    parser.add_argument("--seed", type=int, help="Override RNG seed")
    parser.add_argument("--cells", type=int, help="Override Voronoi plate count")
    parser.add_argument("--width", type=float, help="Override vein half-width (normalized)")
    parser.add_argument("--warp", type=float, help="Override domain warp amplitude")
    parser.add_argument("--stretch", nargs=2, type=float, metavar=("SX", "SY"), help="Override anisotropic stretch")
    parser.add_argument("--flow", type=_parse_flow, help="Override flow wave vectors: 'fx,fy;fx,fy'")
    parser.add_argument("--heat-bias", type=float, help="Override base lava temperature")
    parser.add_argument("--glow", type=float, help="Override glow halo strength")
    parser.add_argument("--char", type=float, help="Override charred edge strength")
    parser.add_argument("--frames", type=int, help="Override animation frame count")
    parser.add_argument("--frametime", type=int, help="Override ticks per animation frame")
    parser.add_argument("--supersample", type=int, help="Override supersampling factor")
    parser.add_argument("--no-interpolate", action="store_true", help="Disable animation frame interpolation")
    return parser


def main(argv: Iterable[str] | None = None) -> int:
    parser = build_parser()
    args = parser.parse_args(list(argv) if argv is not None else None)
    preset_data = load_presets(args.presets)

    if args.list_presets:
        for name in sorted(preset_data["presets"]):
            preset = preset_data["presets"][name]
            print(f"{name}: {preset.get('description', '')}".rstrip())
        return 0

    if not args.all and not args.preset:
        parser.error("Specify --preset NAME, --all, or --list-presets")
    if args.all and args.preset:
        parser.error("Use either --preset or --all, not both")

    overrides: dict[str, Any] = {
        "mode": args.mode,
        "seed": args.seed,
        "cells": args.cells,
        "width": args.width,
        "warp": args.warp,
        "stretch": args.stretch,
        "flow": args.flow,
        "heat_bias": args.heat_bias,
        "glow": args.glow,
        "char": args.char,
        "frames": args.frames,
        "frametime": args.frametime,
        "supersample": args.supersample,
    }
    if args.no_interpolate:
        overrides["interpolate"] = False

    if args.all:
        names = sorted(preset_data["presets"])
    else:
        names = [args.preset]

    if args.base is not None and (args.all or len(names) != 1):
        parser.error("--base can only be used with a single preset")

    generated = 0
    for name in names:
        settings = resolve_settings(name, preset_data, overrides)
        base_image = load_base_image(settings, args.base if not args.all else None, args.client_jar)
        image, mcmeta = generate_animated_texture(base_image, settings)
        if args.output is not None and not args.all:
            output_path = args.output
        else:
            output_path = default_output_path(name, settings, args.output_dir)
        png_path, mcmeta_path = write_texture(image, mcmeta, output_path)
        print(
            f"{name}: wrote {png_path.relative_to(ROOT) if png_path.is_relative_to(ROOT) else png_path} "
            f"({image.width}x{image.height}, {settings['frames']} frames) and {mcmeta_path.name}"
        )
        generated += 1
    print(f"Generated {generated} animated lava-vein texture(s).")
    return 0


if __name__ == "__main__":
    try:
        sys.exit(main())
    except TextureGeneratorError as exc:
        print(f"error: {exc}", file=sys.stderr)
        sys.exit(1)
