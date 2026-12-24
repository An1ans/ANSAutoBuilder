"""Medieval village and castle: ANS261-ANS280."""
from genlib2 import *

DARKLOG, OAKLOG, SPRUCELOG = log(5), log(0), log(1)


def framed(b, x0, z0, x1, z1, y, h, fill, beam=1, step=3):
    """Timber framing over an existing shell."""
    lg = log(beam)
    b.walls(x0, y + h, z0, x1, y + h, z1, lg)
    for x in range(x0, x1 + 1, step):
        for z in (z0, z1):
            b.fill(x, y + 1, z, x, y + h, z, lg)
    for z in range(z0, z1 + 1, step):
        for x in (x0, x1):
            b.fill(x, y + 1, z, x, y + h, z, lg)


def chimney(b, x, z, y0, y1, block=BRICK):
    b.fill(x, y0, z, x, y1, z, block)
    b.set(x, y1 + 1, z, slab(4))


def turret(b, cx, cz, r, h, wall, roof, door_side=None):
    b.disc(cx, 0, cz, r, COBBLE)
    for y in range(1, h + 1):
        b.disc(cx, y, cz, r - 1, AIR)
        b.disc(cx, y, cz, r, wall, ring=True)
    for y in range(3, h - 1, 4):
        for dx, dz in DIRS.values():
            b.set(cx + dx * r, y, cz + dz * r, IRONBARS)
    b.disc(cx, h, cz, r + 1, wall, ring=True)
    b.cone(cx, h + 1, cz, r + 1, roof)
    if door_side:
        dx, dz = DIRS[door_side]
        b.door(cx + dx * r, 1, cz + dz * r, door_side)
        b.goal(cx - 1, cz - 1, cx + 1, cz + 1, 1)


def blacksmith():
    b = B(21, 16, 16)
    b.shell(2, 2, 11, 10, 0, 4, COBBLE, planks(1), DARKLOG)
    b.windows(2, 2, 11, 10, 2, "nsw", 3, tall=2, sill=S_SPRUCE)
    b.door(8, 1, 10, "s", canopy=wslab(1, True))
    b.gable(2, 2, 11, 10, 5, S_DARK, planks(5), planks(0))
    b.bedroom(3, 3, 10, 9, 1, 12)
    b.chest(3, 1, 9, "e")
    # open forge under a lean-to
    b.path(12, 2, 18, 11, SBRICK)
    for x, z in ((18, 2), (18, 10), (14, 10)):
        b.fill(x, 1, z, x, 3, z, FENCE)
    for i, x in enumerate(range(12, 20)):
        b.fill(x, 5 - i // 3, 2, x, 5 - i // 3, 10, wslab(5))
    b.walls(14, 1, 2, 17, 1, 4, BRICK)
    b.fill(15, 0, 3, 16, 0, 3, NETHERRACK)
    b.fill(15, 1, 3, 16, 1, 3, (10, 0))
    chimney(b, 15, 2, 2, 11)
    chimney(b, 16, 2, 2, 11)
    for x in (13, 14, 15):
        b.furnace(x, 1, 6, "s")
    b.put(17, 1, 7, (145, 1))
    b.put(12, 1, 9, CAULDRON)
    b.put(17, 1, 9, (154, 0))
    b.goal(12, 7, 17, 9, 1)
    b.path(8, 11, 9, 15)
    b.oak(3, 13, 4)
    b.plants(0, 11, 20, 15)
    b.lamp(11, 1, 13)
    return b


def inn():
    b = B(27, 22, 24)
    # main wing and side wing forming an L
    b.shell(3, 3, 22, 11, 0, 4, COBBLE, planks(1), DARKLOG)
    b.shell(3, 11, 11, 19, 0, 4, COBBLE, planks(1), DARKLOG)
    b.clear(5, 1, 11, 9, 3, 11)
    for x0, z0, x1, z1 in ((3, 3, 22, 11), (3, 11, 11, 19)):
        b.shell(x0, z0, x1, z1, 4, 4, hclay(0), planks(0), goal=True)
        framed(b, x0, z0, x1, z1, 4, 4, hclay(0))
    b.windows(3, 3, 22, 11, 2, "new", 4, sill=S_SPRUCE)
    b.windows(3, 3, 22, 11, 6, "nsew", 3, tall=1, sill=S_SPRUCE, start=1)
    b.windows(3, 11, 11, 19, 2, "swe", 4)
    b.windows(3, 11, 11, 19, 6, "sw", 3, tall=1, sill=S_SPRUCE, start=1)
    b.door(17, 1, 11, "s", canopy=wslab(5, True))
    b.door(11, 1, 15, "e")
    b.gable(3, 3, 22, 11, 9, S_DARK, planks(5), hclay(0))
    b.gable(3, 11, 11, 19, 9, S_DARK, planks(5), hclay(0), axis="z", over=1)
    # common room
    b.dining(10, 4, 21, 10, 1)
    for x in range(4, 9):
        b.put(x, 1, 6, planks(5))
    b.shelf(4, 1, 4, 6, 4, 3)
    b.furnace(8, 1, 4)
    b.put(9, 1, 4, (117, 0))
    b.kitchen(4, 13, 10, 18, 1)
    b.flight(21, 0, 4, "w", 4, S_SPRUCE, under=planks(1))
    # guest rooms
    for x in (8, 13):
        b.fill(x, 5, 4, x, 8, 10, planks(0))
        b.clear(x, 5, 8, x, 6, 8)
    b.bedroom(4, 4, 7, 10, 5, 14)
    b.bedroom(9, 4, 12, 10, 5, 11)
    b.bed(14, 5, 10, "n") if False else b.bed(15, 5, 9, "n")
    b.chest(14, 5, 10, "n")
    b.clear(5, 5, 11, 9, 7, 11)
    b.bedroom(4, 13, 10, 18, 5, 13)
    chimney(b, 4, 5, 9, 17)
    b.path(17, 12, 18, 23)
    b.hang(19, 4, 12, 1)
    b.table(15, 1, 15)
    b.chair(14, 1, 15, "w")
    b.chair(16, 1, 15, "e")
    b.lamp(20, 1, 17)
    b.oak(23, 19, 5)
    b.plants(0, 12, 26, 23)
    return b


def church():
    b = B(21, 34, 33)
    b.shell(4, 3, 16, 25, 0, 8, SBRICK, planks(1), goal=True)
    b.windows(4, 3, 16, 25, 3, "we", 4, glaze=pane(11), tall=4)
    for z in range(3, 26, 4):
        for x, f in ((3, "e"), (17, "w")):
            b.fill(x, 1, z, x, 6, z, SBRICK)
            b.set(x, 7, z, stair(S_SB, f))
    b.gable(4, 3, 16, 25, 9, S_DARK, planks(5), SBRICK, axis="z")
    # rose window
    for x, y in ((10, 8), (9, 7), (10, 7), (11, 7), (10, 6), (10, 10), (9, 9), (11, 9), (10, 9)):
        b.set(x, y + 1, 3, glass(14 if (x + y) % 2 else 4))
    b.path(8, 4, 12, 24, carpet(14), y=1)
    for z in range(9, 22, 2):
        for x in (5, 6, 7, 13, 14, 15):
            b.chair(x, 1, z, "s", S_SPRUCE)
    b.fill(7, 1, 4, 13, 1, 6, QUARTZ)
    b.clear(9, 1, 6, 11, 1, 6)
    b.path(9, 6, 11, 6, stair(S_QUARTZ, "n"), y=1)
    b.put(10, 2, 4, (116, 0))
    for x in (8, 12):
        b.lamp(x, 2, 4, 2)
    b.shelf(5, 1, 4, 6, 4, 2)
    for z in (9, 15, 21):
        b.hang(10, 12, z, 3, IRONBARS)
    # bell tower over the entrance
    b.shell(7, 25, 13, 31, 0, 18, SBRICK, SBRICK, post=CSBRICK, goal=False, light=False)
    b.door(10, 1, 31, "s", frame=CSBRICK)
    b.door(10, 1, 25, "s")
    b.goal(8, 26, 12, 30, 1)
    b.fill(8, 14, 26, 12, 14, 30, planks(1))
    b.fill(8, 1, 27, 8, 14, 27, (65, FACE["e"]))
    for x, z in ((10, 25), (10, 31), (7, 28), (13, 28)):
        b.clear(x, 15, z, x, 17, z)
        b.set(x, 8, z, glass(4))
    b.set(10, 17, 28, GOLD)
    b.set(10, 18, 28, FENCE)
    b.hip(7, 25, 13, 31, 19, S_DARK, planks(5))
    b.fill(10, 23, 28, 10, 26, 28, FENCE)
    b.set(9, 25, 28, FENCE)
    b.set(11, 25, 28, FENCE)
    b.path(9, 32, 11, 32)
    for z in (6, 12, 18):
        for x in (1, 19):
            b.put(x, 1, z, MWALL)
    b.plants(0, 0, 20, 32)
    return b


def keep():
    b = B(31, 32, 31)
    b.walls(1, 0, 1, 29, 0, 29, COBBLE)
    for a in (1, 2):
        b.walls(a, 0, a, 30 - a, 0, 30 - a, WATER)
    b.path(14, 1, 16, 30, planks(1))
    b.shell(7, 7, 23, 23, 0, 6, SBRICK, COBBLE, post=CSBRICK)
    b.windows(7, 7, 23, 23, 3, "nsew", 4, glaze=IRONBARS)
    b.shell(7, 7, 23, 23, 6, 6, SBRICK, planks(1), post=CSBRICK)
    b.windows(7, 7, 23, 23, 8, "nsew", 3, tall=3)
    b.walls(7, 6, 7, 23, 6, 23, CSBRICK)
    b.flat(7, 7, 23, 23, 13, planks(5), edge=stair(S_SB, "s", True), parapet=SBRICK, merlon=True)
    b.door(15, 1, 23, "s", frame=CSBRICK)
    # great hall below, lord's chambers above
    b.dining(9, 9, 21, 19, 1)
    b.rug(14, 9, 16, 22, 1, 14, 4)
    b.put(15, 1, 9, stair(S_QUARTZ, "n"))
    for x in (12, 18):
        b.fill(x, 1, 8, x, 5, 8, wool(14))
    b.kitchen(8, 19, 13, 22, 1)
    b.fill(15, 7, 8, 15, 12, 17, planks(0))
    b.clear(15, 7, 13, 15, 8, 13)
    b.bedroom(8, 8, 14, 16, 7, 10)
    b.study(16, 8, 22, 16, 7)
    b.storage(9, 18, 14, 22, 7)
    b.flight(21, 0, 15, "s", 6, S_SB, under=SBRICK)
    b.flight(12, 6, 17, "n", 7, S_SPRUCE)
    b.goal(8, 8, 22, 22, 14)
    for x in (7, 23):
        for z in (7, 23):
            b.disc(x, 0, z, 3, COBBLE)
            b.cyl(x, 1, z, 3, 17, SBRICK)
            for y in range(4, 15, 5):
                b.set(x + (-3 if x == 7 else 3), y, z, IRONBARS)
            b.disc(x, 17, z, 4, CSBRICK, ring=True)
            b.cone(x, 18, z, 4, hclay(14))
    return b


def gatehouse():
    b = B(33, 22, 15)
    b.path(14, 0, 18, 14, GRAVEL)
    for x0, x1 in ((0, 9), (23, 32)):
        b.fill(x0, 1, 5, x1, 6, 9, SBRICK)
        b.flat(x0, 5, x1, 9, 7, SBRICK, parapet=SBRICK)
        for x in range(x0, x1 + 1, 2):
            b.set(x, 9, 9, SBRICK)
    for cx in (11, 21):
        turret(b, cx, 7, 3, 13, SBRICK, planks(5), "n")
    b.fill(14, 6, 5, 18, 10, 9, SBRICK)
    b.fill(14, 5, 5, 14, 5, 9, stair(S_SB, "w", True))
    b.fill(18, 5, 5, 18, 5, 9, stair(S_SB, "e", True))
    b.clear(15, 7, 6, 17, 9, 8)
    for x in (15, 16, 17):
        b.set(x, 5, 9, IRONBARS)
        b.set(x, 4, 9, IRONBARS)
        b.set(x, 8, 9, IRONBARS)
    b.flat(14, 5, 18, 9, 11, planks(1), parapet=SBRICK, merlon=True)
    for x in (13, 19):
        b.fill(x, 4, 11, x, 8, 11, wool(14))
        b.fill(x, 9, 11, x, 9, 11, FENCE)
        b.lamp(x, 1, 12, 2, MWALL)
    b.goal(14, 0, 18, 14, 1)
    b.plants(0, 0, 8, 3)
    b.plants(24, 11, 32, 14)
    return b


def windmill():
    b = B(23, 34, 21)
    c, cz = 11, 9
    b.disc(c, 0, cz, 6, COBBLE)
    for y in range(1, 17):
        r = 6 - y // 6
        b.disc(c, y, cz, r, COBBLE if y < 5 else hclay(0), ring=True)
        if y in (6, 11):
            b.disc(c, y, cz, r - 1, planks(1))
    for y in (3, 8, 13):
        r = 6 - y // 6
        for dx, dz in ((r, 0), (-r, 0)):
            b.set(c + dx, y, cz + dz, PANE)
    b.door(c, 1, cz + 6, "s")
    b.fill(c, 1, cz - 5, c, 11, cz - 5, planks(1))
    b.fill(c, 1, cz - 4, c, 11, cz - 4, (65, 3))
    b.goal(c - 3, cz - 2, c + 3, cz + 3, 1)
    b.goal(c - 2, cz - 2, c + 2, cz + 2, 7)
    b.storage(c - 3, cz - 3, c + 3, cz + 2, 1)
    b.disc(c, 17, cz, 5, planks(5), ring=True)
    b.cone(c, 18, cz, 5, planks(1))
    hub, z = 15, cz + 7
    b.fill(c, hub, cz + 4, c, hub, z, log(1, "z"))
    for dx, dy in ((1, 1), (-1, -1), (1, -1), (-1, 1)):
        for i in range(1, 11):
            b.set(c + dx * i, hub + dy * i, z, planks(1))
            if i > 2:
                b.set(c + dx * i - (dx if dx == dy else 0), hub + dy * i - (0 if dx == dy else dy), z, wool(0))
                b.set(c + dx * i - (dx if dx == dy else 0) * 2, hub + dy * i - (0 if dx == dy else dy * 2), z, wool(0))
    b.set(c, hub, z, planks(5))
    b.path(c, cz + 7, c, 20)
    for x in (2, 3, 19, 20):
        for k in (15, 16, 17):
            b.put(x, 1, k, HAY)
    b.plants(0, 0, 22, 20)
    return b


def market():
    b = B(25, 10, 25, COBBLE)
    for x in range(0, 25):
        for z in range(0, 25):
            if (x * 7 + z * 5) % 9 == 0:
                b.set(x, 0, z, GRAVEL)
    goods = ((HAY, MELON), (PUMPKIN, HAY), (BOOKS, CRAFT), ((35, 4), (35, 11)), (MELON, PUMPKIN), ((47, 0), (54, 3)),
             ((5, 1), CAULDRON), (HAY, (5, 0)))
    spots = ((2, 2), (10, 2), (18, 2), (2, 10), (18, 10), (2, 18), (10, 18), (18, 18))
    for n, ((x, z), (g1, g2)) in enumerate(zip(spots, goods)):
        col = (14, 11, 13, 4, 1, 10, 9, 14)[n]
        for px in (x, x + 4):
            for pz in (z, z + 3):
                b.fill(px, 1, pz, px, 3, pz, FENCE)
        for i in range(5):
            b.fill(x + i, 4, z - 1, x + i, 4, z + 4, wool(col if i % 2 == 0 else 0))
            b.set(x + i, 5, z + 1, wool(col if i % 2 == 0 else 0))
            b.set(x + i, 5, z + 2, wool(col if i % 2 == 0 else 0))
        b.fill(x + 1, 1, z + 3, x + 3, 1, z + 3, planks(1))
        b.put(x + 1, 2, z + 3, (72, 0))
        b.put(x + 1, 1, z, g1)
        b.put(x + 2, 1, z, g2)
        b.put(x + 3, 1, z, g1)
        b.put(x + 1, 2, z, g2 if g2[0] != 54 else (140, 0))
    # central well
    b.walls(11, 1, 11, 13, 1, 13, SBRICK)
    b.fill(12, 0, 12, 12, 1, 12, WATER)
    for x in (11, 13):
        for z in (11, 13):
            b.fill(x, 2, z, x, 3, z, FENCE)
    b.hip(11, 11, 13, 13, 4, S_SPRUCE, planks(1))
    for x, z in ((8, 8), (16, 8), (8, 16), (16, 16)):
        b.lamp(x, 1, z, 3, MWALL)
    b.goal(7, 7, 17, 17, 1)
    return b


def bakery():
    b = B(17, 18, 16)
    b.shell(3, 3, 13, 10, 0, 4, BRICK, planks(0), DARKLOG, base=COBBLE)
    b.shell(3, 3, 13, 10, 4, 3, hclay(4), planks(1))
    framed(b, 3, 3, 13, 10, 4, 3, hclay(4), 5, 5)
    b.windows(3, 3, 13, 10, 2, "s", 2, tall=2)
    b.windows(3, 3, 13, 10, 2, "we", 3)
    b.windows(3, 3, 13, 10, 5, "nsew", 3, tall=2, sill=S_DARK)
    b.door(8, 1, 10, "s")
    for x in range(3, 14):
        b.set(x, 4, 11, wool(14 if x % 2 else 0))
        b.set(x, 3, 12, wool(14 if x % 2 else 0))
    b.gable(3, 3, 13, 10, 8, S_BRICK, slab(4), hclay(4))
    for x in (4, 5, 6):
        b.fill(x, 1, 3, x, 2, 3, BRICK)
        b.furnace(x, 1, 4, "s")
    chimney(b, 4, 4, 8, 14)
    for x in range(4, 11):
        if x != 8:
            b.put(x, 1, 8, planks(1))
    b.put(5, 2, 8, (92, 0))
    b.put(9, 2, 8, (92, 0))
    b.put(4, 1, 6, HAY)
    b.put(4, 1, 7, HAY)
    b.flight(12, 0, 8, "n", 4, S_OAK)
    b.bedroom(4, 4, 10, 9, 5, 1)
    b.path(8, 11, 8, 15)
    for x in (3, 4, 5, 11, 12, 13):
        b.put(x, 1, 13, HAY if x < 8 else PUMPKIN)
    b.lamp(10, 1, 14)
    b.plants(0, 11, 16, 15)
    return b


def library():
    b = B(23, 22, 19)
    b.shell(3, 3, 19, 14, 0, 9, SBRICK, planks(5), post=QPILLAR)
    for x in range(3, 20, 4):
        b.fill(x, 1, 3, x, 9, 3, CSBRICK)
        b.fill(x, 1, 14, x, 9, 14, CSBRICK)
    b.windows(3, 3, 19, 14, 2, "ns", 4, tall=3)
    b.windows(3, 3, 19, 14, 7, "nsew", 4, tall=2)
    # gallery floor around an open centre
    b.fill(4, 5, 4, 18, 5, 13, planks(1))
    b.clear(8, 5, 7, 14, 5, 13)
    for x in range(8, 15):
        b.set(x, 6, 6, FENCE)
    for z in range(7, 14):
        b.set(7, 6, z, FENCE)
        b.set(15, 6, z, FENCE)
    b.goal(4, 4, 18, 5, 6)
    b.door(11, 1, 14, "s", frame=QCHIS)
    for x in (5, 8, 14, 16):
        b.shelf(x, 1, 4, x, 7, 4)
    b.shelf(4, 6, 4, 18, 4, 3)
    b.table(11, 1, 9)
    b.chair(10, 1, 9, "w")
    b.chair(12, 1, 9, "e")
    b.put(11, 1, 5, (116, 0))
    b.rug(9, 8, 13, 12, 1, 14, 4)
    b.flight(18, 0, 7, "s", 5, S_DARK, under=planks(5))
    b.hip(3, 3, 19, 14, 10, S_SB, SBRICK, over=1)
    b.path(10, 15, 12, 18, SBRICK)
    for x in (8, 14):
        b.lamp(x, 1, 16, 3, MWALL)
        b.oak(x - 5 if x < 11 else x + 5, 17, 4, 2)
    b.plants(0, 15, 22, 18)
    return b


def stables():
    b = B(29, 14, 21)
    b.path(3, 2, 25, 8, DIRT)
    b.shell(3, 2, 25, 8, 0, 4, planks(1), None, goal=False, light=False)
    b.path(4, 3, 24, 7, HAY)
    b.path(4, 6, 24, 7, COBBLE)
    b.goal(4, 6, 24, 7, 1)
    for x in range(3, 26, 4):
        b.fill(x, 1, 8, x, 4, 8, OAKLOG)
        b.fill(x, 1, 2, x, 4, 2, OAKLOG)
        if x < 25:
            b.clear(x + 1, 1, 8, x + 3, 3, 8)
            b.set(x + 1, 1, 8, FENCE), b.set(x + 3, 1, 8, FENCE)
            b.set(x + 2, 1, 8, (107, 0))
            b.set(x + 2, 3, 2, PANE)
    for x in range(7, 25, 4):
        b.fill(x, 1, 3, x, 2, 5, FENCE)
    for x in range(4, 25, 4):
        b.put(x, 1, 3, CAULDRON)
        b.set(x + 1, 3, 7, (50, TORCH_ON["s"]))
    b.gable(3, 2, 25, 8, 5, S_SPRUCE, planks(1), planks(0))
    b.walls(3, 1, 8, 25, 1, 18, FENCE)
    b.clear(4, 1, 8, 24, 1, 8)
    for x in range(3, 26, 4):
        b.set(x, 1, 8, OAKLOG)
    b.set(14, 1, 18, (107, 0))
    b.fill(20, 0, 14, 23, 0, 15, WATER)
    b.walls(19, 0, 13, 24, 0, 16, COBBLE)
    for x, z in ((6, 14), (7, 14), (6, 15)):
        b.put(x, 1, z, HAY)
    b.put(6, 2, 14, HAY)
    b.goal(5, 10, 18, 17, 1)
    for x in (2, 26):
        b.lamp(x, 1, 18)
    b.plants(0, 9, 28, 20, 0.2)
    return b


def alchemist():
    b = B(19, 30, 19)
    c = 9
    b.disc(c, 0, c, 6, MOSSY)
    for y in range(1, 17):
        b.disc(c, y, c, 5, MOSSY if y < 4 or (y * 7) % 11 == 0 else COBBLE, ring=True)
    for y in (6, 11):
        b.disc(c, y, c, 4, planks(1))
    b.disc(c, 17, c, 6, planks(5))
    for y in (3, 8, 13):
        for dx, dz in ((5, 0), (-5, 0), (0, -5)):
            b.set(c + dx, y, c + dz, pane(10))
            b.set(c + dx, y + 1, c + dz, pane(10))
    b.door(c, 1, c + 5, "s", step=S_COB)
    b.fill(c - 4, 1, c, c - 4, 16, c, (65, FACE["e"]))
    for y in range(1, 17):
        b.set(c - 5, y, c, COBBLE)
    b.goal(c - 2, c - 2, c + 2, c + 2, 1)
    b.goal(c - 2, c - 2, c + 2, c + 2, 7)
    b.goal(c - 2, c - 2, c + 2, c + 2, 12)
    b.put(c, 1, c - 3, (117, 0))
    b.put(c - 1, 1, c - 3, CAULDRON)
    b.put(c + 1, 1, c - 3, CAULDRON)
    b.shelf(c - 2, 7, c - 3, c + 2, c - 3, 3)
    b.put(c + 2, 7, c, (116, 0))
    b.bed(c, 12, c - 2, "n")
    b.chest(c + 2, 12, c, "w")
    for y in (5, 10, 15):
        b.set(c + 3, y, c, GLOW)
    # leaning witch-hat roof
    for i, r in enumerate((7, 6, 5, 5, 4, 4, 3, 3, 2, 2, 1, 1)):
        b.disc(c + i // 4, 18 + i, c, r, hclay(10) if i else planks(5), ring=r > 1 and i > 0)
    b.path(c, c + 7, c, 18, MOSSY)
    b.fill(2, 1, 14, 2, 4, 14, OAKLOG)
    for x, z in ((3, 15), (15, 15), (16, 3), (14, 16)):
        b.put(x, 1, z, (39, 0))
    b.walls(13, 1, 13, 16, 1, 16, FENCE)
    b.fill(14, 0, 14, 15, 0, 15, SOUL)
    for x in (14, 15):
        b.put(x, 1, 14, (115, 3))
    b.plants(0, 0, 18, 18, 0.08)
    return b


def longhouse():
    b = B(29, 16, 19)
    b.shell(3, 4, 25, 13, 0, 3, planks(1), planks(0), base=COBBLE)
    for x in range(3, 26, 4):
        for z, o in ((4, 3), (13, 14)):
            b.fill(x, 1, z, x, 3, z, SPRUCELOG)
            b.set(x, 1, o, SPRUCELOG)
            b.set(x, 2, o, stair(S_SPRUCE, "s" if z == 4 else "n"))
    b.windows(3, 4, 25, 13, 2, "ns", 4, tall=1, start=2)
    b.door(3, 1, 9, "w"), b.door(25, 1, 9, "e")
    top = b.gable(3, 4, 25, 13, 4, S_DARK, planks(5), planks(1), over=1)
    for x in (2, 26):
        for z, d in ((3, -1), (14, 1)):
            b.set(x, 5, z, FENCE)
        b.fill(x, top - 1, 8, x, top + 1, 8, SPRUCELOG)
        b.fill(x, top - 1, 9, x, top + 1, 9, SPRUCELOG)
    for x in range(10, 19):
        b.set(x, 0, 9, NETHERRACK if x % 2 else COBBLE)
        b.set(x, 1, 9, (51, 0) if x % 2 else slab(3))
    for x in range(6, 23, 2):
        for z, back in ((6, "n"), (11, "s")):
            b.chair(x, 1, z, back, S_SPRUCE)
            b.table(x + 1, 1, z)
    b.bed(5, 1, 6, "w"), b.bed(5, 1, 11, "w")
    b.chest(24, 1, 5, "w"), b.chest(24, 1, 12, "w")
    for x in (8, 14, 20):
        b.fill(x, 4, 5, x, 4, 12, log(1, "z"))
        b.set(x, 3, 7, GLOW)
    b.path(0, 9, 2, 9), b.path(26, 9, 28, 9)
    for x, z in ((4, 16), (12, 17), (23, 16), (26, 2), (2, 1)):
        b.spruce(x, z, 7)
    b.plants(0, 15, 28, 18)
    return b


def granary():
    b = B(17, 20, 17)
    for x in (4, 8, 12):
        for z in (4, 8, 12):
            b.fill(x, 1, z, x, 2, z, WALL)
    b.fill(3, 3, 3, 13, 3, 13, planks(1))
    b.shell(3, 3, 13, 13, 3, 5, planks(0), None, SPRUCELOG)
    for y in (5, 7):
        b.walls(3, y, 3, 13, y, 13, wslab(1, True))
        for x in (3, 13):
            for z in (3, 13):
                b.fill(x, 4, z, x, 8, z, SPRUCELOG)
    b.door(8, 4, 13, "s")
    b.flight(8, 0, 16, "n", 3, S_SPRUCE)
    b.gable(3, 3, 13, 13, 9, S_OAK, planks(0), planks(1), over=2)
    for x in (4, 5, 6, 10, 11, 12):
        for z in (4, 5, 6):
            for y in range(4, 7 - (x + z) % 3):
                b.put(x, y, z, HAY)
    b.chest(4, 4, 12, "e"), b.chest(12, 4, 12, "w")
    b.put(4, 4, 9, CRAFT)
    b.set(8, 8, 8, GLOW)
    b.path(7, 16, 9, 16)
    for x in range(1, 5):
        b.put(x, 1, 15, HAY)
    b.plants(0, 0, 16, 16)
    return b


def town_hall():
    b = B(27, 32, 20)
    for x in range(4, 23, 3):
        for z in (6, 12):
            b.fill(x, 1, z, x, 4, z, QPILLAR if x % 6 == 4 else SBRICK)
    b.walls(4, 1, 3, 22, 4, 9, SBRICK)
    b.clear(5, 1, 9, 21, 3, 9)
    for x in range(4, 23, 3):
        b.fill(x, 1, 9, x, 4, 9, SBRICK)
        b.fill(x, 1, 12, x, 4, 12, SBRICK)
    b.path(4, 3, 22, 12, SBRICK)
    for x in range(4, 22, 3):
        for y, z in ((4, 12),):
            b.set(x + 1, y, z, stair(S_SB, "w", True))
            b.set(x + 2, y, z, stair(S_SB, "e", True))
    b.shell(4, 3, 22, 12, 5, 5, hclay(0), planks(1))
    b.walls(4, 5, 3, 22, 5, 12, SBRICK)
    framed(b, 4, 3, 22, 12, 5, 5, hclay(0), 5, 3)
    b.windows(4, 3, 22, 12, 7, "nsew", 3, tall=2, start=1)
    b.gable(4, 3, 22, 12, 11, S_BRICK, BRICK, hclay(0))
    b.flight(6, 0, 4, "e", 5, S_DARK)
    b.dining(8, 4, 21, 11, 6, S_DARK)
    b.chest(21, 6, 4, "w"), b.shelf(19, 6, 4, 20, 4, 3)
    b.kitchen(12, 4, 21, 8, 1)
    b.goal(5, 4, 21, 8, 1)
    b.shell(11, 10, 15, 14, 11, 9, SBRICK, SBRICK, post=CSBRICK, goal=False, light=False)
    for x, z in ((13, 14), (11, 12), (15, 12)):
        b.set(x, 17, z, QUARTZ)
        for dy, dx in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            b.set(x + (dx if z == 14 else 0), 17 + dy, z + (dx if z != 14 else 0), COALB)
    b.hip(11, 10, 15, 14, 21, S_BRICK, BRICK)
    b.fill(13, 24, 12, 13, 27, 12, FENCE)
    b.path(0, 13, 26, 19, COBBLE)
    for x in (2, 24):
        b.lamp(x, 1, 15, 4, MWALL)
        b.walls(x - 1, 1, 17, x + 1, 1, 19, slab(5))
    return b


def cottage_herbalist():
    b = B(19, 15, 19)
    b.shell(5, 4, 13, 11, 0, 3, hclay(12), planks(2), OAKLOG, base=MOSSY)
    b.windows(5, 4, 13, 11, 2, "nsew", 3, tall=1, sill=S_OAK, lintel=leaves(0))
    b.door(9, 1, 11, "s", canopy=leaves(0))
    top = 4
    for k in range(5):  # thatch
        for x in range(4, 15):
            b.set(x, top + k, 3 + k, HAY)
            b.set(x, top + k, 12 - k, HAY)
        for x in (5, 13):
            if k < 4:
                b.fill(x, top + k, 4 + k, x, top + k, 11 - k, hclay(12))
    b.bedroom(6, 5, 12, 10, 1, 5)
    b.put(12, 1, 10, (117, 0)), b.put(6, 1, 10, CAULDRON)
    chimney(b, 12, 6, 4, 11, COBBLE)
    b.walls(1, 1, 1, 17, 1, 17, FENCE)
    b.set(9, 1, 17, (107, 0))
    b.path(9, 12, 9, 18)
    for x0 in (2, 11):
        b.fill(x0, 0, 13, x0 + 5, 0, 16, (60, 7))
        b.fill(x0, 0, 15, x0 + 5, 0, 15, WATER)
        for x in range(x0, x0 + 6):
            b.set(x, 1, 13, (141, 7) if x0 == 2 else (142, 7))
            b.set(x, 1, 14, (59, 7))
    b.flowerbed(2, 2, 3, 11)
    b.flowerbed(15, 2, 16, 11)
    b.goal(6, 12, 12, 12, 1)
    return b


def watch_outpost():
    b = B(21, 24, 21)
    for x in range(2, 19):
        for z in (2, 18):
            b.fill(x, 1, z, x, 3 + x % 2, z, SPRUCELOG)
    for z in range(2, 19):
        for x in (2, 18):
            b.fill(x, 1, z, x, 3 + z % 2, z, SPRUCELOG)
    b.clear(9, 1, 18, 11, 4, 18)
    b.path(9, 11, 11, 20)
    # raised lookout
    for x in (4, 9):
        for z in (4, 9):
            b.fill(x, 1, z, x, 14, z, SPRUCELOG)
    for y in (5, 10):
        for x, z, x1, z1 in ((5, 4, 8, 4), (5, 9, 8, 9), (4, 5, 4, 8), (9, 5, 9, 8)):
            b.fill(x, y, z, x1, y, z1, FENCE)
    b.fill(3, 12, 3, 10, 12, 10, planks(1))
    b.walls(3, 13, 3, 10, 13, 10, FENCE)
    b.fill(6, 1, 4, 6, 12, 4, log(1))
    b.fill(6, 1, 5, 6, 12, 5, (65, 3))
    b.goal(4, 5, 9, 8, 13)
    b.hip(4, 4, 9, 9, 15, S_DARK, planks(5), over=1)
    b.set(7, 14, 7, GLOW)
    # barracks tent
    for i in range(4):
        b.fill(12 + i, 1 + i, 4, 12 + i, 1 + i, 9, wool(14))
        b.fill(17 - i - 0, 1 + i, 4, 17 - i, 1 + i, 9, wool(14))
    b.fill(12, 1, 4, 17, 1, 4, wool(0))
    b.bed(14, 1, 6, "n"), b.bed(15, 1, 6, "n")
    b.path(4, 13, 7, 16, DIRT)
    b.set(5, 0, 14, NETHERRACK), b.set(5, 1, 14, (51, 0))
    for x, z in ((4, 14), (6, 14), (5, 16)):
        b.put(x, 1, z, log(0, "x"))
    for z in (13, 15, 17):
        b.put(16, 1, z, FENCE), b.put(16, 2, z, HAY), b.put(16, 3, z, PUMPKIN)
    b.chest(12, 1, 16, "n"), b.put(13, 1, 16, CRAFT)
    return b


def crypt_chapel():
    b = B(21, 16, 25)
    b.shell(6, 3, 14, 12, 0, 5, MSBRICK, CSBRICK)
    b.windows(6, 3, 14, 12, 2, "we", 3, glaze=pane(14), tall=2)
    b.door(10, 1, 12, "s", step=S_SB)
    b.gable(6, 3, 14, 12, 6, S_NB, NBRICK, MSBRICK, axis="z")
    b.fill(9, 1, 4, 11, 1, 4, QUARTZ), b.put(10, 2, 4, (140, 0))
    b.chair(8, 1, 7, "s"), b.chair(12, 1, 7, "s"), b.chair(8, 1, 9, "s"), b.chair(12, 1, 9, "s")
    b.path(10, 13, 10, 24, MOSSY)
    b.walls(1, 1, 1, 19, 1, 23, WALL)
    b.clear(9, 1, 23, 11, 1, 23)
    b.lamp(8, 1, 23, 3, WALL), b.lamp(12, 1, 23, 3, WALL)
    for x in (3, 6, 14, 17):
        for z in (15, 18, 21):
            b.path(x, z - 1, x, z - 1, DIRT)
            b.put(x, 1, z - 1, (38, 0))
            b.put(x, 1, z - 2, MWALL if (x + z) % 2 else slab(5))
    b.fill(3, 1, 4, 3, 5, 4, OAKLOG)
    for y, x in ((4, 2), (5, 4), (6, 3)):
        b.set(x, y, 4, FENCE)
    b.put(16, 1, 5, WEB), b.put(17, 1, 6, WEB)
    b.spruce(17, 9, 6)
    b.goal(2, 14, 18, 22, 1)
    b.plants(0, 0, 20, 24, 0.1)
    return b


def tavern_cellar():
    """Wine cellar house: ground-floor tap room over a stocked cellar."""
    b = B(19, 20, 18, None)
    b.fill(0, 0, 0, 18, 4, 17, DIRT)
    b.fill(0, 5, 0, 18, 5, 17, GRASS)
    b.shell(4, 3, 14, 12, 0, 4, SBRICK, COBBLE, goal=False)
    b.shell(4, 3, 14, 12, 5, 4, hclay(1), planks(5))
    framed(b, 4, 3, 14, 12, 5, 4, hclay(1), 1, 5)
    b.windows(4, 3, 14, 12, 7, "nsew", 3, tall=2, sill=S_SPRUCE)
    b.door(9, 6, 12, "s")
    b.gable(4, 3, 14, 12, 10, S_SPRUCE, planks(1), hclay(1), axis="z")
    b.flight(13, 0, 9, "n", 5, S_SB)
    for x in (5, 8, 11):
        for z in (4, 6):
            b.put(x, 1, z, log(1, "z")), b.put(x, 2, z, log(1, "z"))
    b.shelf(5, 1, 11, 9, 11, 2, (5, 0))
    b.goal(5, 8, 11, 10, 1)
    b.dining(5, 4, 12, 11, 6)
    b.put(5, 6, 4, (84, 0)), b.put(6, 6, 4, (117, 0))
    b.path(9, 13, 9, 17, GRAVEL, y=5)
    for x in (3, 15):
        b.lamp(x, 6, 15)
    b.plants(0, 13, 18, 17, 0.2, y=6)
    b.goal(5, 4, 12, 11, 6)
    # the walkability search starts at y 1-2, so give it a way up the terrace
    b.clear(0, 1, 15, 8, 8, 16)
    b.path(0, 15, 8, 16, GRAVEL)
    b.flight(3, 0, 15, "e", 5, S_COB, width=2, under=DIRT)
    return b


def village_square():
    """Guard post and notice pavilion on a raised green with a lychgate."""
    b = B(23, 14, 23)
    b.path(10, 0, 12, 22), b.path(0, 10, 22, 12)
    b.disc(11, 0, 11, 6, SBRICK)
    b.oak(11, 11, 8, 0)
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1), (1, 1), (-1, -1), (1, -1), (-1, 1)):
        b.put(11 + dx, 1, 11 + dz, log(0, "x" if dz == 0 else "z"))
    for d, (dx, dz) in DIRS.items():
        b.chair(11 + dx * 4, 1, 11 + dz * 4, OPP[d])
    for x0, z0 in ((2, 2), (15, 2), (2, 15)):
        b.shell(x0, z0, x0 + 5, z0 + 5, 0, 3, COBBLE, planks(1), DARKLOG)
        side = "s" if z0 == 2 else "n"
        b.door(x0 + 2, 1, z0 + 5 if side == "s" else z0, side)
        b.windows(x0, z0, x0 + 5, z0 + 5, 2, "we", 3, tall=1)
        b.hip(x0, z0, x0 + 5, z0 + 5, 4, S_SPRUCE, planks(1))
    b.bedroom(3, 3, 6, 6, 1), b.storage(16, 3, 19, 6, 1), b.furnace(3, 1, 19, "n"), b.furnace(4, 1, 19, "n"), b.put(6, 1, 19, CRAFT), b.table(6, 1, 17)
    for x in (16, 19):
        b.fill(x, 1, 18, x, 3, 18, OAKLOG)
    b.fill(17, 2, 18, 18, 3, 18, planks(2))
    b.gable(15, 18, 20, 18, 4, S_DARK, planks(5))
    b.lamp(9, 1, 3), b.lamp(13, 1, 19), b.lamp(3, 1, 9), b.lamp(19, 1, 13)
    b.plants(0, 0, 22, 22, 0.15)
    return b


BUILDS = [
    ("Kuznia - blacksmith forge", blacksmith), ("Zaizd - two-storey inn", inn), ("Cerkva - village church", church),
    ("Zamkova tsytadel - castle keep", keep), ("Zamkova brama - gatehouse and walls", gatehouse),
    ("Vitriak - stone windmill", windmill), ("Yarmarok - market square", market), ("Pekarnia - bakery", bakery),
    ("Biblioteka - scriptorium", library), ("Stainia - stables and paddock", stables),
    ("Vezha alkhimika - alchemist tower", alchemist), ("Dovhyi dim - mead longhouse", longhouse),
    ("Komora - raised granary", granary), ("Ratusha - town hall with clock", town_hall),
    ("Khata travnyka - herbalist cottage", cottage_herbalist), ("Zastava - palisade outpost", watch_outpost),
    ("Kaplytsia - chapel and graveyard", crypt_chapel), ("Korchma z pohrebom - tavern with cellar", tavern_cellar),
    ("Sertse sela - village green", village_square), ]


def moat_bridge():
    b = B(25, 18, 27)
    b.pond(1, 1, 23, 25)
    b.clear(4, 1, 3, 20, 1, 19)
    b.disc(12, 0, 11, 8, GRASS)
    b.path(11, 17, 13, 26, planks(1))
    for z in range(17, 24):
        b.set(10, 1, z, FENCE), b.set(14, 1, z, FENCE)
    b.disc(12, 0, 11, 6, COBBLE)
    for y in range(1, 11):
        b.disc(12, y, 11, 6, SBRICK, ring=True)
    b.disc(12, 5, 11, 5, planks(1))
    b.disc(12, 11, 11, 6, planks(5))
    b.disc(12, 12, 11, 6, SBRICK, ring=True)
    for x in range(6, 19):
        for z in range(5, 18):
            if b.get(x, 12, z) == SBRICK and (x + z) % 2:
                b.set(x, 13, z, SBRICK)
    for y in (3, 8):
        for dx, dz in ((6, 0), (-6, 0), (0, -6)):
            b.set(12 + dx, y, 11 + dz, IRONBARS), b.set(12 + dx, y + 1, 11 + dz, IRONBARS)
    b.door(12, 1, 17, "s", 64, frame=CSBRICK)
    b.flight(8, 0, 9, "s", 5, S_SB)
    b.fill(16, 6, 11, 16, 11, 11, (65, FACE["w"]))
    b.fill(17, 6, 11, 17, 11, 11, SBRICK)
    b.goal(9, 9, 15, 14, 1), b.goal(9, 8, 14, 14, 6), b.goal(9, 8, 15, 14, 12)
    b.storage(9, 7, 15, 13, 1)
    b.bedroom(9, 8, 14, 13, 6, 14)
    b.set(12, 10, 11, GLOW), b.set(12, 4, 11, GLOW)
    b.fill(12, 12, 11, 12, 16, 11, FENCE)
    b.fill(13, 15, 11, 15, 16, 11, wool(14))
    b.oak(5, 11, 4), b.oak(19, 10, 4, 2)
    return b


BUILDS.append(("Don-zhon na ostrovi - moated round keep", moat_bridge))
