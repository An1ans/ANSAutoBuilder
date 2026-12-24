#!/usr/bin/env python3
"""Regenerates the 50 GENERATED schematics (ANS211-ANS260) inside ans-library.zip,
drops the trivial bundled ones and rewrites sources.csv. Deterministic.

    python3 -I tools/gen_schematics.py
"""
import hashlib, math, pathlib, random, sys, zipfile

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import schemlib

ZIP = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/ans-library.zip"
PREFIX = "ans-studio-imports/"

# (id, meta)
STONE, GRASS, DIRT, COBBLE = (1, 0), (2, 0), (3, 0), (4, 0)
WATER, SAND, GRAVEL, GLASS = (9, 0), (12, 0), (13, 0), (20, 0)
SANDSTONE, SMOOTH_SAND, CUT_SAND = (24, 0), (24, 2), (24, 1)
BRICK, BOOKS, MOSSY, OBSIDIAN = (45, 0), (47, 0), (48, 0), (49, 0)
FARMLAND, SBRICK, MSBRICK, CSBRICK = (60, 7), (98, 0), (98, 1), (98, 2)
FENCE, IRONBARS, PANE, GLOW = (85, 0), (101, 0), (102, 0), (89, 0)
NBRICK, QUARTZ, QPILLAR, CLAY, HAY = (112, 0), (155, 0), (155, 2), (172, 0), (170, 0)
IRON, COALB, WALL, CRAFT = (42, 0), (173, 0), (139, 0), (58, 0)


def planks(s):
    return (5, s)


def wool(c):
    return (35, c)


def hclay(c):
    return (159, c)


def log(species, axis="y"):
    bits = {"y": 0, "x": 4, "z": 8}[axis]
    return (17, species | bits) if species < 4 else (162, (species - 4) | bits)


def leaves(species):
    return (18, species | 4) if species < 4 else (161, (species - 4) | 4)


# stair meta: the direction the stair ascends towards
ASC = {"e": 0, "w": 1, "s": 2, "n": 3}


def stair(block_id, asc, upside=False):
    return (block_id, ASC[asc] | (4 if upside else 0))


class Build:
    def __init__(self, w, h, l):
        self.w, self.h, self.l = w, h, l
        self.b, self.m = bytearray(w * h * l), bytearray(w * h * l)

    def set(self, x, y, z, block):
        if 0 <= x < self.w and 0 <= y < self.h and 0 <= z < self.l:
            i = (y * self.l + z) * self.w + x
            self.b[i], self.m[i] = block

    def fill(self, x0, y0, z0, x1, y1, z1, block):
        for y in range(y0, y1 + 1):
            for z in range(z0, z1 + 1):
                for x in range(x0, x1 + 1):
                    self.set(x, y, z, block)

    def walls(self, x0, y0, z0, x1, y1, z1, block):
        self.fill(x0, y0, z0, x1, y1, z0, block)
        self.fill(x0, y0, z1, x1, y1, z1, block)
        self.fill(x0, y0, z0, x0, y1, z1, block)
        self.fill(x1, y0, z0, x1, y1, z1, block)

    def door(self, x, y, z, block_id, front):
        """front: wall the door is in, 'n' (z min) or 's' (z max)."""
        self.set(x, y, z, (block_id, {"n": 1, "s": 3}[front]))
        self.set(x, y + 1, z, (block_id, 8))

    def gable(self, x0, z0, x1, z1, y, stair_id, ridge, end):
        """Stair roof with its ridge along x; overhang is included in the box."""
        k = 0
        while z0 + k < z1 - k:
            for x in range(x0, x1 + 1):
                self.set(x, y + k, z0 + k, stair(stair_id, "s"))
                self.set(x, y + k, z1 - k, stair(stair_id, "n"))
            for x in (x0 + 1, x1 - 1):
                self.fill(x, y + k, z0 + k + 1, x, y + k, z1 - k - 1, end)
            k += 1
        if z0 + k == z1 - k:
            self.fill(x0, y + k, z0 + k, x1, y + k, z0 + k, ridge)

    def tree(self, x, y, z, species, height):
        for dy in range(height - 2, height + 2):
            r = 2 if dy < height else 1
            for dx in range(-r, r + 1):
                for dz in range(-r, r + 1):
                    if abs(dx) + abs(dz) < 2 * r:
                        self.set(x + dx, y + dy, z + dz, leaves(species))
        self.fill(x, y, z, x, y + height - 1, z, log(species))

    def lamp(self, x, y, z):
        self.fill(x, y, z, x, y + 2, z, FENCE)
        self.set(x, y + 3, z, GLOW)


# ---------------------------------------------------------------- houses
def house(wall, base, post, roof_id, gable_end, floor, door_id, w, d, floors, garden):
    wh = floors * 4
    b = Build(w + 6, wh + d // 2 + 6, d + 8)
    x0, z0, x1, z1 = 3, 3, w + 2, d + 2
    b.fill(0, 0, 0, b.w - 1, 0, b.l - 1, GRASS)
    b.fill(x0, 0, z0, x1, 0, z1, base)
    b.fill(x0 + 1, 0, z0 + 1, x1 - 1, 0, z1 - 1, floor)
    b.walls(x0, 1, z0, x1, wh, z1, wall)
    b.walls(x0, 1, z0, x1, 1, z1, base)
    for f in range(floors):
        y = f * 4
        if f:
            b.fill(x0 + 1, y, z0 + 1, x1 - 1, y, z1 - 1, floor)
            b.fill(x0, y, z0, x1, y, z0, log(post[1], "x"))
            b.fill(x0, y, z1, x1, y, z1, log(post[1], "x"))
            b.fill(x0, y, z0, x0, y, z1, log(post[1], "z"))
            b.fill(x1, y, z0, x1, y, z1, log(post[1], "z"))
        for x in range(x0 + 2, x1 - 1, 3):
            for z in (z0, z1):
                b.fill(x, y + 2, z, x, y + 3, z, PANE)
        for z in range(z0 + 2, z1 - 1, 3):
            for x in (x0, x1):
                b.fill(x, y + 2, z, x, y + 3, z, PANE)
        b.set(x0 + 1, y + 3, z0 + 2, (50, 1))
        b.set(x1 - 1, y + 3, z1 - 2, (50, 2))
    for x in (x0, x1):
        for z in (z0, z1):
            b.fill(x, 1, z, x, wh, z, post)
    b.fill(x0, wh, z0, x1, wh, z1, floor)
    b.gable(x0 - 1, z0 - 1, x1 + 1, z1 + 1, wh + 1, roof_id, planks(1), gable_end)
    dx = x0 + w // 2
    b.door(dx, 1, z1, door_id, "s")
    b.set(dx, 3, z1, wall)
    b.fill(dx - 1, 0, z1 + 1, dx + 1, 0, b.l - 1, GRAVEL)
    b.set(dx - 1, 2, z1 + 1, (50, 3))
    b.set(dx + 1, 2, z1 + 1, (50, 3))
    # furniture
    b.set(x0 + 1, 1, z0 + 1, CRAFT)
    b.set(x0 + 2, 1, z0 + 1, (61, 3))
    b.set(x0 + 3, 1, z0 + 1, (54, 3))
    b.set(x1 - 1, 1, z0 + 2, (26, 2))
    b.set(x1 - 1, 1, z0 + 1, (26, 10))
    b.fill(x1 - 1, 1, z0 + 4, x1 - 1, 2, z0 + 4, BOOKS)
    for f in range(floors - 1):  # ladder on the west wall
        b.fill(x0 + 1, f * 4 + 1, z1 - 1, x0 + 1, f * 4 + 4, z1 - 1, (65, 5))
    # chimney
    b.fill(x1 - 2, wh + 1, z0 + 1, x1 - 2, wh + d // 2 + 3, z0 + 1, BRICK)
    if garden == "flowers":
        for x in range(x0, x1 + 1):
            if abs(x - dx) > 1:
                b.set(x, 1, z1 + 2, (37 if x % 2 else 38, 0))
    elif garden == "fence":
        b.walls(0, 1, 0, b.w - 1, 1, b.l - 1, FENCE)
        b.fill(dx - 1, 1, b.l - 1, dx + 1, 1, b.l - 1, (0, 0))
    elif garden == "tree":
        b.tree(2, 1, b.l - 3, 2, 5)
        b.lamp(b.w - 2, 1, b.l - 2)
    return b


# ---------------------------------------------------------------- towers
def tower(body, trim, floor, r, height, top, stair_id=67):
    s = 2 * r + 5
    b = Build(s, height + r + 10, s)
    c = s // 2

    def disc(y, rad, block, ring=False):
        for x in range(s):
            for z in range(s):
                d = math.hypot(x - c, z - c)
                if d <= rad + 0.3 and (not ring or d > rad - 0.9):
                    b.set(x, y, z, block)

    disc(0, r + 1, trim)
    for y in range(1, height + 1):
        disc(y, r, body, True)
        if y % 5 == 0:
            disc(y, r - 1, floor)
            disc(y, r + 1, trim, True)
    for y in range(2, height - 1, 5):
        for dx, dz in ((r, 0), (-r, 0), (0, -r), (0, r)):
            if y > 2 or dz != r:
                b.fill(c + dx, y + 1, c + dz, c + dx, y + 2, c + dz, IRONBARS)
    b.door(c, 1, c + r, 64, "s")
    b.fill(c, 1, c - r + 1, c, height, c - r + 1, (65, 3))  # against the north wall
    for y in range(3, height, 5):
        b.set(c - r + 1, y, c, (50, 1))
        b.set(c + r - 1, y, c, (50, 2))
    y = height + 1
    disc(y - 1, r + 1, trim)
    b.set(c, y - 1, c - r + 1, (65, 3))
    if top == "cone":
        rad = r + 1
        while rad >= 0:
            disc(y, rad, floor, rad > 0)
            disc(y + 1, rad, floor, rad > 0)
            y += 2 if rad > 2 else 1
            rad -= 1
        b.fill(c, y, c, c, y + 2, c, FENCE)
    elif top == "crown":
        disc(y, r + 1, trim, True)
        for x in range(s):
            for z in range(s):
                if (x + z) % 2 == 0 and r + 0.4 < math.hypot(x - c, z - c) <= r + 1.3:
                    b.set(x, y + 1, z, trim)
        b.lamp(c, y, c)
    else:  # beacon
        disc(y, r + 1, IRONBARS, True)
        disc(y, r - 2, GLOW)
        disc(y + 1, r - 2, GLASS, True)
        disc(y + 2, r - 2, GLOW)
        disc(y + 3, r - 1, floor)
        disc(y + 4, r - 3, floor)
    return b


# ---------------------------------------------------------------- bridges
def bridge(deck, side, pier, length, width, rise, style):
    b = Build(length, rise + 14, width + 2)
    z0, z1 = 1, width
    b.fill(0, 0, 0, length - 1, 0, width + 1, SAND)
    b.fill(3, 1, 0, length - 4, 2, width + 1, WATER)
    b.fill(0, 1, 0, 2, 2, width + 1, DIRT)
    b.fill(length - 3, 1, 0, length - 1, 2, width + 1, DIRT)
    top = []
    for x in range(length):
        y = 3 + round(rise * math.sin(math.pi * x / (length - 1)))
        top.append(y)
        b.fill(x, y, z0, x, y, z1, deck)
        b.set(x, y + 1, z0, side)
        b.set(x, y + 1, z1, side)
        if x % 6 == 3:
            b.lamp(x, y + 1, z0)
            b.lamp(x, y + 1, z1)
        if x % 8 == 4:
            for z in (z0, z1):
                b.fill(x, 1, z, x, y - 1, z, pier)
        if x % 8 in (3, 5):
            b.set(x, y - 1, z0, pier)
            b.set(x, y - 1, z1, pier)
    mid = length // 2
    if style == "covered":
        for x in range(3, length - 3):
            if x % 4 == 3:
                for z in (z0, z1):
                    b.fill(x, top[x] + 1, z, x, top[x] + 4, z, log(1))
            b.fill(x, top[x] + 5, z0, x, top[x] + 5, z1, planks(1))
            b.fill(x, top[x] + 6, z0 + 1, x, top[x] + 6, z1 - 1, (126, 5))
    elif style == "suspension":
        a, c = length // 4, length - 1 - length // 4
        peak = top[mid] + 9
        for x in (a, c):
            for z in (z0 - 1, z1 + 1):
                b.fill(x, 1, z, x, peak, z, pier)
            b.fill(x, peak, z0, x, peak, z1, pier)
        for x in range(a + 1, c):
            t = (x - mid) / (mid - a)
            y = round(top[mid] + 2 + 7 * t * t)
            for z in (z0, z1):
                b.set(x, y, z, COALB)
                if x % 3 == 0:
                    b.fill(x, top[x] + 2, z, x, y - 1, z, IRONBARS)
    elif style == "towers":
        for x0 in (1, length - 6):
            h = top[x0 + 2] + 8
            b.walls(x0, 1, 0, x0 + 4, h, width + 1, pier)
            b.fill(x0, top[x0] + 1, 2, x0 + 4, top[x0] + 4, width - 1, (0, 0))
            for x in range(x0, x0 + 5, 2):
                for z in range(0, width + 2):
                    if z in (0, width + 1) or x in (x0, x0 + 4):
                        b.set(x, h + 1, z, side)
            b.set(x0 + 2, h - 2, 0, GLASS)
    return b


# ---------------------------------------------------------------- industrial halls
def hall(wall, frame, floor, roof, w, d, h, kind):
    b = Build(w, h + d // 2 + 10, d)
    b.fill(0, 0, 0, w - 1, 0, d - 1, floor)
    b.walls(0, 1, 0, w - 1, h, d - 1, wall)
    for x in range(0, w, 5):
        for z in (0, d - 1):
            b.fill(x, 1, z, x, h, z, frame)
        for k in range(1, 4):
            if x + k < w - 1:
                for z in (0, d - 1):
                    b.fill(x + k, 3, z, x + k, h - 2, z, PANE)
        b.fill(x, h, 1, x, h, d - 2, frame)
        b.set(x, h - 1, d // 2, GLOW)
    for x in (0, w - 1):
        b.fill(x, 1, d // 2 - 2, x, 4, d // 2 + 2, (0, 0))
        b.fill(x, 5, d // 2 - 3, x, 5, d // 2 + 3, frame)
    if kind == "gable":
        b.gable(0, 0, w - 1, d - 1, h + 1, 108, roof, wall)
    elif kind == "sawtooth":
        for x0 in range(0, w - 4, 5):
            for k in range(5):
                b.fill(x0 + k, h + 1 + k // 2, 0, x0 + k, h + 1 + k // 2, d - 1, roof)
            b.fill(x0 + 4, h + 1, 1, x0 + 4, h + 2, d - 2, GLASS)
    elif kind == "vault":
        half = (d - 1) / 2
        for z in range(d):
            y = h + 1 + round(math.sqrt(max(0, 1 - ((z - half) / half) ** 2)) * d / 3)
            b.fill(0, y, z, w - 1, y, z, roof)
            for x in (0, w - 1):
                b.fill(x, h + 1, z, x, y - 1, z, GLASS)
            for x in range(0, w, 5):
                b.fill(x, y, z, x, y, z, frame)
    else:  # flat with chimneys
        b.fill(0, h + 1, 0, w - 1, h + 1, d - 1, roof)
        b.walls(0, h + 2, 0, w - 1, h + 2, d - 1, frame)
        for x in range(3, w - 4, 7):
            b.walls(x, h + 2, 2, x + 2, h + 9, 4, BRICK)
            b.walls(x, h + 7, 2, x + 2, h + 7, 4, COBBLE)
    # machine lines and a catwalk
    for x in range(3, w - 4, 6):
        for z in (2, d - 5):
            b.fill(x, 1, z, x + 2, 1, z + 2, IRON)
            b.fill(x, 2, z, x + 2, 2, z + 2, IRONBARS)
            b.set(x + 1, 2, z + 1, (61, 3 if z == 2 else 2))
            b.fill(x + 1, 3, z + 1, x + 1, h - 1, z + 1, IRONBARS)
    b.fill(1, h - 3, 1, w - 2, h - 3, 1, (44, 8))
    b.fill(1, h - 2, 2, w - 2, h - 2, 2, FENCE)
    b.fill(1, 1, 1, 1, h - 3, 1, (65, 5))
    return b


# ---------------------------------------------------------------- farms
def fields(w, d, crop, border):
    b = Build(w, 6, d)
    b.fill(0, 0, 0, w - 1, 0, d - 1, DIRT)
    for x in range(1, w - 1):
        for z in range(1, d - 1):
            if x % 5 == 2:
                b.set(x, 0, z, WATER)
            else:
                b.set(x, 0, z, FARMLAND)
                b.set(x, 1, z, crop if x < w // 2 or crop != (59, 7) else (141 if z < d // 2 else 142, 7))
    b.walls(0, 0, 0, w - 1, 0, d - 1, border)
    b.walls(0, 1, 0, w - 1, 1, d - 1, FENCE)
    b.set(w // 2, 1, d - 1, (107, 0))
    for x in (0, w - 1):
        for z in (0, d - 1):
            b.lamp(x, 1, z)
    # scarecrow
    x, z = w // 2, d // 2
    b.set(x, 0, z, DIRT)
    b.fill(x, 1, z, x, 2, z, FENCE)
    b.set(x, 3, z, HAY)
    b.set(x - 1, 3, z, FENCE)
    b.set(x + 1, 3, z, FENCE)
    b.set(x, 4, z, (86, 0))
    return b


def cane_farm(w, d, wall):
    b = Build(w, 8, d)
    b.fill(0, 0, 0, w - 1, 0, d - 1, COBBLE)
    for x in range(1, w - 1):
        for z in range(1, d - 1):
            if x % 3 == 2:
                b.set(x, 0, z, WATER)
            else:
                b.set(x, 0, z, SAND)
                b.fill(x, 1, z, x, 1 + (x + z) % 3, z, (83, 0))
    for x in (0, w - 1):
        for z in range(0, d, 4):
            b.fill(x, 1, z, x, 5, z, log(0))
    b.fill(0, 6, 0, w - 1, 6, d - 1, GLASS)
    b.walls(0, 6, 0, w - 1, 6, d - 1, wall)
    b.walls(0, 1, 0, w - 1, 1, d - 1, wall)
    b.fill(w // 2, 1, d - 1, w // 2 + 1, 1, d - 1, (0, 0))
    return b


def barn(wall, roof_id, w, d):
    b = Build(w + 2, 8 + d // 2, d + 2)
    x1, z1 = w, d
    b.fill(1, 0, 1, x1, 0, z1, DIRT)
    b.walls(1, 1, 1, x1, 5, z1, wall)
    for x in range(1, x1 + 1, 4):
        b.fill(x, 1, 1, x, 5, 1, log(0))
        b.fill(x, 1, z1, x, 5, z1, log(0))
    b.gable(0, 0, x1 + 1, z1 + 1, 6, roof_id, planks(1), wall)
    mid = d // 2 + 1
    for x in (1, x1):
        b.fill(x, 1, mid - 1, x, 3, mid + 1, (0, 0))
        b.fill(x, 4, mid - 2, x, 4, mid + 2, log(0, "z"))
    for x in range(2, x1 - 3, 4):
        for za, zb in ((2, mid - 2), (mid + 2, z1 - 1)):
            b.fill(x + 3, 1, za, x + 3, 1, zb, FENCE)
        b.set(x, 1, 2, HAY)
        b.set(x + 1, 1, 2, HAY)
        b.set(x, 2, 2, HAY)
        b.set(x, 1, z1 - 1, (118, 3))
    b.fill(2, 4, 2, x1 - 1, 4, mid - 2, planks(1))
    b.fill(3, 5, 2, x1 - 3, 5, 3, HAY)
    b.fill(2, 1, mid - 2, 2, 4, mid - 2, (65, 3))
    return b


def greenhouse(frame, w, d):
    b = Build(w, 9, d)
    b.fill(0, 0, 0, w - 1, 0, d - 1, frame)
    b.walls(0, 1, 0, w - 1, 4, d - 1, GLASS)
    for x in range(0, w, 3):
        for z in (0, d - 1):
            b.fill(x, 1, z, x, 4, z, frame)
    for k in range(3):
        b.walls(k, 5 + k, k, w - 1 - k, 5 + k, d - 1 - k, GLASS)
    b.fill(3, 7, 3, w - 4, 7, d - 4, GLASS)
    b.fill(3, 7, d // 2, w - 4, 7, d // 2, frame)
    for x in range(1, w - 1):
        if x != w // 2:
            for z in range(1, d - 1):
                if x % 4 == 1:
                    b.set(x, 0, z, WATER)
                else:
                    b.set(x, 0, z, FARMLAND)
                    b.set(x, 1, z, ((59, 7), (141, 7), (142, 7))[x % 3])
    b.fill(w // 2, 1, d - 1, w // 2, 2, d - 1, (0, 0))
    b.door(w // 2, 1, d - 1, 64, "s")
    return b


# ---------------------------------------------------------------- decor
def fountain(stone, accent, r, tiers):
    s = 2 * r + 3
    b = Build(s, tiers * 4 + 4, s)
    c = s // 2
    b.fill(0, 0, 0, s - 1, 0, s - 1, accent)
    for t in range(tiers):
        rad, y = r - t * 2, 1 + t * 4
        for x in range(s):
            for z in range(s):
                d = math.hypot(x - c, z - c)
                if d <= rad + 0.3:
                    b.set(x, y - 1 if t else 0, z, stone)
                    b.set(x, y, z, stone if d > rad - 0.8 else WATER)
        b.fill(c, y, c, c, y + 3, c, accent)
    y = tiers * 4 + 1
    b.set(c, y, c, GLOW)
    b.set(c, y + 1, c, WATER)
    for dx, dz in ((1, 1), (1, -1), (-1, 1), (-1, -1)):
        b.lamp(c + dx * (r - 1), 1, c + dz * (r - 1))
    return b


def gazebo(post, roof, floor, r):
    s = 2 * r + 3
    b = Build(s, r + 9, s)
    c = s // 2

    def octagon(x, z, rad):
        return max(abs(x - c), abs(z - c)) <= rad and abs(x - c) + abs(z - c) <= rad * 3 // 2

    for x in range(s):
        for z in range(s):
            if octagon(x, z, r + 1):
                b.set(x, 0, z, SBRICK)
            if octagon(x, z, r):
                b.set(x, 1, z, floor)
                edge = not octagon(x, z, r - 1)
                if edge and z - c != r:
                    b.set(x, 2, z, FENCE)
                if edge and (abs(x - c) + abs(z - c)) % 3 == 0:
                    b.fill(x, 2, z, x, 5, z, post)
    for k in range(r + 2):
        for x in range(s):
            for z in range(s):
                if octagon(x, z, r + 1 - k) and not octagon(x, z, r - 1 - k):
                    b.set(x, 6 + k, z, roof)
    b.set(c, 5, c, GLOW)
    b.fill(c, 6, c, c, r + 7, c, FENCE)
    return b


def statue(colour, accent, plinth, scale):
    s = scale
    b = Build(10 * s + 4, 18 * s + 5, 6 * s + 4)
    ox, oz = 2, 2

    def part(x0, y0, x1, y1, z0, z1, block):
        b.fill(ox + x0 * s, 4 + y0 * s, oz + z0 * s, ox + x1 * s - 1, 4 + y1 * s - 1, oz + z1 * s - 1, block)

    b.fill(0, 0, 0, b.w - 1, 1, b.l - 1, plinth)
    b.walls(0, 2, 0, b.w - 1, 2, b.l - 1, WALL)
    b.fill(1, 2, 1, b.w - 2, 3, b.l - 2, plinth)
    part(2, 0, 4, 6, 2, 4, accent)
    part(6, 0, 8, 6, 2, 4, accent)
    part(2, 6, 8, 12, 2, 4, colour)
    part(0, 7, 2, 12, 2, 4, colour)
    part(8, 11, 10, 16, 2, 4, colour)
    part(3, 12, 7, 16, 1, 5, hclay(4))
    part(3, 15, 7, 16, 1, 5, accent)
    for ex in (4, 5):
        b.set(ox + ex * s + (s - 1 if ex == 5 else 0), 4 + 14 * s - 1, oz + 5 * s - 1, COALB)
    b.set(ox + 9 * s, 4 + 16 * s, oz + 3 * s - 1, GLOW)
    return b


def park(path, species, size, centre):
    b = Build(size, 11, size)
    c = size // 2
    rng = random.Random(size * 31 + species)
    b.fill(0, 0, 0, size - 1, 0, size - 1, GRASS)
    b.fill(c - 1, 0, 0, c + 1, 0, size - 1, path)
    b.fill(0, 0, c - 1, size - 1, 0, c + 1, path)
    for x in range(size):
        for z in range(size):
            if abs(x - c) > 2 and abs(z - c) > 2 and rng.random() < 0.08:
                b.set(x, 1, z, rng.choice(((37, 0), (38, 0), (31, 1))))
    for x in (4, size - 5):
        for z in (4, size - 5):
            b.tree(x, 1, z, species, 6)
    for x in (c - 2, c + 2):
        for z in (c - 5, c + 5):
            b.lamp(x, 1, z)
    b.set(c - 2, 1, c - 7, stair(53, "w"))
    b.set(c - 2, 1, c - 8, stair(53, "w"))
    b.set(c + 2, 1, c + 7, stair(53, "e"))
    b.set(c + 2, 1, c + 8, stair(53, "e"))
    b.fill(c - 2, 0, c - 2, c + 2, 0, c + 2, SBRICK)
    if centre == "well":
        b.walls(c - 1, 1, c - 1, c + 1, 1, c + 1, COBBLE)
        b.set(c, 0, c, WATER)
        for dx, dz in ((1, 1), (1, -1), (-1, 1), (-1, -1)):
            b.fill(c + dx, 2, c + dz, c + dx, 3, c + dz, FENCE)
        b.fill(c - 1, 4, c - 1, c + 1, 4, c + 1, (44, 3))
    else:
        b.walls(c - 2, 1, c - 2, c + 2, 1, c + 2, (44, 5))
        b.fill(c - 1, 0, c - 1, c + 1, 0, c + 1, WATER)
        b.fill(c, 0, c, c, 4, c, QPILLAR)
        b.set(c, 5, c, GLOW)
    return b


def arch(stone, trim, stair_id, span, height, depth):
    b = Build(span + 10, height + span // 2 + 7, depth + 4)
    x0, x1 = 2, span + 7
    b.fill(0, 0, 0, b.w - 1, 0, b.l - 1, GRAVEL)
    for px in (x0, x1 - 2):
        b.fill(px, 1, 2, px + 2, height, depth + 1, stone)
        b.fill(px - 1, 1, 1, px + 3, 1, depth + 2, trim)
        b.fill(px - 1, height, 1, px + 3, height, depth + 2, trim)
        b.lamp(px + 1, 1, 0)
    top = height + span // 2 + 1
    cx = (x0 + x1) / 2
    for x in range(x0, x1 + 1):
        t = abs(x - cx) / (span / 2)
        low = height + 1 + (round(math.sqrt(max(0, 1 - t * t)) * span / 2) if t < 1 else 0)
        if t < 1:
            b.fill(x, low, 2, x, top, depth + 1, stone)
        else:
            b.fill(x, height + 1, 2, x, top, depth + 1, stone)
    b.fill(x0 - 1, top + 1, 1, x1 + 1, top + 1, depth + 2, trim)
    for x in range(x0 - 1, x1 + 2, 2):
        b.set(x, top + 2, 1, WALL)
        b.set(x, top + 2, depth + 2, WALL)
    for x in range(x0 - 1, x1 + 2):
        b.set(x, top, 1, stair(stair_id, "s", True))
        b.set(x, top, depth + 2, stair(stair_id, "n", True))
    return b


# ---------------------------------------------------------------- catalogue
def catalogue():
    O, S, Bi, J = 0, 1, 2, 3
    stair_oak, stair_cob, stair_brick, stair_sb, stair_nb = 53, 67, 108, 109, 114
    stair_sand, stair_spruce, stair_birch, stair_q, stair_dark = 128, 134, 135, 156, 164
    out = []

    def add(name, b):
        out.append((name, b))

    add("Oak cottage", house(planks(O), COBBLE, log(O), stair_spruce, planks(O), planks(S), 64, 9, 7, 1, "flowers"))
    add("Spruce lodge", house(planks(S), MOSSY, log(S), stair_dark, planks(S), planks(O), 64, 13, 9, 2, "tree"))
    add("Brick townhouse", house(BRICK, SBRICK, log(O), stair_sb, BRICK, planks(O), 64, 9, 9, 3, "fence"))
    add("Sandstone villa", house(SANDSTONE, SMOOTH_SAND, log(Bi), stair_sand, CUT_SAND, planks(Bi), 64, 15, 11, 2, "flowers"))
    add("Birch family house", house(planks(Bi), SBRICK, log(Bi), stair_brick, planks(Bi), planks(O), 64, 11, 9, 2, "fence"))
    add("Quartz modern house", house(QUARTZ, STONE, log(S), stair_q, QUARTZ, planks(5), 64, 13, 7, 2, "tree"))
    add("Timber frame inn", house(hclay(0), COBBLE, log(5), stair_dark, hclay(0), planks(S), 64, 15, 9, 3, "tree"))
    add("Stone manor", house(SBRICK, MSBRICK, log(5), stair_nb, SBRICK, planks(5), 64, 17, 13, 3, "fence"))
    add("Jungle bungalow", house(planks(J), COBBLE, log(J), stair_oak, planks(J), planks(Bi), 64, 11, 7, 1, "tree"))
    add("Red clay farmhouse", house(hclay(14), BRICK, log(O), stair_cob, hclay(14), planks(O), 64, 13, 9, 1, "flowers"))

    add("Watchtower", tower(SBRICK, COBBLE, planks(S), 4, 20, "crown"))
    add("Wizard tower", tower(COBBLE, MOSSY, planks(5), 5, 30, "cone"))
    add("Lighthouse", tower(QUARTZ, hclay(14), planks(Bi), 5, 35, "beacon"))
    add("Sandstone minaret", tower(SANDSTONE, SMOOTH_SAND, hclay(3), 3, 30, "cone"))
    add("Nether spire", tower(NBRICK, OBSIDIAN, NBRICK, 4, 40, "crown"))
    add("Brick water tower", tower(BRICK, SBRICK, planks(O), 6, 20, "cone"))
    add("Ruined keep", tower(MSBRICK, CSBRICK, planks(O), 7, 25, "crown"))
    add("Signal station", tower(STONE, IRON, planks(S), 4, 25, "beacon"))

    add("Stone arch bridge", bridge(SBRICK, WALL, STONE, 33, 5, 3, "plain"))
    add("Covered timber bridge", bridge(planks(O), FENCE, COBBLE, 37, 5, 1, "covered"))
    add("Suspension bridge", bridge(hclay(7), IRONBARS, SBRICK, 61, 7, 2, "suspension"))
    add("Gatehouse bridge", bridge(COBBLE, WALL, SBRICK, 45, 7, 1, "towers"))
    add("Garden footbridge", bridge(planks(J), FENCE, log(J), 21, 3, 3, "plain"))
    add("Nether causeway", bridge(NBRICK, (113, 0), NBRICK, 49, 5, 2, "plain"))
    add("Red suspension bridge", bridge(SBRICK, FENCE, hclay(14), 73, 7, 3, "suspension"))

    add("Brick workshop", hall(BRICK, SBRICK, STONE, hclay(7), 26, 15, 9, "gable"))
    add("Sawtooth factory", hall(hclay(0), IRON, STONE, hclay(8), 40, 19, 9, "sawtooth"))
    add("Vaulted hangar", hall(SBRICK, COALB, hclay(7), IRON, 31, 23, 8, "vault"))
    add("Foundry", hall(COBBLE, log(S), SBRICK, hclay(15), 36, 17, 10, "flat"))
    add("Steel plant", hall(hclay(9), IRON, hclay(8), STONE, 46, 21, 12, "flat"))
    add("Grain warehouse", hall(planks(S), log(O), COBBLE, planks(O), 31, 15, 8, "gable"))
    add("Assembly hall", hall(QUARTZ, hclay(11), STONE, hclay(8), 45, 25, 10, "sawtooth"))

    add("Mixed vegetable fields", fields(23, 17, (59, 7), log(O)))
    add("Wheat fields", fields(33, 25, (59, 6), COBBLE))
    add("Sugar cane house", cane_farm(17, 13, SBRICK))
    add("Cane plantation", cane_farm(26, 21, planks(S)))
    add("Oak barn", barn(planks(O), stair_spruce, 19, 13))
    add("Red stable", barn(hclay(14), stair_dark, 27, 15))
    add("Greenhouse", greenhouse(SBRICK, 15, 11))
    add("Orchid glasshouse", greenhouse(QUARTZ, 23, 17))

    add("Plaza fountain", fountain(SBRICK, QUARTZ, 7, 2))
    add("Grand fountain", fountain(QUARTZ, QPILLAR, 10, 3))
    add("Garden gazebo", gazebo(log(Bi), planks(S), planks(Bi), 5))
    add("Sandstone pavilion", gazebo(SANDSTONE, hclay(1), CUT_SAND, 7))
    add("Hero statue", statue(wool(11), wool(7), SBRICK, 1))
    add("Giant guardian statue", statue(STONE, SBRICK, MSBRICK, 2))
    add("Well park", park(GRAVEL, O, 25, "well"))
    add("Birch park with obelisk", park(SBRICK, Bi, 31, "obelisk"))
    add("Triumphal arch", arch(SBRICK, STONE, stair_sb, 9, 9, 5))
    add("Desert gate", arch(SANDSTONE, SMOOTH_SAND, stair_sand, 7, 7, 3))
    return out


def shape_key(w, h, l, blocks, meta):
    return hashlib.sha256(b"%d,%d,%d:" % (w, h, l) + blocks + meta).hexdigest()


def main():
    with zipfile.ZipFile(ZIP) as z:
        old = {n: z.read(n) for n in z.namelist()}

    keep, seen, dropped = {}, set(), []
    for name, data in old.items():
        if not name.endswith(".schematic"):
            keep[name] = data
            continue
        if name[len(PREFIX):].startswith("ANS") and 210 < int(name[len(PREFIX) + 3:][:3]) <= 260:
            continue  # regenerated below
        try:
            key = shape_key(*schemlib.check(data))
        except ValueError as e:
            if str(e) != "trivial":
                raise
            dropped.append(name[len(PREFIX):])
            continue
        assert key not in seen, name
        seen.add(key)
        keep[name] = data

    builds = catalogue()
    assert len(builds) == 50, len(builds)
    rows = []
    for number, (title, b) in enumerate(builds, 211):
        data = schemlib.write(b.w, b.h, b.l, b.b, b.m)
        key = shape_key(*schemlib.check(data))
        assert key not in seen, title
        seen.add(key)
        name = "ANS%03d GENERATED - %s.schematic" % (number, title)
        keep[PREFIX + name] = data
        rows.append("%s,tools/gen_schematics.py (GENERATED),%d,%d,%d,%s"
                    % (name, b.w, b.h, b.l, hashlib.sha256(data).hexdigest()))

    csv_name = next(n for n in keep if n.endswith("sources.csv"))
    lines = keep[csv_name].decode("utf-8-sig").splitlines()
    gone = set(dropped)
    lines = [x for x in lines if x.split(",")[0] not in gone and "tools/gen_schematics.py (GENERATED)" not in x]
    keep[csv_name] = ("\ufeff" + "\r\n".join(lines + rows) + "\r\n").encode()

    with zipfile.ZipFile(ZIP, "w", zipfile.ZIP_DEFLATED) as z:
        for name in sorted(keep):
            info = zipfile.ZipInfo(name, (2020, 1, 1, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            z.writestr(info, keep[name])
    total = sum(n.endswith(".schematic") for n in keep)
    print("dropped now: %d, total schematics: %d" % (len(dropped), total))


if __name__ == "__main__":
    main()
