"""Farms and utility: ANS321-ANS340."""
from genlib2 import *

FARM, WHEAT, CARROT, POTATO, WART = (60, 7), (59, 7), (141, 7), (142, 7), (115, 3)
RBARN = (159, 14)


def crops(b, x0, z0, x1, z1, crop, y=0, water="x", every=5):
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            k = (x - x0 if water == "x" else z - z0) % every
            if k == every // 2:
                b.set(x, y, z, WATER)
            else:
                b.set(x, y, z, FARMLAND)
                b.set(x, y + 1, z, crop)


FARMLAND = FARM


def pen(b, x0, z0, x1, z1, floor=None, gate="s", fence=FENCE):
    if floor:
        b.path(x0 + 1, z0 + 1, x1 - 1, z1 - 1, floor)
    b.walls(x0, 1, z0, x1, 1, z1, fence)
    gx, gz = {"s": ((x0 + x1) // 2, z1), "n": ((x0 + x1) // 2, z0), "w": (x0, (z0 + z1) // 2), "e": (x1, (z0 + z1) // 2)}[gate]
    b.set(gx, 1, gz, (107, 0 if gate in "ns" else 1))
    b.goal(x0 + 1, z0 + 1, x1 - 1, z1 - 1, 1)


def trough(b, x, z):
    b.put(x, 1, z, CAULDRON)


def haystack(b, x, z, r=2, y=1):
    for k in range(r + 1):
        b.disc(x, y + k, z, r - k, HAY)


def shack(b, x0, z0, x1, z1, wall, roof_id, ridge, side="s", h=3, floor=planks(1), axis="x", post=None):
    b.shell(x0, z0, x1, z1, 0, h, wall, floor, post)
    mx, mz = (x0 + x1) // 2, (z0 + z1) // 2
    dx, dz = {"s": (mx, z1), "n": (mx, z0), "w": (x0, mz), "e": (x1, mz)}[side]
    b.door(dx, 1, dz, side)
    b.gable(x0, z0, x1, z1, h + 1, roof_id, ridge, wall, axis=axis)


def big_barn():
    b = B(29, 22, 29)
    b.shell(4, 3, 20, 21, 0, 6, RBARN, planks(1), log(0), goal=True)
    for x in (8, 16):
        b.fill(x, 1, 21, x, 6, 21, QUARTZ), b.fill(x, 1, 3, x, 6, 3, QUARTZ)
    for a, z in ((0, 21), (0, 3)):
        b.clear(10, 1, z, 14, 4, z)
        b.walls(9, 5, z, 15, 5, z, QUARTZ)
    b.windows(4, 3, 20, 21, 3, "we", 4, tall=2)
    # gambrel roof
    z0, z1 = 2, 22
    prof = [(0, 7), (0, 8), (1, 9), (1, 10), (2, 11), (3, 11), (4, 12), (5, 12), (6, 13), (7, 13), (8, 14)]
    for i, (dx, y) in enumerate(prof):
        x0, x1 = 3 + dx, 21 - dx
        b.fill(x0, y, z0, x0, y, z1, planks(5)), b.fill(x1, y, z0, x1, y, z1, planks(5))
        for z in (3, 21):
            b.fill(x0 + 1, y, z, x1 - 1, y, z, RBARN)
    b.fill(12, 15, z0, 12, 15, z1, slab(5) if False else wslab(5))
    b.fill(11, 14, z0, 13, 14, z1, planks(5))
    b.fill(11, 8, 21, 13, 10, 21, planks(2))
    b.fill(5, 5, 4, 7, 5, 20, planks(1)), b.fill(17, 5, 4, 19, 5, 20, planks(1))
    for x, z in ((5, 5), (6, 5), (5, 6), (18, 18), (19, 18), (19, 17), (5, 14), (19, 7)):
        b.put(x, 6, z, HAY)
    b.fill(8, 1, 6, 8, 5, 6, log(0)), b.fill(9, 1, 6, 9, 5, 6, (65, FACE["e"]))
    for z in range(5, 20, 4):
        b.fill(5, 1, z + 2, 8, 1, z + 2, FENCE) if z > 5 else None
        b.fill(16, 1, z + 2, 19, 1, z + 2, FENCE)
        trough(b, 19, z)
    b.set(12, 13, 12, GLOW), b.set(8, 4, 12, GLOW), b.set(16, 4, 12, GLOW)
    b.fill(12, 14, 12, 12, 14, 12, GLOW)
    pen(b, 22, 6, 28, 20, DIRT, "s")
    trough(b, 27, 8)
    b.path(10, 22, 14, 28)
    haystack(b, 4, 25, 2)
    b.plants(0, 22, 28, 28)
    return b


def wheat_terraces():
    b = B(31, 14, 31, DIRT)
    for i in range(4):
        z0 = 2 + i * 6
        h = 4 - i
        b.fill(1, 0, z0, 29, h - 1, z0 + 5, DIRT)
        b.fill(1, h, z0, 29, h, z0 + 5, GRASS)
        crops(b, 2, z0 + 1, 28, z0 + 4, (WHEAT, CARROT, POTATO, WHEAT)[i], y=h, every=6)
        b.walls(1, 0, z0, 29, h, z0 + 5, COBBLE) if False else b.fill(1, 1, z0 + 5, 29, h, z0 + 5, MOSSY)
        crops(b, 2, z0 + 1, 28, z0 + 4, (WHEAT, CARROT, POTATO, WHEAT)[i], y=h, every=6)
    b.fill(14, 1, 2, 16, 5, 30, AIR)
    for i in range(4):
        h = 4 - i
        z0 = 2 + i * 6
        b.fill(14, 0, z0, 16, h - 1, z0 + 5, COBBLE)
        b.fill(14, h, z0, 16, h, z0 + 5, GRAVEL)
        for x in (14, 15, 16):
            b.set(x, h, z0 + 6, stair(S_COB, "n"))
        b.lamp(13, h + 1, z0 + 5, 2), b.lamp(17, h + 1, z0 + 5, 2)
    b.fill(14, 0, 26, 16, 0, 30, GRAVEL)
    b.fill(1, 1, 1, 29, 4, 1, MOSSY)
    b.walls(1, 5, 1, 29, 5, 1, FENCE)
    b.plants(0, 26, 12, 30, 0.3)
    b.goal(14, 3, 16, 6, 5)
    haystack(b, 6, 28, 1), haystack(b, 25, 28, 2)
    return b


def animal_farm():
    b = B(33, 12, 31)
    for x0, z0, fl in ((2, 2, GRASS), (13, 2, DIRT), (24, 2, SAND)):
        pen(b, x0, z0, x0 + 7, z0 + 11, fl, "s")
        for k in range(8):
            b.set(x0 + k, 4, z0 + 1 if k else z0 + 1, planks(1))
        b.fill(x0, 4, z0, x0 + 7, 4, z0 + 4, wslab(1))
        for x in (x0, x0 + 7):
            b.fill(x, 1, z0, x, 3, z0, log(0)), b.fill(x, 1, z0 + 4, x, 3, z0 + 4, FENCE)
        trough(b, x0 + 2, z0 + 1), b.put(x0 + 5, 1, z0 + 1, HAY), b.put(x0 + 4, 1, z0 + 1, HAY)
    b.pond(26, 7, 30, 11)
    b.path(1, 15, 31, 17)
    shack(b, 4, 20, 14, 27, planks(0), S_SPRUCE, planks(1), "s", post=log(0))
    b.windows(4, 20, 14, 27, 2, "we", 3, tall=1)
    b.storage(5, 21, 13, 26, 1)
    b.walls(19, 1, 20, 28, 1, 28, FENCE), b.set(23, 1, 20, (107, 0))
    crops(b, 20, 21, 27, 27, CARROT)
    b.clear(23, 1, 20, 23, 1, 20), b.set(23, 1, 20, (107, 0))
    b.oak(2, 26, 5), b.oak(30, 20, 4, 2)
    b.plants(0, 0, 32, 30)
    return b


def mushroom_house():
    b = B(23, 18, 23)
    c = 11
    b.disc(c, 0, c, 8, (3, 2))  # podzol
    for y in range(1, 7):
        b.disc(c, y, c, 5, wool(0), ring=True)
    b.disc(c, 4, c, 4, planks(0)) if False else None
    b.door(c, 1, c + 5, "s")
    for dx, dz in ((5, 0), (-5, 0), (0, -5)):
        b.fill(c + dx, 3, c + dz, c + dx, 4, c + dz, glass(4))
    for k, r in enumerate((9, 9, 8, 7, 5, 3)):
        b.disc(c, 7 + k, c, r, wool(14), ring=k < 4)
    for x in range(b.w):
        for z in range(b.l):
            for y in range(12, 6, -1):
                if b.get(x, y, z) == wool(14):
                    if ((x // 2) * 5 + (z // 2) * 3 + y // 2) % 7 == 0:
                        b.set(x, y, z, wool(0))
    b.goal(c - 3, c - 3, c + 3, c + 3, 1)
    for x in range(c - 3, c + 4, 2):
        b.put(x, 1, c - 3, (39, 0)), b.put(x, 1, c - 2, (40, 0))
    b.put(c - 4, 1, c, CRAFT), b.chest(c + 4, 1, c, "w"), b.put(c + 4, 1, c + 1, CAULDRON)
    b.hang(c, 12, c, 5)
    b.path(c, c + 6, c, 22)
    for x, z, col in ((3, 18, 14), (19, 19, 12), (3, 3, 12)):
        b.fill(x, 1, z, x, 2, z, wool(0))
        b.disc(x, 3, z, 2, wool(col)), b.disc(x, 4, z, 1, wool(col))
    b.plants(0, 0, 22, 22, 0.1)
    return b


def fish_farm():
    b = B(31, 12, 25, SAND)
    b.fill(2, 0, 2, 28, 0, 14, WATER)
    b.fill(2, 0, 15, 28, 0, 22, GRASS)
    for x in (2, 11, 20, 28):
        b.fill(x, 0, 2, x, 0, 14, planks(1))
        for z in range(2, 15, 4):
            b.set(x, 1, z, FENCE)
    b.fill(2, 0, 2, 28, 0, 2, planks(1)), b.fill(2, 0, 14, 28, 0, 14, planks(1))
    for x in (6, 15, 24):
        b.set(x, 1, 5, (111, 0)), b.set(x + 1, 1, 10, (111, 0))
    for x in (11, 20):
        b.set(x, 2, 6, GLOW) if False else b.lamp(x, 1, 6, 2)
    shack(b, 4, 16, 12, 22, planks(2), S_BIRCH, planks(2), "e", post=log(2))
    b.windows(4, 16, 12, 22, 2, "nsw", 3, tall=1)
    b.kitchen(5, 17, 11, 21, 1)
    for x in range(17, 27, 3):
        b.fill(x, 1, 18, x, 2, 18, FENCE), b.fill(x, 1, 21, x, 2, 21, FENCE)
        b.fill(x, 3, 18, x, 3, 21, FENCE)
    b.fill(17, 3, 19, 26, 3, 19, wool(12)) if False else None
    for x in (15, 16):
        b.chest(x, 1, 16, "s")
    b.path(14, 15, 14, 24, GRAVEL)
    b.goal(3, 14, 27, 14, 1)
    return b


def tree_farm():
    b = B(29, 16, 29)
    b.walls(0, 0, 0, 28, 0, 28, COBBLE)
    b.walls(0, 1, 0, 28, 1, 28, COBBLE if False else FENCE)
    b.clear(13, 1, 28, 15, 1, 28)
    for i, x in enumerate((5, 12, 19)):
        for j, z in enumerate((5, 12)):
            sp = (0, 1, 2)[i]
            if sp == 1:
                b.spruce(x, z, 8 if j else 6)
            else:
                b.oak(x, z, 6 if j else 5, sp)
    for x in range(3, 24, 3):
        b.put(x, 1, 18, (6, x % 3))
    b.path(13, 15, 15, 28)
    b.path(2, 21, 26, 21)
    shack(b, 19, 22, 26, 26, log(1), S_DARK, planks(5), "w")
    b.chest(25, 1, 23, "w"), b.put(21, 1, 23, CRAFT), b.put(23, 1, 23, (145, 0))
    for z in (23, 25):
        b.fill(3, 1, z, 9, 1, z, log(0, "x")), b.fill(4, 2, z, 8, 2, z, log(0, "x"))
    b.put(24, 1, 8, log(0)), b.put(24, 2, 8, (72, 0))
    b.lamp(12, 1, 22), b.lamp(16, 1, 22)
    b.plants(0, 0, 28, 28)
    return b


def apiary_orchard():
    b = B(31, 13, 27)
    b.walls(0, 1, 0, 30, 1, 26, leaves(0))
    b.clear(14, 1, 26, 16, 1, 26)
    for x in (5, 11, 19, 25):
        for z in (5, 12):
            b.oak(x, z, 4, 0 if (x + z) % 2 else 2)
    for i, x in enumerate(range(4, 28, 4)):
        b.put(x, 1, 19, FENCE), b.put(x, 2, 19, planks(2 if i % 2 else 0)), b.put(x, 3, 19, wslab(1))
        b.flowerbed(x, 18, x + 1, 18)
    b.path(14, 14, 16, 26)
    b.clear(14, 1, 18, 16, 1, 18)
    b.path(3, 16, 27, 16)
    b.flowerbed(2, 21, 12, 24), b.flowerbed(18, 21, 28, 24)
    b.table(15, 1, 8), b.chair(14, 1, 8, "w"), b.chair(16, 1, 8, "e")
    for x in (12, 18):
        b.fill(x, 1, 1, x, 4, 1, log(2)), b.fill(x, 1, 4, x, 4, 4, log(2))
    b.hip(12, 1, 18, 4, 5, S_BIRCH, planks(2))
    b.chest(13, 1, 2), b.put(17, 1, 2, (117, 0)), b.put(16, 1, 2, CAULDRON)
    b.goal(13, 2, 17, 3, 1)
    return b


def quarry():
    b = B(29, 24, 29, None)
    b.fill(0, 0, 0, 28, 10, 28, STONE)
    b.fill(0, 9, 0, 28, 9, 28, DIRT)
    b.fill(0, 10, 0, 28, 10, 28, GRASS)
    for i in range(9):
        k = 2 + i
        b.clear(k, 10 - i, k, 28 - k, 10 - i, 28 - k)
    for x, y, z in ((3, 8, 9), (25, 7, 18), (9, 4, 7), (20, 5, 22), (12, 2, 9), (18, 3, 19), (6, 6, 22), (22, 6, 5)):
        for dx in (0, 1):
            if b.get(x + dx, y, z) != AIR:
                b.set(x + dx, y, z, (16, 0) if (x + z) % 2 else (15, 0))
    # access ramp down the north side
    b.clear(0, 1, 0, 1, 15, 0) if False else None
    for i in range(9):
        x = 6 + i
        b.clear(x, 11 - i, 2, x, 14 - i, 3)
        b.fill(x, 1, 2, x, 9 - i, 3, STONE)
        b.fill(x, 10 - i, 2, x, 10 - i, 3, stair(S_COB, "w"))
    b.fill(5, 10, 2, 5, 10, 3, COBBLE)
    b.goal(12, 12, 16, 16, 2)
    b.entry = (11,)
    for x, z in ((12, 12), (16, 16)):
        b.lamp(x, 2, z, 2)
    b.chest(14, 2, 12), b.put(15, 2, 12, CRAFT), b.furnace(13, 2, 12)
    # derrick on the rim
    b.fill(24, 11, 24, 24, 20, 24, log(1))
    b.fill(14, 20, 24, 27, 20, 24, planks(1))
    b.fill(27, 18, 23, 27, 19, 25, COBBLE)
    b.fill(15, 12, 24, 15, 19, 24, FENCE), b.fill(15, 11, 24, 15, 11, 24, AIR)
    b.clear(0, 1, 27, 0, 0, 27)
    for x in range(2, 27, 2):
        b.put(x, 11, 27, FENCE)
    return b


def pumpkin_melon():
    b = B(27, 12, 27, DIRT)
    b.walls(0, 0, 0, 26, 0, 26, GRASS)
    for z in range(2, 24, 3):
        fruit, stem = (PUMPKIN, (104, 7)) if (z // 3) % 2 else (MELON, (105, 7))
        for x in range(2, 25):
            b.set(x, 0, z, FARM), b.set(x, 1, z, stem)
            b.set(x, 0, z + 1, DIRT)
            if x % 2 == z % 2:
                b.set(x, 1, z + 1, fruit)
            b.set(x, 0, z + 2, WATER if (z // 3) % 2 == 0 else GRASS)
    b.path(12, 1, 14, 26, planks(1))
    b.clear(12, 1, 1, 14, 2, 25)
    b.walls(1, 1, 1, 25, 1, 25, FENCE)
    b.clear(12, 1, 25, 14, 1, 25)
    for x in (11, 15):
        for z in range(4, 24, 8):
            b.fill(x, 0, z, x, 0, z, planks(1))
            b.lamp(x, 1, z, 2)
    for x, z in ((6, 26), (20, 26)):
        b.set(x, 1, z, PUMPKIN), b.set(x + 1, 1, z, PUMPKIN), b.set(x, 2, z, JACK)
    b.goal(12, 2, 14, 24, 1)
    return b


def nether_wart():
    b = B(23, 14, 27, NETHERRACK)
    b.shell(3, 3, 19, 20, 0, 6, NBRICK, NBRICK, light=False)
    for z in (6, 10, 14, 18):
        for x in (3, 19):
            b.fill(x, 2, z, x, 4, z, NFENCE)
        b.fill(3, 1, z - 2, 3, 6, z - 2, OBSIDIAN), b.fill(19, 1, z - 2, 19, 6, z - 2, OBSIDIAN)
    for x0 in (5, 13):
        b.fill(x0, 0, 5, x0 + 4, 0, 17, SOUL)
        for x in range(x0, x0 + 5):
            for z in range(5, 18):
                b.set(x, 1, z, WART)
    b.door(11, 1, 20, "s", step=None)
    b.gable(3, 3, 19, 20, 7, S_NB, NBRICK, NBRICK, axis="z")
    for z in (6, 11, 16):
        b.hang(11, 10, z, 3, NFENCE)
    for x in (5, 6, 7):
        b.put(x, 1, 19, (117, 0))
    b.chest(15, 1, 19, "n"), b.chest(16, 1, 19, "n"), b.put(17, 1, 19, CAULDRON)
    b.path(11, 21, 11, 26, NBRICK)
    for x in (9, 13):
        b.lamp(x, 1, 23, 3, NFENCE)
    for x, z in ((1, 23), (20, 1), (21, 24)):
        b.fill(x, 1, z, x + 1, 2, z + 1, (87, 0))
    return b


def water_mill():
    b = B(29, 22, 23)
    b.fill(2, 0, 0, 7, 0, 22, WATER)
    shack(b, 9, 6, 21, 16, COBBLE, S_DARK, planks(5), "s", h=8, post=log(1), axis="z")
    b.fill(10, 4, 7, 20, 4, 15, planks(1))
    b.windows(9, 6, 21, 16, 2, "ne", 4)
    b.windows(9, 6, 21, 16, 6, "nse", 3)
    b.flight(20, 0, 14, "n", 4, S_OAK)
    b.goal(10, 7, 19, 15, 5)
    cy, cz = 6, 11
    for a in range(0, 360, 6):
        y, z = cy + round(5 * math.sin(math.radians(a))), cz + round(5 * math.cos(math.radians(a)))
        b.fill(6, y, z, 7, y, z, planks(1))
    for d in range(-4, 5):
        b.set(6, cy + d, cz, planks(5)), b.set(6, cy, cz + d, planks(5))
        b.set(7, cy + d, cz + d, FENCE), b.set(7, cy + d, cz - d, FENCE)
    b.fill(6, cy, cz, 9, cy, cz, log(1, "x"))
    b.fill(11, 1, 8, 12, 2, 9, COBBLE), b.put(11, 3, 9, slab(0))
    for x in (14, 15, 16):
        b.furnace(x, 1, 7)
    b.put(17, 1, 7, CRAFT)
    for x, z in ((10, 7), (11, 7), (10, 8)):
        b.put(x, 5, z, HAY)
    b.chest(19, 5, 7, "s"), b.chest(18, 5, 7, "s")
    b.path(15, 17, 15, 22)
    b.walls(22, 1, 6, 27, 1, 16, FENCE)
    crops(b, 23, 7, 26, 15, WHEAT)
    b.clear(22, 1, 11, 22, 1, 11)
    b.plants(0, 0, 28, 22)
    b.oak(25, 20, 4), b.spruce(12, 2, 7)
    return b


def mob_tower():
    b = B(19, 32, 19)
    b.flows = True
    for x in (5, 13):
        for z in (5, 13):
            b.fill(x, 1, z, x, 17, z, SBRICK)
    b.fill(8, 2, 8, 10, 17, 10, COBBLE)
    b.clear(9, 2, 9, 9, 18, 9)
    b.shell(6, 6, 12, 12, 0, 4, SBRICK, COBBLE, goal=True, light=False)
    b.fill(8, 2, 8, 10, 4, 10, AIR)
    b.door(9, 1, 12, "s")
    b.chest(7, 1, 7), b.chest(8, 1, 7), b.put(9, 1, 9, (154, 0)), b.set(11, 3, 9, GLOW)
    for y in (18, 24):
        b.shell(2, 2, 16, 16, y, 4, COBBLE, COBBLE, goal=False, light=False)
        for x in range(3, 16):
            b.set(x, y, 9, WATER if x != 9 else AIR)
        for z in range(3, 16):
            b.set(9, y, z, WATER if z != 9 else AIR)
        b.walls(2, y, 2, 16, y, 16, SBRICK)
    b.flat(2, 2, 16, 16, 29, SBRICK, parapet=slab(3))
    b.fill(9, 1, 5, 9, 29, 5, SBRICK)
    b.fill(9, 1, 4, 9, 29, 4, (65, FACE["n"]))
    b.clear(9, 29, 4, 9, 31, 4)
    b.path(9, 13, 9, 18)
    b.plants(0, 0, 18, 18)
    return b


def cactus_farm():
    b = B(27, 12, 23, SANDSTONE)
    for x in range(3, 16, 2):
        for z in range(3 + (x // 2) % 2, 20, 2):
            b.set(x, 0, z, SAND)
            for y in range(1, 2 + (x + z) % 3):
                b.set(x, y, z, CACTUS)
    b.walls(1, 1, 1, 17, 1, 21, slab(1))
    b.clear(17, 1, 11, 17, 1, 11)
    b.shell(19, 6, 25, 16, 0, 4, CUT_SAND if False else (24, 1), planks(2))
    b.door(19, 1, 11, "w")
    b.windows(19, 6, 25, 16, 2, "nse", 3, tall=1)
    b.flat(19, 6, 25, 16, 5, (24, 2), parapet=slab(1))
    b.storage(20, 7, 24, 15, 1)
    for k in range(4):
        b.fill(19 + k, 4 - k // 2, 17 + k, 25 - k, 4 - k // 2, 17 + k, wool(1 if k % 2 else 0))
    b.fill(20, 1, 20, 20, 3, 20, FENCE), b.fill(24, 1, 20, 24, 3, 20, FENCE)
    b.walls(20, 1, 1, 23, 1, 4, SANDSTONE)
    b.fill(21, 0, 2, 22, 0, 3, WATER)
    b.path(18, 1, 18, 22, SAND)
    return b


def sheep_dyeworks():
    b = B(33, 14, 27)
    cols = (14, 1, 4, 5, 9, 11, 10, 0)
    for i, c in enumerate(cols):
        x0, z0 = 1 + (i % 4) * 8, 2 + (i // 4) * 13
        pen(b, x0, z0, x0 + 6, z0 + 7, None, "s" if i < 4 else "n")
        zb = z0 if i < 4 else z0 + 7
        for x in (x0, x0 + 6):
            b.fill(x, 1, zb, x, 3, zb, log(0))
        b.fill(x0, 4, zb, x0 + 6, 4, zb, wool(c))
        b.fill(x0 + 1, 5, zb, x0 + 5, 5, zb, wool(c))
        trough(b, x0 + 1, z0 + 1 if i < 4 else z0 + 6)
    b.path(0, 11, 32, 13, GRAVEL)
    for x in (8, 16, 24):
        b.lamp(x, 1, 12) if False else b.lamp(x, 1, 11)
    b.plants(0, 0, 32, 26)
    return b


def rail_station():
    b = B(41, 16, 23, GRASS)
    for z in (15, 18):
        b.path(0, z - 1, 40, z + 1, GRAVEL)
        for x in range(41):
            b.set(x, 1, z, (66, 1))
    b.fill(4, 1, 10, 36, 1, 13, SBRICK)
    for x in range(6, 36, 6):
        b.fill(x, 2, 12, x, 4, 12, log(1))
    b.fill(5, 5, 10, 35, 5, 13, wslab(1))
    for x in range(9, 34, 6):
        b.chair(x, 2, 11, "n", S_SPRUCE), b.chair(x + 1, 2, 11, "n", S_SPRUCE)
        b.set(x + 3, 5, 12, GLOW)
    b.shell(12, 3, 28, 9, 1, 4, BRICK, planks(1), goal=False, light=False)
    b.fill(12, 1, 3, 28, 1, 9, planks(1))
    b.windows(12, 3, 28, 9, 3, "nswe", 3, tall=2, sill=S_SPRUCE)
    b.door(20, 2, 9, "s"), b.door(20, 2, 3, "n")
    b.gable(12, 3, 28, 9, 6, S_DARK, planks(5), BRICK)
    for x in (14, 15, 16):
        b.chair(x, 2, 4, "n", S_SPRUCE)
    b.table(25, 2, 5), b.chair(26, 2, 5, "e"), b.chest(27, 2, 8, "w"), b.shelf(23, 2, 4, 27, 4, 2)
    for x in (19, 20, 21):
        b.set(x, 1, 2, stair(S_SB, "s"))
    for x in (3,):
        b.fill(x, 1, 10, x, 1, 13, stair(S_SB, "e"))
        b.fill(37, 1, 10, 37, 1, 13, stair(S_SB, "w"))
    b.goal(13, 4, 27, 8, 2)
    b.goal(4, 10, 36, 11, 2)
    b.path(20, 0, 20, 2)
    for x in (6, 34):
        b.oak(x, 4, 5)
    b.plants(0, 0, 40, 9)
    return b


def campsite():
    b = B(29, 13, 29)
    for x0, z0, c in ((3, 4, 14), (20, 4, 11), (3, 19, 13)):
        for i in range(4):
            b.fill(x0 + i, 1 + i, z0, x0 + i, 1 + i, z0 + 6, wool(c))
            b.fill(x0 + 6 - i, 1 + i, z0, x0 + 6 - i, 1 + i, z0 + 6, wool(c))
        b.fill(x0 + 1, 1, z0, x0 + 5, 2, z0, wool(c)), b.set(x0 + 3, 3, z0, wool(c))
        b.bed(x0 + 2, 1, z0 + 2, "n"), b.bed(x0 + 4, 1, z0 + 2, "n")
        b.chest(x0 + 3, 1, z0 + 1)
        b.goal(x0 + 2, z0 + 4, x0 + 4, z0 + 5, 1)
    b.disc(14, 0, 14, 4, DIRT)
    b.set(14, 0, 14, NETHERRACK), b.set(14, 1, 14, (51, 0))
    for dx, dz, ax in ((-3, 0, "z"), (3, 0, "z"), (0, -3, "x"), (0, 3, "x")):
        for k in (-1, 0, 1):
            b.put(14 + dx + (k if ax == "x" else 0), 1, 14 + dz + (k if ax == "z" else 0), log(1, ax))
    b.pond(19, 18, 27, 26)
    b.fill(19, 0, 22, 23, 0, 22, planks(1))
    for x, z in ((1, 1), (13, 2), (27, 14), (1, 15), (13, 26), (27, 1)):
        b.spruce(x, z, 7 + (x + z) % 3)
    b.path(14, 18, 14, 28, DIRT)
    b.plants(0, 0, 28, 28, 0.15)
    return b


def village_wells():
    """Irrigation hub: aqueduct on arches feeding a cistern and garden plots."""
    b = B(35, 16, 23)
    for x in range(2, 30, 6):
        b.fill(x, 1, 4, x + 1, 6, 6, SBRICK)
        for k in range(4):
            if x + 2 + k < 32:
                b.set(x + 2 + k, 6 if k in (1, 2) else 5, 4, SBRICK)
                b.set(x + 2 + k, 6 if k in (1, 2) else 5, 5, SBRICK)
                b.set(x + 2 + k, 6 if k in (1, 2) else 5, 6, SBRICK)
    b.fill(2, 7, 4, 31, 7, 6, SBRICK)
    b.fill(2, 8, 4, 31, 8, 4, slab(5)), b.fill(2, 8, 6, 31, 8, 6, slab(5))
    b.fill(2, 8, 5, 31, 8, 5, WATER), b.set(1, 8, 5, SBRICK)
    for z in (4, 5, 6):
        b.set(32, 8, z, SBRICK), b.set(32, 7, z, SBRICK)
    b.walls(30, 1, 7, 34, 2, 11, SBRICK)
    b.fill(31, 1, 8, 33, 1, 10, WATER)
    b.fill(32, 3, 7, 32, 6, 7, WATER) if False else None
    for x0 in (3, 12, 21):
        b.walls(x0, 0, 11, x0 + 7, 0, 19, log(0, "x"))
        crops(b, x0 + 1, 12, x0 + 6, 18, (WHEAT, CARROT, POTATO)[(x0 // 9) % 3])
        b.lamp(x0, 1, 20)
    b.path(0, 9, 29, 9, GRAVEL), b.path(0, 21, 34, 21, GRAVEL)
    b.plants(0, 0, 34, 22)
    b.goal(2, 8, 28, 10, 1)
    return b


def fort_storage():
    """Public sorting storehouse: labelled wool aisles with chest walls."""
    b = B(27, 14, 23, COBBLE)
    b.shell(3, 3, 23, 18, 0, 5, planks(1), planks(0), log(0), light=False)
    for x in (8, 13, 18):
        b.fill(x, 1, 3, x, 5, 3, log(0)), b.fill(x, 1, 18, x, 5, 18, log(0))
    for i, x in enumerate((4, 9, 14, 19)):
        c = (14, 4, 5, 11)[i]
        for z in range(5, 15):
            b.set(x, 1, z, (54, FACE["e"])), b.set(x, 2, z, wool(c)), b.set(x, 3, z, (54, FACE["e"]))
        b.fill(x + 1, 0, 5, x + 2, 0, 14, wool(c))
    b.door(13, 1, 18, "s"), b.door(12, 1, 18, "s")
    b.windows(3, 3, 23, 18, 3, "we", 3, tall=2)
    b.hip(3, 3, 23, 18, 6, S_SPRUCE, planks(1))
    for x in (7, 13, 19):
        for z in (7, 13):
            b.hang(x, 9 if x == 13 else 7, z, 1 if x != 13 else 3)
    b.put(5, 1, 17, CRAFT), b.furnace(6, 1, 17, "n"), b.put(7, 1, 17, (145, 0))
    b.put(21, 1, 17, (130, 2)), b.put(20, 1, 17, (116, 0))
    b.path(12, 19, 13, 22, GRAVEL)
    return b


def lumber_mill():
    b = B(33, 18, 23)
    b.path(2, 2, 22, 14, planks(1))
    for x in (2, 8, 15, 22):
        for z in (2, 14):
            b.fill(x, 1, z, x, 5, z, log(0))
    b.gable(2, 2, 22, 14, 6, S_SPRUCE, planks(1), planks(0))
    b.fill(6, 1, 8, 18, 1, 8, log(2, "x"))
    b.fill(6, 1, 7, 18, 1, 7, slab(0)), b.fill(12, 2, 8, 12, 3, 8, IRONBARS)
    for x in (4, 5, 6):
        b.put(x, 1, 3, CRAFT if x == 4 else planks(x - 4))
    for x in range(10, 21, 2):
        b.put(x, 1, 3, planks(0)), b.put(x, 2, 3, planks(0)), b.put(x, 3, 3, planks(0))
    b.set(8, 5, 8, GLOW), b.set(16, 5, 8, GLOW)
    b.fill(8, 6, 8, 16, 6, 8, planks(1))
    for y, n in ((1, 4), (2, 3), (3, 2), (4, 1)):
        for k in range(n):
            z = 4 + (4 - n) + k * 2
            b.fill(25, y, z, 31, y, z, log((y % 2), "x"))
    b.fill(2, 0, 17, 30, 0, 21, WATER)
    b.fill(5, 0, 19, 12, 0, 19, log(0, "x")), b.fill(16, 0, 20, 24, 0, 20, log(1, "x"))
    b.fill(14, 0, 15, 15, 0, 19, planks(1))
    b.oak(30, 2, 5)
    b.goal(3, 3, 21, 13, 1)
    b.plants(0, 0, 32, 16)
    return b


BUILDS = [
    ("Velyka klunia - gambrel barn", big_barn), ("Terasy - terraced fields", wheat_terraces),
    ("Ferma tvaryn - animal pens", animal_farm), ("Hrybnyi budynok - mushroom farm", mushroom_house),
    ("Rybne hospodarstvo - fish ponds", fish_farm), ("Lisorozsadnyk - tree farm", tree_farm),
    ("Pasika z sadom - apiary orchard", apiary_orchard), ("Karier - stepped quarry", quarry),
    ("Harbuzove pole - pumpkin and melon", pumpkin_melon), ("Nezherska ferma - wart greenhouse", nether_wart),
    ("Vodianyi mlyn - water mill", water_mill), ("Ferma mobiv - mob tower", mob_tower),
    ("Kaktusova ferma - cactus yard", cactus_farm), ("Koshary z vovnoiu - dyed sheep pens", sheep_dyeworks),
    ("Zaliznychna stantsiia - rail station", rail_station), ("Tabir - campsite", campsite),
    ("Akveduk z horodom - aqueduct gardens", village_wells), ("Skhovyshche - sorted storehouse", fort_storage),
    ("Lisopylka - sawmill", lumber_mill), ("Dim fermera - farmhouse with porch", None),  # filled in below
]


def farmhouse():
    b = B(27, 18, 27)
    b.shell(5, 4, 17, 13, 0, 4, QUARTZ, planks(2), log(2), base=COBBLE)
    b.windows(5, 4, 17, 13, 2, "nswe", 3, tall=2, sill=S_BIRCH)
    b.door(11, 1, 13, "s")
    b.gable(5, 4, 17, 13, 5, S_NB, NBRICK, QUARTZ)
    # wraparound porch
    b.path(5, 14, 17, 17, planks(0))
    for x in (5, 8, 14, 17):
        b.fill(x, 1, 17, x, 3, 17, FENCE)
    b.fill(5, 4, 14, 17, 4, 17, wslab(2))
    for x in (6, 7, 15, 16):
        b.put(x, 1, 17, FENCE)
    b.chair(7, 1, 14, "n", S_BIRCH), b.chair(15, 1, 14, "n", S_BIRCH), b.table(8, 1, 14)
    b.bedroom(6, 5, 10, 9, 1, 3), b.kitchen(12, 5, 16, 12, 1)
    b.path(11, 18, 11, 26)
    b.walls(19, 1, 3, 25, 1, 15, FENCE)
    crops(b, 20, 4, 24, 14, WHEAT)
    b.clear(19, 1, 9, 19, 1, 9)
    b.walls(19, 1, 18, 25, 3, 24, planks(1)) if False else None
    shack(b, 19, 18, 25, 24, RBARN, S_SPRUCE, planks(1), "w", axis="z")
    b.storage(20, 19, 24, 23, 1)
    b.oak(2, 22, 6), b.flowerbed(2, 5, 3, 12)
    b.plants(0, 0, 26, 26)
    return b


BUILDS[-1] = ("Dim fermera - farmhouse with porch", farmhouse)
