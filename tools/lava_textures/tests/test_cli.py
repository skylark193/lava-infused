"""End-to-end CLI tests through the ``tools/generate_textures.py`` launcher."""

from __future__ import annotations

import json
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

import numpy as np
from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
sys.path.insert(0, str(Path(__file__).resolve().parents[2]))

from helpers import make_pickaxe, make_stone

ROOT = Path(__file__).resolve().parents[3]
LAUNCHER = ROOT / "tools" / "generate_textures.py"


def _run(*args: str) -> subprocess.CompletedProcess[str]:
    return subprocess.run(
        [sys.executable, str(LAUNCHER), *args],
        cwd=ROOT,
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
        timeout=120,
        check=False,
    )


def _write_png(path: Path, image: Image.Image) -> Path:
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path, format="PNG")
    return path


class CliTests(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.root = Path(self._tmp.name)

    def tearDown(self):
        self._tmp.cleanup()

    def test_block_single_with_manifest(self):
        base = _write_png(self.root / "stone.png", make_stone())
        output = self.root / "out" / "stone_lava.png"
        manifest = self.root / "out" / "manifest.json"
        result = _run(
            "block", str(base), str(output),
            "--frames", "2", "--frametime", "3", "--no-interpolate",
            "--supersample", "1", "--manifest", str(manifest), "--quiet",
        )
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assertEqual(result.stdout, "")
        self.assertTrue(output.is_file())
        self.assertTrue(Path(str(output) + ".mcmeta").is_file())
        self.assertTrue(manifest.is_file())
        mcmeta = json.loads(Path(str(output) + ".mcmeta").read_text(encoding="utf-8"))
        self.assertEqual(
            mcmeta["animation"],
            {"frames": [0, 1], "width": 16, "height": 16, "frametime": 3, "interpolate": False},
        )
        data = json.loads(manifest.read_text(encoding="utf-8"))
        self.assertEqual(data["mode"], "single")
        self.assertEqual(data["kind"], "block")
        self.assertEqual(len(data["entries"]), 1)
        self.assertEqual(data["entries"][0]["output"], output.as_posix())
        with Image.open(output) as image:
            self.assertEqual(image.size, (16, 32))

    def test_item_variants_and_transparency(self):
        base = _write_png(self.root / "pickaxe.png", make_pickaxe())
        output = self.root / "out" / "pickaxe_lava.png"
        result = _run(
            "item", str(base), str(output),
            "--frames", "2", "--supersample", "1", "--item-seed-attempts", "3",
            "--variants", "2", "--quiet",
        )
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assertEqual(result.stdout, "")
        self.assertFalse(output.exists())
        outputs = [self.root / "out" / f"pickaxe_lava_v{index}.png" for index in (1, 2)]
        base_array = np.asarray(make_pickaxe())
        transparent = base_array[..., 3] == 0
        images = []
        for path in outputs:
            self.assertTrue(path.is_file())
            self.assertTrue(Path(str(path) + ".mcmeta").is_file())
            with Image.open(path) as image:
                frames = np.asarray(image).reshape(2, 16, 16, 4)
            for frame in frames:
                np.testing.assert_array_equal(frame[..., 3], base_array[..., 3])
                np.testing.assert_array_equal(frame[transparent], base_array[transparent])
            images.append(frames)
        self.assertGreater(float(np.abs(images[0].astype(np.int16) - images[1].astype(np.int16)).mean()), 1.0)
        self.assertFalse((self.root / "out" / "lava_textures_manifest.json").exists())

    def test_batch_default_manifest_and_reproducibility(self):
        input_dir = self.root / "inputs"
        _write_png(input_dir / "a" / "one.png", make_stone(seed=11))
        _write_png(input_dir / "b" / "two.png", make_stone(seed=12))
        (input_dir / "readme.txt").write_text("ignored", encoding="utf-8")
        output_dir = self.root / "outputs"

        base_args = [
            "batch", "--kind", "block", "--input-dir", str(input_dir),
            "--seed", "cli-seed", "--variants", "2", "--frames", "2",
            "--supersample", "1", "--quiet",
        ]
        first = _run(*base_args, "--output-dir", str(output_dir))
        self.assertEqual(first.returncode, 0, first.stderr)
        manifest_path = output_dir / "lava_textures_manifest.json"
        self.assertTrue(manifest_path.is_file())
        manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
        self.assertEqual(manifest["mode"], "batch")
        self.assertEqual(manifest["master_seed"], "cli-seed")
        self.assertEqual(len(manifest["entries"]), 4)
        expected = {
            "a/one_v1.png", "a/one_v2.png", "b/two_v1.png", "b/two_v2.png",
        }
        self.assertEqual({entry["output"] for entry in manifest["entries"]}, expected)
        for entry in manifest["entries"]:
            path = output_dir / entry["output"]
            self.assertTrue(path.is_file())
            self.assertTrue(Path(str(path) + ".mcmeta").is_file())
        self.assertEqual(len({entry["seed"] for entry in manifest["entries"]}), 4)

        second_dir = self.root / "outputs-again"
        second = _run(*base_args, "--output-dir", str(second_dir))
        self.assertEqual(second.returncode, 0, second.stderr)
        manifest_second = json.loads(
            (second_dir / "lava_textures_manifest.json").read_text(encoding="utf-8")
        )
        first_entries = {entry["source"] + ":" + str(entry["variant"]): entry for entry in manifest["entries"]}
        second_entries = {entry["source"] + ":" + str(entry["variant"]): entry for entry in manifest_second["entries"]}
        self.assertEqual(set(first_entries), set(second_entries))
        for key, entry in first_entries.items():
            self.assertEqual(entry["seed"], second_entries[key]["seed"])
            self.assertEqual(entry["output_sha256"], second_entries[key]["output_sha256"])
            self.assertEqual(entry["mcmeta_sha256"], second_entries[key]["mcmeta_sha256"])

    def test_help_and_errors(self):
        help_result = _run("--help")
        self.assertEqual(help_result.returncode, 0)
        self.assertIn("Examples:", help_result.stdout)

        base = _write_png(self.root / "stone.png", make_stone())
        missing = _run(
            "block", str(self.root / "missing.png"), str(self.root / "out.png"),
            "--frames", "2", "--supersample", "1",
        )
        self.assertEqual(missing.returncode, 1)
        self.assertIn("error:", missing.stderr)

        invalid = _run(
            "block", str(base), str(self.root / "out-invalid.png"),
            "--frames", "1", "--supersample", "1",
        )
        self.assertEqual(invalid.returncode, 1)
        self.assertIn("frames must be", invalid.stderr)
        self.assertFalse((self.root / "out-invalid.png").exists())

        bad_suffix = _run(
            "block", str(base), str(self.root / "out.jpg"),
            "--frames", "2", "--supersample", "1",
        )
        self.assertEqual(bad_suffix.returncode, 1)
        self.assertIn(".png", bad_suffix.stderr)

        bad_kind = _run(
            "batch", "--kind", "entity", "--input-dir", str(self.root),
            "--output-dir", str(self.root / "out"),
        )
        self.assertEqual(bad_kind.returncode, 2)


if __name__ == "__main__":
    unittest.main()
