"""Parts kit and walkability check for the ANS261-ANS360 schematics (gen_schematics2.py).

Conventions: y=0 is the ground layer, the front of a building faces south (+z).
Metadata is 1.7.10.
"""
import math, random

from gen_schematics import Build, stair, log, leaves, planks, wool, hclay

AIR = (0, 0)
STONE, GRASS, DIRT, COBBLE, WATER, SAND, GRAVEL = (1, 0), (2, 0), (3, 0), (4, 0), (9, 0), (12, 0), (13, 0)
GLASS, SANDSTONE, BRICK, BOOKS, MOSSY, OBSIDIAN = (20, 0), (24, 0), (45, 0), (47, 0), (48, 0), (49, 0)
SBRICK, MSBRICK, CSBRICK, QSBRICK = (98, 0), (98, 1), (98, 2), (98, 3)
FENCE, IRONBARS, PANE, GLOW, NBRICK, NFENCE = (85, 0), (101, 0), (102, 0), (89, 0), (112, 0), (113, 0)
QUARTZ, QCHIS, QPILLAR, IRON, GOLD, COALB, HAY = (155, 0), (155, 1), (155, 2), (42, 0), (41, 0), (173, 0), (170, 0)
WALL, MWALL, CRAFT, CAULDRON, SNOW, ICE, PICE = (139, 0), (139, 1), (58, 0), (118, 3), (80, 0), (79, 0), (174, 0)
ANDES = STONE  # 1.7.10 has no andesite
PUMPKIN, JACK, MELON, CACTUS, ENDSTONE, CLAY, WEB = (86, 0), (91, 2), (103, 0), (81, 0), (121, 0), (172, 0), (30, 0)
NETHERRACK, SOUL, GLOWSTONE = (87, 0), (88, 0), GLOW

# stair block ids
S_OAK, S_COB, S_BRICK, S_SB, S_NB, S_SAND, S_SPRUCE, S_BIRCH, S_JUNGLE = 53, 67, 108, 109, 114, 128, 134, 135, 136
S_QUARTZ, S_ACACIA, S_DARK = 156, 163, 164


def slab(s, top=False):
    """Stone-type slab: 0 stone, 1 sandstone, 3 cobble, 4 brick, 5 stone brick, 6 nether, 7 quartz."""
    return (44, s | (8 if top else 0))


def wslab(s, top=False):
    return (126, s | (8 if top else 0))


def glass(c):
    return (95, c)


def pane(c):
    return (160, c)


def carpet(c):
    return (171, c)


DIRS = {"n": (0, -1), "s": (0, 1), "w": (-1, 0), "e": (1, 0)}
OPP = {"n": "s", "s": "n", "w": "e", "e": "w"}
FACE = {"n": 2, "s": 3, "w": 4, "e": 5}          # ladder/chest/furnace facing
TORCH_ON = {"w": 1, "e": 2, "n": 3, "s": 4}      # keyed by the side the supporting block is on
BED = {"s": 0, "w": 1, "n": 2, "e": 3}
DOOR = {"w": 0, "n": 1, "e": 2, "s": 3}


class B(Build):
    def __init__(self, w, h, l, ground=GRASS):
        super().__init__(w, h, l)
        self.goals = []  # (x0, z0, x1, z1, y): rooms that must be walkable from the map edge
        self.flows = False  # intentional waterfalls or water channels
        self.entry = (1, 2)  # heights at the map edge where a player can walk in
        self.rng = random.Random(w * 10007 + h * 101 + l)
        if ground:
            self.fill(0, 0, 0, w - 1, 0, l - 1, ground)

    # ------------------------------------------------------------ basics
    def get(self, x, y, z):
        if 0 <= x < self.w and 0 <= y < self.h and 0 <= z < self.l:
            i = (y * self.l + z) * self.w + x
            return (self.b[i], self.m[i])
        return AIR

    def put(self, x, y, z, block):
        """Furniture: only into air, only on something."""
        if self.get(x, y, z) == AIR and self.get(x, y - 1, z) != AIR:
            self.set(x, y, z, block)

    def clear(self, x0, y0, z0, x1, y1, z1):
        self.fill(x0, y0, z0, x1, y1, z1, AIR)

    def goal(self, x0, z0, x1, z1, y):
        self.goals.append((x0, z0, x1, z1, y))

    def line(self, x0, y0, z0, x1, y1, z1, block):
        n = max(abs(x1 - x0), abs(y1 - y0), abs(z1 - z0), 1)
        for i in range(n + 1):
            self.set(round(x0 + (x1 - x0) * i / n), round(y0 + (y1 - y0) * i / n), round(z0 + (z1 - z0) * i / n), block)

    def disc(self, cx, y, cz, r, block, ring=False, inner=None):
        for x in range(int(cx - r - 1), int(cx + r + 2)):
            for z in range(int(cz - r - 1), int(cz + r + 2)):
                d = math.hypot(x - cx, z - cz)
                if d <= r + 0.35 and (not ring or d > r - 0.75):
                    self.set(x, y, z, block)

    def cyl(self, cx, y0, cz, r, y1, block):
        for y in range(y0, y1 + 1):
            self.disc(cx, y, cz, r, block, ring=True)

    # ------------------------------------------------------------ shells
    def shell(self, x0, z0, x1, z1, y, h, wall, floor=None, post=None, base=None, goal=True, light=True):
        """Floor at y, walls y+1..y+h."""
        if floor:
            self.fill(x0, y, z0, x1, y, z1, floor)
        self.clear(x0, y + 1, z0, x1, y + h, z1)
        self.walls(x0, y + 1, z0, x1, y + h, z1, wall)
        if base:
            self.walls(x0, y + 1, z0, x1, y + 1, z1, base)
        if post:
            for x in (x0, x1):
                for z in (z0, z1):
                    self.fill(x, y + 1, z, x, y + h, z, post)
        if goal:
            self.goal(x0 + 1, z0 + 1, x1 - 1, z1 - 1, y + 1)
        if light:
            ty = y + min(3, h)
            for x in range(x0 + 2, x1 - 1, 5):
                self.torch(x, ty, z0 + 1, "n")
                self.torch(x, ty, z1 - 1, "s")
            if z1 - z0 > 6:
                self.torch(x0 + 1, ty, (z0 + z1) // 2, "w")
                self.torch(x1 - 1, ty, (z0 + z1) // 2, "e")

    def torch(self, x, y, z, side):
        """Wall torch, skipped unless the block on that side is a full one."""
        dx, dz = DIRS[side]
        i = self.get(x + dx, y, z + dz)[0]
        if self.get(x, y, z) == AIR and i not in PASS and i not in NOSTAND and i not in (20, 95, 30, 18, 161):
            self.set(x, y, z, (50, TORCH_ON[side]))

    def windows(self, x0, z0, x1, z1, y, sides="nsew", step=3, glaze=PANE, tall=2, sill=None, lintel=None, start=2):
        """Window bays in the walls of a shell; y is the bottom glass row. sill: stair id, lintel: block."""
        for s in sides:
            horiz = s in "ns"
            a0, a1 = (x0, x1) if horiz else (z0, z1)
            fix = {"n": z0, "s": z1, "w": x0, "e": x1}[s]
            dx, dz = DIRS[s]
            for a in range(a0 + start, a1 - 1, step):
                x, z = (a, fix) if horiz else (fix, a)
                for k in range(tall):
                    self.set(x, y + k, z, glaze)
                    if self.get(x - dx, y + k, z - dz)[0] == 50:
                        self.set(x - dx, y + k, z - dz, AIR)
                if sill and self.get(x + dx, y - 1, z + dz) == AIR:
                    self.set(x + dx, y - 1, z + dz, stair(sill, OPP[s], True))
                if lintel and self.get(x + dx, y + tall, z + dz) == AIR:
                    self.set(x + dx, y + tall, z + dz, lintel)

    def door(self, x, y, z, side, block_id=64, frame=None, canopy=None, step=None):
        dx, dz = DIRS[side]
        self.set(x, y, z, (block_id, DOOR[side]))
        self.set(x, y + 1, z, (block_id, 8))
        ox, oz = x + dx, z + dz
        self.clear(ox, y, oz, ox, y + 1, oz)
        self.clear(x - dx, y, z - dz, x - dx, y + 1, z - dz)
        for k in (1, 2):
            if self.get(x - dx, y - 1, z - dz) != AIR:
                break
        if frame:
            self.set(x, y + 2, z, frame)
        if canopy:
            for k in (-1, 0, 1):
                self.set(ox + abs(dz) * k, y + 2, oz + abs(dx) * k, canopy)
        if step and self.get(ox, y - 1, oz) == AIR:
            self.set(ox, y - 1, oz, stair(step, OPP[side]))

    def flight(self, x, y, z, d, rise, stair_id, width=1, under=None):
        """Stairs from floor level y up to floor level y+rise, first step at (x, y+1, z), going d.
        width grows towards south/east. Clears headroom, so floors above must be laid first."""
        dx, dz = DIRS[d]
        for i in range(rise):
            for w in range(width):
                sx, sz = x + dx * i + abs(dz) * w, z + dz * i + abs(dx) * w
                self.clear(sx, y + i + 2, sz, sx, min(y + i + 4, y + rise + 3), sz)
                self.set(sx, y + i + 1, sz, stair(stair_id, d))
                if under:
                    self.fill(sx, y + 1, sz, sx, y + i, sz, under)

    # ------------------------------------------------------------ roofs
    def gable(self, x0, z0, x1, z1, y, stair_id, ridge, end=None, axis="x", over=1):
        """Pitched roof over the wall box x0..x1/z0..z1; y is the first roof row."""
        a0, a1, b0, b1 = (x0, x1, z0, z1) if axis == "x" else (z0, z1, x0, x1)

        def at(a, yy, b, block):
            self.set(*((a, yy, b) if axis == "x" else (b, yy, a)), block)

        up, down = ("s", "n") if axis == "x" else ("e", "w")
        lo, hi, k = b0 - over, b1 + over, 0
        while lo < hi:
            for a in range(a0 - over, a1 + over + 1):
                at(a, y + k, lo, stair(stair_id, up))
                at(a, y + k, hi, stair(stair_id, down))
            if end:
                for a in (a0, a1):
                    for b in range(max(lo + 1, b0), min(hi - 1, b1) + 1):
                        at(a, y + k, b, end)
            lo, hi, k = lo + 1, hi - 1, k + 1
        if lo == hi:
            for a in range(a0 - over, a1 + over + 1):
                at(a, y + k, lo, ridge)
            if end:
                for a in (a0, a1):
                    at(a, y + k - 1, lo, end)
        return y + k

    def hip(self, x0, z0, x1, z1, y, stair_id, cap, over=1, steps=99):
        x0, z0, x1, z1 = x0 - over, z0 - over, x1 + over, z1 + over
        k = 0
        while k < steps and x1 - x0 >= 2 and z1 - z0 >= 2:
            for x in range(x0, x1 + 1):
                self.set(x, y + k, z0, stair(stair_id, "s"))
                self.set(x, y + k, z1, stair(stair_id, "n"))
            for z in range(z0 + 1, z1):
                self.set(x0, y + k, z, stair(stair_id, "e"))
                self.set(x1, y + k, z, stair(stair_id, "w"))
            x0, z0, x1, z1, k = x0 + 1, z0 + 1, x1 - 1, z1 - 1, k + 1
        self.fill(x0, y + k, z0, x1, y + k, z1, cap)
        return y + k

    def flat(self, x0, z0, x1, z1, y, block, edge=None, parapet=None, merlon=False):
        self.fill(x0, y, z0, x1, y, z1, block)
        if edge:
            self.walls(x0 - 1, y, z0 - 1, x1 + 1, y, z1 + 1, edge)
        if parapet:
            self.walls(x0, y + 1, z0, x1, y + 1, z1, parapet)
            if merlon:
                for x in range(x0, x1 + 1, 2):
                    self.set(x, y + 2, z0, parapet)
                    self.set(x, y + 2, z1, parapet)
                for z in range(z0, z1 + 1, 2):
                    self.set(x0, y + 2, z, parapet)
                    self.set(x1, y + 2, z, parapet)

    def cone(self, cx, y, cz, r, block, slope=2, tip=FENCE):
        rad = r
        while rad >= 1:
            for k in range(slope):
                self.disc(cx, y, cz, rad, block, ring=True)
                y += 1
            rad -= 1
        self.set(cx, y, cz, block)
        self.fill(cx, y + 1, cz, cx, y + 2, cz, tip)
        return y + 2

    def dome(self, cx, y, cz, r, block, hollow=True):
        for dy in range(int(r) + 1):
            for x in range(int(cx - r - 1), int(cx + r + 2)):
                for z in range(int(cz - r - 1), int(cz + r + 2)):
                    d = math.sqrt((x - cx) ** 2 + (z - cz) ** 2 + dy * dy)
                    if d <= r + 0.4 and (not hollow or d > r - 0.8):
                        self.set(x, y + dy, z, block)

    def vault(self, x0, z0, x1, z1, y, rise, block, end=None, rib=None, every=5):
        """Barrel roof with its axis along x."""
        mid, half = (z0 + z1) / 2, (z1 - z0) / 2 or 1
        prev = y
        hs = [y + round(math.sqrt(max(0, 1 - ((z - mid) / (half + 0.5)) ** 2)) * rise) for z in range(z0, z1 + 1)]
        for i, z in enumerate(range(z0, z1 + 1)):
            h = hs[i]
            low = min(h, min(hs[max(0, i - 1):i + 2]) + 1)
            for x in range(x0, x1 + 1):
                b = rib if rib and (x - x0) % every == 0 else block
                self.fill(x, low, z, x, h, z, b)
            if end:
                for x in (x0, x1):
                    self.fill(x, y, z, x, low - 1, z, end)

    # ------------------------------------------------------------ furniture
    def table(self, x, y, z, top=(72, 0)):
        self.put(x, y, z, FENCE)
        self.put(x, y + 1, z, top)

    def chair(self, x, y, z, back, sid=S_OAK):
        """back: side the backrest is on."""
        self.put(x, y, z, stair(sid, back))

    def bed(self, x, y, z, head):
        dx, dz = DIRS[head]
        if all(self.get(a, y, c) == AIR and self.get(a, y - 1, c) != AIR for a, c in ((x, z), (x + dx, z + dz))):
            self.set(x, y, z, (26, BED[head]))
            self.set(x + dx, y, z + dz, (26, BED[head] | 8))

    def chest(self, x, y, z, facing="s"):
        self.put(x, y, z, (54, FACE[facing]))

    def furnace(self, x, y, z, facing="s"):
        self.put(x, y, z, (61, FACE[facing]))

    def shelf(self, x0, y, z0, x1, z1, h=2, block=BOOKS):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                for k in range(h):
                    self.put(x, y + k, z, block)

    def rug(self, x0, z0, x1, z1, y, c, border=None):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                edge = x in (x0, x1) or z in (z0, z1)
                self.put(x, y, z, carpet(border if border is not None and edge else c))

    def hang(self, x, ceil, z, drop=1, chain=FENCE):
        """Lantern hanging from the ceiling block at height ceil."""
        self.fill(x, ceil - drop, z, x, ceil - 1, z, chain)
        self.set(x, ceil - drop - 1, z, GLOW)

    # Room sets. (x0..x1, z0..z1) is the interior, y the walking level.
    def bedroom(self, x0, z0, x1, z1, y, c=14):
        self.bed(x0, y, z0 + 1, "n")
        self.chest(x0 + 1, y, z0, "s")
        if x1 - x0 > 3:
            self.bed(x1, y, z0 + 1, "n")
            self.table(x1 - 1, y, z0)
        self.rug(x0 + 1, z0 + 2, x1 - 1, z1 - 2, y, c, 0)

    def kitchen(self, x0, z0, x1, z1, y):
        self.furnace(x0, y, z0)
        self.furnace(x0 + 1, y, z0)
        self.put(x0 + 2, y, z0, CRAFT)
        self.put(x0 + 3, y, z0, CAULDRON)
        self.chest(x0 + 4, y, z0)
        mx, mz = (x0 + x1) // 2, (z0 + z1) // 2 + 1
        self.table(mx, y, mz)
        self.chair(mx - 1, y, mz, "w")
        self.chair(mx + 1, y, mz, "e")

    def dining(self, x0, z0, x1, z1, y, sid=S_SPRUCE):
        mz = (z0 + z1) // 2
        for x in range(x0 + 2, x1 - 1, 2):
            self.table(x, y, mz)
            self.chair(x, y, mz - 1, "n", sid)
            self.chair(x, y, mz + 1, "s", sid)

    def study(self, x0, z0, x1, z1, y):
        self.shelf(x0, y, z0, x1, z0, 3)
        self.table(x0 + 1, y, z0 + 3)
        self.chair(x0 + 1, y, z0 + 4, "s")
        self.put(x1, y, z1, (84, 0))
        self.rug(x0 + 2, z0 + 2, x1 - 2, z1 - 2, y, 12, 14)

    def storage(self, x0, z0, x1, z1, y):
        for x in range(x0, x1 + 1):
            if x % 3 != 2:
                self.chest(x, y, z0, "s")
                self.put(x, y + 1, z0, planks(1))
                self.chest(x, y + 2, z0, "s")
        self.put(x1, y, z1, HAY)
        self.put(x1 - 1, y, z1, HAY)
        self.put(x1, y + 1, z1, HAY)
        self.put(x0, y, z1, CRAFT)

    def lounge(self, x0, z0, x1, z1, y, c=11):
        for x in range(x0 + 1, min(x0 + 4, x1)):
            self.chair(x, y, z0, "n", S_QUARTZ)
        self.table(x0 + 2, y, z0 + 2)
        self.rug(x0 + 1, z0 + 1, x0 + 3, z0 + 3, y, c)
        self.put(x1, y, z0, BOOKS)
        self.put(x1, y + 1, z0, (140, 0))

    # ------------------------------------------------------------ landscape
    def path(self, x0, z0, x1, z1, block=GRAVEL, y=0):
        self.fill(x0, y, z0, x1, y, z1, block)

    def pond(self, x0, z0, x1, z1, rim=None):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                if (x in (x0, x1)) and (z in (z0, z1)):
                    continue
                self.set(x, 0, z, rim if rim and (x in (x0, x1) or z in (z0, z1)) else WATER)
        for x in range(x0 + 2, x1 - 1, 3):
            self.put(x, 1, z0 + 2 + x % 2, (111, 0))

    def plants(self, x0, z0, x1, z1, density=0.12, y=1):
        kinds = ((31, 1), (31, 1), (31, 1), (37, 0), (38, 0), (38, 3), (38, 8))
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                if self.get(x, y - 1, z) == GRASS and self.rng.random() < density:
                    self.put(x, y, z, self.rng.choice(kinds))

    def flowerbed(self, x0, z0, x1, z1, edge=None):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                if self.get(x, 0, z) == GRASS:
                    self.put(x, 1, z, ((37, 0), (38, 0), (38, 4), (38, 7))[(x + 2 * z) % 4])

    def bush(self, x, z, species=0, h=1, y=1):
        for k in range(h):
            self.put(x, y + k, z, leaves(species))

    def hedge(self, x0, z0, x1, z1, species=0, h=1):
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                self.bush(x, z, species, h)

    def oak(self, x, z, h=5, species=0, y=1):
        for dy in range(h - 2, h + 2):
            r = 2 if dy < h else 1
            for dx in range(-r, r + 1):
                for dz in range(-r, r + 1):
                    if abs(dx) + abs(dz) < 2 * r and self.get(x + dx, y + dy, z + dz) == AIR:
                        self.set(x + dx, y + dy, z + dz, leaves(species))
        self.fill(x, y, z, x, y + h - 1, z, log(species))

    def spruce(self, x, z, h=8, y=1):
        for dy in range(2, h + 1):
            r = 1 if dy > h - 3 else (2 if dy % 2 else 1)
            if dy % 2 == 0 and dy < h - 3:
                r = 3
            for dx in range(-r, r + 1):
                for dz in range(-r, r + 1):
                    if abs(dx) + abs(dz) <= r and self.get(x + dx, y + dy, z + dz) == AIR:
                        self.set(x + dx, y + dy, z + dz, leaves(1))
        self.fill(x, y, z, x, y + h - 1, z, log(1))
        self.set(x, y + h + 1, z, leaves(1))

    def lamp(self, x, y, z, h=3, post=FENCE):
        self.fill(x, y, z, x, y + h - 1, z, post)
        self.set(x, y + h, z, GLOW)


# ---------------------------------------------------------------- walkability
PASS = {0, 6, 27, 31, 32, 37, 38, 39, 40, 50, 59, 63, 64, 65, 66, 68, 69, 70, 72, 75, 76, 77, 83, 104, 105,
        106, 107, 111, 115, 141, 142, 143, 147, 148, 157, 171, 175}
NOSTAND = {9, 11, 85, 113, 139, 101, 102, 160}  # liquids and thin/tall blocks
DOORS = {64, 71}


def walkable(b):
    """Cells a player can reach starting from the map edge on foot (stairs, ladders, doors)."""
    w, h, l = b.w, b.h, b.l

    def bid(x, y, z):
        if not (0 <= x < w and 0 <= z < l) or y < 0:
            return 1
        return b.b[(y * l + z) * w + x] if y < h else 0

    def free(x, y, z):
        return bid(x, y, z) in PASS

    def stand(x, y, z):
        if not (free(x, y, z) and free(x, y + 1, z)):
            return False
        under = bid(x, y - 1, z)
        return (bid(x, y, z) == 65 or under == 65 or (under not in PASS and under not in NOSTAND)
                or under in DOORS)

    seen = set()
    todo = [(x, y, z) for x in range(w) for z in range(l) for y in b.entry
            if (x in (0, w - 1) or z in (0, l - 1)) and stand(x, y, z)]
    seen.update(todo)
    while todo:
        x, y, z = todo.pop()
        nxt = []
        if bid(x, y, z) == 65:
            nxt.append((x, y + 1, z))
        if bid(x, y - 1, z) == 65:
            nxt.append((x, y - 1, z))
        for dx, dz in DIRS.values():
            a, c = x + dx, z + dz
            if not (0 <= a < w and 0 <= c < l):
                continue
            if free(x, y + 2, z):
                nxt.append((a, y + 1, c))
            if free(a, y + 1, c):
                nxt += [(a, y, c), (a, y - 1, c), (a, y - 2, c), (a, y - 3, c)]
        for p in nxt:
            if p not in seen and stand(*p):
                seen.add(p)
                todo.append(p)
    return seen, stand


def problems(b):
    """Structural faults a player would notice. Drops orphaned torches."""
    out = []
    seen, stand = walkable(b)
    for x0, z0, x1, z1, y in b.goals:
        cells = [(x, y, z) for x in range(x0, x1 + 1) for z in range(z0, z1 + 1) if stand(x, y, z)]
        got = sum(c in seen for c in cells)
        if not cells or got < 0.6 * len(cells):
            out.append("room %d,%d..%d,%d y=%d reachable %d/%d" % (x0, z0, x1, z1, y, got, len(cells)))
    solid = lambda t: t[0] not in PASS and t[0] not in (9, 11)
    for y in range(b.h):
        for z in range(b.l):
            for x in range(b.w):
                i, m = b.get(x, y, z)
                if not i:
                    continue
                under = b.get(x, y - 1, z)
                bad = None
                if i in (12, 13, 145) and y and not solid(under):
                    bad = "falling"
                elif i in DOORS and not m & 8 and (b.get(x, y + 1, z)[0] != i or not solid(under)):
                    bad = "door"
                elif i == 26:
                    dx, dz = {0: (0, 1), 1: (-1, 0), 2: (0, -1), 3: (1, 0)}[m & 3]
                    s = -1 if m & 8 else 1
                    if b.get(x + s * dx, y, z + s * dz) != (26, m ^ 8):
                        bad = "bed"
                elif i in (50, 65):
                    at = ({1: (-1, 0, 0), 2: (1, 0, 0), 3: (0, 0, -1), 4: (0, 0, 1), 5: (0, -1, 0)} if i == 50
                          else {2: (0, 0, 1), 3: (0, 0, -1), 4: (1, 0, 0), 5: (-1, 0, 0)})[m]
                    s = b.get(x + at[0], y + at[1], z + at[2])
                    if not solid(s) or s[0] in (20, 95, 102, 160, 101):
                        if i == 50:
                            b.set(x, y, z, AIR)  # a later step removed its wall: drop it
                        else:
                            bad = "ladder"
                elif i in (59, 141, 142) and under[0] != 60:
                    bad = "crop"
                elif i in (37, 38, 31, 175) and not (m & 8 and i == 175) and under[0] not in (2, 3):
                    bad = "flower"
                elif i == 115 and under[0] != 88:
                    bad = "wart"
                elif i == 81 and under[0] not in (12, 81):
                    bad = "cactus"
                elif i == 83 and under[0] not in (83, 2, 3, 12):
                    bad = "cane"
                elif i == 111 and under[0] != 9:
                    bad = "lily"
                elif i in (171, 72) and not under[0]:
                    bad = "floating carpet/plate"
                if i in (9, 11) and y and not b.flows and any(
                        not (0 <= x + dx < b.w and 0 <= z + dz < b.l) or not b.get(x + dx, y, z + dz)[0]
                        for dx, dz in DIRS.values()):
                    bad = "spilling liquid"
                if bad:
                    out.append("%s at %d,%d,%d" % (bad, x, y, z))
    return out
