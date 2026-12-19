"""Reusable animated lava-vein texture generator for Minecraft block/item textures."""

from .pipeline import (
    MANIFEST_FILENAME,
    MANIFEST_SCHEMA,
    TextureGenerationError,
    build_mcmeta,
    generate_batch,
    generate_single,
    load_base_texture,
    write_manifest,
)
from .veins import (
    LayoutProbe,
    RenderResult,
    VeinSettings,
    candidate_seed,
    derive_seed,
    render_animated,
    render_direct,
)

__version__ = "1.0.0"

__all__ = [
    "LayoutProbe",
    "MANIFEST_FILENAME",
    "MANIFEST_SCHEMA",
    "RenderResult",
    "TextureGenerationError",
    "VeinSettings",
    "build_mcmeta",
    "candidate_seed",
    "derive_seed",
    "generate_batch",
    "generate_single",
    "load_base_texture",
    "render_animated",
    "render_direct",
    "write_manifest",
]
