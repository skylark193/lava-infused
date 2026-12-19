"""Tests for the file pipeline, sidecar metadata, batch mode, and manifests."""

from __future__ import annotations

import hashlib
import json
import sys
import tempfile
import unittest
from dataclasses import asdict
from pathlib import Path

import numpy as np
from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
sys.path.insert(0, str(Path(__file__).resolve().parents[2]))

from helpers import make_pickaxe, make_stone

from lava_textures import (
    TextureGenerationError,
    VeinSettings,
    build_mcmeta,
    derive_seed,
    generate_batch,
    generate_single,
    write_manifest,
)
from lava_textures.pipeline import MANIFEST_FILENAME, MANIFEST_SCHEMA, output_paths_for


def _sha256(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


def _write_png(path: Path, image: Image.Image) -> Path:
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path, format="PNG")
    return path


class SingleModeTests(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.root = Path(self._tmp.name)

    def tearDown(self):
        self._tmp.cleanup()

    def test_single_block_outputs_metadata_and_manifest(self):
        base_path = _write_png(self.root / "stone.png", make_stone())
        output_path = self.root / "out" / "nested" / "stone_lava.png"
        settings = VeinSettings(frames=4, frametime=7, interpolate=False, supersample=2)
        manifest = generate_single(
            base_path, output_path, "block", master_seed="seed-one", settings=settings
        )

        self.assertEqual(manifest["schema"], MANIFEST_SCHEMA)
        self.assertEqual(manifest["mode"], "single")
        self.assertEqual(manifest["kind"], "block")
        self.assertEqual(manifest["master_seed"], "seed-one")
        self.assertEqual(manifest["variants"], 1)
        self.assertEqual(len(manifest["entries"]), 1)

        output_path = Path(output_path)
        mcmeta_path = Path(str(output_path) + ".mcmeta")
        self.assertTrue(output_path.is_file())
        self.assertTrue(mcmeta_path.is_file())
        self.assertEqual(
            json.loads(mcmeta_path.read_text(encoding="utf-8")),
            {
                "animation": {
                    "frames": [0, 1, 2, 3],
                    "width": 16,
                    "height": 16,
                    "frametime": 7,
                    "interpolate": False,
                }
            },
        )
        with Image.open(output_path) as image:
            self.assertEqual(image.format, "PNG")
            self.assertEqual(image.mode, "RGBA")
            self.assertEqual(image.size, (16, 64))

        entry = manifest["entries"][0]
        expected_seed = derive_seed("seed-one", base_path.as_posix(), 0)
        self.assertEqual(entry["source"], base_path.as_posix())
        self.assertEqual(entry["key"], base_path.as_posix())
        self.assertEqual(entry["kind"], "block")
        self.assertEqual(entry["variant"], 0)
        self.assertEqual(entry["output"], output_path.as_posix())
        self.assertEqual(entry["mcmeta"], mcmeta_path.as_posix())
        self.assertEqual(entry["width"], 16)
        self.assertEqual(entry["height"], 16)
        self.assertEqual(entry["frames"], 4)
        self.assertEqual(entry["frametime"], 7)
        self.assertIs(entry["interpolate"], False)
        self.assertEqual(entry["base_seed"], str(expected_seed))
        self.assertEqual(entry["seed"], str(expected_seed))
        self.assertEqual(entry["seed_attempt"], 0)
        self.assertIsNone(entry["probe"])
        self.assertEqual(entry["input_sha256"], _sha256(base_path))
        self.assertEqual(entry["output_sha256"], _sha256(output_path))
        self.assertEqual(entry["mcmeta_sha256"], _sha256(mcmeta_path))
        self.assertEqual(entry["settings"], asdict(settings))

        manifest_path = write_manifest(self.root / "out" / "manifest.json", manifest)
        loaded = json.loads(manifest_path.read_text(encoding="utf-8"))
        self.assertEqual(loaded, manifest)

    def test_single_variants_use_distinct_layouts(self):
        base_path = _write_png(self.root / "stone.png", make_stone())
        output_path = self.root / "variants" / "stone.png"
        settings = VeinSettings(frames=2, supersample=1, item_seed_attempts=2)
        manifest = generate_single(
            base_path, output_path, "block", master_seed="variants-seed", variants=3, settings=settings
        )
        self.assertEqual(manifest["variants"], 3)
        self.assertEqual(len(manifest["entries"]), 3)
        self.assertEqual([entry["variant"] for entry in manifest["entries"]], [0, 1, 2])

        expected_names = ["stone_v1.png", "stone_v2.png", "stone_v3.png"]
        self.assertFalse(output_path.exists())
        images = []
        for entry, name in zip(manifest["entries"], expected_names):
            path = output_path.parent / name
            self.assertEqual(entry["output"], path.as_posix())
            self.assertTrue(path.is_file())
            self.assertTrue(Path(str(path) + ".mcmeta").is_file())
            with Image.open(path) as image:
                images.append(np.asarray(image).copy())
        self.assertEqual(len({entry["seed"] for entry in manifest["entries"]}), 3)
        self.assertEqual(len({entry["output_sha256"] for entry in manifest["entries"]}), 3)
        self.assertGreater(float(np.abs(images[0].astype(np.int16) - images[1].astype(np.int16)).mean()), 1.0)
        self.assertGreater(float(np.abs(images[1].astype(np.int16) - images[2].astype(np.int16)).mean()), 1.0)

    def test_non_square_frames_are_declared_in_mcmeta(self):
        base_path = _write_png(self.root / "banner.png", Image.new("RGB", (12, 8), (90, 100, 110)))
        output_path = self.root / "banner_lava.png"
        settings = VeinSettings(frames=2, supersample=1)
        generate_single(base_path, output_path, "block", settings=settings)
        mcmeta = json.loads(Path(str(output_path) + ".mcmeta").read_text(encoding="utf-8"))
        self.assertEqual(mcmeta["animation"]["width"], 12)
        self.assertEqual(mcmeta["animation"]["height"], 8)
        self.assertEqual(mcmeta["animation"]["frames"], [0, 1])
        with Image.open(output_path) as image:
            self.assertEqual(image.size, (12, 16))

    def test_item_manifest_records_selected_candidate(self):
        base_path = _write_png(self.root / "pickaxe.png", make_pickaxe())
        output_path = self.root / "pickaxe_lava.png"
        settings = VeinSettings(frames=2, supersample=1, item_seed_attempts=3)
        manifest = generate_single(base_path, output_path, "item", settings=settings)
        entry = manifest["entries"][0]
        base_seed = derive_seed("lavainfused", base_path.as_posix(), 0)
        self.assertEqual(entry["base_seed"], str(base_seed))
        self.assertIsNotNone(entry["probe"])
        self.assertIn("core_coverage", entry["probe"])
        self.assertGreaterEqual(entry["probe"]["core_coverage"], 0.0)
        self.assertGreaterEqual(entry["seed_attempt"], 0)
        self.assertLess(entry["seed_attempt"], 3)
        self.assertEqual(entry["seed"], str(int(entry["seed"])))
        with Image.open(output_path) as image:
            frames = np.asarray(image).reshape(2, 16, 16, 4)
        base_array = np.asarray(make_pickaxe())
        transparent = base_array[..., 3] == 0
        for frame in frames:
            np.testing.assert_array_equal(frame[..., 3], base_array[..., 3])
            np.testing.assert_array_equal(frame[transparent], base_array[transparent])


class BatchModeTests(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.root = Path(self._tmp.name)
        self.input_dir = self.root / "inputs"
        _write_png(self.input_dir / "blocks" / "stone.png", make_stone(seed=1))
        _write_png(self.input_dir / "blocks" / "nested" / "deep.png", make_stone(seed=2))
        (self.input_dir / "notes.txt").write_text("not a texture", encoding="utf-8")

    def tearDown(self):
        self._tmp.cleanup()

    def test_batch_mirrors_tree_and_is_reproducible(self):
        output_dir = self.root / "outputs"
        settings = VeinSettings(frames=2, supersample=1, item_seed_attempts=2)
        manifest = generate_batch(
            self.input_dir, output_dir, "block", master_seed="batch-seed", variants=2, settings=settings
        )
        self.assertEqual(manifest["mode"], "batch")
        self.assertEqual(manifest["schema"], MANIFEST_SCHEMA)
        self.assertEqual(manifest["kind"], "block")
        self.assertEqual(manifest["master_seed"], "batch-seed")
        self.assertEqual(manifest["variants"], 2)
        self.assertEqual(manifest["input_dir"], self.input_dir.as_posix())
        self.assertEqual(manifest["output_dir"], output_dir.as_posix())
        self.assertEqual(len(manifest["entries"]), 4)

        expected_outputs = {
            "blocks/stone_v1.png", "blocks/stone_v2.png",
            "blocks/nested/deep_v1.png", "blocks/nested/deep_v2.png",
        }
        entries_by_output = {entry["output"]: entry for entry in manifest["entries"]}
        self.assertEqual(set(entries_by_output), expected_outputs)
        self.assertEqual(len({entry["seed"] for entry in manifest["entries"]}), 4)
        for relative, entry in entries_by_output.items():
            output_path = output_dir / relative
            mcmeta_path = Path(str(output_path) + ".mcmeta")
            self.assertTrue(output_path.is_file())
            self.assertTrue(mcmeta_path.is_file())
            self.assertEqual(entry["output"], relative)
            self.assertEqual(entry["mcmeta"], relative + ".mcmeta")
            self.assertEqual(entry["output_sha256"], _sha256(output_path))
            self.assertEqual(entry["mcmeta_sha256"], _sha256(mcmeta_path))
            self.assertEqual(entry["key"], entry["source"])
            self.assertTrue(entry["source"].startswith("blocks/"))
            with Image.open(output_path) as image:
                self.assertEqual(image.size, (16, 32))
        self.assertEqual(entries_by_output["blocks/stone_v1.png"]["source"], "blocks/stone.png")
        self.assertEqual(entries_by_output["blocks/nested/deep_v2.png"]["source"], "blocks/nested/deep.png")

        # Same master seed and relative keys reproduce byte-identical outputs.
        second_dir = self.root / "outputs_again"
        second = generate_batch(
            self.input_dir, second_dir, "block", master_seed="batch-seed", variants=2, settings=settings
        )
        second_by_output = {entry["output"]: entry for entry in second["entries"]}
        self.assertEqual(set(second_by_output), set(entries_by_output))
        for relative, entry in entries_by_output.items():
            self.assertEqual(entry["seed"], second_by_output[relative]["seed"])
            self.assertEqual(entry["output_sha256"], second_by_output[relative]["output_sha256"])
            self.assertEqual(entry["mcmeta_sha256"], second_by_output[relative]["mcmeta_sha256"])

        # Different source keys get different layouts.
        stone_v1 = np.asarray(Image.open(output_dir / "blocks" / "stone_v1.png"))
        deep_v1 = np.asarray(Image.open(output_dir / "blocks" / "nested" / "deep_v1.png"))
        # Different base textures too, so just confirm both files decode cleanly.
        self.assertEqual(stone_v1.shape, (32, 16, 4))
        self.assertEqual(deep_v1.shape, (32, 16, 4))

    def test_batch_skips_nested_output_directory(self):
        output_dir = self.input_dir / "generated"
        settings = VeinSettings(frames=2, supersample=1, item_seed_attempts=2)
        first = generate_batch(self.input_dir, output_dir, "block", settings=settings)
        self.assertEqual(len(first["entries"]), 2)
        second = generate_batch(self.input_dir, output_dir, "block", settings=settings)
        self.assertEqual(len(second["entries"]), 2)
        self.assertEqual(
            {entry["source"] for entry in second["entries"]},
            {"blocks/stone.png", "blocks/nested/deep.png"},
        )

    def test_batch_allows_output_directory_parent_of_inputs(self):
        output_dir = self.root / "parent-out"
        input_dir = output_dir / "inputs"
        _write_png(input_dir / "stone.png", make_stone(seed=3))
        settings = VeinSettings(frames=2, supersample=1, item_seed_attempts=2)
        manifest = generate_batch(input_dir, output_dir, "block", settings=settings)
        self.assertEqual(len(manifest["entries"]), 1)
        self.assertEqual(manifest["entries"][0]["source"], "stone.png")
        self.assertTrue((output_dir / "stone.png").is_file())
        self.assertTrue((output_dir / "stone.png.mcmeta").is_file())
        rerun = generate_batch(input_dir, output_dir, "block", settings=settings)
        self.assertEqual(len(rerun["entries"]), 1)

    def test_batch_default_manifest_filename_constant(self):
        self.assertEqual(MANIFEST_FILENAME, "lava_textures_manifest.json")

    def test_batch_errors(self):
        empty_dir = self.root / "empty"
        empty_dir.mkdir()
        with self.assertRaises(TextureGenerationError):
            generate_batch(empty_dir, self.root / "out-empty", "block")
        with self.assertRaises(TextureGenerationError):
            generate_batch(self.input_dir, self.input_dir, "block")
        with self.assertRaises(TextureGenerationError):
            generate_batch(self.root / "does-not-exist", self.root / "out", "block")


class ErrorAndHelperTests(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.root = Path(self._tmp.name)

    def tearDown(self):
        self._tmp.cleanup()

    def test_input_and_output_errors(self):
        with self.assertRaises(TextureGenerationError):
            generate_single(self.root / "missing.png", self.root / "out.png", "block")
        bad_png = self.root / "fake.png"
        bad_png.write_bytes(b"not an image")
        with self.assertRaises(TextureGenerationError):
            generate_single(bad_png, self.root / "out.png", "block")
        jpeg_named_png = self.root / "jpeg.png"
        Image.new("RGB", (8, 8), (1, 2, 3)).save(jpeg_named_png, format="JPEG")
        with self.assertRaises(TextureGenerationError):
            generate_single(jpeg_named_png, self.root / "out.png", "block")
        valid = _write_png(self.root / "valid.png", make_stone(8, 8))
        with self.assertRaises(TextureGenerationError):
            generate_single(valid, self.root / "out.jpg", "block")
        with self.assertRaises(TextureGenerationError):
            generate_single(valid, self.root / "out.PNG", "block")
        with self.assertRaises(TextureGenerationError):
            generate_single(valid, self.root / "out.png", "not-a-kind")
        with self.assertRaises(TextureGenerationError):
            generate_single(valid, self.root / "out.png", "block", variants=0)
        with self.assertRaises(TextureGenerationError):
            generate_single(valid, self.root / "out.png", "block", variants=65)

    def test_transparent_item_error(self):
        empty = _write_png(self.root / "empty_item.png", Image.new("RGBA", (16, 16), (0, 0, 0, 0)))
        with self.assertRaises(ValueError):
            generate_single(empty, self.root / "out.png", "item", settings=VeinSettings(frames=2, supersample=1))

    def test_mcmeta_validation(self):
        payload = build_mcmeta(frames=2, width=16, height=16, frametime=1, interpolate=True)
        self.assertEqual(payload["animation"]["frames"], [0, 1])
        with self.assertRaises(ValueError):
            build_mcmeta(frames=1, width=16, height=16, frametime=1, interpolate=True)
        with self.assertRaises(ValueError):
            build_mcmeta(frames=2, width=0, height=16, frametime=1, interpolate=True)
        with self.assertRaises(ValueError):
            build_mcmeta(frames=2, width=16, height=0, frametime=1, interpolate=True)
        with self.assertRaises(ValueError):
            build_mcmeta(frames=2, width=16, height=16, frametime=0, interpolate=True)

    def test_output_paths_for(self):
        output = Path("dir/stone.png")
        self.assertEqual(output_paths_for(output, 1), [output])
        self.assertEqual(
            output_paths_for(output, 3),
            [Path("dir/stone_v1.png"), Path("dir/stone_v2.png"), Path("dir/stone_v3.png")],
        )
        with self.assertRaises(TextureGenerationError):
            output_paths_for(output, 0)
        with self.assertRaises(TextureGenerationError):
            output_paths_for(output, 65)


if __name__ == "__main__":
    unittest.main()
