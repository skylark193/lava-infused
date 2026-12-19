"""Tests for the animated lava vein renderer."""

from __future__ import annotations

import sys
import unittest
from dataclasses import replace
from pathlib import Path

import numpy as np
from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
sys.path.insert(0, str(Path(__file__).resolve().parents[2]))

from helpers import (
    make_pickaxe,
    make_semi_transparent_item,
    make_solid,
    make_stone,
    make_sword,
    strip_frames,
)

from lava_textures import (
    VeinSettings,
    derive_seed,
    render_animated,
    render_direct,
)


FAST = VeinSettings(frames=4, supersample=2, item_seed_attempts=6)


def _red_dominant(pixels: np.ndarray) -> np.ndarray:
    rgb = pixels[..., :3].astype(np.int16)
    return (rgb[..., 0] > rgb[..., 1] * 1.3) & (rgb[..., 0] > rgb[..., 2] * 1.5)


class DirectRenderTests(unittest.TestCase):
    def test_dimensions_determinism_and_variation(self):
        base = make_stone()
        seed = derive_seed("test-suite", "stone.png")
        first = render_direct(base, "block", seed, FAST)
        second = render_direct(base, "block", seed, FAST)
        other = render_direct(base, "block", derive_seed("test-suite", "other.png"), FAST)

        self.assertEqual(first.mode, "RGBA")
        self.assertEqual(first.size, (16, 16 * FAST.frames))
        np.testing.assert_array_equal(np.asarray(first), np.asarray(second))
        self.assertGreater(float(np.abs(np.asarray(first, dtype=np.int16) - np.asarray(other, dtype=np.int16)).mean()), 2.0)

        frames = strip_frames(first, FAST.frames)
        self.assertEqual(frames.shape, (FAST.frames, 16, 16, 4))
        self.assertGreater(float(np.abs(frames[0].astype(np.int16) - frames[1].astype(np.int16)).mean()), 0.5)

    def test_default_settings_output(self):
        base = make_stone()
        result = render_animated(base, "block", derive_seed("test-suite", "default.png"))
        self.assertEqual(result.image.size, (16, 16 * VeinSettings().frames))
        self.assertEqual(result.frames, VeinSettings().frames)
        self.assertIsNone(result.probe)
        self.assertEqual(result.attempt, 0)
        self.assertEqual(result.seed, derive_seed("test-suite", "default.png"))

    def test_block_veins_tile_seamlessly(self):
        base = make_solid(16)
        settings = VeinSettings(frames=4, supersample=2, item_seed_attempts=2)
        for key in ("a/stone.png", "b/stone.png", "c/stone.png"):
            image = render_direct(base, "block", derive_seed("seam-test", key), settings)
            frames = strip_frames(image, settings.frames)
            rgb = frames[..., :3].astype(np.int16)
            for frame in range(settings.frames):
                current = rgb[frame]
                seam_cols = np.abs(current[:, 0] - current[:, -1]).mean()
                interior_cols = np.abs(current[:, 1:] - current[:, :-1]).mean(axis=0)
                seam_rows = np.abs(current[0, :] - current[-1, :]).mean()
                interior_rows = np.abs(current[1:, :] - current[:-1, :]).mean(axis=1)
                self.assertLessEqual(seam_cols, float(interior_cols.max()) * 2.0 + 3.0, key)
                self.assertLessEqual(seam_rows, float(interior_rows.max()) * 2.0 + 3.0, key)
            changed = float(np.abs(rgb.astype(np.float32) - np.asarray(base)[..., :3].astype(np.float32)).mean())
            self.assertGreater(changed, 3.0)
            self.assertGreater(int(_red_dominant(frames[0])[frames[0, ..., 3] > 0].sum()), 3)
        # Layouts differ visibly between blocks.
        image_a = np.asarray(render_direct(base, "block", derive_seed("seam-test", "a/stone.png"), settings))
        image_b = np.asarray(render_direct(base, "block", derive_seed("seam-test", "b/stone.png"), settings))
        self.assertGreater(float(np.abs(image_a.astype(np.int16) - image_b.astype(np.int16)).mean()), 2.0)

    def test_loop_is_seamless_and_animated(self):
        settings = VeinSettings(frames=8, supersample=2, item_seed_attempts=2)
        image = render_direct(make_solid(16), "block", derive_seed("loop-test", "stone.png"), settings)
        frames = strip_frames(image, settings.frames)
        rgb = frames[..., :3].astype(np.float32)
        deltas = [
            float(np.abs(rgb[index] - rgb[(index + 1) % settings.frames]).mean())
            for index in range(settings.frames)
        ]
        closing = deltas[-1]
        other_deltas = deltas[:-1]
        self.assertGreater(float(np.median(other_deltas)), 0.5)
        self.assertLessEqual(closing, max(other_deltas) * 1.5)
        self.assertLessEqual(closing, float(np.median(other_deltas)) * 2.5)
        self.assertGreater(float(np.abs(rgb[0] - rgb[settings.frames // 2]).mean()), 1.0)

    def test_non_square_and_hd_blocks(self):
        base = Image.new("RGBA", (12, 8), (100, 110, 120, 255))
        image = render_direct(base, "block", derive_seed("test", "rect.png"), VeinSettings(frames=2, supersample=1))
        self.assertEqual(image.size, (12, 8 * 2))
        frames = strip_frames(image, 2)
        self.assertEqual(frames.shape, (2, 8, 12, 4))
        self.assertGreater(int(np.count_nonzero(frames[0, ..., 0] > frames[0, ..., 2])), 0)

        hd = make_stone(32, 32)
        hd_image = render_direct(hd, "block", derive_seed("test", "hd.png"), VeinSettings(frames=2, supersample=1))
        self.assertEqual(hd_image.size, (32, 64))


class ItemRenderTests(unittest.TestCase):
    def test_item_preserves_silhouette_and_alpha(self):
        base = make_pickaxe()
        base_array = np.asarray(base)
        transparent = base_array[..., 3] == 0
        opaque = ~transparent
        self.assertTrue(transparent.any() and opaque.any())

        seed = derive_seed("item-test", "pickaxe.png")
        result = render_animated(base, "item", seed, FAST)
        self.assertIsNotNone(result.probe)
        self.assertGreater(result.probe.core_coverage, 0.05)
        self.assertGreaterEqual(result.probe.quadrants, 2.0)
        self.assertEqual(result.image.size, (16, 16 * FAST.frames))

        frames = strip_frames(result.image, FAST.frames)
        for frame in frames:
            np.testing.assert_array_equal(frame[..., 3], base_array[..., 3])
            np.testing.assert_array_equal(frame[transparent], base_array[transparent])

        changed = np.abs(
            frames[:, opaque, :3].astype(np.int16) - base_array[opaque, :3][None].astype(np.int16)
        )
        self.assertGreater(int(changed.max()), 30)
        for frame in frames:
            self.assertGreater(int(_red_dominant(frame)[opaque].sum()), 0)
        # Every frame inside the occupied mask is affected by the animation.
        frame_diffs = [
            float(np.abs(frames[index, opaque, :3].astype(np.int16)
                         - frames[(index + 1) % FAST.frames, opaque, :3].astype(np.int16)).mean())
            for index in range(FAST.frames)
        ]
        self.assertGreater(float(np.median(frame_diffs)), 0.2)

    def test_item_selection_is_deterministic_and_varied(self):
        base = make_pickaxe()
        seed = derive_seed("item-test", "pickaxe.png")
        first = render_animated(base, "item", seed, FAST)
        second = render_animated(base, "item", seed, FAST)
        np.testing.assert_array_equal(np.asarray(first.image), np.asarray(second.image))
        self.assertEqual(first.seed, second.seed)
        self.assertEqual(first.attempt, second.attempt)

        other = render_animated(base, "item", derive_seed("item-test", "other_pickaxe.png"), FAST)
        self.assertNotEqual(first.seed, other.seed)
        self.assertGreater(
            float(np.abs(np.asarray(first.image, dtype=np.int16) - np.asarray(other.image, dtype=np.int16)).mean()),
            1.0,
        )

    def test_single_attempt_uses_base_seed(self):
        settings = VeinSettings(frames=2, supersample=1, item_seed_attempts=1)
        seed = derive_seed("item-test", "pickaxe-single.png")
        result = render_animated(make_pickaxe(), "item", seed, settings)
        self.assertEqual(result.attempt, 0)
        self.assertEqual(result.seed, seed)

    def test_sword_shape_and_semi_transparent_item(self):
        for base in (make_sword(), make_semi_transparent_item()):
            base_array = np.asarray(base)
            transparent = base_array[..., 3] == 0
            solid = base_array[..., 3] > 0
            settings = VeinSettings(frames=2, supersample=2, item_seed_attempts=4)
            result = render_animated(base, "item", derive_seed("item-shapes", "shape.png"), settings)
            frames = strip_frames(result.image, settings.frames)
            for frame in frames:
                np.testing.assert_array_equal(frame[..., 3], base_array[..., 3])
                np.testing.assert_array_equal(frame[transparent], base_array[transparent])
            changed = np.abs(frames[0, solid, :3].astype(np.int16) - base_array[solid, :3].astype(np.int16))
            self.assertGreater(int(changed.max()), 5)

    def test_transparent_item_rejected(self):
        empty = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        with self.assertRaises(ValueError):
            render_direct(empty, "item", 123, FAST)
        with self.assertRaises(ValueError):
            render_animated(empty, "item", 123, FAST)


class ValidationTests(unittest.TestCase):
    def test_settings_validation(self):
        VeinSettings().validate()
        invalid = [
            {"frames": 1}, {"frames": 257}, {"frametime": 0}, {"frametime": 1001},
            {"interpolate": 1}, {"supersample": 0}, {"supersample": 9},
            {"veins": 2}, {"veins": 13}, {"min_point_distance": 0.01},
            {"min_point_distance": 0.5}, {"warp": -0.01}, {"warp": 0.4},
            {"point_motion": -0.01}, {"point_motion": 0.2}, {"core_width": 0.001},
            {"core_width": 0.25}, {"filament_width": 0.1}, {"filament_width": 1.0},
            {"glow_width": 0.01}, {"glow_width": 0.4}, {"glow_strength": 0.7},
            {"halo_strength": 0.6}, {"char_strength": 1.0}, {"flow_cycles": 0},
            {"flow_cycles": 9}, {"item_seed_attempts": 0}, {"item_seed_attempts": 65},
        ]
        for change in invalid:
            with self.subTest(change=change):
                with self.assertRaises(ValueError):
                    replace(VeinSettings(), **change).validate()

    def test_kind_and_seed_validation(self):
        base = make_solid(8)
        with self.assertRaises(ValueError):
            render_direct(base, "entity", 1, FAST)
        with self.assertRaises(ValueError):
            render_direct(base, "block", -1, FAST)
        with self.assertRaises(ValueError):
            render_direct(base, "block", 1 << 64, FAST)
        with self.assertRaises(ValueError):
            render_animated(base, "unknown", 1, FAST)


if __name__ == "__main__":
    unittest.main()
