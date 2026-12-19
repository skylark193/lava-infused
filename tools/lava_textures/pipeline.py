"""File pipeline: load base textures, write animated strips and ``.mcmeta`` files.

The output layout matches Minecraft's animated-texture convention:

* ``<name>.png`` is a vertical strip of ``frames`` square-or-rectangular cells,
  one frame per row, top to bottom. Each generated cell has the same dimensions
  as the input base texture (non-square inputs are supported because every
  sidecar declares explicit ``width`` and ``height`` frame dimensions).
* ``<name>.png.mcmeta`` is UTF-8 JSON with the nested ``"animation"`` object
  understood by Minecraft 26.1.2's ``AnimationMetadataSection`` codec.
"""

from __future__ import annotations

import hashlib
import json
from dataclasses import asdict
from pathlib import Path
from typing import Any

from PIL import Image, UnidentifiedImageError

from .veins import RenderResult, VeinSettings, derive_seed, render_animated

MANIFEST_FILENAME = "lava_textures_manifest.json"
MANIFEST_SCHEMA = 1


class TextureGenerationError(Exception):
    """Raised for invalid input files, output paths, or batch configuration."""


def build_mcmeta(
    *,
    frames: int,
    width: int,
    height: int,
    frametime: int,
    interpolate: bool,
) -> dict[str, Any]:
    """Build the sidecar JSON object for an animated texture strip."""
    if frames < 2:
        raise ValueError("animated textures require at least 2 frames")
    if width < 1 or height < 1:
        raise ValueError("frame width and height must be positive")
    if frametime < 1:
        raise ValueError("frametime must be positive")
    return {
        "animation": {
            "frames": list(range(int(frames))),
            "width": int(width),
            "height": int(height),
            "frametime": int(frametime),
            "interpolate": bool(interpolate),
        }
    }


def _sha256_bytes(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def _sha256_file(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        for chunk in iter(lambda: handle.read(65536), b""):
            digest.update(chunk)
    return digest.hexdigest()


def load_base_texture(path: Path) -> Image.Image:
    """Load a PNG base texture as RGBA, raising helpful errors."""
    if not path.exists():
        raise TextureGenerationError(f"input texture not found: {path}")
    if not path.is_file():
        raise TextureGenerationError(f"input texture is not a file: {path}")
    try:
        with Image.open(path) as image:
            image.load()
            if image.format != "PNG":
                raise TextureGenerationError(f"input texture must be a PNG file: {path}")
            rgba = image.convert("RGBA")
    except TextureGenerationError:
        raise
    except (UnidentifiedImageError, OSError) as exc:
        raise TextureGenerationError(f"could not read input texture {path}: {exc}") from exc
    if rgba.width < 1 or rgba.height < 1:
        raise TextureGenerationError(f"input texture has invalid dimensions: {path}")
    return rgba


def validate_output_png(path: Path) -> Path:
    """Ensure a single-file output path uses the exact ``.png`` suffix."""
    if path.suffix != ".png":
        raise TextureGenerationError(f"output path must end with .png: {path}")
    return path


def output_paths_for(output_path: Path, variants: int) -> list[Path]:
    """Return the output paths for ``variants`` layouts of one texture."""
    if not isinstance(variants, int) or isinstance(variants, bool) or not 1 <= variants <= 64:
        raise TextureGenerationError("variants must be an integer between 1 and 64")
    if variants == 1:
        return [output_path]
    prefix = output_path.stem
    suffix = output_path.suffix or ".png"
    return [
        output_path.with_name(f"{prefix}_v{index}{suffix}")
        for index in range(1, variants + 1)
    ]


def _write_result(result: RenderResult, output_path: Path) -> tuple[str, str]:
    output_path.parent.mkdir(parents=True, exist_ok=True)
    result.image.save(output_path, format="PNG")
    mcmeta_path = Path(str(output_path) + ".mcmeta")
    payload = build_mcmeta(
        frames=result.frames,
        width=result.width,
        height=result.height,
        frametime=result.settings.frametime,
        interpolate=result.settings.interpolate,
    )
    mcmeta_path.write_text(json.dumps(payload, indent=2) + "\n", encoding="utf-8")
    return _sha256_file(output_path), _sha256_file(mcmeta_path)


def _make_entry(
    *,
    source: str,
    key: str,
    kind: str,
    variant_index: int,
    output_display: str,
    mcmeta_display: str,
    master_seed: str,
    base_seed: int,
    result: RenderResult,
    input_sha256: str,
    output_sha256: str,
    mcmeta_sha256: str,
) -> dict[str, Any]:
    return {
        "source": source,
        "key": key,
        "kind": kind,
        "variant": variant_index,
        "output": output_display,
        "mcmeta": mcmeta_display,
        "width": result.width,
        "height": result.height,
        "frames": result.frames,
        "frametime": result.settings.frametime,
        "interpolate": result.settings.interpolate,
        "master_seed": str(master_seed),
        "base_seed": str(base_seed),
        "seed": str(result.seed),
        "seed_attempt": result.attempt,
        "input_sha256": input_sha256,
        "output_sha256": output_sha256,
        "mcmeta_sha256": mcmeta_sha256,
        "settings": asdict(result.settings),
        "probe": asdict(result.probe) if result.probe is not None else None,
    }


def _render_one(
    *,
    base_image: Image.Image,
    input_path: Path,
    input_sha256: str,
    output_path: Path,
    output_display: str,
    mcmeta_display: str,
    kind: str,
    key: str,
    variant_index: int,
    master_seed: str,
    settings: VeinSettings,
) -> dict[str, Any]:
    base_seed = derive_seed(master_seed, key, variant_index)
    result = render_animated(base_image, kind, base_seed, settings)
    output_sha, mcmeta_sha = _write_result(result, output_path)
    return _make_entry(
        source=Path(input_path).as_posix(),
        key=key,
        kind=kind,
        variant_index=variant_index,
        output_display=output_display,
        mcmeta_display=mcmeta_display,
        master_seed=master_seed,
        base_seed=base_seed,
        result=result,
        input_sha256=input_sha256,
        output_sha256=output_sha,
        mcmeta_sha256=mcmeta_sha,
    )


def generate_single(
    input_path: Path | str,
    output_path: Path | str,
    kind: str,
    *,
    master_seed: str = "lavainfused",
    variants: int = 1,
    settings: VeinSettings | None = None,
) -> dict[str, Any]:
    """Generate one or more animated textures from a single base texture.

    Returns a manifest dictionary with ``entries`` for each variant.
    """
    settings = settings or VeinSettings()
    settings.validate()
    if kind not in ("block", "item"):
        raise TextureGenerationError("kind must be 'block' or 'item'")
    if not isinstance(variants, int) or isinstance(variants, bool) or not 1 <= variants <= 64:
        raise TextureGenerationError("variants must be an integer between 1 and 64")

    input_path = Path(input_path)
    output_path = validate_output_png(Path(output_path))
    base_image = load_base_texture(input_path)
    input_sha = _sha256_file(input_path)
    key = Path(input_path).as_posix()
    paths = output_paths_for(output_path, variants)
    entries: list[dict[str, Any]] = []
    for variant_index, variant_path in enumerate(paths):
        variant_display = variant_path.as_posix()
        entries.append(
            _render_one(
                base_image=base_image,
                input_path=input_path,
                input_sha256=input_sha,
                output_path=variant_path,
                output_display=variant_display,
                mcmeta_display=variant_display + ".mcmeta",
                kind=kind,
                key=key,
                variant_index=variant_index,
                master_seed=master_seed,
                settings=settings,
            )
        )
    return {
        "schema": MANIFEST_SCHEMA,
        "tool": "lava_textures",
        "mode": "single",
        "kind": kind,
        "master_seed": str(master_seed),
        "variants": variants,
        "entries": entries,
    }


def _is_relative_to(path: Path, parent: Path) -> bool:
    try:
        path.relative_to(parent)
        return True
    except ValueError:
        return False


def discover_inputs(input_dir: Path, output_dir: Path) -> list[Path]:
    """Find PNG files under ``input_dir``, sorted, skipping a nested output dir."""
    input_resolved = input_dir.resolve()
    output_resolved = output_dir.resolve()
    if input_resolved == output_resolved:
        raise TextureGenerationError("input directory and output directory must be different")
    # Only skip the output subtree when it lies inside the scanned input tree.
    # If output_dir is a parent of input_dir, the inputs are legitimate and the
    # generated outputs land outside the scanned subtree anyway.
    skip_output = _is_relative_to(output_resolved, input_resolved)
    discovered: list[Path] = []
    for candidate in sorted(input_dir.rglob("*")):
        if not candidate.is_file():
            continue
        if candidate.suffix.lower() != ".png":
            continue
        if skip_output and _is_relative_to(candidate.resolve(), output_resolved):
            continue
        discovered.append(candidate)
    return discovered


def generate_batch(
    input_dir: Path | str,
    output_dir: Path | str,
    kind: str,
    *,
    master_seed: str = "lavainfused",
    variants: int = 1,
    settings: VeinSettings | None = None,
) -> dict[str, Any]:
    """Generate animated textures for every PNG under ``input_dir``.

    Relative directory structure is mirrored into ``output_dir``. Each input's
    layout seed is derived from its relative POSIX path, so the batch is
    reproducible regardless of where the input directory lives.
    """
    settings = settings or VeinSettings()
    settings.validate()
    if kind not in ("block", "item"):
        raise TextureGenerationError("kind must be 'block' or 'item'")
    if not isinstance(variants, int) or isinstance(variants, bool) or not 1 <= variants <= 64:
        raise TextureGenerationError("variants must be an integer between 1 and 64")

    input_dir = Path(input_dir)
    output_dir = Path(output_dir)
    if not input_dir.exists() or not input_dir.is_dir():
        raise TextureGenerationError(f"input directory not found: {input_dir}")

    inputs = discover_inputs(input_dir, output_dir)
    if not inputs:
        raise TextureGenerationError(f"no .png textures found under: {input_dir}")
    output_dir.mkdir(parents=True, exist_ok=True)

    entries: list[dict[str, Any]] = []
    for input_path in inputs:
        relative = input_path.relative_to(input_dir)
        key = relative.as_posix()
        source_display = key
        base_image = load_base_texture(input_path)
        input_sha = _sha256_file(input_path)
        if variants == 1:
            output_relatives = [relative.with_suffix(".png")]
        else:
            output_relatives = [
                relative.with_name(f"{relative.stem}_v{index}.png")
                for index in range(1, variants + 1)
            ]
        for variant_index, output_relative in enumerate(output_relatives):
            output_display = output_relative.as_posix()
            output_path = output_dir / output_relative
            entries.append(
                _render_one(
                    base_image=base_image,
                    input_path=Path(source_display),
                    input_sha256=input_sha,
                    output_path=output_path,
                    output_display=output_display,
                    mcmeta_display=output_display + ".mcmeta",
                    kind=kind,
                    key=key,
                    variant_index=variant_index,
                    master_seed=master_seed,
                    settings=settings,
                )
            )
    return {
        "schema": MANIFEST_SCHEMA,
        "tool": "lava_textures",
        "mode": "batch",
        "kind": kind,
        "master_seed": str(master_seed),
        "variants": variants,
        "input_dir": input_dir.as_posix(),
        "output_dir": output_dir.as_posix(),
        "entries": entries,
    }


def write_manifest(path: Path | str, manifest: dict[str, Any]) -> Path:
    """Write a manifest dictionary as pretty UTF-8 JSON."""
    manifest_path = Path(path)
    manifest_path.parent.mkdir(parents=True, exist_ok=True)
    manifest_path.write_text(json.dumps(manifest, indent=2) + "\n", encoding="utf-8")
    return manifest_path
