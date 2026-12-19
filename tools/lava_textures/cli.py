"""Command-line interface for the animated lava vein texture generator."""

from __future__ import annotations

import argparse
import sys
from pathlib import Path
from typing import Sequence

from .pipeline import (
    MANIFEST_FILENAME,
    TextureGenerationError,
    generate_batch,
    generate_single,
    write_manifest,
)
from .veins import VeinSettings

DEFAULTS = VeinSettings()


def _add_common_options(parser: argparse.ArgumentParser) -> None:
    parser.add_argument(
        "--seed",
        default="lavainfused",
        metavar="MASTER_SEED",
        help="master seed string; layout seeds derive from it plus each input key/variant (default: lavainfused)",
    )
    parser.add_argument(
        "--variants",
        type=int,
        default=1,
        metavar="N",
        help="number of distinct layouts to generate per texture (1-64; default: 1)",
    )
    parser.add_argument(
        "--manifest",
        type=Path,
        default=None,
        metavar="PATH",
        help="manifest JSON output path (single: optional; batch: default <output-dir>/%s)" % MANIFEST_FILENAME,
    )
    parser.add_argument("--frames", type=int, default=DEFAULTS.frames, help="animation frame count (default: %(default)s)")
    parser.add_argument("--frametime", type=int, default=DEFAULTS.frametime, help="ticks per frame (default: %(default)s)")
    parser.add_argument(
        "--no-interpolate",
        dest="interpolate",
        action="store_false",
        default=DEFAULTS.interpolate,
        help="disable frame cross-fading (default: interpolate enabled)",
    )
    parser.add_argument(
        "--supersample",
        type=int,
        default=DEFAULTS.supersample,
        help="supersampling factor for anti-aliased downsampling (default: %(default)s)",
    )
    tuning = parser.add_argument_group("vein tuning")
    tuning.add_argument("--veins", type=int, default=DEFAULTS.veins, help="number of Voronoi vein cells (default: %(default)s)")
    tuning.add_argument(
        "--core-width",
        type=float,
        default=DEFAULTS.core_width,
        help="bright vein core width in tile units (default: %(default)s)",
    )
    tuning.add_argument(
        "--filament-width",
        type=float,
        default=DEFAULTS.filament_width,
        help="inner filament width as a fraction of core width (default: %(default)s)",
    )
    tuning.add_argument(
        "--glow-width",
        type=float,
        default=DEFAULTS.glow_width,
        help="glow falloff width in tile units (default: %(default)s)",
    )
    tuning.add_argument(
        "--glow-strength",
        type=float,
        default=DEFAULTS.glow_strength,
        help="glow opacity contribution (default: %(default)s)",
    )
    tuning.add_argument(
        "--halo-strength",
        type=float,
        default=DEFAULTS.halo_strength,
        help="ambient halo tint strength (default: %(default)s)",
    )
    tuning.add_argument(
        "--char-strength",
        type=float,
        default=DEFAULTS.char_strength,
        help="darkening of base texture around veins (default: %(default)s)",
    )
    tuning.add_argument(
        "--warp",
        type=float,
        default=DEFAULTS.warp,
        help="domain warp amplitude (default: %(default)s)",
    )
    tuning.add_argument(
        "--point-motion",
        type=float,
        default=DEFAULTS.point_motion,
        help="orbit radius of vein junctions per loop (default: %(default)s)",
    )
    tuning.add_argument(
        "--flow-cycles",
        type=int,
        default=DEFAULTS.flow_cycles,
        help="traveling pulse cycles per animation loop (default: %(default)s)",
    )
    tuning.add_argument(
        "--item-seed-attempts",
        type=int,
        default=DEFAULTS.item_seed_attempts,
        help="candidate layouts evaluated for item textures (default: %(default)s)",
    )
    parser.add_argument("--quiet", "-q", action="store_true", help="suppress per-file progress output")


def _settings_from_args(args: argparse.Namespace) -> VeinSettings:
    return VeinSettings(
        frames=args.frames,
        frametime=args.frametime,
        interpolate=args.interpolate,
        supersample=args.supersample,
        veins=args.veins,
        warp=args.warp,
        point_motion=args.point_motion,
        core_width=args.core_width,
        filament_width=args.filament_width,
        glow_width=args.glow_width,
        glow_strength=args.glow_strength,
        halo_strength=args.halo_strength,
        char_strength=args.char_strength,
        flow_cycles=args.flow_cycles,
        item_seed_attempts=args.item_seed_attempts,
    )


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(
        prog="generate_textures.py",
        description=(
            "Apply slow-flowing, seamlessly looping lava veins to Minecraft block or item "
            "textures and emit animated strip PNGs with .png.mcmeta sidecars."
        ),
        epilog=(
            "Examples:\n"
            "  python tools/generate_textures.py block base_stone.png out/stone_lava.png\n"
            "  python tools/generate_textures.py item base_pickaxe.png out/pickaxe_lava.png\n"
            "  python tools/generate_textures.py batch --kind block --input-dir art/blocks --output-dir out/blocks --variants 3\n"
        ),
        formatter_class=argparse.RawDescriptionHelpFormatter,
    )
    subparsers = parser.add_subparsers(dest="command", required=True)

    for name, help_text in (
        ("block", "generate an animated lava-vein block texture"),
        ("item", "generate an animated lava-vein item texture"),
    ):
        sub = subparsers.add_parser(name, help=help_text)
        sub.add_argument("input", type=Path, help="input base texture PNG")
        sub.add_argument("output", type=Path, help="output strip PNG path (must end with .png)")
        _add_common_options(sub)

    batch = subparsers.add_parser("batch", help="generate animated textures for a directory of PNGs")
    batch.add_argument("--kind", required=True, choices=("block", "item"), help="texture kind for all inputs")
    batch.add_argument("--input-dir", required=True, type=Path, help="directory to scan recursively for PNGs")
    batch.add_argument("--output-dir", required=True, type=Path, help="directory to write strips, sidecars, and manifest")
    _add_common_options(batch)
    return parser


def _print_entry(entry: dict, quiet: bool) -> None:
    if quiet:
        return
    attempt = ""
    if entry["kind"] == "item":
        attempt = f", attempt {entry['seed_attempt']}"
    print(
        f"[{entry['kind']}] {entry['source']} -> {entry['output']} "
        f"({entry['frames']} frames, {entry['frametime']}t, seed {entry['seed']}{attempt})"
    )


def _run(args: argparse.Namespace) -> int:
    settings = _settings_from_args(args)
    settings.validate()

    if args.command in ("block", "item"):
        manifest = generate_single(
            args.input,
            args.output,
            args.command,
            master_seed=args.seed,
            variants=args.variants,
            settings=settings,
        )
        for entry in manifest["entries"]:
            _print_entry(entry, args.quiet)
        if args.manifest is not None:
            manifest_path = write_manifest(args.manifest, manifest)
            if not args.quiet:
                print(f"manifest: {manifest_path.as_posix()}")
        return 0

    if args.command == "batch":
        manifest = generate_batch(
            args.input_dir,
            args.output_dir,
            args.kind,
            master_seed=args.seed,
            variants=args.variants,
            settings=settings,
        )
        manifest_path = args.manifest
        if manifest_path is None:
            manifest_path = args.output_dir / MANIFEST_FILENAME
        write_manifest(manifest_path, manifest)
        for entry in manifest["entries"]:
            _print_entry(entry, args.quiet)
        if not args.quiet:
            print(f"generated {len(manifest['entries'])} textures; manifest: {manifest_path.as_posix()}")
        return 0

    raise TextureGenerationError(f"unknown command: {args.command}")


def main(argv: Sequence[str] | None = None) -> int:
    parser = build_parser()
    args = parser.parse_args(argv)
    try:
        return _run(args)
    except (TextureGenerationError, ValueError, OSError) as exc:
        print(f"error: {exc}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
