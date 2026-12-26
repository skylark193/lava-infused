#!/usr/bin/env python3
"""Reusable animated lava-vein texture generator for Lava-Infused.

Reads square pixel-art base textures (blocks or alpha-masked items), overlays a
periodic, seamlessly tiling and seamlessly looping lava-vein field, and writes
vertical animated texture strips plus Minecraft ``.png.mcmeta`` files.

The generator is implemented with the Python standard library only.
"""

from __future__ import annotations

import argparse
import json
import math
import random
import struct
import zlib
from dataclasses import dataclass
from pathlib import Path
from typing import Callable, Iterable, Sequence

RGBA = tuple[int, int, int, int]
Mask = tuple[bool, ...]  # row-major alpha mask for a square texture

TAU = math.tau
MASK64 = (1 << 64) - 1


# ---------------------------------------------------------------------------
# PNG codec (8-bit, non-interlaced; sufficient for Minecraft textures)
# ---------------------------------------------------------------------------


def _paeth(a: int, b: int, c: int) -> int:
    p = a + b - c
    pa = abs(p - a)
    pb = abs(p - b)
    pc = abs(p - c)
    if pa <= pb and pa <= pc:
        return a
    if pb <= pc:
        return b
    return c


def read_png(path: Path) -> tuple[int, int, list[list[RGBA]]]:
    """Decode an 8-bit PNG into RGBA rows."""
    data = path.read_bytes()
    if data[:8] != b"\x89PNG\r\n\x1a\n":
        raise ValueError(f"{path}: not a PNG file")

    offset = 8
    width = height = bit_depth = color_type = interlace = 0
    palette: list[tuple[int, int, int]] = []
    transparency: bytes = b""
    idat = bytearray()

    while offset < len(data):
        length = struct.unpack(">I", data[offset : offset + 4])[0]
        kind = data[offset + 4 : offset + 8]
        payload = data[offset + 8 : offset + 8 + length]
        offset += 12 + length
        if kind == b"IHDR":
            width, height, bit_depth, color_type, _comp, _filt, interlace = struct.unpack(
                ">IIBBBBB", payload
            )
        elif kind == b"PLTE":
            palette = [
                (payload[i], payload[i + 1], payload[i + 2])
                for i in range(0, len(payload), 3)
            ]
        elif kind == b"tRNS":
            transparency = payload
        elif kind == b"IDAT":
            idat.extend(payload)
        elif kind == b"IEND":
            break

    if bit_depth != 8:
        raise ValueError(f"{path}: only 8-bit PNGs are supported (got {bit_depth})")
    if interlace != 0:
        raise ValueError(f"{path}: interlaced PNGs are not supported")

    channels = {0: 1, 2: 3, 3: 1, 4: 2, 6: 4}.get(color_type)
    if channels is None:
        raise ValueError(f"{path}: unsupported PNG color type {color_type}")

    raw = zlib.decompress(bytes(idat))
    stride = width * channels
    recon = bytearray(height * stride)
    prev = bytearray(stride)
    src = 0

    for y in range(height):
        filter_type = raw[src]
        src += 1
        line = bytearray(raw[src : src + stride])
        src += stride
        for i in range(stride):
            a = line[i - channels] if i >= channels else 0
            b = prev[i]
            c = prev[i - channels] if i >= channels else 0
            if filter_type == 0:
                value = line[i]
            elif filter_type == 1:
                value = line[i] + a
            elif filter_type == 2:
                value = line[i] + b
            elif filter_type == 3:
                value = line[i] + ((a + b) >> 1)
            elif filter_type == 4:
                value = line[i] + _paeth(a, b, c)
            else:
                raise ValueError(f"{path}: invalid PNG filter {filter_type}")
            line[i] = value & 0xFF
        recon[y * stride : (y + 1) * stride] = line
        prev = line

    rows: list[list[RGBA]] = []
    for y in range(height):
        row: list[RGBA] = []
        base = y * stride
        for x in range(width):
            i = base + x * channels
            if color_type == 0:
                v = recon[i]
                row.append((v, v, v, 255))
            elif color_type == 2:
                row.append((recon[i], recon[i + 1], recon[i + 2], 255))
            elif color_type == 3:
                idx = recon[i]
                r, g, b = palette[idx]
                a = transparency[idx] if idx < len(transparency) else 255
                row.append((r, g, b, a))
            elif color_type == 4:
                v = recon[i]
                row.append((v, v, v, recon[i + 1]))
            else:
                row.append((recon[i], recon[i + 1], recon[i + 2], recon[i + 3]))
        rows.append(row)
    return width, height, rows


def _chunk(kind: bytes, payload: bytes) -> bytes:
    crc = zlib.crc32(kind + payload) & 0xFFFFFFFF
    return struct.pack(">I", len(payload)) + kind + payload + struct.pack(">I", crc)


def encode_png(width: int, height: int, rows: Sequence[Sequence[RGBA]]) -> bytes:
    if len(rows) != height or any(len(row) != width for row in rows):
        raise ValueError("row dimensions do not match width/height")
    raw = bytearray()
    for row in rows:
        raw.append(0)  # filter type None
        for r, g, b, a in row:
            raw.extend((r & 0xFF, g & 0xFF, b & 0xFF, a & 0xFF))
    ihdr = struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0)
    return (
        b"\x89PNG\r\n\x1a\n"
        + _chunk(b"IHDR", ihdr)
        + _chunk(b"IDAT", zlib.compress(bytes(raw), 9))
        + _chunk(b"IEND", b"")
    )


def write_png(path: Path, rows: Sequence[Sequence[RGBA]]) -> None:
    height = len(rows)
    width = len(rows[0]) if height else 0
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(encode_png(width, height, rows))


def rgba_to_mask(rows: Sequence[Sequence[RGBA]], alpha_threshold: int = 1) -> Mask:
    mask: Mask = []
    for row in rows:
        mask.extend(pixel[3] >= alpha_threshold for pixel in row)
    return tuple(mask)


# ---------------------------------------------------------------------------
# Deterministic helpers / periodic signals
# ---------------------------------------------------------------------------


def _mix64(value: int) -> int:
    value &= MASK64
    value ^= value >> 30
    value = (value * 0xBF58476D1CE4E5B9) & MASK64
    value ^= value >> 27
    value = (value * 0x94D049BB133111EB) & MASK64
    value ^= value >> 31
    return value


def rand01(x: int, y: int, seed: int, salt: int = 0) -> float:
    h = _mix64((x & 0xFFFFFFFF) * 0x9E3779B1 + (y & 0xFFFFFFFF) * 0x85EBCA77 + seed * 0xC2B2AE3D + salt)
    return (h >> 11) * (1.0 / (1 << 53))


def _smooth(t: float) -> float:
    return t * t * (3.0 - 2.0 * t)


def periodic_value_noise(
    x: float, y: float, size: int, period_x: int, period_y: int, seed: int
) -> float:
    """Periodic value noise sampled at pixel coordinate (x, y)."""
    u = (x + 0.5) * period_x / size
    v = (y + 0.5) * period_y / size
    x0 = math.floor(u)
    y0 = math.floor(v)
    fx = _smooth(u - x0)
    fy = _smooth(v - y0)
    xa = x0 % period_x
    xb = (x0 + 1) % period_x
    ya = y0 % period_y
    yb = (y0 + 1) % period_y

    def val(ix: int, iy: int, salt: int) -> float:
        return rand01(ix, iy, seed, salt)

    v00 = val(xa, ya, 0)
    v10 = val(xb, ya, 1)
    v01 = val(xa, yb, 2)
    v11 = val(xb, yb, 3)
    top = v00 + (v10 - v00) * fx
    bottom = v01 + (v11 - v01) * fx
    return top + (bottom - top) * fy


def lerp(a: float, b: float, t: float) -> float:
    return a + (b - a) * t


def clamp01(v: float) -> float:
    return 0.0 if v < 0.0 else (1.0 if v > 1.0 else v)


def smoothstep(edge0: float, edge1: float, x: float) -> float:
    if edge0 == edge1:
        return 1.0 if x >= edge1 else 0.0
    t = clamp01((x - edge0) / (edge1 - edge0))
    return t * t * (3.0 - 2.0 * t)


def mix3(a: tuple[int, int, int], b: tuple[int, int, int], t: float) -> tuple[int, int, int]:
    t = clamp01(t)
    return (
        int(round(a[0] + (b[0] - a[0]) * t)),
        int(round(a[1] + (b[1] - a[1]) * t)),
        int(round(a[2] + (b[2] - a[2]) * t)),
    )


def _clamp_byte(value: float) -> int:
    return 0 if value <= 0 else (255 if value >= 255 else int(round(value)))


# ---------------------------------------------------------------------------
# Procedural base textures (original assets, no Mojang texture copies)
# ---------------------------------------------------------------------------


def _brick_base(
    size: int,
    seed: int,
    palette: tuple[tuple[int, int, int], tuple[int, int, int], tuple[int, int, int]],
    mortar: tuple[int, int, int],
    grid: int = 3,
    mortar_width: float = 0.55,
) -> list[list[RGBA]]:
    dark, mid, light = palette
    cell = size / grid
    rng = random.Random(seed)
    points: list[tuple[float, float, int]] = []
    for gy in range(grid):
        for gx in range(grid):
            jx = (rng.random() - 0.5) * cell * 0.46
            jy = (rng.random() - 0.5) * cell * 0.42
            cx = (gx + 0.5) * cell + jx
            cy = (gy + 0.5) * cell + jy
            points.append((cx, cy, len(points)))

    cell_shade = [0.24 + 0.52 * rng.random() for _ in points]
    rows: list[list[RGBA]] = []
    for y in range(size):
        row: list[RGBA] = []
        for x in range(size):
            px = x + 0.5
            py = y + 0.5
            best = 1e9
            second = 1e9
            best_i = 0
            for qx, qy, qi in points:
                dx = abs(px - qx)
                dy = abs(py - qy)
                dx = min(dx, size - dx)
                dy = min(dy, size - dy)
                d = math.hypot(dx, dy)
                if d < best:
                    second = best
                    best = d
                    best_i = qi
                elif d < second:
                    second = d

            # Approximate perpendicular distance to the Voronoi bisector.
            q1x, q1y, _ = points[best_i]
            nearest_other = None
            nearest_d = 1e9
            for qx, qy, qi in points:
                if qi == best_i:
                    continue
                dx = abs(px - qx)
                dy = abs(py - qy)
                dx = min(dx, size - dx)
                dy = min(dy, size - dy)
                d = math.hypot(dx, dy)
                if d < nearest_d:
                    nearest_d = d
                    nearest_other = (qx, qy)
            assert nearest_other is not None
            # Wrapped vector from cell point to pixel and between cell points.
            vx = px - q1x
            vy = py - q1y
            vx -= size * round(vx / size)
            vy -= size * round(vy / size)
            ox = nearest_other[0] - q1x
            oy = nearest_other[1] - q1y
            ox -= size * round(ox / size)
            oy -= size * round(oy / size)
            olen = math.hypot(ox, oy) or 1.0
            edge_dist = abs((vx * ox + vy * oy) - olen * olen * 0.5) / olen

            grain = rand01(x, y, seed, 71) - 0.5
            if edge_dist < mortar_width:
                t = 0.08 + 0.10 * grain + 0.20 * (edge_dist / mortar_width)
                color = mix3(mortar, dark, t)
            else:
                # Light from the top-left gives each cobble a beveled highlight.
                bevel = -(vx + vy) / (cell * 2.6)
                t = cell_shade[best_i] + bevel + grain * 0.16
                t += 0.10 * (periodic_value_noise(x, y, size, grid * 2, grid * 2, seed + 5) - 0.5)
                q = round(clamp01(t) * 4.0) / 4.0
                if q < 0.5:
                    color = mix3(dark, mid, q * 2.0)
                else:
                    color = mix3(mid, light, (q - 0.5) * 2.0)
                if edge_dist < mortar_width + 0.7 and (vx + vy) < 0:
                    color = mix3(color, light, 0.20)
            row.append((color[0], color[1], color[2], 255))
        rows.append(row)
    return rows


def make_stone_base(size: int = 16, seed: int = 1903) -> list[list[RGBA]]:
    dark, mid, light = (98, 100, 102), (126, 128, 130), (149, 151, 153)
    rows: list[list[RGBA]] = []
    for y in range(size):
        row: list[RGBA] = []
        for x in range(size):
            macro = periodic_value_noise(x, y, size, 4, 4, seed)
            mid_n = periodic_value_noise(x, y, size, 8, 8, seed + 1)
            fine = rand01(x, y, seed, 9)
            t = 0.50 * macro + 0.30 * mid_n + 0.20 * fine
            # A few darker mineral flecks and subtle pale highlights.
            fleck = periodic_value_noise(x, y, size, 8, 8, seed + 17)
            if fleck < 0.17:
                t -= 0.16
            elif fleck > 0.88:
                t += 0.10
            q = round(clamp01(t) * 6.0) / 6.0
            if q < 0.5:
                color = mix3(dark, mid, q * 2.0)
            else:
                color = mix3(mid, light, (q - 0.5) * 2.0)
            row.append((color[0], color[1], color[2], 255))
        rows.append(row)
    return rows


def make_cobblestone_base(size: int = 16, seed: int = 3111) -> list[list[RGBA]]:
    return _brick_base(
        size,
        seed,
        ((78, 80, 82), (116, 118, 120), (148, 150, 152)),
        (55, 57, 59),
        grid=3,
        mortar_width=0.62,
    )


def make_deepslate_side_base(size: int = 16, seed: int = 4207) -> list[list[RGBA]]:
    dark, mid, light = (36, 39, 45), (58, 63, 71), (82, 88, 97)
    rows: list[list[RGBA]] = []
    for y in range(size):
        row: list[RGBA] = []
        for x in range(size):
            streaks = periodic_value_noise(x, y, size, 8, 2, seed)
            blotch = periodic_value_noise(x, y, size, 4, 4, seed + 1)
            fine = rand01(x, y, seed, 2)
            t = 0.56 * streaks + 0.30 * blotch + 0.14 * fine
            # Thin, slightly darker horizontal bedding lines.
            bed = periodic_value_noise(x, y, size, 2, 8, seed + 9)
            if bed < 0.22:
                t -= 0.12
            elif bed > 0.86:
                t += 0.08
            q = round(clamp01(t) * 5.0) / 5.0
            if q < 0.5:
                color = mix3(dark, mid, q * 2.0)
            else:
                color = mix3(mid, light, (q - 0.5) * 2.0)
            row.append((color[0], color[1], color[2], 255))
        rows.append(row)
    return rows


def make_deepslate_top_base(size: int = 16, seed: int = 5231) -> list[list[RGBA]]:
    dark, mid, light = (36, 39, 45), (59, 64, 72), (85, 91, 100)
    rows: list[list[RGBA]] = []
    for y in range(size):
        row: list[RGBA] = []
        for x in range(size):
            swirl = periodic_value_noise(x, y, size, 2, 2, seed)
            rings = 0.5 + 0.5 * math.sin(TAU * swirl * 1.5 + 0.4)
            detail = periodic_value_noise(x, y, size, 5, 5, seed + 3)
            fine = rand01(x, y, seed, 4)
            t = 0.34 * swirl + 0.28 * rings + 0.25 * detail + 0.13 * fine
            q = round(clamp01(t) * 5.0) / 5.0
            if q < 0.5:
                color = mix3(dark, mid, q * 2.0)
            else:
                color = mix3(mid, light, (q - 0.5) * 2.0)
            row.append((color[0], color[1], color[2], 255))
        rows.append(row)
    return rows


def make_cobbled_deepslate_base(size: int = 16, seed: int = 6359) -> list[list[RGBA]]:
    return _brick_base(
        size,
        seed,
        ((32, 35, 41), (57, 62, 70), (83, 89, 98)),
        (22, 24, 28),
        grid=3,
        mortar_width=0.58,
    )


_ORE_PALETTES: dict[str, tuple[tuple[int, int, int], ...]] = {
    "coal": ((10, 10, 12), (22, 22, 26), (36, 36, 41), (54, 54, 60), (80, 80, 88)),
    "redstone": ((80, 6, 12), (140, 10, 18), (198, 22, 26), (234, 48, 44), (255, 108, 96)),
    "lapis": ((14, 30, 86), (26, 54, 136), (44, 82, 196), (78, 122, 238), (146, 186, 255)),
    "diamond": ((14, 78, 92), (26, 126, 142), (52, 184, 194), (116, 232, 234), (216, 255, 250)),
}

_STORAGE_PALETTES: dict[str, tuple[tuple[int, int, int], ...]] = {
    "coal": ((10, 10, 12), (24, 24, 28), (42, 42, 48), (68, 68, 76), (110, 110, 120), (34, 34, 40)),
    "redstone": (
        (72, 4, 10),
        (132, 10, 16),
        (190, 20, 24),
        (230, 46, 42),
        (255, 108, 92),
        (104, 8, 12),
    ),
    "lapis": (
        (10, 24, 72),
        (22, 46, 124),
        (40, 74, 182),
        (72, 112, 226),
        (140, 176, 255),
        (28, 58, 150),
    ),
}

_ORE_CLUSTER_SHAPES = (
    ((0, 0), (1, 0), (0, 1), (1, 1), (2, 0)),
    ((0, 0), (1, 0), (1, 1), (2, 1)),
    ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)),
    ((0, 0), (1, 0), (0, 1), (-1, 0), (1, 1)),
    ((0, 0), (1, 0), (2, 0), (2, 1), (1, 1), (0, 1)),
)


def _shade_palette(
    palette: tuple[tuple[int, int, int], ...], t: float
) -> tuple[int, int, int]:
    """Sample a five-stop shadow..highlight palette at ``t`` in 0..1."""
    t = clamp01(t)
    if t <= 0.25:
        return mix3(palette[0], palette[1], t / 0.25)
    if t <= 0.5:
        return mix3(palette[1], palette[2], (t - 0.25) / 0.25)
    if t <= 0.75:
        return mix3(palette[2], palette[3], (t - 0.5) / 0.25)
    return mix3(palette[3], palette[4], (t - 0.75) / 0.25)


def make_ore_base(material: str, size: int = 16, seed: int = 7103) -> list[list[RGBA]]:
    """Stone base with embedded ore clusters for a Lava-Infused ore block."""
    if material not in _ORE_PALETTES:
        raise ValueError(f"unknown ore material: {material}")
    palette = _ORE_PALETTES[material]
    rows = make_stone_base(size=size, seed=seed)
    rng = random.Random(seed * 131 + 17)
    occupied: set[tuple[int, int]] = set()
    cluster_count = 7 if material == "coal" else 5
    placed = 0
    attempts = 0
    while placed < cluster_count and attempts < 400:
        attempts += 1
        shape = rng.choice(_ORE_CLUSTER_SHAPES)
        cx = rng.randrange(0, size)
        cy = rng.randrange(0, size)
        pixels: list[tuple[int, int]] = []
        ok = True
        for dx, dy in shape:
            # Wrap so ore clusters tile seamlessly across block edges.
            px = (cx + dx) % size
            py = (cy + dy) % size
            if (px, py) in occupied:
                ok = False
                break
            pixels.append((px, py))
        if not ok:
            continue
        placed += 1
        for i, (px, py) in enumerate(pixels):
            dx = px - cx
            dy = py - cy
            depth = (i + 0.5) / len(pixels)
            t = 0.72 - 0.30 * depth + 0.34 * (rand01(px, py, seed, 23) - 0.5)
            if dx + dy <= -1:
                t += 0.18
            elif dx + dy >= 2:
                t -= 0.18
            r, g, b = _shade_palette(palette, t)
            rows[py][px] = (r, g, b, 255)
            occupied.add((px, py))
        # Recessed contact shadow on neighbouring stone makes clusters pop.
        for px, py in pixels:
            for nx, ny in ((px + 1, py), (px, py + 1)):
                nx %= size
                ny %= size
                if (nx, ny) in occupied:
                    continue
                r, g, b, a = rows[ny][nx]
                c = mix3((r, g, b), (34, 30, 28), 0.30)
                rows[ny][nx] = (max(0, c[0] - 10), max(0, c[1] - 10), max(0, c[2] - 8), a)
    return rows


def make_storage_block_base(material: str, size: int = 16) -> list[list[RGBA]]:
    """Compressed material block base with a forged bevel border."""
    if material not in ("coal", "redstone", "lapis", "diamond"):
        raise ValueError(f"unknown storage material: {material}")
    if material == "diamond":
        return _block_texture_base("diamond", size)
    palette = _STORAGE_PALETTES[material]
    shadow, dark, mid, light, highlight, _trim = palette
    seed = 8600 + ("coal", "redstone", "lapis").index(material) * 53
    rows: list[list[RGBA]] = []
    for y in range(size):
        row: list[RGBA] = []
        for x in range(size):
            edge = min(x, y, size - 1 - x, size - 1 - y)
            fine = rand01(x, y, seed, 3)
            macro = periodic_value_noise(x, y, size, 4, 4, seed)
            if material == "coal":
                # Compressed coal lumps embossed on a 4x4 tiling grid.
                cell_x = (x % 4) / 3.0
                cell_y = (y % 4) / 3.0
                grid_edge = min(x % 4, y % 4, 3 - (x % 4), 3 - (y % 4))
                diag = 0.5 + 0.5 * math.sin(TAU * ((x + y) / size) * 2.0)
                t = (
                    0.30 * macro
                    + 0.22 * diag
                    + 0.30 * (1.0 - 0.5 * (cell_x + cell_y))
                    + 0.18 * fine
                    - (0.28 if grid_edge == 0 else 0.0)
                )
            elif material == "redstone":
                # Crystalline red panels with bright cores and strong seams.
                facet = 1.0 if ((x // 4) + (y // 4)) % 2 == 0 else 0.25
                core = periodic_value_noise(x, y, size, 8, 8, seed + 4)
                seam = 0.28 if (x % 4 == 0 or y % 4 == 0) else 0.0
                t = 0.28 * macro + 0.34 * facet + 0.24 * core + 0.14 * fine - seam
            else:  # lapis
                # Mottled lazurite stone with pale pyrite flecks.
                blotch = periodic_value_noise(x, y, size, 6, 6, seed + 9)
                swirl = 0.5 + 0.5 * math.sin(TAU * blotch * 1.5)
                t = 0.36 * macro + 0.30 * blotch + 0.20 * swirl + 0.14 * fine
                if periodic_value_noise(x, y, size, 8, 8, seed + 21) > 0.88:
                    t = 0.92
            if edge == 0:
                if x == 0 or y == 0:
                    c = mix3(light, highlight, 0.45)
                else:
                    c = mix3(shadow, dark, 0.60)
            elif edge == 1:
                t = (0.72 + 0.20 * t) if (x == 1 or y == 1) else (0.22 + 0.16 * t)
                c = _shade_palette(palette, t)
            else:
                q = round(clamp01(0.20 + 0.55 * t) * 6.0) / 6.0
                c = _shade_palette(palette, q)
                if material == "coal" and min(x % 4, y % 4, 3 - (x % 4), 3 - (y % 4)) == 0:
                    c = mix3(c, shadow, 0.45)
            row.append((c[0], c[1], c[2], 255))
        rows.append(row)
    return rows


def make_item_coal_base(size: int = 16) -> list[list[RGBA]]:
    """Lumpy charcoal chunk silhouette for the Lava-Infused Coal item icon."""
    palette = ((14, 14, 16), (28, 28, 32), (48, 48, 54), (78, 78, 86), (124, 124, 132))
    seed = 9203
    rows = [[(0, 0, 0, 0) for _ in range(size)] for _ in range(size)]
    cx, cy = 7.6, 8.2
    for y in range(size):
        for x in range(size):
            dx, dy = x - cx, y - cy
            angle = math.atan2(dy, dx)
            radius = (
                5.0
                + 0.85 * math.sin(angle * 3.0 + 0.6)
                + 0.55 * math.sin(angle * 5.0 - 1.1)
            )
            dist = math.hypot(dx * 0.96, dy * 1.06)
            if dist > radius:
                continue
            facet = 0.5 + 0.5 * math.sin((dx - dy) * 1.15 + 0.4)
            noise = (periodic_value_noise(x, y, size, 8, 8, seed) - 0.5) * 0.35
            t = 0.46 - 0.055 * (dx + dy) + 0.22 * (facet - 0.5) + noise
            if dist > radius - 0.9:
                t -= 0.14
            if rand01(x, y, seed, 7) > 0.90:
                t += 0.22
            c = _shade_palette(palette, clamp01(t))
            rows[y][x] = (c[0], c[1], c[2], 255)
    return rows


def _make_pile_icon(
    palette: tuple[tuple[int, int, int], ...],
    seed: int,
    sparkle_rgb: tuple[int, int, int],
) -> list[list[RGBA]]:
    """Coloured dust mound silhouette sharing the generic dust pile geometry."""
    size = 16
    rows = [[(0, 0, 0, 0) for _ in range(size)] for _ in range(size)]
    cx, cy = (size - 1) / 2.0, 9.7
    for y in range(size):
        for x in range(size):
            dx, dy = x - cx, y - cy
            inside = (dx / 5.6) ** 2 + (dy / 4.6) ** 2 <= 1.0
            if 11 <= y <= 13:
                wobble = 0.35 * math.sin(x * 0.9 + seed * 0.01)
                if abs(dx) <= 5.0 + wobble and y <= 13 - (1 if abs(dx) > 4.0 else 0):
                    inside = True
            if inside:
                lit = 0.72 - 0.42 * (dy / 4.6) - 0.14 * (dx / 5.6)
                noise = (periodic_value_noise(x, y, size, 8, 8, seed) - 0.5) * 0.35
                grain = (rand01(x, y, seed, 5) - 0.5) * 0.20
                c = _shade_palette(palette, clamp01(lit + noise + grain))
                if rand01(x, y, seed, 11) > 0.88:
                    c = mix3(c, sparkle_rgb, 0.65)
                rows[y][x] = (c[0], c[1], c[2], 255)
            else:
                grain = rand01(x, y, seed, 23)
                near = abs(dx) < 6.0 and 7 <= y <= 12
                if near and grain > 0.975:
                    c = _shade_palette(palette, 0.85)
                    rows[y][x] = (c[0], c[1], c[2], 255)
    return rows


def make_item_redstone_base(size: int = 16) -> list[list[RGBA]]:
    """Red powder mound silhouette for the Lava-Infused Redstone item icon."""
    return _make_pile_icon(
        ((84, 6, 8), (148, 12, 14), (204, 24, 20), (244, 54, 40), (255, 132, 92)),
        9311,
        (255, 214, 150),
    )


def make_item_lapis_base(size: int = 16) -> list[list[RGBA]]:
    """Faceted lazurite chunk silhouette for the Lava-Infused Lapis item."""
    palette = _ORE_PALETTES["lapis"]
    seed = 9341
    rows = [[(0, 0, 0, 0) for _ in range(size)] for _ in range(size)]
    cx, cy = 7.5, 7.8
    for y in range(size):
        for x in range(size):
            dx, dy = (x - cx) / 5.6, (y - cy) / 5.2
            box = max(abs(dx), abs(dy))
            radial = abs(dx) + abs(dy)
            if box > 1.0 or radial > 1.32:
                continue
            if y <= 5:
                facet = 0.28  # bright top crown
            elif y >= 11:
                facet = -0.26  # shadowed underside
            elif x <= 5:
                facet = 0.12
            elif x >= 11:
                facet = -0.14
            else:
                facet = 0.0
            noise = (periodic_value_noise(x, y, size, 8, 8, seed) - 0.5) * 0.30
            t = 0.56 + facet - 0.045 * (dx + dy) + noise
            if rand01(x, y, seed, 13) > 0.90:
                t += 0.22
            c = _shade_palette(palette, clamp01(t))
            rows[y][x] = (c[0], c[1], c[2], 255)
    return rows


def make_item_diamond_base(size: int = 16) -> list[list[RGBA]]:
    """Faceted gem silhouette for the Lava-Infused Diamond item icon."""
    palette = _ORE_PALETTES["diamond"]
    seed = 9463
    rows = [[(0, 0, 0, 0) for _ in range(size)] for _ in range(size)]
    cx = 7.5
    for y in range(size):
        for x in range(size):
            if y < 3 or y > 13:
                continue
            half = (5.6 - 0.25 * (y - 3)) if y <= 7 else (4.6 * (13 - y) / 6.0 + 0.4)
            dx = abs(x - cx)
            if dx > half + 0.35:
                continue
            if y <= 4:
                facet = 0.30
            elif y <= 7:
                facet = 0.52 - 0.10 * dx
            elif y <= 10:
                facet = 0.12 - 0.16 * (dx / 5.0) - 0.06 * (y - 8)
            else:
                facet = -0.10 - 0.22 * (dx / 5.0) - 0.07 * (y - 10)
            noise = (periodic_value_noise(x, y, size, 8, 8, seed) - 0.5) * 0.16
            t = 0.62 + facet + noise
            if dx > half - 0.8:
                t -= 0.16
            c = _shade_palette(palette, clamp01(t))
            rows[y][x] = (c[0], c[1], c[2], 255)
    return rows


BASE_GENERATORS = {
    "stone": make_stone_base,
    "cobblestone": make_cobblestone_base,
    "deepslate": make_deepslate_side_base,
    "deepslate_top": make_deepslate_top_base,
    "cobbled_deepslate": make_cobbled_deepslate_base,
    "ore_coal": lambda: make_ore_base("coal", seed=7103),
    "ore_redstone": lambda: make_ore_base("redstone", seed=7211),
    "ore_lapis": lambda: make_ore_base("lapis", seed=7331),
    "ore_diamond": lambda: make_ore_base("diamond", seed=7457),
    "block_coal": lambda: make_storage_block_base("coal"),
    "block_redstone": lambda: make_storage_block_base("redstone"),
    "block_lapis": lambda: make_storage_block_base("lapis"),
    "block_diamond": lambda: make_storage_block_base("diamond"),
    "item_coal": make_item_coal_base,
    "item_redstone": make_item_redstone_base,
    "item_lapis": make_item_lapis_base,
    "item_diamond": make_item_diamond_base,
}


# Furnace tier palettes: (shadow, dark, mid, light, highlight, trim).
_FURNACE_PALETTES: dict[str, tuple[tuple[int, int, int], ...]] = {
    "base": (
        (30, 28, 27),
        (58, 54, 52),
        (92, 86, 81),
        (126, 117, 109),
        (164, 153, 141),
        (76, 68, 62),
    ),
    "iron": (
        (44, 48, 54),
        (78, 84, 93),
        (122, 130, 141),
        (170, 178, 188),
        (224, 230, 237),
        (102, 110, 122),
    ),
    "gold": (
        (94, 60, 8),
        (148, 100, 14),
        (204, 152, 26),
        (244, 198, 58),
        (255, 226, 118),
        (174, 118, 16),
    ),
    "diamond": (
        (16, 74, 86),
        (26, 112, 128),
        (46, 166, 180),
        (98, 218, 226),
        (202, 252, 250),
        (34, 138, 152),
    ),
}

_FURNACE_FACES = ("front", "front_on", "side", "top")


def _furnace_color(
    palette: tuple[tuple[int, int, int], ...], t: float
) -> tuple[int, int, int]:
    shadow, dark, mid, light, highlight, _trim = palette
    t = clamp01(t)
    if t < 0.2:
        return mix3(shadow, dark, t / 0.2)
    if t < 0.55:
        return mix3(dark, mid, (t - 0.2) / 0.35)
    if t < 0.85:
        return mix3(mid, light, (t - 0.55) / 0.30)
    return mix3(light, highlight, (t - 0.85) / 0.15)


def _metal_body(size: int, seed: int, palette: tuple[tuple[int, int, int], ...]) -> list[list[RGBA]]:
    """Tileable beveled metal/stone plate used as the furnace body."""
    shadow, dark, mid, light, highlight, trim = palette
    rows: list[list[RGBA]] = []
    for y in range(size):
        row: list[RGBA] = []
        for x in range(size):
            edge = min(x, y, size - 1 - x, size - 1 - y)
            macro = periodic_value_noise(x, y, size, 4, 4, seed)
            detail = periodic_value_noise(x, y, size, 8, 8, seed + 5)
            fine = rand01(x, y, seed, 11)
            t = 0.40 * macro + 0.34 * detail + 0.26 * fine
            # Directional bevel: light from the top-left.
            bevel = 1.0 - (x + y) / (2.0 * (size - 1))
            t = 0.72 * t + 0.28 * bevel
            if edge == 0:
                if x == 0 or y == 0:
                    color = mix3(dark, trim, 0.35)
                else:
                    color = mix3(shadow, dark, 0.45)
            elif edge == 1:
                if x == 1 or y == 1:
                    t = 0.62 + 0.22 * t
                else:
                    t = 0.24 + 0.18 * t
                color = _furnace_color(palette, t + 0.10)
            else:
                # Slight recessed inner panel to read as a machine casing.
                if edge == 2:
                    t -= 0.10 if (x == 2 or y == 2) else -0.04
                color = _furnace_color(palette, t)
            # Corner rivets on the inner bezel.
            if (x in (2, size - 3)) and (y in (2, size - 3)) and edge >= 2:
                color = highlight if (x + y) % 2 == 0 else mix3(light, highlight, 0.55)
                if x == size - 3 or y == size - 3:
                    color = mix3(light, shadow, 0.25)
            row.append((color[0], color[1], color[2], 255))
        rows.append(row)
    return rows


def _draw_firebox(
    rows: list[list[RGBA]],
    palette: tuple[tuple[int, int, int], ...],
    lit: bool,
    seed: int,
) -> None:
    size = len(rows)
    shadow, dark, mid, light, highlight, trim = palette
    x0, x1 = 4, size - 5
    y0, y1 = 6, size - 3
    # Iron lintel above the firebox.
    for x in range(x0, x1 + 1):
        if x in (x0, x1):
            rows[y0 - 1][x] = (*mix3(dark, trim, 0.4), 255)
        else:
            rows[y0 - 1][x] = (*mix3(mid, light, 0.35), 255)
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            # Rounded arch at the top corners.
            if y == y0 and x in (x0, x1):
                rows[y][x] = (*mix3(dark, trim, 0.3), 255)
                continue
            if lit:
                # Radial fire glow from the lower center of the chamber.
                dx = (x - 7.5) / 4.1
                dy = (y - 10.6) / 3.6
                heat = 1.0 - min(1.0, math.hypot(dx, dy))
                heat += (rand01(x, y, seed, 13) - 0.5) * 0.30
                heat += (periodic_value_noise(x, y, size, 4, 4, seed + 23) - 0.5) * 0.24
                heat = clamp01(heat)
                if heat > 0.68:
                    color = mix3((255, 204, 64), (255, 252, 214), (heat - 0.68) / 0.32)
                elif heat > 0.36:
                    color = mix3((224, 74, 12), (255, 176, 32), (heat - 0.36) / 0.32)
                else:
                    color = mix3((54, 16, 10), (156, 38, 8), heat / 0.36)
            else:
                # Cold soot-black chamber with a faint ember glow low down.
                soot = 0.17 + 0.12 * rand01(x, y, seed, 17)
                ember = 1.0 if (y >= y1 - 1 and 6 <= x <= 9 and (x + y) % 4 != 0) else 0.0
                if ember > 0:
                    color = mix3((56, 18, 10), (128, 38, 14), rand01(x, y, seed, 19))
                else:
                    color = mix3((22, 18, 17), (58, 44, 38), soot)
            rows[y][x] = (color[0], color[1], color[2], 255)
    # Dark grate bars across the firebox.
    for y in (y0 + 3, y1 - 2):
        for x in range(x0 + 1, x1):
            if (x + y) % 5 == 0:
                continue
            color = mix3(shadow, dark, 0.55 if lit else 0.3)
            rows[y][x] = (color[0], color[1], color[2], 255)
    # Warm rim on the lit chamber.
    if lit:
        warm = mix3(mid, (255, 172, 62), 0.55)
        for x in range(x0 + 1, x1):
            rows[y0][x] = (warm[0], warm[1], warm[2], 255)


def make_furnace_base(tier: str, face: str, size: int = 16) -> list[list[RGBA]]:
    """Original procedural furnace texture for one tier and face."""
    if tier not in _FURNACE_PALETTES:
        raise ValueError(f"unknown furnace tier: {tier}")
    if face not in _FURNACE_FACES:
        raise ValueError(f"unknown furnace face: {face}")
    palette = _FURNACE_PALETTES[tier]
    shadow, dark, mid, light, highlight, trim = palette
    seed = 7000 + list(_FURNACE_PALETTES).index(tier) * 43 + _FURNACE_FACES.index(face) * 7
    rows = _metal_body(size, seed, palette)

    if face in ("front", "front_on"):
        # Top exhaust vent.
        for x in range(5, size - 5):
            rows[2][x] = (*mix3(shadow, dark, 0.55), 255)
            rows[3][x] = (*mix3(shadow, dark, 0.35), 255)
            if x in (5, size - 6):
                rows[2][x] = (*mix3(mid, light, 0.35), 255)
        for x in (7, 8, 9):
            rows[2][x] = (*mix3(dark, mid, 0.45), 255)
        _draw_firebox(rows, palette, face == "front_on", seed)
        # Tier accent inlay on the brow above the firebox.
        for x in range(6, size - 6):
            rows[4][x] = (*mix3(trim, highlight, 0.45), 255)
        return rows

    if face == "side":
        if tier == "base":
            # Stone brickwork with a pair of narrow vent slits.
            for y in (5, 10):
                for x in range(3, size - 3):
                    shade = mix3(shadow, dark, 0.5) if (x + y) % 4 else mix3(mid, light, 0.25)
                    rows[y][x] = (shade[0], shade[1], shade[2], 255)
            for y in range(6, 10):
                for x in (6, 7, 9, 10):
                    t = 0.22 + 0.10 * rand01(x, y, seed, 31)
                    c = mix3(shadow, dark, t)
                    rows[y][x] = (c[0], c[1], c[2], 255)
            for x in (5, 8, 11):
                rows[6][x] = (*mix3(trim, mid, 0.4), 255)
                rows[9][x] = (*mix3(trim, mid, 0.4), 255)
        elif tier == "iron":
            # Riveted cross-brace.
            for i in range(4, size - 4):
                for p in ((i, 8), (8, i), (i, 7), (7, i)):
                    x, y = p
                    if 2 <= x <= size - 3 and 2 <= y <= size - 3:
                        c = mix3(light, highlight, 0.45 if (x + y) % 3 == 0 else 0.15)
                        rows[y][x] = (c[0], c[1], c[2], 255)
            for x, y in ((4, 4), (size - 5, 4), (4, size - 5), (size - 5, size - 5)):
                rows[y][x] = (*highlight, 255)
                rows[y + 1][x] = (*mix3(trim, shadow, 0.35), 255)
                rows[y][x + 1] = (*mix3(trim, shadow, 0.35), 255)
        elif tier == "gold":
            # Embossed diamond medallion.
            cx = cy = (size - 1) / 2.0
            for y in range(3, size - 3):
                for x in range(3, size - 3):
                    d = abs(x - cx) + abs(y - cy)
                    if d <= 5.2:
                        if d >= 4.2:
                            c = mix3(light, highlight, 0.6)
                        elif x < cx and y < cy:
                            c = mix3(light, highlight, 0.45)
                        elif x > cx and y > cy:
                            c = mix3(dark, mid, 0.4)
                        else:
                            c = mix3(mid, light, 0.45)
                        rows[y][x] = (c[0], c[1], c[2], 255)
            for x, y in ((7, 7), (8, 7), (7, 8)):
                rows[y][x] = (*highlight, 255)
            rows[8][8] = (*mix3(light, highlight, 0.5), 255)
        else:
            # Faceted gem set into a dark bezel.
            cx = cy = (size - 1) / 2.0
            for y in range(3, size - 3):
                for x in range(3, size - 3):
                    d = abs(x - cx) + abs(y - cy)
                    if d <= 5.2:
                        if d >= 4.2:
                            c = mix3(trim, dark, 0.35)
                        elif d >= 3.2:
                            c = mix3(light, highlight, 0.55)
                        elif (x - cx) * (y - cy) < 0:
                            c = mix3(light, highlight, 0.30)
                        else:
                            c = mix3(mid, light, 0.55)
                        rows[y][x] = (c[0], c[1], c[2], 255)
            for x, y in ((8, 7), (7, 8)):
                rows[y][x] = (*highlight, 255)
            rows[7][7] = (245, 255, 254, 255)
        return rows

    # Top face: concentric plate, central exhaust grate, tier-colored inlay ring.
    cx = cy = (size - 1) / 2.0
    for y in range(3, size - 3):
        for x in range(3, size - 3):
            d = max(abs(x - cx), abs(y - cy))
            if d <= 1.2:
                c = mix3(shadow, dark, 0.62)
            elif d <= 2.2:
                c = mix3(trim, mid, 0.40 if tier == "base" else 0.58)
            elif d <= 3.2:
                c = mix3(light, highlight, 0.55)
            else:
                c = mix3(mid, light, 0.25)
            if d <= 1.2 and (y in (7, 8)) and (x % 2 == 0):
                c = mix3(shadow, dark, 0.25)
            rows[y][x] = (c[0], c[1], c[2], 255)
    # Subtle corner bolt on each quadrant of the top plate.
    for x, y in ((4, 4), (size - 5, 4), (4, size - 5), (size - 5, size - 5)):
        rows[y][x] = (*highlight, 255)
        rows[y + 1][x] = (*mix3(shadow, dark, 0.45), 255)
    return rows

for _tier in _FURNACE_PALETTES:
    for _face in _FURNACE_FACES:
        BASE_GENERATORS[f"furnace_{_tier}_{_face}"] = (
            lambda _tier=_tier, _face=_face: make_furnace_base(_tier, _face)
        )


# ---------------------------------------------------------------------------
# Crusher tier bases: stone base for the base tier, block-like metal bases
# for the upgrades, with a front crushing mouth, cog side, and animated
# blender-style impeller top.
# ---------------------------------------------------------------------------

_CRUSHER_TIERS = ("base", "iron", "gold", "diamond")
_CRUSHER_FACES = ("front", "front_on", "side", "top")


def _block_texture_base(style: str, size: int = 16) -> list[list[RGBA]]:
    """Procedural block-of-metal base (iron, gold, or diamond styling)."""
    if style not in ("iron", "gold", "diamond"):
        raise ValueError(f"unknown block texture style: {style}")
    palette = _FURNACE_PALETTES[style]
    shadow, dark, mid, light, highlight, trim = palette
    seed = 8100 + ("iron", "gold", "diamond").index(style) * 37
    rows: list[list[RGBA]] = []
    for y in range(size):
        row: list[RGBA] = []
        for x in range(size):
            edge = min(x, y, size - 1 - x, size - 1 - y)
            fine = rand01(x, y, seed, 3)
            macro = periodic_value_noise(x, y, size, 4, 4, seed)
            if style == "iron":
                # Brushed diagonal sheen.
                diag = 0.5 + 0.5 * math.sin(TAU * ((x + 0.5 * y) / size) * 2.0)
                t = 0.34 * macro + 0.36 * diag + 0.30 * fine
            elif style == "gold":
                # Warm diagonal shine bands.
                diag = 0.5 + 0.5 * math.sin(TAU * ((x - y) / size) * 2.0)
                band = periodic_value_noise(x, y, size, 8, 2, seed + 7)
                t = 0.34 * macro + 0.30 * diag + 0.20 * band + 0.16 * fine
            else:
                # Faceted cyan panels with diagonal reflections.
                facet = 1.0 if ((x // 4) + (y // 4)) % 2 == 0 else 0.0
                diag = 0.5 + 0.5 * math.sin(TAU * ((x + y) / size) * 3.0)
                t = 0.28 * macro + 0.24 * diag + 0.36 * facet + 0.12 * fine
            if edge == 0:
                if x == 0 or y == 0:
                    c = mix3(light, highlight, 0.45)
                else:
                    c = mix3(shadow, dark, 0.60)
            elif edge == 1:
                if x == 1 or y == 1:
                    t = 0.72 + 0.20 * t
                else:
                    t = 0.22 + 0.16 * t
                c = _furnace_color(palette, t)
            else:
                c = _furnace_color(palette, 0.20 + 0.55 * t)
            row.append((c[0], c[1], c[2], 255))
        rows.append(row)
    return rows


def _stone_crusher_body(size: int = 16) -> list[list[RGBA]]:
    """Stone base texture with a forged casing border for the base crusher."""
    rows = make_stone_base(size=size, seed=7603)
    shadow, dark, _mid, light, highlight, _trim = _FURNACE_PALETTES["base"]
    for y in range(size):
        for x in range(size):
            edge = min(x, y, size - 1 - x, size - 1 - y)
            if edge == 0:
                c = (
                    mix3(light, highlight, 0.35)
                    if (x == 0 or y == 0)
                    else mix3(shadow, dark, 0.60)
                )
                rows[y][x] = (c[0], c[1], c[2], 255)
            elif edge == 1:
                base = rows[y][x][:3]
                c = mix3(base, shadow if (x == 1 or y == 1) else dark, 0.32)
                rows[y][x] = (c[0], c[1], c[2], 255)
    return rows


def _crusher_body(tier: str, size: int = 16) -> list[list[RGBA]]:
    if tier == "base":
        return _stone_crusher_body(size)
    return _block_texture_base(tier, size)


def _draw_crusher_front(
    rows: list[list[RGBA]],
    palette: tuple[tuple[int, int, int], ...],
    lit: bool,
    seed: int,
    tier: str,
) -> None:
    size = len(rows)
    shadow, dark, mid, light, highlight, trim = palette
    # Feed funnel rim and dark throat.
    for x in range(4, size - 4):
        if x in (4, size - 5):
            c = mix3(dark, trim, 0.40)
        else:
            c = mix3(mid, light, 0.35)
        rows[2][x] = (c[0], c[1], c[2], 255)
    for x in range(4, size - 4):
        if 6 <= x < size - 6:
            t = 0.10 + 0.16 * rand01(x, 3, seed, 43)
            c = mix3((10, 8, 7), (32, 25, 22), t)
        else:
            t = 0.16 + 0.18 * rand01(x, 3, seed, 41)
            c = mix3(shadow, dark, t)
        rows[3][x] = (c[0], c[1], c[2], 255)
    # Lower funnel lip.
    for x in range(3, size - 3):
        if x in (3, size - 4):
            c = mix3(dark, trim, 0.42)
        else:
            c = mix3(mid, light, 0.28)
        rows[4][x] = (c[0], c[1], c[2], 255)
    # Chamber frame.
    frame = mix3(shadow, dark, 0.55)
    for x in range(3, size - 3):
        rows[5][x] = (*frame, 255)
        rows[10][x] = (*frame, 255)
    for y in range(5, 11):
        rows[y][3] = (*frame, 255)
        rows[y][size - 4] = (*frame, 255)
    # Interlocking jaw teeth with contiguous molten pools between them.
    top_teeth = (4, 5, size - 7, size - 6)
    bottom_teeth = (6, 7, size - 6, size - 5)
    for y in range(6, 10):
        for x in range(4, size - 4):
            if y <= 7:
                tooth = x in top_teeth
                root = y == 6
            else:
                tooth = x in bottom_teeth
                root = y == 9
            if tooth:
                jitter = rand01(x, y, seed, 47)
                if lit:
                    c = mix3(mid, highlight, 0.46 + 0.30 * jitter)
                    c = mix3(c, (255, 176, 70), 0.18)
                    if not root:
                        c = mix3(c, dark, 0.26)
                else:
                    c = mix3(dark, light, 0.44 + 0.32 * jitter)
                    if root and x < size // 2:
                        c = mix3(c, highlight, 0.38)
                    elif not root:
                        c = mix3(c, mid, 0.25)
                rows[y][x] = (c[0], c[1], c[2], 255)
            else:
                if lit:
                    heat = 0.50 + 0.34 * rand01(x, y, seed, 53)
                    if y in (7, 8):
                        heat += 0.10
                    if x in (4, size - 5):
                        heat -= 0.12
                    heat = clamp01(heat)
                    if heat > 0.72:
                        c = mix3(
                            (255, 200, 64),
                            (255, 252, 214),
                            (heat - 0.72) / 0.28,
                        )
                    else:
                        c = mix3((136, 30, 8), (255, 140, 28), heat / 0.72)
                else:
                    t = 0.10 + 0.16 * rand01(x, y, seed, 59)
                    c = mix3((12, 10, 9), (44, 36, 32), t)
                rows[y][x] = (c[0], c[1], c[2], 255)
    # Discharge slot with grate bars.
    for y in (11, 12):
        for x in range(5, size - 5):
            if x in (6, size - 7) or y == 11:
                c = mix3(shadow, dark, 0.55)
            else:
                c = mix3((10, 8, 7), (34, 27, 24), rand01(x, y, seed, 61))
                if lit:
                    c = mix3(c, (190, 74, 16), 0.45)
            rows[y][x] = (c[0], c[1], c[2], 255)
    for x in range(4, size - 4):
        c = mix3(mid, light, 0.30)
        rows[13][x] = (c[0], c[1], c[2], 255)
    # Tier accent inlay on the brow above the funnel.
    for x in range(5, size - 5):
        c = mix3(trim, highlight, 0.45)
        rows[1][x] = (c[0], c[1], c[2], 255)
    if lit:
        warm = mix3(mid, (255, 160, 52), 0.50)
        for x in range(4, size - 4):
            rows[5][x] = (warm[0], warm[1], warm[2], 255)
        rows[11][4] = (warm[0], warm[1], warm[2], 255)
        rows[11][size - 5] = (warm[0], warm[1], warm[2], 255)


def _draw_crusher_side(
    rows: list[list[RGBA]],
    palette: tuple[tuple[int, int, int], ...],
    seed: int,
    tier: str,
) -> None:
    size = len(rows)
    shadow, dark, mid, light, highlight, trim = palette
    cx = cy = (size - 1) / 2.0
    teeth = 8
    for y in range(size):
        for x in range(size):
            dx, dy = x - cx, y - cy
            r = math.hypot(dx, dy)
            if r >= 5.5:
                continue
            tooth = math.cos(teeth * math.atan2(dy, dx)) > 0.05
            outer = 5.0 if tooth else 4.1
            if r > outer:
                c = mix3(shadow, dark, 0.55)
            elif r <= 1.0:
                t = 0.35 + 0.20 * rand01(x, y, seed, 67)
                c = mix3(shadow, dark, t)
            elif r <= 1.9:
                c = mix3(trim, highlight, 0.55)
                if dx + dy > 0:
                    c = mix3(c, shadow, 0.28)
            else:
                light_t = clamp01(0.55 - (dx + dy) / 14.0)
                c = _furnace_color(palette, 0.35 + 0.55 * light_t)
                if 2.7 <= r <= 3.3:
                    c = mix3(c, shadow, 0.55)
                if tier == "base" and r > 4.4:
                    c = mix3(c, highlight, 0.25)
            rows[y][x] = (c[0], c[1], c[2], 255)
    for x, y in ((2, 2), (size - 3, 2), (2, size - 3), (size - 3, size - 3)):
        rows[y][x] = (*highlight, 255)
        rows[y + 1][x] = (*mix3(shadow, dark, 0.5), 255)


def _crusher_top_body(tier: str, size: int = 16) -> list[list[RGBA]]:
    rows = _crusher_body(tier, size)
    shadow, dark, _mid, _light, highlight, _trim = _FURNACE_PALETTES[tier]
    for x, y in ((2, 2), (size - 3, 2), (2, size - 3), (size - 3, size - 3)):
        rows[y][x] = (*highlight, 255)
        rows[y + 1][x] = (*mix3(shadow, dark, 0.5), 255)
    return rows


def _draw_crusher_top(
    rows: list[list[RGBA]],
    tier: str,
    angle: float,
    seed: int,
) -> None:
    size = len(rows)
    palette = _FURNACE_PALETTES[tier]
    shadow, dark, mid, light, highlight, trim = palette
    cx = cy = (size - 1) / 2.0
    for y in range(size):
        for x in range(size):
            dx, dy = x - cx, y - cy
            r = math.hypot(dx, dy)
            if r > 5.0:
                continue
            if r > 4.4:
                c = (
                    mix3(dark, trim, 0.55)
                    if (dx + dy) < 0
                    else mix3(shadow, dark, 0.55)
                )
            elif r > 3.8:
                c = mix3(light, highlight, 0.45 if (dx + dy) < 0 else 0.15)
                if r > 4.15:
                    c = mix3(c, shadow, 0.35)
            else:
                floor_t = clamp01(
                    0.30
                    - 0.30 * (dx + dy) / 8.0
                    + 0.12 * rand01(x, y, seed, 71)
                )
                c = mix3((14, 12, 12), mix3(shadow, dark, 0.65), floor_t)
                theta = math.atan2(dy, dx)
                u = ((theta - angle + 0.80 * (r / 4.0)) * 2.0 / TAU) % 1.0
                blade_width = 0.23 + 0.08 * (r / 4.0)
                if 0.95 < r <= 3.55 and u < blade_width:
                    edge = u / max(blade_width, 1e-6)
                    c = mix3(highlight, light, 0.15 + 0.75 * edge)
                    if r > 3.2:
                        c = mix3(c, mid, 0.30)
                    if r < 1.35:
                        c = mix3(c, mid, 0.35)
                elif r <= 0.95:
                    # Recessed dark hub with a bright center pin.
                    if r <= 0.45:
                        c = mix3(light, highlight, 0.55)
                    else:
                        c = mix3(
                            trim,
                            dark,
                            0.45 + 0.15 * rand01(x, y, seed, 73),
                        )
                        if dx + dy > 0:
                            c = mix3(c, shadow, 0.35)
            rows[y][x] = (c[0], c[1], c[2], 255)


def make_crusher_base(tier: str, face: str, size: int = 16) -> list[list[RGBA]]:
    """Original procedural crusher texture for one tier and face."""
    if tier not in _FURNACE_PALETTES:
        raise ValueError(f"unknown crusher tier: {tier}")
    if face not in _CRUSHER_FACES:
        raise ValueError(f"unknown crusher face: {face}")
    palette = _FURNACE_PALETTES[tier]
    seed = (
        7900
        + _CRUSHER_TIERS.index(tier) * 47
        + _CRUSHER_FACES.index(face) * 9
    )
    if face == "top":
        rows = _crusher_top_body(tier, size)
        _draw_crusher_top(rows, tier, 0.0, seed)
        return rows
    rows = _crusher_body(tier, size)
    if face in ("front", "front_on"):
        _draw_crusher_front(rows, palette, face == "front_on", seed, tier)
    else:
        _draw_crusher_side(rows, palette, seed, tier)
    return rows


def make_crusher_top_frames(
    tier: str, size: int = 16, frames: int = 16
) -> list[list[list[RGBA]]]:
    """Seamlessly looping blender-impeller top frames (half turn per loop)."""
    if tier not in _FURNACE_PALETTES:
        raise ValueError(f"unknown crusher tier: {tier}")
    if frames < 1:
        raise ValueError("frames must be >= 1")
    seed = 7900 + _CRUSHER_TIERS.index(tier) * 47 + _CRUSHER_FACES.index("top") * 9
    result: list[list[list[RGBA]]] = []
    for t in range(frames):
        rows = _crusher_top_body(tier, size)
        angle = TAU * t / (2.0 * frames)
        _draw_crusher_top(rows, tier, angle, seed)
        result.append(rows)
    return result


def make_generic_dust_icon(size: int = 16) -> list[list[RGBA]]:
    """Neutral light-gray dust pile item icon meant to be tinted per material."""
    seed = 9137
    rows = [[(0, 0, 0, 0) for _ in range(size)] for _ in range(size)]
    cx, cy = (size - 1) / 2.0, 9.7
    for y in range(size):
        for x in range(size):
            dx, dy = x - cx, y - cy
            inside = (dx / 5.6) ** 2 + (dy / 4.6) ** 2 <= 1.0
            if 11 <= y <= 13:
                wobble = 0.35 * math.sin(x * 0.9 + seed * 0.01)
                if abs(dx) <= 5.0 + wobble and y <= 13 - (
                    1 if abs(dx) > 4.0 else 0
                ):
                    inside = True
            if inside:
                lit = 0.74 - 0.38 * (dy / 4.6) - 0.16 * (dx / 5.6)
                noise = (
                    periodic_value_noise(x, y, size, 8, 8, seed) - 0.5
                ) * 0.35
                grain = (rand01(x, y, seed, 5) - 0.5) * 0.22
                t = clamp01(lit + noise + grain)
                v = int(round(98 + 130 * t))
                if rand01(x, y, seed, 11) > 0.86:
                    v = min(255, v + 26)
                rows[y][x] = (v, v, v, 255)
            else:
                grain = rand01(x, y, seed, 23)
                near = abs(dx) < 6.0 and 7 <= y <= 12
                if near and grain > 0.975:
                    v = 190 + (int(grain * 1000) % 30)
                    rows[y][x] = (v, v, v, 255)
    return rows


for _tier in _CRUSHER_TIERS:
    for _face in _CRUSHER_FACES:
        BASE_GENERATORS[f"crusher_{_tier}_{_face}"] = (
            lambda _tier=_tier, _face=_face: make_crusher_base(_tier, _face)
        )


# ---------------------------------------------------------------------------
# Animated lava-vein field
# ---------------------------------------------------------------------------


@dataclass(frozen=True)
class VeinConfig:
    frames: int = 16
    frametime: int = 10
    interpolate: bool = True
    seed: int = 1
    outer_width: float = 0.78
    rim_width: float = 0.78
    halo_width: float = 1.30
    warp_strength: float = 1.10
    flow_strength: float = 1.0
    speed: int = 1
    alpha_threshold: int = 1
    min_component: int = 4
    component_connectivity: int = 4
    rim_dark: float = 0.46
    heat_floor: float = 0.0
    protect_border: int = 0
    protect_rects: tuple[tuple[int, int, int, int], ...] = ()
    protect_diamond_radius: float = 0.0
    # Keeps veins this many pixels inside alpha-masked silhouettes (item icons).
    silhouette_inset: int = 0
    sparkle_rgb: tuple[int, int, int] = (255, 246, 184)
    halo_scale: float = 1.0

    def validate(self) -> None:
        if self.frames < 1:
            raise ValueError("frames must be >= 1")
        if self.frametime < 1:
            raise ValueError("frametime must be >= 1")
        if self.outer_width <= 0:
            raise ValueError("outer_width must be > 0")
        if not (0 <= self.alpha_threshold <= 255):
            raise ValueError("alpha_threshold must be 0..255")
        if self.min_component < 1:
            raise ValueError("min_component must be >= 1")
        if self.component_connectivity not in (4, 8):
            raise ValueError("component_connectivity must be 4 or 8")
        if not (0 <= self.rim_dark <= 1):
            raise ValueError("rim_dark must be 0..1")
        if not (0 <= self.heat_floor <= 1):
            raise ValueError("heat_floor must be 0..1")
        if self.protect_border < 0:
            raise ValueError("protect_border must be >= 0")
        if self.silhouette_inset < 0:
            raise ValueError("silhouette_inset must be >= 0")
        if self.halo_scale < 0:
            raise ValueError("halo_scale must be >= 0")


@dataclass(frozen=True)
class _Mode:
    kx: int
    ky: int
    amp: float
    phase: float
    time_freq: int
    sin_mix: float


def _make_modes(
    seed: int, size: int, speed: int = 1
) -> tuple[list[_Mode], list[_Mode], list[_Mode], list[_Mode], tuple[float, float]]:
    """Build deterministic periodic modes for veins, warp, flow, and width."""
    rng = random.Random(seed * 7919 + 104729)
    speed = max(1, int(speed))

    # Integer wavevectors wrap exactly over the square torus.  Low-frequency
    # modes produce long connected channels; they translate together by one
    # full tile per loop, so vein topology stays stable while clearly flowing.
    contour_waves = [
        (1, 0), (0, 1), (1, 1), (1, -1),
        (2, 0), (0, 2), (2, 1), (1, 2), (2, -1), (1, -2),
    ]
    contour: list[_Mode] = []
    for kx, ky in contour_waves:
        length = math.hypot(kx, ky)
        amp = (1.0 / (length ** 1.25)) * (0.78 + 0.44 * rng.random())
        contour.append(
            _Mode(kx, ky, amp, rng.random() * TAU, 0, rng.uniform(0.25, 0.70))
        )

    # A shared per-loop displacement of an integer number of tiles guarantees
    # an exact, seamless frame loop for every mode.
    drift_dir = rng.choice(
        ((1, 0), (-1, 0), (0, 1), (0, -1), (1, 1), (-1, 1), (1, -1), (-1, -1))
    )
    drift = (float(drift_dir[0] * size), float(drift_dir[1] * size))

    warp: list[_Mode] = []
    for kx, ky in ((1, 0), (0, 1), (1, 1), (1, -1)):
        warp.append(
            _Mode(
                kx,
                ky,
                0.9 + 0.25 * rng.random(),
                rng.random() * TAU,
                (1 if rng.random() < 0.7 else -1) * speed,
                0.5,
            )
        )

    flow: list[_Mode] = []
    for kx, ky in ((1, 1), (2, -1), (1, 2), (3, 1), (2, 2), (1, -3)):
        flow.append(
            _Mode(
                kx,
                ky,
                0.6 + 0.5 * rng.random(),
                rng.random() * TAU,
                (1 if rng.random() < 0.8 else -1) * speed,
                0.4,
            )
        )

    # Width modulation travels with the vein field and creates thin trickles
    # and wider pools along the same connected channels.
    width_modes: list[_Mode] = []
    for kx, ky in ((1, 0), (0, 1), (1, 1), (1, -1), (2, 0), (0, 2)):
        width_modes.append(
            _Mode(
                kx,
                ky,
                0.7 + 0.45 * rng.random(),
                rng.random() * TAU,
                0,
                rng.uniform(0.3, 0.7),
            )
        )
    return contour, warp, flow, width_modes, drift


def _mode_angle(
    mode: _Mode,
    x: float,
    y: float,
    size: int,
    t: float,
    frames: int,
    drift_x: float = 0.0,
    drift_y: float = 0.0,
) -> float:
    return (
        TAU * (mode.kx * x + mode.ky * y) / size
        + mode.phase
        - TAU * mode.time_freq * t / frames
        - TAU * (mode.kx * drift_x + mode.ky * drift_y) * t / (size * frames)
    )


def _eval_mode_sum(
    modes: Sequence[_Mode],
    x: float,
    y: float,
    size: int,
    t: float,
    frames: int,
    drift: tuple[float, float] = (0.0, 0.0),
) -> float:
    total = 0.0
    dx, dy = drift
    for mode in modes:
        angle = _mode_angle(mode, x, y, size, t, frames, dx, dy)
        total += mode.amp * (
            math.cos(angle) * (1.0 - mode.sin_mix) + math.sin(angle) * mode.sin_mix
        )
    return total


def _eval_field_and_gradient(
    modes: Sequence[_Mode],
    x: float,
    y: float,
    size: int,
    t: float,
    frames: int,
    drift: tuple[float, float] = (0.0, 0.0),
) -> tuple[float, float, float]:
    value = 0.0
    gx = 0.0
    gy = 0.0
    scale = TAU / size
    dx, dy = drift
    for mode in modes:
        angle = _mode_angle(mode, x, y, size, t, frames, dx, dy)
        c = math.cos(angle)
        s = math.sin(angle)
        mixed = c * (1.0 - mode.sin_mix) + s * mode.sin_mix
        value += mode.amp * mixed
        dmixed = -s * (1.0 - mode.sin_mix) + c * mode.sin_mix
        gx += mode.amp * dmixed * (scale * mode.kx)
        gy += mode.amp * dmixed * (scale * mode.ky)
    return value, gx, gy


def _distance_to_contour(
    modes: Sequence[_Mode],
    amp_sum: float,
    x: float,
    y: float,
    size: int,
    t: float,
    frames: int,
    drift: tuple[float, float] = (0.0, 0.0),
) -> float:
    value, gx, gy = _eval_field_and_gradient(modes, x, y, size, t, frames, drift)
    grad = math.hypot(gx, gy)
    norm_grad = grad / max(amp_sum, 1e-6)
    norm_value = value / max(amp_sum, 1e-6)
    if norm_grad < 1e-5:
        return 1e6
    return abs(norm_value) / norm_grad


HOT_PALETTE: tuple[tuple[float, tuple[int, int, int]], ...] = (
    (0.00, (122, 24, 8)),
    (0.22, (178, 45, 11)),
    (0.42, (224, 82, 16)),
    (0.60, (250, 124, 22)),
    (0.78, (255, 176, 46)),
    (0.90, (255, 216, 92)),
    (1.00, (255, 244, 170)),
)


def _hot_color(heat: float) -> tuple[int, int, int]:
    heat = clamp01(heat)
    for i in range(len(HOT_PALETTE) - 1):
        t0, c0 = HOT_PALETTE[i]
        t1, c1 = HOT_PALETTE[i + 1]
        if heat <= t1:
            f = 0.0 if t1 == t0 else (heat - t0) / (t1 - t0)
            return mix3(c0, c1, f)
    return HOT_PALETTE[-1][1]


def _filter_vein_components(
    mask: Sequence[Sequence[bool]],
    size: int,
    min_component: int,
    connectivity: int = 4,
) -> list[list[bool]]:
    """Remove tiny isolated lava islands while preserving torus-connected veins."""
    if min_component <= 1:
        return [list(row) for row in mask]
    if connectivity == 8:
        offsets = (
            (1, 0),
            (-1, 0),
            (0, 1),
            (0, -1),
            (1, 1),
            (1, -1),
            (-1, 1),
            (-1, -1),
        )
    else:
        offsets = ((1, 0), (-1, 0), (0, 1), (0, -1))
    keep = [[False] * size for _ in range(size)]
    visited = [[False] * size for _ in range(size)]
    for start_y in range(size):
        for start_x in range(size):
            if not mask[start_y][start_x] or visited[start_y][start_x]:
                continue
            stack = [(start_x, start_y)]
            visited[start_y][start_x] = True
            component: list[tuple[int, int]] = []
            while stack:
                cx, cy = stack.pop()
                component.append((cx, cy))
                for ox, oy in offsets:
                    nx = (cx + ox) % size
                    ny = (cy + oy) % size
                    if mask[ny][nx] and not visited[ny][nx]:
                        visited[ny][nx] = True
                        stack.append((nx, ny))
            if len(component) >= min_component:
                for cx, cy in component:
                    keep[cy][cx] = True
    return keep


def generate_frames(
    base_rows: Sequence[Sequence[RGBA]],
    config: VeinConfig,
    frame_bases: Sequence[Sequence[Sequence[RGBA]]] | None = None,
) -> list[list[list[RGBA]]]:
    """Generate animated frames from a square RGBA base texture.

    When ``frame_bases`` is provided it supplies one base image per animation
    frame (for hardware that animates, such as crusher impellers); the lava
    vein field stays on the same seamless loop across all frames.
    """
    config.validate()
    size = len(base_rows)
    if size == 0 or any(len(row) != size for row in base_rows):
        raise ValueError("base texture must be a non-empty square")
    if frame_bases is not None:
        if len(frame_bases) != config.frames:
            raise ValueError("frame_bases length must match config.frames")
        for rows in frame_bases:
            if len(rows) != size or any(len(row) != size for row in rows):
                raise ValueError("all frame bases must match base texture size")

    def _prepare(
        rows: Sequence[Sequence[RGBA]],
    ) -> tuple[
        list[list[tuple[int, int, int]]],
        list[list[int]],
        list[list[bool]],
    ]:
        rgb = [[(r, g, b) for r, g, b, _a in row] for row in rows]
        alpha = [[a for _r, _g, _b, a in row] for row in rows]
        visible = [[a >= config.alpha_threshold for a in row] for row in alpha]
        return rgb, alpha, visible

    base_rgb, alpha, visible = _prepare(base_rows)
    # Hardware details listed in protect_rects and the border ring stay free of
    # veins so furnace faces keep their firebox, vent, medallion, and bezel.
    protected = [[False] * size for _ in range(size)]
    if config.protect_border > 0:
        border = config.protect_border
        for y in range(size):
            for x in range(size):
                if x < border or y < border or x >= size - border or y >= size - border:
                    protected[y][x] = True
    for x0, y0, x1, y1 in config.protect_rects:
        for y in range(max(0, y0), min(size - 1, y1) + 1):
            for x in range(max(0, x0), min(size - 1, x1) + 1):
                protected[y][x] = True
    if config.protect_diamond_radius > 0:
        cx = cy = (size - 1) / 2.0
        for y in range(size):
            for x in range(size):
                if abs(x - cx) + abs(y - cy) <= config.protect_diamond_radius:
                    protected[y][x] = True
    if config.silhouette_inset > 0:
        # Erode the visible mask so item icons keep a clean, vein-free outline.
        eroded = [row[:] for row in visible]
        for _ in range(config.silhouette_inset):
            next_eroded = [[False] * size for _ in range(size)]
            for y in range(size):
                for x in range(size):
                    if not eroded[y][x]:
                        continue
                    touches_clear = any(
                        nx < 0
                        or ny < 0
                        or nx >= size
                        or ny >= size
                        or not eroded[ny][nx]
                        for nx, ny in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1))
                    )
                    next_eroded[y][x] = not touches_clear
            eroded = next_eroded
        for y in range(size):
            for x in range(size):
                if visible[y][x] and not eroded[y][x]:
                    protected[y][x] = True

    contour_modes, warp_modes, flow_modes, width_modes, drift = _make_modes(
        config.seed, size, config.speed
    )
    contour_amp = sum(m.amp for m in contour_modes)
    warp_amp = sum(m.amp for m in warp_modes)
    flow_amp = sum(m.amp for m in flow_modes)
    width_amp = sum(m.amp for m in width_modes)

    frames: list[list[list[RGBA]]] = []
    for t in range(config.frames):
        if frame_bases is not None:
            base_rgb, alpha, visible = _prepare(frame_bases[t])
        dists = [[1e6] * size for _ in range(size)]
        outers = [[config.outer_width] * size for _ in range(size)]
        flows = [[0.5] * size for _ in range(size)]
        widths = [[0.5] * size for _ in range(size)]
        mask = [[False] * size for _ in range(size)]

        for y in range(size):
            for x in range(size):
                if not visible[y][x] or protected[y][x]:
                    continue
                px = x + 0.5
                py = y + 0.5

                wx = _eval_mode_sum(warp_modes, px, py, size, t, config.frames) / max(
                    warp_amp, 1e-6
                )
                wy = _eval_mode_sum(
                    warp_modes, px + 3.7, py + 5.1, size, t, config.frames
                ) / max(warp_amp, 1e-6)
                qx = px + config.warp_strength * wx
                qy = py + config.warp_strength * wy

                dist = _distance_to_contour(
                    contour_modes, contour_amp, qx, qy, size, t, config.frames, drift
                )
                flow_raw = _eval_mode_sum(
                    flow_modes, px, py, size, t, config.frames, drift
                ) / max(flow_amp, 1e-6)
                width_raw = _eval_mode_sum(
                    width_modes, px, py, size, t, config.frames, drift
                ) / max(width_amp, 1e-6)

                flow = clamp01(0.5 + 0.55 * flow_raw)
                width_norm = clamp01(0.5 + 0.85 * width_raw)
                width_factor = 0.55 + 1.05 * smoothstep(0.15, 0.85, width_norm)
                outer_eff = config.outer_width * width_factor

                dists[y][x] = dist
                outers[y][x] = outer_eff
                flows[y][x] = flow
                widths[y][x] = width_norm
                mask[y][x] = dist <= outer_eff

        mask = _filter_vein_components(
            mask, size, config.min_component, config.component_connectivity
        )

        frame: list[list[RGBA]] = []
        for y in range(size):
            row: list[RGBA] = []
            for x in range(size):
                a = alpha[y][x]
                if a == 0 or not visible[y][x]:
                    row.append((base_rgb[y][x][0], base_rgb[y][x][1], base_rgb[y][x][2], a))
                    continue

                br, bg, bb = base_rgb[y][x]
                if protected[y][x]:
                    row.append((br, bg, bb, a))
                    continue
                dist = dists[y][x]
                outer = outers[y][x]
                flow = flows[y][x]
                width_norm = widths[y][x]
                rim_end = outer + config.rim_width
                halo_end = rim_end + config.halo_width

                if mask[y][x]:
                    # Lava body with a dark-red edge, orange mid-band, hot core,
                    # and rare yellow-white pockets where the channel is widest.
                    edge = clamp01(1.0 - (dist / outer) ** 1.25)
                    pulse = 0.5 + 0.5 * math.sin(
                        TAU * (0.35 * flow + 0.11 * edge) + flow * 5.3
                    )
                    hotspot = smoothstep(0.52, 0.94, width_norm) * smoothstep(
                        0.34, 0.88, flow
                    )
                    heat = (
                        edge * (0.56 + 0.52 * flow)
                        + 0.12 * flow
                        - 0.07
                        + 0.16 * hotspot
                        + 0.05 * pulse
                    )
                    if config.heat_floor > 0.0:
                        heat = max(heat, config.heat_floor)
                    cr, cg, cb = _hot_color(clamp01(heat))
                    # Cooled crust islands only in wide, slow pockets so thin
                    # trickles stay bright and readable.
                    cold = smoothstep(0.24, 0.05, flow) * smoothstep(
                        0.58, 0.94, width_norm
                    )
                    if cold > 0.0:
                        cr, cg, cb = mix3(
                            (cr, cg, cb), (96, 23, 10), 0.42 * cold * (1.0 - 0.35 * edge)
                        )
                    sparkle = (
                        smoothstep(0.72, 0.96, flow)
                        * smoothstep(0.55, 0.95, width_norm)
                        * smoothstep(0.45, 0.90, edge)
                    )
                    if sparkle > 0.0:
                        cr, cg, cb = mix3(
                            (cr, cg, cb), config.sparkle_rgb, 0.60 * sparkle
                        )
                    r, g, b = cr, cg, cb
                else:
                    # Removed micro-islands are treated as cooled halo, not lava.
                    if mask[y][x] is False and dist <= outer:
                        dist = outer + config.rim_width * 0.65
                    if dist <= rim_end:
                        rim_t = 1.0 - (dist - outer) / max(config.rim_width, 1e-6)
                        rim_t = _smooth(clamp01(rim_t))
                        dark_blend = config.rim_dark * rim_t
                        r = int(round(br * (1.0 - dark_blend) + 28 * dark_blend + 18 * rim_t))
                        g = int(round(bg * (1.0 - dark_blend) + 15 * dark_blend + 4 * rim_t))
                        b = int(round(bb * (1.0 - dark_blend) + 13 * dark_blend))
                    elif dist < halo_end:
                        halo_t = 1.0 - (dist - rim_end) / max(config.halo_width, 1e-6)
                        halo_t = (
                            _smooth(clamp01(halo_t))
                            * config.flow_strength
                            * config.halo_scale
                        )
                        r = int(round(br + 26 * halo_t))
                        g = int(round(bg + 8 * halo_t))
                        b = int(round(bb - 2 * halo_t))
                    else:
                        r, g, b = br, bg, bb

                row.append((_clamp_byte(r), _clamp_byte(g), _clamp_byte(b), a))
            frame.append(row)
        frames.append(frame)
    return frames


def strip_frames(frames: Sequence[Sequence[Sequence[RGBA]]]) -> list[list[RGBA]]:
    if not frames:
        raise ValueError("no frames")
    width = len(frames[0][0])
    strip: list[list[RGBA]] = []
    for frame in frames:
        if len(frame[0]) != width or len(frame) != width:
            raise ValueError("all frames must be square and equal size")
        strip.extend(frame)
    return strip


def mcmeta_json(config: VeinConfig) -> str:
    payload = {
        "animation": {
            "frametime": config.frametime,
            "interpolate": config.interpolate,
        }
    }
    return json.dumps(payload, indent=2) + "\n"


def generate_texture_file(
    base_path: Path,
    out_path: Path,
    config: VeinConfig,
    write_mcmeta: bool = True,
) -> None:
    width, height, base_rows = read_png(base_path)
    if width != height:
        raise ValueError(f"{base_path}: base texture must be square ({width}x{height})")
    frames = generate_frames(base_rows, config)
    write_png(out_path, strip_frames(frames))
    if write_mcmeta:
        meta_path = out_path.with_name(out_path.name + ".mcmeta")
        meta_path.write_text(mcmeta_json(config), encoding="utf-8")


# ---------------------------------------------------------------------------
# Preview/diagnostic helper
# ---------------------------------------------------------------------------


def write_preview(texture_path: Path, preview_path: Path, scale: int = 4) -> None:
    """Write a 2x2 contact sheet; each quadrant tiles one frame 2x2 at 4x.

    Tiling each frame in both axes exposes horizontal and vertical seams while
    the four quadrants show animation progress at frames 0, 1/4, 1/2 and 3/4.
    """
    width, height, rows = read_png(texture_path)
    frame_h = width
    if height % width != 0:
        raise ValueError(f"{texture_path}: not a vertical frame strip")
    frames = height // width
    picked = [0, max(0, frames // 4), max(0, frames // 2), max(0, (3 * frames) // 4)]
    tile_w = width * 2 * scale
    out_rows: list[list[RGBA]] = []
    for qy in range(2):
        for ty in range(tile_w):
            src_y = (ty // scale) % width
            line: list[RGBA] = []
            for qx in range(2):
                frame_index = picked[qy * 2 + qx]
                src_row = rows[frame_index * frame_h + src_y]
                for tx in range(tile_w):
                    line.append(src_row[(tx // scale) % width])
            out_rows.append(line)
    write_png(preview_path, out_rows)


# ---------------------------------------------------------------------------
# Repository build step
# ---------------------------------------------------------------------------


@dataclass(frozen=True)
class AssetSpec:
    key: str
    out_name: str
    seed: int
    overrides: dict[str, object]
    # Optional per-frame base images for animated hardware (e.g. crusher tops).
    animated_base: Callable[[], list[list[list[RGBA]]]] | None = None
    # "block" writes to textures/block; "item" writes to textures/item.
    output: str = "block"


_FRONT_OVERRIDES: dict[str, object] = {
    "outer_width": 0.54,
    "rim_width": 0.50,
    "halo_width": 0.80,
    "rim_dark": 0.28,
    "protect_border": 1,
    "protect_rects": ((4, 6, 11, 13), (5, 2, 10, 3), (6, 4, 9, 4)),
    "warp_strength": 1.45,
    "speed": 2,
    "sparkle_rgb": (255, 252, 216),
}
_SIDE_OVERRIDES: dict[str, object] = {
    "outer_width": 0.50,
    "rim_width": 0.50,
    "halo_width": 0.80,
    "rim_dark": 0.28,
    "protect_border": 1,
    "protect_rects": ((5, 5, 10, 10),),
    "warp_strength": 1.35,
    "sparkle_rgb": (255, 252, 216),
}
_BASE_SIDE_OVERRIDES: dict[str, object] = {
    **_SIDE_OVERRIDES,
    "protect_rects": ((4, 4, 11, 11), (3, 5, 12, 10)),
}
_IRON_SIDE_OVERRIDES: dict[str, object] = {
    **_SIDE_OVERRIDES,
    "protect_rects": ((4, 4, 11, 11),),
}
_GOLD_SIDE_OVERRIDES: dict[str, object] = {
    **_SIDE_OVERRIDES,
    "protect_rects": (),
    "protect_diamond_radius": 5.4,
}
_TOP_OVERRIDES: dict[str, object] = {
    "outer_width": 0.48,
    "rim_width": 0.50,
    "halo_width": 0.75,
    "rim_dark": 0.28,
    "protect_border": 1,
    "protect_rects": ((6, 6, 9, 9),),
    "sparkle_rgb": (255, 252, 216),
}

_CRUSHER_FRONT_OVERRIDES: dict[str, object] = {
    "outer_width": 0.68,
    "rim_width": 0.50,
    "halo_width": 0.80,
    "rim_dark": 0.28,
    "protect_border": 1,
    # Funnel and crushing chamber stay clear of veins; the discharge grate may
    # be crossed by lava flows so front-face veins remain clearly visible.
    "protect_rects": ((4, 2, 11, 3), (3, 5, 12, 10)),
    "warp_strength": 1.35,
    "speed": 2,
    "sparkle_rgb": (255, 252, 216),
}
_CRUSHER_SIDE_OVERRIDES: dict[str, object] = {
    "outer_width": 0.56,
    "rim_width": 0.50,
    "halo_width": 0.80,
    "rim_dark": 0.28,
    "protect_border": 1,
    "protect_rects": ((3, 3, 12, 12),),
    "warp_strength": 1.35,
    "sparkle_rgb": (255, 252, 216),
}
_CRUSHER_TOP_OVERRIDES: dict[str, object] = {
    "outer_width": 0.62,
    "rim_width": 0.50,
    "halo_width": 0.78,
    "rim_dark": 0.28,
    "protect_border": 1,
    "protect_rects": ((3, 3, 12, 12),),
    "min_component": 3,
    "warp_strength": 1.30,
    "speed": 2,
    "sparkle_rgb": (255, 252, 216),
}
# Gold's warm yellow base sits close to the orange lava palette, so gold-tier
# crushers get a wider, darker vein crust and a tighter halo to keep veins
# readable against the metal.
_GOLD_CRUSHER_FRONT_OVERRIDES: dict[str, object] = {
    **_CRUSHER_FRONT_OVERRIDES,
    "rim_width": 0.62,
    "halo_width": 0.55,
    "rim_dark": 0.55,
}
_GOLD_CRUSHER_SIDE_OVERRIDES: dict[str, object] = {
    **_CRUSHER_SIDE_OVERRIDES,
    "outer_width": 0.50,
    "rim_width": 0.62,
    "halo_width": 0.55,
    "rim_dark": 0.55,
    "warp_strength": 1.20,
}
_GOLD_CRUSHER_TOP_OVERRIDES: dict[str, object] = {
    **_CRUSHER_TOP_OVERRIDES,
    "rim_width": 0.62,
    "halo_width": 0.55,
    "rim_dark": 0.55,
}


def _crusher_top_frames_for(tier: str) -> Callable[[], list[list[list[RGBA]]]]:
    return lambda: make_crusher_top_frames(tier)


# Lava-Infused ores and storage blocks. Ores get thinner veins with a moderate
# halo so the material flecks stay readable; saturated storage materials get
# tighter, darker-crusted veins (like gold tier) so lava stays legible against
# the base, and their forged bevel border stays vein-free.
_ORE_OVERRIDES: dict[str, object] = {"outer_width": 0.62, "halo_width": 0.90}
_ORE_COAL_OVERRIDES: dict[str, object] = {
    **_ORE_OVERRIDES,
    "outer_width": 0.45,
    "rim_width": 0.40,
    "halo_width": 0.60,
}
_ORE_REDSTONE_OVERRIDES: dict[str, object] = {
    **_ORE_OVERRIDES,
    "outer_width": 0.60,
    "rim_dark": 0.60,
    "halo_width": 0.60,
}
_ORE_LAPIS_OVERRIDES: dict[str, object] = {
    **_ORE_OVERRIDES,
    "outer_width": 0.58,
    "rim_width": 0.58,
    "rim_dark": 0.42,
    "halo_width": 0.70,
}
_ORE_DIAMOND_OVERRIDES: dict[str, object] = {
    **_ORE_OVERRIDES,
    "outer_width": 0.56,
    "halo_width": 0.85,
    "warp_strength": 2.00,
}
_STORAGE_COAL_OVERRIDES: dict[str, object] = {"outer_width": 0.72, "protect_border": 1}
_STORAGE_REDSTONE_OVERRIDES: dict[str, object] = {
    "outer_width": 0.48,
    "rim_width": 0.62,
    "halo_width": 0.55,
    "rim_dark": 0.55,
    "warp_strength": 1.25,
    "protect_border": 1,
    "sparkle_rgb": (255, 252, 216),
}
_STORAGE_LAPIS_OVERRIDES: dict[str, object] = {
    "outer_width": 0.58,
    "rim_width": 0.58,
    "rim_dark": 0.42,
    "halo_width": 0.45,
    "min_component": 6,
    "component_connectivity": 8,
    "protect_border": 1,
}
_STORAGE_DIAMOND_OVERRIDES: dict[str, object] = {
    "outer_width": 0.58,
    "rim_width": 0.58,
    "rim_dark": 0.40,
    "halo_width": 0.70,
    "warp_strength": 1.45,
    "protect_border": 1,
}
# Item icons are small alpha-masked silhouettes, so veins use thinner, tighter
# lines inset one pixel from the silhouette edge to keep a crisp outline.
_ITEM_OVERRIDES: dict[str, object] = {
    "outer_width": 0.54,
    "rim_width": 0.44,
    "halo_width": 0.65,
    "rim_dark": 0.42,
    "warp_strength": 0.95,
    "min_component": 3,
    "silhouette_inset": 1,
    # Keep even the coolest trough of the ember field visibly glowing so every
    # animation frame reads as lava-infused on the small item silhouette.
    "heat_floor": 0.25,
}
_ITEM_COAL_OVERRIDES: dict[str, object] = {**_ITEM_OVERRIDES, "outer_width": 0.70}
_ITEM_REDSTONE_OVERRIDES: dict[str, object] = {
    **_ITEM_OVERRIDES,
    "outer_width": 0.50,
    "rim_width": 0.52,
    "rim_dark": 0.55,
    "halo_width": 0.50,
}
_ITEM_DIAMOND_OVERRIDES: dict[str, object] = {**_ITEM_OVERRIDES, "outer_width": 0.56}

ASSET_SPECS: tuple[AssetSpec, ...] = (
    AssetSpec("stone", "lava_infused_stone", 101, {"outer_width": 0.68}),
    AssetSpec("cobblestone", "lava_infused_cobblestone", 211, {"outer_width": 0.72}),
    AssetSpec("deepslate", "lava_infused_deepslate_side", 307, {"outer_width": 0.68}),
    AssetSpec("deepslate_top", "lava_infused_deepslate_top", 401, {"outer_width": 0.68}),
    AssetSpec(
        "cobbled_deepslate", "lava_infused_cobbled_deepslate", 503, {"outer_width": 0.72}
    ),
    # Furnace tiers: 16 animated faces (front, lit front, side, top).
    # Furnace specs keep the border ring and hardware features (firebox, vent,
    # medallion, gem, grate) free of veins so each face and tier stays readable.
    AssetSpec("furnace_base_front", "lava_infused_furnace_front", 606, _FRONT_OVERRIDES),
    AssetSpec("furnace_base_front_on", "lava_infused_furnace_front_on", 606, _FRONT_OVERRIDES),
    AssetSpec("furnace_base_side", "lava_infused_furnace_side", 613, _BASE_SIDE_OVERRIDES),
    AssetSpec("furnace_base_top", "lava_infused_furnace_top", 603, _TOP_OVERRIDES),
    AssetSpec("furnace_iron_front", "iron_lava_infused_furnace_front", 616, _FRONT_OVERRIDES),
    AssetSpec("furnace_iron_front_on", "iron_lava_infused_furnace_front_on", 616, _FRONT_OVERRIDES),
    AssetSpec("furnace_iron_side", "iron_lava_infused_furnace_side", 620, _IRON_SIDE_OVERRIDES),
    AssetSpec("furnace_iron_top", "iron_lava_infused_furnace_top", 615, _TOP_OVERRIDES),
    AssetSpec("furnace_gold_front", "gold_lava_infused_furnace_front", 641, _FRONT_OVERRIDES),
    AssetSpec("furnace_gold_front_on", "gold_lava_infused_furnace_front_on", 641, _FRONT_OVERRIDES),
    AssetSpec("furnace_gold_side", "gold_lava_infused_furnace_side", 624, _GOLD_SIDE_OVERRIDES),
    AssetSpec("furnace_gold_top", "gold_lava_infused_furnace_top", 623, _TOP_OVERRIDES),
    AssetSpec("furnace_diamond_front", "diamond_lava_infused_furnace_front", 681, _FRONT_OVERRIDES),
    AssetSpec("furnace_diamond_front_on", "diamond_lava_infused_furnace_front_on", 681, _FRONT_OVERRIDES),
    AssetSpec("furnace_diamond_side", "diamond_lava_infused_furnace_side", 642, _SIDE_OVERRIDES),
    AssetSpec("furnace_diamond_top", "diamond_lava_infused_furnace_top", 636, _TOP_OVERRIDES),
    # Crusher tiers: 16 faces (front, active front, cog side, animated
    # blender-style impeller top). Hardware stays free of veins so the
    # crushing mouth, cog, and impeller remain readable.
    AssetSpec("crusher_base_front", "lava_infused_crusher_front", 911, _CRUSHER_FRONT_OVERRIDES),
    AssetSpec("crusher_base_front_on", "lava_infused_crusher_front_on", 911, _CRUSHER_FRONT_OVERRIDES),
    AssetSpec("crusher_base_side", "lava_infused_crusher_side", 917, _CRUSHER_SIDE_OVERRIDES),
    AssetSpec(
        "crusher_base_top",
        "lava_infused_crusher_top",
        910,
        _CRUSHER_TOP_OVERRIDES,
        _crusher_top_frames_for("base"),
    ),
    AssetSpec("crusher_iron_front", "iron_lava_infused_crusher_front", 931, _CRUSHER_FRONT_OVERRIDES),
    AssetSpec("crusher_iron_front_on", "iron_lava_infused_crusher_front_on", 931, _CRUSHER_FRONT_OVERRIDES),
    AssetSpec("crusher_iron_side", "iron_lava_infused_crusher_side", 940, _CRUSHER_SIDE_OVERRIDES),
    AssetSpec(
        "crusher_iron_top",
        "iron_lava_infused_crusher_top",
        929,
        _CRUSHER_TOP_OVERRIDES,
        _crusher_top_frames_for("iron"),
    ),
    AssetSpec("crusher_gold_front", "gold_lava_infused_crusher_front", 951, _GOLD_CRUSHER_FRONT_OVERRIDES),
    AssetSpec("crusher_gold_front_on", "gold_lava_infused_crusher_front_on", 951, _GOLD_CRUSHER_FRONT_OVERRIDES),
    AssetSpec("crusher_gold_side", "gold_lava_infused_crusher_side", 955, _GOLD_CRUSHER_SIDE_OVERRIDES),
    AssetSpec(
        "crusher_gold_top",
        "gold_lava_infused_crusher_top",
        949,
        _GOLD_CRUSHER_TOP_OVERRIDES,
        _crusher_top_frames_for("gold"),
    ),
    AssetSpec("crusher_diamond_front", "diamond_lava_infused_crusher_front", 971, _CRUSHER_FRONT_OVERRIDES),
    AssetSpec("crusher_diamond_front_on", "diamond_lava_infused_crusher_front_on", 971, _CRUSHER_FRONT_OVERRIDES),
    AssetSpec("crusher_diamond_side", "diamond_lava_infused_crusher_side", 986, _CRUSHER_SIDE_OVERRIDES),
    AssetSpec(
        "crusher_diamond_top",
        "diamond_lava_infused_crusher_top",
        969,
        _CRUSHER_TOP_OVERRIDES,
        _crusher_top_frames_for("diamond"),
    ),
    # Lava-Infused ores, storage blocks, and raw item icons.
    AssetSpec("ore_coal", "lava_infused_coal_ore", 5121, _ORE_COAL_OVERRIDES),
    AssetSpec("ore_redstone", "lava_infused_redstone_ore", 5133, _ORE_REDSTONE_OVERRIDES),
    AssetSpec("ore_lapis", "lava_infused_lapis_ore", 5147, _ORE_LAPIS_OVERRIDES),
    AssetSpec("ore_diamond", "lava_infused_diamond_ore", 5197, _ORE_DIAMOND_OVERRIDES),
    AssetSpec("block_coal", "lava_infused_coal_block", 5211, _STORAGE_COAL_OVERRIDES),
    AssetSpec("block_redstone", "lava_infused_redstone_block", 5227, _STORAGE_REDSTONE_OVERRIDES),
    AssetSpec("block_lapis", "lava_infused_lapis_block", 5233, _STORAGE_LAPIS_OVERRIDES),
    AssetSpec("block_diamond", "lava_infused_diamond_block", 5249, _STORAGE_DIAMOND_OVERRIDES),
    AssetSpec("item_coal", "lava_infused_coal", 5317, _ITEM_COAL_OVERRIDES, output="item"),
    AssetSpec("item_redstone", "lava_infused_redstone", 5323, _ITEM_REDSTONE_OVERRIDES, output="item"),
    AssetSpec("item_lapis", "lava_infused_lapis_lazuli", 5337, _ITEM_OVERRIDES, output="item"),
    AssetSpec("item_diamond", "lava_infused_diamond", 5333, _ITEM_DIAMOND_OVERRIDES, output="item"),
)


def build_all(base_dir: Path, out_dir: Path, preview_dir: Path | None = None) -> list[Path]:
    base_dir.mkdir(parents=True, exist_ok=True)
    item_dir = out_dir.parent / "item"
    item_dir.mkdir(parents=True, exist_ok=True)
    for name, maker in BASE_GENERATORS.items():
        write_png(base_dir / f"{name}.png", maker())
    outputs: list[Path] = []
    for spec in ASSET_SPECS:
        config = VeinConfig(seed=spec.seed, **spec.overrides)  # type: ignore[arg-type]
        target_dir = item_dir if spec.output == "item" else out_dir
        out_path = target_dir / f"{spec.out_name}.png"
        if spec.animated_base is not None:
            base_frames = spec.animated_base()
            frames = generate_frames(base_frames[0], config, frame_bases=base_frames)
            write_png(out_path, strip_frames(frames))
            out_path.with_name(out_path.name + ".mcmeta").write_text(
                mcmeta_json(config), encoding="utf-8"
            )
        else:
            generate_texture_file(base_dir / f"{spec.key}.png", out_path, config)
        outputs.append(out_path)
        if preview_dir is not None:
            write_preview(out_path, preview_dir / f"{spec.out_name}_preview.png", scale=4)
    # Tintable generic dust icon lives beside the block textures.
    dust_path = item_dir / "generic_dust.png"
    write_png(dust_path, make_generic_dust_icon())
    outputs.append(dust_path)
    return outputs


# ---------------------------------------------------------------------------
# Self-tests
# ---------------------------------------------------------------------------


def _mean_abs_diff(a: RGBA, b: RGBA) -> float:
    return (abs(a[0] - b[0]) + abs(a[1] - b[1]) + abs(a[2] - b[2])) / 3.0


def self_test() -> None:
    size = 12
    # PNG round trip, including transparency.
    rows: list[list[RGBA]] = []
    for y in range(size):
        row: list[RGBA] = []
        for x in range(size):
            if x < 3:
                row.append((0, 0, 0, 0))
            else:
                row.append(((x * 17) % 256, (y * 29) % 256, 123, 255))
        rows.append(row)
    decoded_w, decoded_h, decoded = read_png_bytes(encode_png(size, size, rows))
    assert (decoded_w, decoded_h) == (size, size)
    assert decoded == rows, "PNG round trip mismatch"

    # Alpha masking and silhouette preservation.
    item_rows: list[list[RGBA]] = []
    for y in range(size):
        row = []
        for x in range(size):
            inside = (x - size / 2) ** 2 + (y - size / 2) ** 2 <= (size * 0.36) ** 2
            if inside:
                row.append((90, 94, 98, 255))
            else:
                row.append((0, 0, 0, 0))
        item_rows.append(row)
    cfg = VeinConfig(frames=4, seed=77)
    frames = generate_frames(item_rows, cfg)
    assert len(frames) == 4
    for frame in frames:
        for y in range(size):
            for x in range(size):
                base_alpha = item_rows[y][x][3]
                out = frame[y][x]
                assert out[3] == base_alpha, "alpha channel changed"
                if base_alpha == 0:
                    assert out[:3] == (0, 0, 0), "lava leaked outside item silhouette"

    # Determinism and seed variation.
    frames_a = generate_frames(item_rows, VeinConfig(frames=4, seed=1234))
    frames_b = generate_frames(item_rows, VeinConfig(frames=4, seed=1234))
    frames_c = generate_frames(item_rows, VeinConfig(frames=4, seed=4321))
    assert frames_a == frames_b, "same seed produced different output"
    assert frames_a != frames_c, "different seeds produced identical output"

    # Seamless toroidal tiling and animation loop.
    base = make_stone_base()
    seam_size = len(base)
    frames = generate_frames(base, VeinConfig(frames=8, seed=99))
    for frame in frames:
        horiz_seam = sum(_mean_abs_diff(frame[y][0], frame[y][seam_size - 1]) for y in range(seam_size)) / seam_size
        horiz_interior = sum(
            _mean_abs_diff(frame[y][x], frame[y][(x + 1) % seam_size])
            for y in range(seam_size)
            for x in range(seam_size)
            if x != seam_size - 1
        ) / (seam_size * (seam_size - 1))
        vert_seam = sum(_mean_abs_diff(frame[0][x], frame[seam_size - 1][x]) for x in range(seam_size)) / seam_size
        vert_interior = sum(
            _mean_abs_diff(frame[y][x], frame[(y + 1) % seam_size][x])
            for y in range(seam_size)
            for x in range(seam_size)
            if y != seam_size - 1
        ) / (seam_size * (seam_size - 1))
        assert horiz_seam <= max(2.2 * horiz_interior, 4.0), "horizontal tile seam discontinuity"
        assert vert_seam <= max(2.2 * vert_interior, 4.0), "vertical tile seam discontinuity"

    loop_seam = sum(
        _mean_abs_diff(frames[0][y][x], frames[-1][y][x])
        for y in range(seam_size)
        for x in range(seam_size)
    ) / (seam_size * seam_size)
    loop_interior = sum(
        _mean_abs_diff(frames[t][y][x], frames[(t + 1) % len(frames)][y][x])
        for t in range(len(frames))
        for y in range(seam_size)
        for x in range(seam_size)
    ) / (len(frames) * seam_size * seam_size)
    assert loop_seam <= max(2.2 * loop_interior, 4.0), "animation loop discontinuity"

    # Basic coverage sanity: veins should be clearly visible but not cover all rock.
    for spec in ASSET_SPECS:
        base = BASE_GENERATORS[spec.key]()
        assert len(base) == 16 and all(len(row) == 16 for row in base)
        if spec.output == "item":
            # Item icons are alpha-masked silhouettes: corners stay transparent,
            # alpha is preserved exactly, and veins never leak outside the shape.
            assert base[0][0][3] == 0 and base[0][15][3] == 0, (
                f"{spec.out_name}: item corners must be transparent"
            )
            assert base[15][0][3] == 0 and base[15][15][3] == 0, (
                f"{spec.out_name}: item corners must be transparent"
            )
            opaque = [(x, y) for y in range(16) for x in range(16) if base[y][x][3] == 255]
            assert len(opaque) >= 60, f"{spec.out_name}: item silhouette too small"
            frames = generate_frames(
                base,
                VeinConfig(frames=4, seed=spec.seed, **spec.overrides),  # type: ignore[arg-type]
            )
            frame = frames[0]
            for y in range(16):
                for x in range(16):
                    out = frame[y][x]
                    assert out[3] == base[y][x][3], f"{spec.out_name}: alpha channel changed"
                    if base[y][x][3] == 0:
                        assert out[:3] == (0, 0, 0), (
                            f"{spec.out_name}: lava leaked outside item silhouette"
                        )
            if spec.overrides.get("silhouette_inset"):
                for y in range(16):
                    for x in range(16):
                        if base[y][x][3] == 0:
                            continue
                        boundary = any(
                            nx < 0
                            or ny < 0
                            or nx >= 16
                            or ny >= 16
                            or base[ny][nx][3] == 0
                            for nx, ny in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1))
                        )
                        if boundary:
                            assert frame[y][x] == base[y][x], (
                                f"{spec.out_name}: vein overwrote silhouette outline"
                            )
            vein_pixels = sum(
                1 for x, y in opaque if _mean_abs_diff(frame[y][x], base[y][x]) > 12.0
            )
            coverage = vein_pixels / len(opaque)
            assert 0.08 <= coverage <= 0.70, (
                f"{spec.out_name}: unexpected item vein coverage {coverage:.2f}"
            )
            bright = sum(
                1 for x, y in opaque if frame[y][x][0] >= 220 and frame[y][x][1] >= 70
            )
            assert bright >= 4, f"{spec.out_name}: no bright lava pixels on item"
            continue
        assert all(pixel[3] == 255 for row in base for pixel in row)
        # Measure the vein overlay against a neutral mid-gray base so bright
        # material palettes (gold, diamond) do not skew coverage thresholds.
        neutral = [[(80, 80, 80, 255) for _ in range(16)] for _ in range(16)]
        frames = generate_frames(
            neutral,
            VeinConfig(frames=4, seed=spec.seed, **spec.overrides),  # type: ignore[arg-type]
        )
        frame = frames[0]
        vein_pixels = sum(
            1
            for y in range(16)
            for x in range(16)
            if _mean_abs_diff(frame[y][x], neutral[y][x]) > 12.0
        )
        coverage = vein_pixels / (16 * 16)
        has_protected = bool(
            spec.overrides.get("protect_border")
            or spec.overrides.get("protect_rects")
            or spec.overrides.get("protect_diamond_radius")
        )
        min_coverage = 0.06 if has_protected else 0.10
        assert min_coverage <= coverage <= 0.55, (
            f"{spec.out_name}: unexpected vein coverage {coverage:.2f}"
        )
        # Interior of veins should contain bright lava pixels.
        bright = sum(
            1
            for row in frame
            for r, g, b, _a in row
            if r >= 220 and g >= 70
        )
        assert bright >= 6, f"{spec.out_name}: no bright lava pixels"

    # Animated crusher tops: one base per frame, blades actually move, and
    # the strip loops seamlessly back to frame 0.
    for tier in _CRUSHER_TIERS:
        top_frames = make_crusher_top_frames(tier)
        assert len(top_frames) == 16
        assert all(
            len(frame) == 16 and all(len(row) == 16 for row in frame)
            for frame in top_frames
        )
        assert top_frames[0] != top_frames[4], f"crusher {tier} top impeller is static"
        assert top_frames[0] == make_crusher_base(tier, "top"), (
            f"crusher {tier} top base frame mismatch"
        )
    animated_specs = [spec for spec in ASSET_SPECS if spec.animated_base is not None]
    assert len(animated_specs) == 4, "expected animated tops for all crusher tiers"
    for spec in animated_specs:
        frames_for_spec = spec.animated_base()  # type: ignore[misc]
        cfg = VeinConfig(frames=16, seed=spec.seed, **spec.overrides)  # type: ignore[arg-type]
        generated = generate_frames(frames_for_spec[0], cfg, frame_bases=frames_for_spec)
        assert len(generated) == 16
        loop_seam = sum(
            _mean_abs_diff(generated[0][y][x], generated[-1][y][x])
            for y in range(16)
            for x in range(16)
        ) / 256.0
        mid_diff = sum(
            _mean_abs_diff(generated[0][y][x], generated[8][y][x])
            for y in range(16)
            for x in range(16)
        ) / 256.0
        assert mid_diff > 0.0, f"{spec.out_name}: animation frames identical"
        assert loop_seam < 30.0, f"{spec.out_name}: animation loop discontinuity"

    # Generic dust icon: transparent background, neutral bright grayscale pile.
    dust = make_generic_dust_icon()
    assert len(dust) == 16 and all(len(row) == 16 for row in dust)
    assert dust[0][0][3] == 0 and dust[0][15][3] == 0, "dust icon corners must be transparent"
    opaque_dust = [p for row in dust for p in row if p[3] == 255]
    assert len(opaque_dust) >= 60, "dust icon silhouette too small"
    assert all(r == g == b for r, g, b, a in opaque_dust if a == 255), (
        "dust icon must be neutral grayscale for tinting"
    )
    bright_dust = sum(1 for r, _g, _b, a in opaque_dust if r >= 200)
    assert bright_dust >= 12, "dust icon has too few bright tintable pixels"
    print("self-test: PASS")


def read_png_bytes(data: bytes) -> tuple[int, int, list[list[RGBA]]]:
    import tempfile

    with tempfile.TemporaryDirectory() as tmp:
        p = Path(tmp) / "test.png"
        p.write_bytes(data)
        return read_png(p)


# ---------------------------------------------------------------------------
# CLI
# ---------------------------------------------------------------------------


def _print_stats(path: Path) -> None:
    width, height, rows = read_png(path)
    if height % width != 0:
        print(f"{path.name}: {width}x{height} (not a frame strip)")
        return
    frames = height // width
    opaque = sum(1 for row in rows for _r, _g, _b, a in row if a > 0)
    hot = sum(1 for row in rows for r, g, _b, a in row if a > 0 and r >= 200 and g >= 60)
    print(
        f"{path.name}: {width}x{width} x {frames} frames, "
        f"opaque={opaque / (width * height):.1%}, hot={hot / max(opaque, 1):.1%}"
    )


def main(argv: Iterable[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    sub = parser.add_subparsers(dest="command", required=True)

    p_bases = sub.add_parser("bases", help="regenerate the bundled procedural base textures")
    p_bases.add_argument("--out", type=Path, default=Path("tools/textures/base"))

    p_gen = sub.add_parser("generate", help="overlay animated lava veins on one base texture")
    p_gen.add_argument("--base", type=Path, required=True)
    p_gen.add_argument("--out", type=Path, required=True)
    p_gen.add_argument("--seed", type=int, required=True)
    p_gen.add_argument("--frames", type=int, default=16)
    p_gen.add_argument("--frametime", type=int, default=10)
    p_gen.add_argument("--outer-width", type=float, default=0.78)
    p_gen.add_argument("--rim-width", type=float, default=0.78)
    p_gen.add_argument("--halo-width", type=float, default=1.30)
    p_gen.add_argument("--warp-strength", type=float, default=1.10)
    p_gen.add_argument("--speed", type=int, default=1)
    p_gen.add_argument("--alpha-threshold", type=int, default=1)
    p_gen.add_argument("--min-component", type=int, default=4)
    p_gen.add_argument("--no-interpolate", action="store_true")
    p_gen.add_argument("--no-mcmeta", action="store_true")

    p_build = sub.add_parser("build", help="generate bundled bases and all Lava-Infused block textures")
    p_build.add_argument("--base-dir", type=Path, default=Path("tools/textures/base"))
    p_build.add_argument(
        "--out-dir",
        type=Path,
        default=Path("src/main/resources/assets/lavainfused/textures/block"),
    )
    p_build.add_argument("--preview-dir", type=Path, default=None)

    p_preview = sub.add_parser("preview", help="write a scaled tiled preview of a texture")
    p_preview.add_argument("--texture", type=Path, required=True)
    p_preview.add_argument("--out", type=Path, required=True)
    p_preview.add_argument("--scale", type=int, default=4)

    p_stats = sub.add_parser("stats", help="print frame/coverage statistics for textures")
    p_stats.add_argument("paths", type=Path, nargs="+")

    sub.add_parser("self-test", help="run built-in generator self-tests")

    args = parser.parse_args(list(argv) if argv is not None else None)

    if args.command == "bases":
        args.out.mkdir(parents=True, exist_ok=True)
        for name, maker in BASE_GENERATORS.items():
            write_png(args.out / f"{name}.png", maker())
            print(f"wrote {args.out / (name + '.png')}")
    elif args.command == "generate":
        config = VeinConfig(
            frames=args.frames,
            frametime=args.frametime,
            interpolate=not args.no_interpolate,
            seed=args.seed,
            outer_width=args.outer_width,
            rim_width=args.rim_width,
            halo_width=args.halo_width,
            warp_strength=args.warp_strength,
            speed=args.speed,
            alpha_threshold=args.alpha_threshold,
            min_component=args.min_component,
        )
        generate_texture_file(args.base, args.out, config, write_mcmeta=not args.no_mcmeta)
        print(f"wrote {args.out}")
    elif args.command == "build":
        outputs = build_all(args.base_dir, args.out_dir, args.preview_dir)
        for path in outputs:
            print(f"wrote {path}")
    elif args.command == "preview":
        write_preview(args.texture, args.out, args.scale)
        print(f"wrote {args.out}")
    elif args.command == "stats":
        for path in args.paths:
            _print_stats(path)
    elif args.command == "self-test":
        self_test()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
