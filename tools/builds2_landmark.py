"""Landmarks, bridges, ships and fantasy: ANS341-ANS360."""
from genlib2 import *


def sea(w, h, l, depth=2):
    """Water scene: bed at y=0, water up to y=depth."""
    b = B(w, h, l, SAND)
    b.fill(0, 1, 0, w - 1, depth, l - 1, WATER)
    b.walls(0, 1, 0, w - 1, depth, l - 1, SANDSTONE)  # rim, or the sea floods the site
    return b


def jetty(b, x0, x1, z, y):
    b.fill(x0, y, z - 1, x1, y, z + 1, planks(1))
    for x in range(x0, x1 + 1, 4):
        b.fill(x, 1, z - 1, x, y - 1, z - 1, log(1)), b.fill(x, 1, z + 1, x, y - 1, z + 1, log(1))


def hull(b, x0, x1, zc, half, y0, y1, plank, keel):
    """Ship hull with a pointed bow at x1 and square-ish stern at x0; returns half width per x."""
    widths = {}
    n = x1 - x0
    for x in range(x0, x1 + 1):
        t = (x - x0) / n
        f = min(1.0, 0.7 + t * 1.6) if t < 0.6 else max(0.0, 1 - ((t - 0.6) / 0.4) ** 2)
        wd = round(half * f)
        widths[x] = wd
        for y in range(y0, y1 + 1):
            k = max(0, wd - max(0, y0 + 2 - y) * 2)
            b.fill(x, y, zc - k, x, y, zc + k, plank if y > y0 else keel)
    return widths


def mast(b, x, zc, y0, h, w, c=0):
    b.fill(x, y0, zc, x, y0 + h, zc, log(1))
    for yard, sw, sh in ((h - 1, w, 7), (h - 9, w - 2, 5)):
        if yard - sh < 2:
            continue
        top = y0 + yard
        b.fill(x + 1, top, zc - sw, x + 1, top, zc + sw, log(1, "z"))
        for dy in range(1, sh):
            bulge = 1 if 1 < dy < sh - 1 else 0
            b.fill(x + 1 + bulge, top - dy, zc - sw + 1, x + 1 + bulge, top - dy, zc + sw - 1, wool(c))


def galleon():
    b = sea(49, 40, 21)
    zc = 10
    wd = hull(b, 3, 45, zc, 7, 1, 7, planks(1), planks(5))
    for x in range(4, 44):
        k = wd[x]
        if k < 2:
            continue
        b.clear(x, 4, zc - k + 1, x, 6, zc + k - 1) if 5 < x < 40 else None
        if 5 < x < 40:
            b.fill(x, 3, zc - k + 1, x, 3, zc + k - 1, planks(0))
        b.set(x, 8, zc - k, FENCE), b.set(x, 8, zc + k, FENCE)
        if x % 4 == 0 and 8 < x < 38:
            b.set(x, 5, zc - k, IRONBARS), b.set(x, 5, zc + k, IRONBARS)
    # aft castle
    b.shell(3, 4, 13, 16, 7, 4, planks(5), planks(0), goal=True)
    b.windows(3, 4, 13, 16, 9, "wns", 2, glaze=glass(4), tall=2)
    b.door(13, 8, 10, "e")
    b.flat(3, 4, 13, 16, 12, planks(1), parapet=FENCE)
    b.bed(4, 8, 6, "w"), b.table(8, 8, 10), b.chair(8, 8, 9, "n"), b.chest(4, 8, 15, "e"), b.shelf(6, 8, 15, 9, 15, 2)
    b.put(5, 13, 10, planks(5)), b.put(5, 14, 10, (72, 0))
    mast(b, 19, zc, 8, 24, 7), mast(b, 31, zc, 8, 27, 8)
    mast(b, 9, zc, 13, 14, 5)
    b.fill(44, 8, zc, 48, 8, zc, log(1, "x"))
    b.fill(32, 32, zc, 32, 36, zc, FENCE), b.fill(27, 35, zc, 31, 36, zc, wool(15))
    b.set(29, 36, zc, wool(0))
    # hold hatch and ladder
    b.fill(23, 4, zc, 23, 7, zc, (65, FACE["e"])), b.fill(22, 4, zc, 22, 7, zc, log(1))
    b.goal(16, 9, 30, 11, 4)
    for x in (26, 27, 28):
        b.put(x, 4, zc - 3, planks(2)), b.chest(x, 4, zc + 3, "n")
    b.set(16, 6, zc, GLOW), b.set(34, 6, zc, GLOW)
    jetty(b, 14, 30, 19, 8)
    b.clear(20, 8, zc + 7, 22, 8, zc + 7)
    b.fill(20, 7, 17, 22, 7, 18, planks(1))
    # steps from the water's edge up to the jetty
    for i in range(6):
        b.fill(36 - i, 1, 18, 36 - i, 2 + i, 20, planks(1))
        b.fill(36 - i, 3 + i, 18, 36 - i, 3 + i, 20, stair(S_SPRUCE, "w"))
    b.fill(30, 8, 18, 30, 8, 20, planks(1))
    b.entry = (3,)
    b.fill(37, 2, 18, 48, 2, 20, planks(1))
    return b


def airship():
    b = B(41, 34, 19)
    zc, cy = 9, 24
    for x in range(3, 38):
        r = math.sqrt(max(0, 1 - ((x - 20) / 17.5) ** 2)) * 7.5
        for y in range(cy - 8, cy + 9):
            for z in range(b.l):
                d = math.hypot(y - cy, z - zc)
                if r - 1.2 < d <= r:
                    b.set(x, y, z, wool(14 if x % 8 < 4 else 0))
    for k in range(5):
        b.fill(3, cy + 3 + k, zc, 8 - k, cy + 3 + k, zc, wool(14))
        b.fill(3, cy, zc - 4 - k, 8 - k, cy, zc - 4 - k, wool(14))
        b.fill(3, cy, zc + 4 + k, 8 - k, cy, zc + 4 + k, wool(14))
    wd = hull(b, 11, 31, zc, 4, 9, 12, planks(1), planks(5))
    for x in range(12, 29):
        k = wd[x]
        if k > 1:
            b.set(x, 13, zc - k, FENCE), b.set(x, 13, zc + k, FENCE)
    for x in (14, 26):
        for z in (zc - 3, zc + 3):
            b.fill(x, 13, z, x, cy - 4, z, FENCE)
    b.goal(14, 7, 24, 11, 13)
    b.chest(15, 13, zc - 2), b.furnace(17, 13, zc - 2), b.put(19, 13, zc - 2, CRAFT)
    b.table(23, 13, zc), b.chair(22, 13, zc, "w")
    b.set(20, 12, zc, GLOW)
    # mooring tower
    b.shell(19, 14, 23, 18, 0, 12, COBBLE, COBBLE, post=log(0), goal=False, light=False)
    b.door(21, 1, 18, "s")
    b.fill(21, 1, 15, 21, 12, 15, (65, FACE["s"]))
    b.walls(19, 13, 14, 23, 13, 18, FENCE)
    b.fill(19, 12, 14, 23, 12, 18, planks(1)), b.set(21, 12, 15, (65, FACE["s"]))
    b.fill(21, 12, 13, 21, 12, 14, planks(1)), b.clear(21, 13, 14, 21, 13, 14), b.clear(21, 13, 13, 21, 14, 13)
    b.path(1, 3, 8, 15, SBRICK)
    for x, z in ((3, 3), (6, 14), (37, 4), (36, 15)):
        b.oak(x, z, 4, 0)
    b.plants(0, 0, 40, 18)
    return b


def viking_longship():
    b = sea(39, 24, 17)
    zc = 8
    wd = hull(b, 4, 34, zc, 5, 1, 4, planks(1), planks(5))
    for x in range(6, 33):
        k = wd[x]
        if k < 2:
            continue
        b.clear(x, 4, zc - k + 1, x, 4, zc + k - 1)
        for z in (zc - k, zc + k):
            b.set(x, 5, z, wool(14 if x % 2 else 4))
        if x % 4 == 1:
            b.fill(x, 4, zc - k + 1, x, 4, zc - 1, slab(0) if False else wslab(1))
            b.fill(x, 4, zc + 1, x, 4, zc + k - 1, wslab(1))
            b.line(x, 4, zc - k, x, 2, zc - k - 3, FENCE), b.line(x, 4, zc + k, x, 2, zc + k + 3, FENCE)
    for x, d in ((4, -1), (34, 1)):
        for i in range(7):
            b.set(x + d * (i // 3), 4 + i, zc, log(1))
        b.set(x + d * 2, 11, zc, log(1)), b.set(x + d * 3, 11, zc, planks(5))
    b.fill(19, 4, zc, 19, 19, zc, log(1))
    b.fill(20, 18, zc - 6, 20, 18, zc + 6, log(1, "z"))
    for y in range(10, 18):
        for z in range(zc - 5, zc + 6):
            b.set(21 if 11 < y < 16 else 20, y, z, wool(14 if (z - zc + 5) % 4 < 2 else 0))
    b.chest(8, 4, zc), b.put(9, 4, zc, planks(2)), b.set(31, 4, zc, GLOW)
    jetty(b, 0, 14, 15, 4)
    b.fill(9, 4, zc + 5, 11, 4, 14, planks(1))
    b.clear(9, 5, zc + 5, 11, 5, zc + 5)
    b.entry = (5,)
    return b


def lighthouse_cliff():
    b = sea(31, 48, 31)
    for y in range(1, 9):
        b.disc(13, y, 13, 12 - y // 2 + (y % 3 == 0), STONE if y % 4 else COBBLE)
    b.disc(13, 9, 13, 8, GRASS)
    c = 13
    for y in range(10, 34):
        r = 5 - (y - 10) // 9
        b.disc(c, y, c, r, (159, 14) if (y - 10) // 4 % 2 else QUARTZ, ring=True)
        if y in (10 + 8, 10 + 16):
            b.disc(c, y, c, r - 1, planks(1))
    b.door(c, 10, c + 5, "s")
    b.fill(c, 10, c - 2, c, 34, c - 2, (65, 3))
    b.fill(c, 10, c - 3, c, 34, c - 3, QUARTZ)
    for y in (13, 21, 29):
        r = 5 - (y - 10) // 9
        b.set(c + r, y, c, PANE), b.set(c - r, y, c, PANE)
    b.disc(c, 34, c, 5, SBRICK)
    b.set(c, 34, c - 2, (65, 3))
    b.disc(c, 35, c, 5, IRONBARS, ring=True)
    b.disc(c, 35, c, 2, GLASS, ring=True), b.disc(c, 36, c, 2, GLASS, ring=True), b.disc(c, 37, c, 2, GLASS, ring=True)
    b.fill(c, 35, c, c, 37, c, GLOW)
    b.clear(c, 35, c - 2, c, 37, c - 2)
    b.cone(c, 38, c, 3, (159, 14))
    b.goal(c - 2, c - 1, c + 2, c + 2, 10)
    b.goal(c - 1, c, c + 1, c + 1, 19)
    jetty(b, 18, 30, 24, 3)
    for i in range(7):
        b.fill(18, 3 + i, 23 - i, 20, 3 + i, 23 - i, stair(S_SB, "n"))
        b.fill(18, 1, 23 - i, 20, 2 + i, 23 - i, COBBLE)
        b.clear(18, 4 + i, 23 - i, 20, 7 + i, 23 - i)
    b.fill(14, 9, 17, 20, 9, 17, GRAVEL), b.clear(14, 10, 17, 20, 13, 17)
    b.entry = (4,)
    b.spruce(7, 12, 5, y=10)
    return b


def stone_viaduct():
    b = sea(57, 26, 11, 1)
    b.fill(0, 1, 0, 6, 3, 10, DIRT), b.fill(50, 1, 0, 56, 3, 10, DIRT)
    b.fill(0, 4, 0, 6, 4, 10, GRASS), b.fill(50, 4, 0, 56, 4, 10, GRASS)
    b.fill(0, 5, 2, 56, 17, 8, SBRICK)
    b.clear(0, 14, 2, 56, 17, 8)
    b.fill(0, 14, 2, 56, 14, 8, COBBLE)
    for cx in (12, 23, 34, 45):
        for x in range(cx - 4, cx + 5):
            top = 8 + round(math.sqrt(max(0, 1 - ((x - cx) / 4.5) ** 2)) * 4)
            b.clear(x, 2, 2, x, top, 8)
            b.fill(x, 0, 2, x, 0, 8, SAND), b.fill(x, 1, 2, x, 1, 8, WATER)
            b.fill(x, 1, 1, x, 1, 9, WATER)
        for x in (cx - 5, cx + 5):
            b.fill(x, 1, 1, x, 9, 1, MSBRICK), b.fill(x, 1, 9, x, 9, 9, MSBRICK)
    b.walls(0, 15, 2, 56, 15, 8, MWALL)
    b.clear(0, 15, 3, 0, 15, 7), b.clear(56, 15, 3, 56, 15, 7)
    b.fill(0, 14, 4, 56, 14, 6, GRAVEL)
    for x in range(57):
        b.set(x, 15, 5, (66, 1))
    for x in range(5, 55, 11):
        b.lamp(x, 15, 3, 2, MWALL), b.lamp(x, 15, 7, 2, MWALL)
    b.fill(0, 1, 2, 0, 13, 8, SBRICK)
    b.entry = (15,)
    b.goal(1, 4, 55, 4, 15)
    return b


def tower_bridge():
    b = sea(53, 36, 13)
    b.fill(0, 1, 0, 5, 4, 12, SBRICK), b.fill(47, 1, 0, 52, 4, 12, SBRICK)
    b.fill(0, 5, 3, 52, 5, 9, COBBLE)
    b.walls(0, 6, 3, 52, 6, 9, IRONBARS)
    b.clear(0, 6, 4, 0, 6, 8), b.clear(52, 6, 4, 52, 6, 8)
    for x0 in (13, 33):
        b.fill(x0, 1, 1, x0 + 6, 4, 11, SBRICK)
        b.shell(x0, 2, x0 + 6, 10, 5, 18, SANDSTONE, COBBLE, post=SBRICK, goal=False, light=False)
        for x in (x0, x0 + 6):
            b.clear(x, 6, 4, x, 10, 8)
            b.fill(x, 11, 4, x, 11, 8, stair(S_SB, "w" if x == x0 else "e", True))
        b.windows(x0, 2, x0 + 6, 10, 13, "ns", 2, glaze=IRONBARS, tall=3)
        b.windows(x0, 2, x0 + 6, 10, 19, "nswe", 2, tall=2)
        b.fill(x0, 17, 2, x0 + 6, 17, 10, planks(1))
        b.walls(x0 - 1, 23, 1, x0 + 7, 23, 11, slab(5, True))
        b.hip(x0, 2, x0 + 6, 10, 24, S_DARK, planks(5), over=0)
        for x, z in ((x0, 2), (x0 + 6, 2), (x0, 10), (x0 + 6, 10)):
            b.fill(x, 23, z, x, 27, z, SBRICK), b.set(x, 28, z, slab(5))
        b.set(x0 + 3, 12, 6, GLOW)
    for z in (4, 8):
        b.fill(20, 18, z, 32, 18, z, IRON)
        b.fill(20, 19, z, 32, 19, z, IRONBARS)
        for x0, x1 in ((0, 13), (52, 39)):
            d = 1 if x1 > x0 else -1
            for i in range(13):
                x, y = x0 + d * i, 6 + round(12 * (i / 13) ** 2)
                b.set(x, y, z - 1 if z == 4 else z + 1, wool(11))
                if i % 3 == 0:
                    b.fill(x, 6, z - 1 if z == 4 else z + 1, x, y - 1, z - 1 if z == 4 else z + 1, IRONBARS)
    b.fill(20, 18, 5, 32, 18, 7, planks(1))
    for x in range(1, 52):
        b.set(x, 5, 6, wool(4) if x % 3 == 0 else COBBLE)
    b.entry = (6,)
    b.goal(1, 5, 51, 7, 6)
    return b


def rope_bridge_islands():
    b = B(47, 38, 25, None)
    def island(cx, cz, top, r):
        for k in range(r + 3):
            b.disc(cx, top - 1 - k, cz, max(0.5, r - k * r / (r + 2)), DIRT if k < 2 else STONE)
        b.disc(cx, top, cz, r, GRASS)
    island(9, 12, 16, 8)
    island(36, 12, 21, 9)
    for i, x in enumerate(range(17, 28)):
        y = 16 + round(5 * i / 10)
        b.fill(x, y, 11, x, y, 13, wslab(1) if False else planks(1))
        b.set(x, y + 1, 10, FENCE), b.set(x, y + 1, 14, FENCE)
        b.set(x, y, 10, planks(5)), b.set(x, y, 14, planks(5))
    shack(b, 5, 8, 11, 13, 16, planks(0), S_SPRUCE, planks(1), "s")
    b.bedroom(6, 9, 10, 12, 17, 3)
    shack(b, 35, 6, 41, 11, 21, hclay(9), S_NB, NBRICK, "s")
    b.study(36, 7, 40, 10, 22) if False else None
    b.shelf(36, 22, 7, 40, 7, 3), b.put(38, 22, 9, (116, 0))
    b.oak(8, 17, 5, 0, y=17), b.oak(40, 17, 5, 2, y=22)
    b.fill(33, 21, 14, 34, 21, 16, WATER)
    b.fill(33, 6, 17, 33, 20, 17, WATER) if False else None
    for x, z, y in ((4, 14, 17), (31, 9, 22)):
        b.lamp(x, y, z)
    b.plants(1, 4, 17, 21, 0.2, y=17), b.plants(27, 3, 45, 21, 0.2, y=22)
    b.entry = (17,)
    b.fill(0, 16, 11, 1, 16, 13, planks(1))
    return b


def shack(b, x0, z0, x1, z1, y, wall, roof_id, ridge, side):
    b.shell(x0, z0, x1, z1, y, 3, wall, planks(1), log(1), light=False)
    mx = (x0 + x1) // 2
    b.door(mx, y + 1, z1 if side == "s" else z0, side)
    b.windows(x0, z0, x1, z1, y + 2, "we", 2, tall=1)
    b.gable(x0, z0, x1, z1, y + 4, roof_id, ridge, wall)
    b.set(mx, y + 4, (z0 + z1) // 2, GLOW)


def wizard_island():
    b = sea(31, 48, 31)
    c = 15
    for y in range(1, 5):
        b.disc(c, y, c, 13 - y, STONE)
    b.disc(c, 5, c, 9, GRASS)
    for y in range(6, 27):
        x = c + round(math.sin(y / 5))
        r = 4 if y < 20 else 3
        b.disc(x, y, c, r, MOSSY if (y + x) % 9 == 0 else SBRICK, ring=True)
        if y % 4 == 0:
            b.set(x + r, y + 1, c, glass(2)), b.set(x - r, y + 1, c, glass(2))
    b.door(c + 1, 6, c + 4, "s")
    b.goal(c - 1, c - 2, c + 2, c + 2, 6)
    b.put(c, 6, c - 2, (116, 0)), b.put(c + 2, 6, c - 2, (117, 0)), b.put(c - 1, 6, c - 1, BOOKS)
    for y in range(27, 30):
        b.disc(c - 1, y, c, y - 22, SBRICK, ring=True)
    b.disc(c - 1, 27, c, 4, planks(5))
    b.cone(c - 1, 30, c, 7, hclay(10), slope=2)
    for dx, dz, y in ((9, -6, 24), (-10, 3, 30), (6, 9, 36), (-7, -8, 20)):
        x, z = c + dx, c + dz
        b.disc(x, y, z, 2, GRASS), b.disc(x, y - 1, z, 1, DIRT), b.set(x, y - 2, z, STONE)
        b.set(x, y + 1, z, GLOW), b.set(x, y + 2, z, glass(2)), b.set(x, y + 3, z, glass(10))
    jetty(b, 20, 30, 15, 5)
    b.entry = (6,)
    b.fill(17, 5, 17, 21, 5, 20, GRASS), b.fill(20, 5, 14, 22, 5, 16, planks(1))
    b.clear(20, 6, 14, 30, 8, 16)
    b.spruce(9, 19, 7, y=6), b.spruce(10, 10, 6, y=6)
    return b


def giant_tree():
    b = B(41, 44, 41)
    c = 20
    for y in range(1, 27):
        r = 5 if y < 3 else 4
        b.disc(c, y, c, r, log(0), ring=True)
        b.disc(c, y, c, r - 1, log(0), ring=True)
    b.clear(c - 2, 1, c - 2, c + 2, 26, c + 2)
    for y in (7, 14, 21):
        b.disc(c, y, c, 2, planks(2))
    b.fill(c, 1, c - 2, c, 21, c - 2, (65, 3))
    b.fill(c, 1, c - 3, c, 22, c - 3, log(0))
    b.goal(c - 1, c - 1, c + 1, c + 1, 1)
    for y in (3, 10, 17):
        b.set(c + 2, y + 1, c, GLOW)
    b.put(c - 2, 1, c, CRAFT), b.chest(c + 2, 1, c + 1, "w")
    for dx, dz, y in ((1, 0, 18), (-1, 0, 20), (0, 1, 23), (0, -1, 17), (1, 1, 22), (-1, -1, 24)):
        b.line(c + dx * 3, y, c + dz * 3, c + dx * 11, y + 6, c + dz * 11, log(0))
        for ddy, rr in ((0, 4), (1, 5), (2, 4), (3, 3), (4, 2)):
            x, z = c + dx * 11, c + dz * 11
            for xx in range(x - rr, x + rr + 1):
                for zz in range(z - rr, z + rr + 1):
                    if math.hypot(xx - x, zz - z) <= rr + 0.3 and b.get(xx, y + 5 + ddy, zz) == AIR:
                        b.set(xx, y + 5 + ddy, zz, leaves(0))
    for dy, rr in enumerate((9, 10, 9, 7, 5, 2)):
        for xx in range(c - rr, c + rr + 1):
            for zz in range(c - rr, c + rr + 1):
                if math.hypot(xx - c, zz - c) <= rr + 0.3 and b.get(xx, 28 + dy, zz) == AIR:
                    b.set(xx, 28 + dy, zz, leaves(0))
    for dx, dz in DIRS.values():
        for k in range(5, 10):
            h = max(1, 10 - k) // 2 + 1
            b.fill(c + dx * k, 1, c + dz * k, c + dx * k, h - 1, c + dz * k, log(0)) if h > 1 else None
            b.set(c + dx * k, h, c + dz * k, log(0, "x" if dx else "z")) if h > 1 else None
    b.clear(c, 1, c + 3, c, 3, c + 10)
    b.door(c, 1, c + 5, "s")
    b.path(c, c + 6, c, 40)
    b.plants(0, 0, 40, 40, 0.15)
    return b


def pyramid():
    b = B(41, 26, 41, SAND)
    c = 20
    for k in range(17):
        a = 3 + k
        e = 37 - k
        b.fill(a, 1 + k, a, e, 1 + k, e, SANDSTONE)
        b.walls(a, 1 + k, a, e, 1 + k, e, (24, 2) if k % 4 == 3 else SANDSTONE)
    b.set(c, 18, c, GOLD), b.set(c, 19, c, GOLD)
    b.clear(c - 1, 1, 26, c + 1, 3, 37)
    for z in (37, 36):
        b.fill(c - 2, 1, z, c - 2, 4, z, (24, 1)), b.fill(c + 2, 1, z, c + 2, 4, z, (24, 1))
    b.fill(c - 2, 5, 36, c + 2, 5, 37, (24, 2))
    b.clear(c - 6, 1, c - 6, c + 6, 6, c + 6)
    b.fill(c - 6, 0, c - 6, c + 6, 0, c + 6, (24, 2))
    for x in (c - 4, c + 4):
        for z in (c - 4, c, c + 4):
            b.fill(x, 1, z, x, 6, z, (24, 1)), b.set(x, 4, z, GLOW)
    b.fill(c - 1, 1, c - 2, c + 1, 1, c, (24, 1)), b.fill(c, 2, c - 2, c, 2, c, GOLD)
    for x in (c - 5, c + 5):
        b.chest(x, 1, c - 6), b.put(x, 1, c - 5, (140, 0))
    b.goal(c - 5, c - 5, c + 5, c + 5, 1)
    b.path(c - 1, 37, c + 1, 40, (24, 2))
    for x in (c - 5, c + 5):
        b.fill(x, 1, 39, x, 6, 39, (24, 1)), b.set(x, 7, 39, SANDSTONE), b.set(x, 8, 39, slab(1))
    for x, z in ((3, 38), (37, 38), (2, 2)):
        b.fill(x, 1, z, x, 5, z, log(3))
        for dx, dz in DIRS.values():
            b.line(x, 6, z, x + dx * 2, 5, z + dz * 2, leaves(3))
    return b


def pagoda():
    b = B(31, 46, 31)
    c = 15
    b.fill(c - 8, 1, c - 8, c + 8, 1, c + 8, SBRICK)
    for x in range(c - 1, c + 2):
        b.set(x, 1, c + 9, stair(S_SB, "n"))
    y = 1
    for f, r in enumerate((6, 5, 4, 3, 2)):
        b.shell(c - r, c - r, c + r, c + r, y, 4, QUARTZ, planks(5), hclay(14), goal=f < 4, light=False)
        for k in (-r, r):
            if r > 2:
                b.fill(c + k, y + 2, c - 1, c + k, y + 3, c + 1, FENCE)
                b.fill(c - 1, y + 2, c + k, c + 1, y + 3, c + k, FENCE)
        top = y + 4
        e = r + 3
        for x in range(c - e, c + e + 1):
            b.set(x, top, c - e, stair(S_NB, "s")), b.set(x, top, c + e, stair(S_NB, "n"))
            b.set(x, top, c - e + 1, slab(6, True)), b.set(x, top, c + e - 1, slab(6, True))
        for z in range(c - e + 1, c + e):
            b.set(c - e, top, z, stair(S_NB, "e")), b.set(c + e, top, z, stair(S_NB, "w"))
            b.set(c - e + 1, top, z, slab(6, True)), b.set(c + e - 1, top, z, slab(6, True))
        for dx in (-e, e):
            for dz in (-e, e):
                b.set(c + dx, top + 1, c + dz, slab(6))
        b.fill(c - r - 1, top, c - r - 1, c + r + 1, top, c + r + 1, NBRICK)
        b.fill(c - r, top, c - r, c + r, top, c + r, planks(5))
        b.set(c, y + 4, c, GLOW)
        y = top
    b.hip(c - 2, c - 2, c + 2, c + 2, y + 1, S_NB, NBRICK, over=1)
    b.fill(c, y + 4, c, c, y + 8, c, IRONBARS), b.set(c, y + 9, c, GOLD)
    b.door(c, 2, c + 6, "s")
    for f, r in enumerate((6, 5, 4)):
        x = c - r + 1 if f % 2 == 0 else c + r - 1
        b.flight(x, 1 + 4 * f, c + 2 if f % 2 == 0 else c - 2, "n" if f % 2 == 0 else "s", 4, S_DARK)
    for x in (c - 7, c + 7):
        b.lamp(x, 2, c + 7, 2, NFENCE)
    b.pond(1, 24, 7, 29, SBRICK), b.pond(23, 24, 29, 29, SBRICK)
    b.path(c - 1, 25, c + 1, 30)
    b.plants(0, 0, 30, 30)
    return b


def colosseum():
    b = B(45, 16, 37, GRAVEL)
    cx, cz = 22, 18
    for x in range(45):
        for z in range(37):
            d = math.hypot((x - cx) / 21, (z - cz) / 17)
            if d > 1:
                continue
            if d > 0.9:
                a = int(math.degrees(math.atan2(z - cz, x - cx)) + 180) // 6
                for y in range(1, 13):
                    if a % 2 == 0 or y % 4 == 0:
                        b.set(x, y, z, SANDSTONE if y % 4 else (24, 2))
                if a % 4 == 0:
                    b.set(x, 13, z, (24, 1))
            elif d > 0.55:
                h = 1 + int((d - 0.55) / 0.05)
                b.fill(x, 1, z, x, h - 1, z, SANDSTONE)
                b.set(x, h, z, slab(1) if int(d * 20) % 2 else (24, 2))
            else:
                b.set(x, 0, z, SAND)
    b.clear(cx - 2, 1, cz + 8, cx + 2, 4, 36)
    b.clear(cx - 2, 1, 0, cx + 2, 4, cz - 8)
    b.path(cx - 2, cz + 8, cx + 2, 36, (24, 2)), b.path(cx - 2, 0, cx + 2, cz - 8, (24, 2))
    for x in (cx - 3, cx + 3):
        for z in (cz + 9, cz - 9):
            b.lamp(x, 1, z, 3, WALL)
    b.goal(cx - 6, cz - 5, cx + 6, cz + 5, 1)
    return b


def clock_tower():
    b = B(23, 50, 23, SBRICK)
    c = 11
    b.shell(7, 7, 15, 15, 0, 30, BRICK, COBBLE, post=SBRICK, goal=True, light=False)
    for y in (10, 20, 30):
        b.walls(6, y, 6, 16, y, 16, slab(5, True))
        b.fill(8, y, 8, 14, y, 14, planks(1))
    for y in (4, 14, 24):
        b.windows(7, 7, 15, 15, y, "nsew", 4, glaze=IRONBARS, tall=4, start=2)
    b.shell(6, 6, 16, 16, 30, 9, SANDSTONE, planks(5), post=QPILLAR, goal=False, light=False)
    for fz, ax in ((16, "x"), (6, "x"), (16, "z"), (6, "z")):
        def at(u, v, blk):
            b.set(*((c + u, 35 + v, fz) if ax == "x" else (fz, 35 + v, c + u)), blk)
        for u in range(-4, 5):
            for v in range(-4, 5):
                d = math.hypot(u, v)
                if d <= 4.3:
                    at(u, v, COALB if d > 3.4 else QUARTZ)
        for v in range(0, 4):
            at(0, v, COALB)
        at(1, 0, COALB), at(2, 0, COALB)
    b.walls(5, 40, 5, 17, 40, 17, slab(7, True))
    b.hip(6, 6, 16, 16, 40, S_DARK, planks(5), over=0, steps=4)
    b.cone(c, 44, c, 2, planks(5), slope=1, tip=IRONBARS)
    b.door(c, 1, 15, "s", frame=QCHIS), b.door(c - 1, 1, 15, "s")
    b.fill(8, 1, 8, 8, 30, 8, (65, FACE["s"])), b.fill(8, 1, 7, 8, 30, 7, BRICK)
    b.goal(9, 9, 13, 13, 11), b.goal(9, 9, 13, 13, 31)
    b.set(c, 9, c, GLOW), b.set(c, 19, c, GLOW), b.set(c, 29, c, GLOW)
    b.path(0, 17, 22, 22, COBBLE)
    for x in (3, 19):
        b.lamp(x, 1, 19, 4, MWALL), b.oak(x, 3, 4)
    return b


def dragon_skeleton_gate():
    """Fantasy: a dragon skeleton arching over a road, with its hoard."""
    b = B(45, 24, 25)
    b.path(20, 0, 24, 24)
    zc = 12
    spine = {}
    for x in range(8, 37):
        y = 3 + round(math.sin(math.pi * (x - 8) / 28) * 12)
        spine[x] = y
        b.set(x, y, zc, QPILLAR)
        b.set(x, y - 1, zc, QUARTZ) if abs(spine.get(x - 1, y) - y) else None
        if x % 2 == 0:
            b.set(x, y + 1, zc, slab(7))
    for x in range(12, 34, 4):
        y = spine[x]
        for s in (-1, 1):
            for k in range(1, 6):
                b.set(x, y - (0, 0, 0, 1, 2, 3)[k], zc + s * k, QUARTZ)
            b.line(x, y - 3, zc + s * 5, x, max(1, y - 9), zc + s * 4, QUARTZ)
    # head
    b.fill(36, 2, zc - 2, 42, 6, zc + 2, QUARTZ)
    b.clear(39, 3, zc - 1, 42, 3, zc + 1)
    b.clear(40, 2, zc - 1, 42, 2, zc + 1)
    for z in (zc - 2, zc + 2):
        b.set(38, 5, z, COALB), b.set(39, 5, z, GLOW)
        b.line(37, 7, z, 33, 10, z, QPILLAR)
    for x in (39, 41):
        b.set(x, 3, zc - 2, QUARTZ), b.set(x, 3, zc + 2, QUARTZ)
    b.line(8, 3, zc, 2, 1, zc + 6, QUARTZ), b.line(2, 1, zc + 6, 8, 1, zc + 10, QUARTZ)
    b.disc(9, 1, 5, 4, GOLD), b.disc(9, 2, 5, 2, GOLD), b.set(9, 3, 5, GOLD)
    b.chest(14, 1, 5, "w"), b.chest(9, 1, 10), b.put(13, 1, 8, (130, 4))
    for x, z in ((18, 2), (26, 2), (18, 22), (26, 22)):
        b.lamp(x, 1, z, 3, NFENCE)
    for x, z in ((30, 3), (33, 20), (5, 21), (15, 19)):
        b.put(x, 1, z, (31, 1))
    b.plants(0, 0, 44, 24, 0.06)
    return b


def sky_temple():
    b = B(35, 36, 35, None)
    c = 17
    for k in range(12):
        b.disc(c, 17 - k, c, 14 - k * 1.2, DIRT if k < 2 else STONE)
    b.disc(c, 18, c, 14, GRASS)
    b.fill(9, 19, 9, 25, 19, 25, QUARTZ)
    for x in range(9, 26, 4):
        for z in (9, 25):
            b.fill(x, 20, z, x, 26, z, QPILLAR)
    for z in range(13, 22, 4):
        for x in (9, 25):
            b.fill(x, 20, z, x, 26, z, QPILLAR)
    b.fill(9, 27, 9, 25, 27, 25, QUARTZ)
    b.clear(13, 27, 13, 21, 27, 21)
    b.walls(8, 27, 8, 26, 27, 26, stair(S_QUARTZ, "s", True)) if False else b.walls(8, 27, 8, 26, 27, 26, slab(7, True))
    b.dome(c, 28, c, 6, glass(3))
    b.walls(11, 28, 11, 23, 28, 23, slab(7))
    b.disc(c, 19, c, 3, GOLD, ring=True)
    b.fill(c - 1, 19, c - 1, c + 1, 19, c + 1, WATER)
    b.fill(c, 19, c, c, 22, c, QCHIS), b.set(c, 23, c, GLOW)
    for x, z in ((12, 12), (22, 12), (12, 22), (22, 22)):
        b.hang(x, 27, z, 2, IRONBARS)
    for x in range(c - 2, c + 3):
        b.set(x, 19, 26, stair(S_QUARTZ, "n"))
    b.path(c - 2, 27, c + 2, 34, QUARTZ, y=18)
    b.fill(c + 10, 8, c, c + 10, 17, c, WATER)
    for x, z in ((6, 14), (28, 22), (14, 5), (22, 29)):
        b.oak(x, z, 4, 2, y=19)
    b.plants(3, 3, 31, 31, 0.15, y=19)
    b.entry = (19,)
    b.flows = True
    b.goal(10, 10, 24, 24, 20)
    return b


def hobbit_hill():
    b = B(33, 18, 27)
    cx, cz = 16, 10
    for x in range(33):
        for z in range(19):
            h = round(9 * max(0, 1 - ((x - cx) / 15) ** 2 - ((z - cz) / 11) ** 2) ** 0.6)
            if h:
                b.fill(x, 1, z, x, h, z, DIRT)
                b.set(x, h, z, GRASS)
    # rooms dug into the hill
    b.clear(7, 1, 7, 25, 4, 15)
    b.fill(7, 0, 7, 25, 0, 15, planks(1))
    b.walls(6, 1, 6, 26, 4, 16, planks(0))
    for x in (12, 20):
        b.fill(x, 1, 7, x, 4, 15, planks(0))
        b.clear(x, 1, 11, x, 2, 12)
    b.fill(6, 5, 6, 26, 5, 16, planks(5))
    b.fill(6, 5, 16, 26, 5, 16, log(1, "x"))
    for x in (6, 12, 20, 26):
        b.fill(x, 1, 16, x, 4, 16, log(1))
    b.fill(7, 1, 16, 25, 4, 16, planks(0))
    for x in (6, 12, 20, 26):
        b.fill(x, 1, 16, x, 4, 16, log(1))
    b.door(16, 1, 16, "s", frame=hclay(4))
    for x, y in ((15, 1), (15, 2), (17, 1), (17, 2)):
        b.set(x, y, 16, hclay(13))
    for x in (9, 23):
        for dx, dy in ((0, 2), (-1, 2), (1, 2), (0, 3), (0, 1)):
            b.set(x + dx, dy, 16, glass(4))
    for x in (9, 16, 23):
        b.set(x, 5, 11, GLOW)
    b.bedroom(7, 7, 11, 15, 1, 13)
    b.kitchen(21, 7, 25, 15, 1) if False else (b.furnace(21, 1, 7), b.furnace(22, 1, 7), b.put(23, 1, 7, CRAFT), b.table(23, 1, 11))
    b.shelf(13, 1, 7, 19, 7, 3), b.table(16, 1, 11), b.chair(15, 1, 11, "w"), b.chair(17, 1, 11, "e")
    b.fill(9, 5, 9, 9, 12, 9, BRICK)
    b.walls(3, 1, 20, 29, 1, 25, FENCE), b.clear(15, 1, 20, 17, 1, 25)
    b.path(16, 17, 16, 26)
    b.clear(14, 1, 17, 18, 4, 19)
    b.flowerbed(4, 18, 13, 19), b.flowerbed(19, 18, 28, 19)
    crops(b, 4, 21, 13, 24), crops(b, 19, 21, 28, 24)
    b.oak(cx + 4, 7, 5, 0, y=9)
    b.plants(0, 0, 32, 26, 0.2)
    return b


def crops(b, x0, z0, x1, z1):
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if x % 4 == 1:
                b.set(x, 0, z, WATER)
            else:
                b.set(x, 0, z, (60, 7)), b.set(x, 1, z, (141, 7))


def lava_forge_citadel():
    b = B(35, 30, 35, NETHERRACK)
    for x in range(35):
        for z in range(35):
            if 2 <= math.hypot(x - 17, z - 17) - 11 <= 5:
                b.set(x, 0, z, (11, 0))
    b.shell(9, 9, 25, 25, 0, 9, NBRICK, NBRICK, post=OBSIDIAN, light=False)
    b.flat(9, 9, 25, 25, 10, NBRICK, parapet=NBRICK, merlon=True)
    for x, z in ((9, 9), (25, 9), (9, 25), (25, 25)):
        b.fill(x - 2, 1, z - 2, x + 2, 16, z + 2, OBSIDIAN)
        b.fill(x - 2, 12, z - 2, x + 2, 12, z + 2, NBRICK)
        b.hip(x - 2, z - 2, x + 2, z + 2, 17, S_NB, NBRICK)
        b.set(x, 20, z, GLOW)
    for a in (13, 17, 21):
        for y in range(3, 7):
            b.set(a, y, 25, glass(14)), b.set(a, y, 9, glass(14))
    b.door(17, 1, 25, "s", frame=OBSIDIAN)
    b.path(16, 26, 18, 34, NBRICK)
    for z in range(27, 34):
        b.set(15, 1, z, NFENCE), b.set(19, 1, z, NFENCE)
    b.fill(15, 0, 12, 19, 0, 15, (11, 0))
    b.walls(14, 1, 11, 20, 1, 16, NBRICK)
    for x in (12, 22):
        b.put(x, 1, 13, (145, 0)), b.furnace(x, 1, 16), b.furnace(x, 1, 17), b.chest(x, 1, 20)
    b.hang(17, 10, 20, 3, NFENCE), b.hang(13, 10, 17, 3, NFENCE), b.hang(21, 10, 17, 3, NFENCE)
    return b


BUILDS = [
    ("Haleon - galleon at dock", galleon), ("Dyryzhabl - airship and mooring tower", airship),
    ("Drakkar - viking longship", viking_longship), ("Maiak na skeli - cliff lighthouse", lighthouse_cliff),
    ("Viaduk - railway viaduct", stone_viaduct), ("Vezhovyi mist - twin tower bridge", tower_bridge),
    ("Ostrovy z mostom - floating islands", rope_bridge_islands), ("Ostriv charivnyka - wizard isle", wizard_island),
    ("Derevo-velet - hollow world tree", giant_tree), ("Piramida z hrobnytseiu - pyramid tomb", pyramid),
    ("Pahoda - five tier pagoda", pagoda), ("Kolizei - amphitheatre", colosseum),
    ("Hodynnykova vezha - clock tower", clock_tower), ("Kistiak drakona - dragon bones", dragon_skeleton_gate),
    ("Nebesnyi khram - sky temple", sky_temple), ("Nora v pahorbi - hill burrow", hobbit_hill),
    ("Tsytadel v netheri - lava forge citadel", lava_forge_citadel),
]


def stone_circle():
    b = B(31, 14, 31)
    c = 15
    b.disc(c, 0, c, 11, DIRT)
    for i in range(12):
        a = i * math.pi / 6
        x, z = c + round(10 * math.cos(a)), c + round(10 * math.sin(a))
        b.fill(x, 1, z, x, 5 if i % 5 else 3, z, MOSSY if i % 3 == 0 else COBBLE)
        b.fill(x + (z > c) - (z < c), 1, z + (x < c) - (x > c), x + (z > c) - (z < c), 4, z + (x < c) - (x > c), STONE)
    for dx, dz in ((4, 0), (-4, 0), (0, -4)):
        ax, az = abs(dz) // 4, abs(dx) // 4
        for s in (-2, 2):
            b.fill(c + dx + s * ax, 1, c + dz + s * az, c + dx + s * ax, 6, c + dz + s * az, SBRICK)
        b.line(c + dx - 2 * ax, 7, c + dz - 2 * az, c + dx + 2 * ax, 7, c + dz + 2 * az, MSBRICK)
    b.fill(c - 1, 1, c - 1, c + 1, 1, c, slab(5)), b.set(c, 2, c - 1, JACK)
    b.path(c, c + 4, c, 30, DIRT)
    for x, z in ((2, 3), (28, 4), (3, 27), (27, 26)):
        b.oak(x, z, 6, 1)
    b.plants(0, 0, 30, 30, 0.2)
    return b


def windswept_ruins():
    b = B(33, 18, 27)
    for x in range(5, 28, 4):
        for z in (6, 20):
            h = 3 + (x * 7 + z) % 8
            b.fill(x, 1, z, x, h, z, CSBRICK if x % 8 == 1 else SBRICK)
            if h > 8:
                b.fill(x - 1, h + 1, z, x + 1, h + 1, z, slab(5))
    b.walls(3, 1, 4, 29, 2, 22, MSBRICK)
    b.clear(14, 1, 22, 18, 2, 22), b.clear(29, 1, 9, 29, 2, 14), b.clear(3, 2, 15, 3, 2, 19)
    b.path(4, 7, 28, 19, MOSSY)
    for x in range(4, 29):
        for z in range(7, 20):
            if (x * 13 + z * 7) % 5 < 2:
                b.set(x, 0, z, GRASS if (x + z) % 3 else CSBRICK)
    b.fill(3, 3, 7, 3, 12, 19, SBRICK)
    for y in range(5, 13):
        half = 3 if y < 10 else 12 - y
        b.clear(3, y, 13 - half, 3, y, 13 + half)
    b.clear(3, 12, 7, 3, 12, 9), b.clear(3, 11, 17, 3, 12, 19)
    b.fill(19, 1, 14, 25, 1, 14, log(0, "x"))
    b.fill(8, 1, 12, 10, 1, 14, SBRICK), b.set(9, 2, 13, (130, 5))
    for x, z in ((6, 6), (20, 20), (13, 6)):
        for y in (1, 2, 3):
            b.put(x, y, z - 1 if z == 6 else z + 1, leaves(0))
    b.path(16, 20, 16, 26, GRAVEL)
    b.oak(24, 10, 6, 0), b.oak(10, 17, 4, 2)
    b.plants(0, 0, 32, 26, 0.3)
    b.goal(12, 9, 18, 18, 1)
    return b


def tournament_arena():
    """Jousting field with royal box and banners."""
    b = B(41, 16, 25)
    b.path(3, 7, 37, 17, SAND)
    for x in range(6, 35):
        b.set(x, 1, 12, FENCE)
    b.walls(2, 1, 6, 38, 1, 18, planks(5))
    b.clear(2, 1, 11, 2, 1, 13), b.clear(38, 1, 11, 38, 1, 13)
    for k in range(4):
        b.fill(5, 1 + k, 4 - k, 35, 1 + k, 4 - k, planks(1))
        b.fill(5, 1 + k, 4 - k, 35, 1 + k, 4 - k, stair(S_SPRUCE, "n"))
        if k:
            b.fill(5, 1, 4 - k, 35, k, 4 - k, planks(1))
    b.fill(16, 1, 20, 24, 3, 23, planks(0))
    b.fill(17, 4, 20, 23, 4, 23, carpet(14))
    for x in (16, 24):
        for z in (20, 23):
            b.fill(x, 4, z, x, 7, z, log(0))
    b.fill(15, 8, 19, 25, 8, 24, wool(14)), b.fill(17, 9, 20, 23, 9, 23, wool(4))
    b.chair(19, 4, 22, "s", S_QUARTZ), b.chair(21, 4, 22, "s", S_QUARTZ)
    for i in range(3):
        b.fill(15 - i, 1, 21, 15 - i, 3 - i - 1, 22, planks(0)) if i < 2 else None
        b.fill(15 - i, 3 - i, 21, 15 - i, 3 - i, 22, stair(S_OAK, "e"))
    b.goal(17, 20, 23, 22, 4)
    for x in range(4, 38, 8):
        for z in (6, 18):
            b.fill(x, 2, z, x, 7, z, FENCE)
            b.fill(x + 1, 5, z, x + 1, 7, z, wool((14, 11, 4, 13, 10)[x // 8]))
    for x0 in (1, 33):
        for i in range(4):
            b.fill(x0 + i, 1 + i, 20, x0 + i, 1 + i, 23, wool(0 if i % 2 else 11))
            b.fill(x0 + 6 - i, 1 + i, 20, x0 + 6 - i, 1 + i, 23, wool(0 if i % 2 else 11))
    b.plants(0, 0, 40, 24, 0.08)
    return b


BUILDS += [("Kromlekh - stone circle", stone_circle), ("Ruiny khramu - overgrown ruins", windswept_ruins),
           ("Turnirne pole - jousting arena", tournament_arena)]
