#!/usr/bin/env python3
"""Programmatic verification for generated animated lava-vein textures.

Checks each generated texture + `.png.mcmeta` pair for:
- valid animated strip geometry and metadata
- alpha silhouette preservation and stray pixels (including item masking)
- seamless tiling across all four edges
- seamless animation looping (last frame -> first frame)
- visible lava coverage/contrast while preserving the base texture
- uniqueness/variety across presets

Also exercises item mode with a vanilla item texture that has transparent
pixels and verifies veins never appear outside the item silhouette.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import sys
import zipfile
from io import BytesIO
from pathlib import Path
from typing import Any

import numpy as np
from PIL import Image

from lava_texture_generator import (
    DEFAULT_PRESETS_FILE,
    ROOT,
    TextureGeneratorError,
    default_output_path,
    load_base_image,
    load_presets,
    resolve_client_jar,
    resolve_settings,
    generate_animated_texture,
)


class VerificationFailure(Exception):
    pass


def _check(condition: bool, message: str) -> None:
    if not condition:
        raise VerificationFailure(message)


def _warm_mask(frames_rgb: np.ndarray) -> np.ndarray:
    return (
        (frames_rgb[..., 0] > frames_rgb[..., 1] * 1.35)
        & (frames_rgb[..., 0] > 100.0)
    )


def _hot_mask(frames_rgb: np.ndarray) -> np.ndarray:
    return (frames_rgb[..., 0] > 200.0) & (frames_rgb[..., 1] > 110.0)


def verify_texture(
    preset_name: str,
    settings: dict[str, Any],
    png_path: Path,
    base_image: Image.Image,
) -> dict[str, Any]:
    mcmeta_path = png_path.with_name(png_path.name + ".mcmeta")
    _check(png_path.exists(), f"{preset_name}: missing texture file {png_path}")
    _check(mcmeta_path.exists(), f"{preset_name}: missing animation metadata {mcmeta_path}")

    image = Image.open(png_path).convert("RGBA")
    width, height = image.size
    _check(height % width == 0, f"{preset_name}: strip height {height} is not a multiple of width {width}")
    frame_count = height // width
    expected_frames = int(settings["frames"])
    _check(frame_count == expected_frames, f"{preset_name}: expected {expected_frames} frames, got {frame_count}")
    _check(frame_count >= 2, f"{preset_name}: animation needs at least 2 frames")
    _check(width == base_image.width and width == base_image.height, f"{preset_name}: frame size does not match base texture")

    mcmeta = json.loads(mcmeta_path.read_text(encoding="utf-8"))
    animation = mcmeta.get("animation")
    _check(isinstance(animation, dict), f"{preset_name}: mcmeta missing 'animation' object")
    _check(
        animation.get("frametime") == int(settings["frametime"]),
        f"{preset_name}: mcmeta frametime {animation.get('frametime')} != {settings['frametime']}",
    )
    _check(
        bool(animation.get("interpolate", False)) == bool(settings.get("interpolate", True)),
        f"{preset_name}: mcmeta interpolate flag mismatch",
    )
    if "frames" in animation:
        _check(
            all(0 <= int(frame) < frame_count for frame in animation["frames"]),
            f"{preset_name}: animation frame index out of range",
        )

    frames = np.asarray(image, dtype=np.float32).reshape(frame_count, width, width, 4)
    rgb = frames[..., :3]
    alpha = frames[..., 3]

    base_rgba = np.asarray(base_image, dtype=np.float32)
    base_rgb = base_rgba[..., :3]
    base_alpha = base_rgba[..., 3]
    mode = str(settings.get("mode", "block"))

    # Alpha channel must be preserved exactly (no stray/new opaque pixels).
    for frame_index in range(frame_count):
        _check(
            np.array_equal(alpha[frame_index], base_alpha),
            f"{preset_name}: frame {frame_index} alpha channel differs from base mask",
        )
    if mode == "block":
        _check(np.all(alpha == 255.0), f"{preset_name}: block texture contains non-opaque pixels")
        _check(np.all(base_alpha == 255.0), f"{preset_name}: expected opaque base block texture")
    else:
        transparent = base_alpha == 0.0
        _check(transparent.any(), f"{preset_name}: item test base has no transparent pixels")
        for frame_index in range(frame_count):
            _check(
                np.array_equal(rgb[frame_index][transparent], base_rgb[transparent]),
                f"{preset_name}: frame {frame_index} painted veins outside item silhouette",
            )

    # Seamless tiling: the wrap boundary must look like any interior pixel boundary.
    col_seam = np.abs(rgb[:, :, 0] - rgb[:, :, -1]).mean()
    col_interior = np.abs(rgb[:, :, 1:] - rgb[:, :, :-1]).mean()
    row_seam = np.abs(rgb[:, 0, :] - rgb[:, -1, :]).mean()
    row_interior = np.abs(rgb[:, 1:, :] - rgb[:, :-1, :]).mean()
    col_ratio = float(col_seam / max(col_interior, 1e-6))
    row_ratio = float(row_seam / max(row_interior, 1e-6))
    if mode == "block":
        base_rgb_float = np.asarray(base_image.convert("RGB"), dtype=np.float32)
        base_col_ratio = float(
            np.abs(base_rgb_float[:, 0] - base_rgb_float[:, -1]).mean()
            / max(float(np.abs(base_rgb_float[:, 1:] - base_rgb_float[:, :-1]).mean()), 1e-6)
        )
        base_row_ratio = float(
            np.abs(base_rgb_float[0, :] - base_rgb_float[-1, :]).mean()
            / max(float(np.abs(base_rgb_float[1:, :] - base_rgb_float[:-1, :]).mean()), 1e-6)
        )
        col_limit = max(1.65, base_col_ratio * 1.45)
        row_limit = max(1.65, base_row_ratio * 1.45)
        _check(col_ratio <= col_limit, f"{preset_name}: vertical tile seam ratio too high ({col_ratio:.2f} > {col_limit:.2f})")
        _check(row_ratio <= row_limit, f"{preset_name}: horizontal tile seam ratio too high ({row_ratio:.2f} > {row_limit:.2f})")

    # Animated loop continuity: last -> first frame must be no worse than regular steps.
    consecutive = [
        float(np.abs(rgb[index] - rgb[(index + 1) % frame_count]).mean())
        for index in range(frame_count)
    ]
    loop_step = consecutive[-1]
    regular_steps = consecutive[:-1]
    mean_step = float(np.mean(regular_steps))
    _check(mean_step >= 1.0, f"{preset_name}: animation motion too subtle (mean step {mean_step:.2f})")
    _check(
        loop_step <= max(1.65 * mean_step, mean_step + 1.0),
        f"{preset_name}: animation loop discontinuity (last->first step {loop_step:.2f}, mean {mean_step:.2f})",
    )

    # Lava visibility and flow contrast.
    warm = _warm_mask(rgb)
    hot = _hot_mask(rgb)
    warm_fraction = float(warm.mean())
    hot_fraction = float(hot.mean())
    base_warm_fraction = float(_warm_mask(base_rgb).mean())
    warm_toned_base = base_warm_fraction >= 0.50
    warm_upper = max(0.70, base_warm_fraction + 0.15)
    _check(0.05 <= warm_fraction <= warm_upper, f"{preset_name}: warm vein coverage out of range ({warm_fraction:.2%})")
    _check(hot_fraction >= 0.02, f"{preset_name}: too few bright lava pixels ({hot_fraction:.2%})")
    _check(
        float(rgb.max()) - float(rgb.min()) >= 100.0,
        f"{preset_name}: insufficient contrast in generated frames",
    )

    # Veins must reach tile edges so identical adjacent blocks visibly connect.
    if mode == "block":
        edge_coverage = {
            "left": float(warm[:, :, 0].mean()),
            "right": float(warm[:, :, -1].mean()),
            "top": float(warm[:, 0, :].mean()),
            "bottom": float(warm[:, -1, :].mean()),
        }
        _check(
            all(value >= 0.01 for value in edge_coverage.values()),
            f"{preset_name}: veins do not reach all tile edges ({edge_coverage})",
        )
    else:
        opaque = base_alpha > 0.0
        changed = max(float(np.abs(rgb[index][opaque] - base_rgb[opaque]).mean()) for index in range(frame_count))
        _check(changed > 5.0, f"{preset_name}: veins were not applied inside the item silhouette")

    # Base texture must remain visible and recognizable in the rock areas.
    pixel_warm_fraction = warm.mean(axis=0)
    cool_mask = pixel_warm_fraction < 0.25
    cool_fraction = float(cool_mask.mean())
    if not warm_toned_base:
        _check(cool_fraction >= 0.25, f"{preset_name}: base rock texture is almost entirely covered ({cool_fraction:.2%})")
    base_lum = base_rgb.mean(axis=-1)
    out_lum = rgb.mean(axis=-1).mean(axis=0)
    x = base_lum[cool_mask]
    y = out_lum[cool_mask]
    if x.std() > 1e-3 and y.std() > 1e-3:
        correlation = float(np.corrcoef(x, y)[0, 1])
    else:
        correlation = 1.0
    if settings.get("animated_overlay") or warm_toned_base:
        # Animated overlays intentionally cover part of the base texture (e.g. a blender top),
        # and some bases (e.g. redstone block) are already warm-toned so no cool pixels remain.
        # Base correlation is not meaningful for those presets, but contrast/motion/tiling still are.
        correlation = float("nan")
    else:
        _check(correlation >= 0.50, f"{preset_name}: base texture detail not preserved in rock areas (corr {correlation:.2f})")

    digest = hashlib.sha256(png_path.read_bytes()).hexdigest()
    return {
        "frames": frame_count,
        "size": width,
        "warm_fraction": warm_fraction,
        "hot_fraction": hot_fraction,
        "col_seam_ratio": col_ratio,
        "row_seam_ratio": row_ratio,
        "loop_ratio": float(loop_step / max(mean_step, 1e-6)),
        "mean_motion": mean_step,
        "base_correlation": correlation,
        "digest": digest,
    }


def verify_item_masking(preset_data: dict[str, Any], client_jar: Path) -> dict[str, Any]:
    settings = resolve_settings("lava_infused_stone", preset_data, {"mode": "item"})
    with zipfile.ZipFile(client_jar) as archive:
        payload = archive.read("assets/minecraft/textures/item/diamond.png")
    base_image = Image.open(BytesIO(payload)).convert("RGBA")
    image, mcmeta = generate_animated_texture(base_image, settings)
    tmp_dir = Path("/tmp/lava-infused-item-mask-verify")
    tmp_dir.mkdir(parents=True, exist_ok=True)
    png_path = tmp_dir / "item_mask_test.png"
    image.save(png_path, format="PNG")
    png_path.with_name(png_path.name + ".mcmeta").write_text(json.dumps(mcmeta), encoding="utf-8")
    metrics = verify_texture("item_mask_test", settings, png_path, base_image)
    return metrics


def main() -> int:
    parser = argparse.ArgumentParser(description="Verify generated animated lava-vein textures.")
    parser.add_argument("--presets", type=Path, default=DEFAULT_PRESETS_FILE)
    parser.add_argument(
        "--output-dir",
        type=Path,
        default=None,
        help="Override output directory for every preset (defaults to textures/block or textures/item by mode)",
    )
    parser.add_argument("--client-jar", type=Path)
    parser.add_argument("--skip-item-test", action="store_true")
    args = parser.parse_args()

    try:
        preset_data = load_presets(args.presets)
        client_jar = resolve_client_jar(args.client_jar)
        results: dict[str, dict[str, Any]] = {}
        seeds: dict[int, str] = {}
        digests: dict[str, str] = {}

        for preset_name in sorted(preset_data["presets"]):
            settings = resolve_settings(preset_name, preset_data, {})
            seed = int(settings["seed"])
            _check(seed not in seeds, f"duplicate seed {seed} shared by {seeds.get(seed)} and {preset_name}")
            seeds[seed] = preset_name

            base_image = load_base_image(settings, None, client_jar)
            output_path = default_output_path(preset_name, settings, args.output_dir)
            metrics = verify_texture(preset_name, settings, output_path, base_image)
            _check(
                metrics["digest"] not in digests,
                f"{preset_name}: identical output to {digests.get(metrics['digest'])}",
            )
            digests[metrics["digest"]] = preset_name
            results[preset_name] = metrics
            if metrics["base_correlation"] == metrics["base_correlation"]:
                base_info = f"base corr {metrics['base_correlation']:.2f}"
            elif "redstone" in preset_name:
                base_info = "warm-toned base"
            else:
                base_info = "animated overlay"
            print(
                f"PASS {preset_name}: {metrics['frames']}x{metrics['size']}px frames | "
                f"warm {metrics['warm_fraction']:.1%}, hot {metrics['hot_fraction']:.1%} | "
                f"seam col {metrics['col_seam_ratio']:.2f} row {metrics['row_seam_ratio']:.2f} | "
                f"loop {metrics['loop_ratio']:.2f} | motion {metrics['mean_motion']:.2f} | "
                f"{base_info}"
            )

        # Verify variety: first frames of different presets must not be near-identical.
        names = sorted(results)
        first_frames: dict[str, np.ndarray] = {}
        for name in names:
            settings = resolve_settings(name, preset_data, {})
            output_path = default_output_path(name, settings, args.output_dir)
            image = np.asarray(Image.open(output_path).convert("RGB"), dtype=np.float32)
            first_frames[name] = image[: image.shape[1]]
        for i, name_a in enumerate(names):
            for name_b in names[i + 1 :]:
                diff = float(np.abs(first_frames[name_a] - first_frames[name_b]).mean())
                _check(diff >= 3.0, f"{name_a} and {name_b} look too similar (mean diff {diff:.2f})")
        print(f"PASS variety: {len(names)} unique presets with distinct motifs")

        if not args.skip_item_test:
            item_metrics = verify_item_masking(preset_data, client_jar)
            print(
                f"PASS item masking: alpha preserved, no stray pixels outside item silhouette "
                f"(warm {item_metrics['warm_fraction']:.1%}, motion {item_metrics['mean_motion']:.2f})"
            )
    except (TextureGeneratorError, VerificationFailure) as exc:
        print(f"FAIL: {exc}", file=sys.stderr)
        return 1

    print("All lava texture verifications passed.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
