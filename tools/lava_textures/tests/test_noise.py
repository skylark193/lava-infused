"""Tests for periodic noise primitives and seed derivation."""

from __future__ import annotations

import sys
import unittest
from pathlib import Path

import numpy as np

sys.path.insert(0, str(Path(__file__).resolve().parent))
sys.path.insert(0, str(Path(__file__).resolve().parents[2]))

from helpers import TOOLS_DIR  # noqa: F401  (also puts tools/ on sys.path)

from lava_textures import candidate_seed, derive_seed
from lava_textures.noise import fbm3, mix_ramp, smoothstep
from lava_textures.veins import FLOW_DIRECTIONS, VeinSettings, _base_points, _compute_masks, _grid, _worley


class NoiseTests(unittest.TestCase):
    def _grid_and_t(self):
        x = np.linspace(0.03, 0.97, 23, dtype=np.float32)
        y = np.linspace(0.07, 0.93, 19, dtype=np.float32)
        xx, yy = np.meshgrid(x, y)
        zz = np.full_like(xx, 0.0)
        return xx, yy, zz

    def test_fbm_is_periodic_in_x_and_y(self):
        xx, yy, zz = self._grid_and_t()
        base = fbm3(xx, yy, zz, 2, 2, 1234, time_period=1, persistence=0.4)
        shifted_x = fbm3(xx + 1.0, yy, zz, 2, 2, 1234, time_period=1, persistence=0.4)
        shifted_y = fbm3(xx, yy - 3.0, zz, 2, 2, 1234, time_period=1, persistence=0.4)
        np.testing.assert_allclose(base, shifted_x, atol=1e-5)
        np.testing.assert_allclose(base, shifted_y, atol=1e-5)

    def test_fbm_is_periodic_in_time(self):
        xx, yy, _ = self._grid_and_t()
        seed = 4242
        zero = fbm3(xx, yy, np.zeros_like(xx), 2, 2, seed, time_period=1, persistence=0.4)
        one = fbm3(xx, yy, np.ones_like(xx), 2, 2, seed, time_period=1, persistence=0.4)
        two = fbm3(xx, yy, np.full_like(xx, 2.0), 2, 2, seed, time_period=2, persistence=0.4)
        zero_t2 = fbm3(xx, yy, np.zeros_like(xx), 2, 2, seed, time_period=2, persistence=0.4)
        half = fbm3(xx, yy, np.full_like(xx, 0.5), 2, 2, seed, time_period=1, persistence=0.4)
        np.testing.assert_allclose(zero, one, atol=1e-5)
        np.testing.assert_allclose(zero_t2, two, atol=1e-5)
        self.assertGreater(float(np.abs(zero - half).max()), 0.05)

    def test_smoothstep_and_ramp(self):
        values = np.array([-1.0, 0.0, 0.5, 1.0, 2.0], dtype=np.float32)
        stepped = smoothstep(0.0, 1.0, values)
        np.testing.assert_allclose(stepped, [0.0, 0.0, 0.5, 1.0, 1.0], atol=1e-6)
        stops = [(0.0, (0, 0, 0)), (1.0, (255, 255, 255))]
        ramp = mix_ramp(np.array([0.0, 0.5, 1.0], dtype=np.float32), stops)
        np.testing.assert_allclose(ramp[0], [0.0, 0.0, 0.0])
        np.testing.assert_allclose(ramp[1], [0.5, 0.5, 0.5])
        np.testing.assert_allclose(ramp[2], [1.0, 1.0, 1.0])

    def test_worley_is_toroidal(self):
        xx, yy = np.meshgrid(
            np.linspace(0.01, 0.99, 11, dtype=np.float32),
            np.linspace(0.02, 0.98, 9, dtype=np.float32),
        )
        points = [(0.05, 0.10), (0.75, 0.45), (0.30, 0.85)]
        f1, f2 = _worley(xx, yy, points)
        s1, s2 = _worley(xx + 1.0, yy - 2.0, points)
        np.testing.assert_allclose(f1, s1, atol=1e-6)
        np.testing.assert_allclose(f2, s2, atol=1e-6)
        self.assertTrue(np.all(f2 >= f1 - 1e-7))

    def test_vein_masks_are_temporally_periodic(self):
        x, y = _grid(8, 8, 2)
        settings = VeinSettings(frames=4, supersample=2)
        seed = derive_seed("test", "stone.png")
        core_a, fil_a, glow_a = _compute_masks(x, y, 0.0, seed, settings)
        core_b, fil_b, glow_b = _compute_masks(x, y, 1.0, seed, settings)
        np.testing.assert_allclose(core_a, core_b, atol=1e-5)
        np.testing.assert_allclose(fil_a, fil_b, atol=1e-5)
        np.testing.assert_allclose(glow_a, glow_b, atol=1e-5)
        core_mid, _, _ = _compute_masks(x, y, 0.5, seed, settings)
        self.assertGreater(float(np.abs(core_a - core_mid).max()), 0.05)


class SeedTests(unittest.TestCase):
    def test_derive_seed_deterministic_and_distinct(self):
        first = derive_seed("lavainfused", "block/stone.png", 0)
        self.assertEqual(first, derive_seed("lavainfused", "block/stone.png", 0))
        self.assertNotEqual(first, derive_seed("lavainfused", "block/deepslate.png", 0))
        self.assertNotEqual(first, derive_seed("lavainfused", "block/stone.png", 1))
        self.assertNotEqual(first, derive_seed("other", "block/stone.png", 0))
        self.assertTrue(0 <= first < 1 << 64)
        seeds = {derive_seed("lavainfused", f"path/{index}.png", 0) for index in range(500)}
        self.assertEqual(len(seeds), 500)
        with self.assertRaises(ValueError):
            derive_seed("lavainfused", "x.png", -1)

    def test_candidate_seeds(self):
        base = derive_seed("lavainfused", "item/pickaxe.png")
        self.assertEqual(candidate_seed(base, 0), base)
        self.assertEqual(candidate_seed(base, 3), candidate_seed(base, 3))
        candidates = [candidate_seed(base, attempt) for attempt in range(64)]
        self.assertEqual(len(set(candidates)), 64)
        with self.assertRaises(ValueError):
            candidate_seed(-1, 0)
        with self.assertRaises(ValueError):
            candidate_seed(base, -1)

    def test_base_points_unique_and_toroidal(self):
        points = _base_points(12345, 5, 0.2)
        self.assertEqual(len(points), 5)
        for index, (px, py) in enumerate(points):
            self.assertTrue(0.0 <= px < 1.0)
            self.assertTrue(0.0 <= py < 1.0)
            for qx, qy in points[:index]:
                dx = min(abs(px - qx), 1.0 - abs(px - qx))
                dy = min(abs(py - qy), 1.0 - abs(py - qy))
                self.assertGreaterEqual((dx * dx + dy * dy) ** 0.5, 0.19)
        self.assertEqual(len(_base_points(12345, 12, 0.2)), 12)

    def test_flow_directions_are_integer_and_varied(self):
        self.assertTrue(all(isinstance(kx, int) and isinstance(ky, int) for kx, ky in FLOW_DIRECTIONS))
        self.assertGreater(len(set(FLOW_DIRECTIONS)), 4)


if __name__ == "__main__":
    unittest.main()
