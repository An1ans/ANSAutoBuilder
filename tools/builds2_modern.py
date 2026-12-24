"""Modern and city: ANS281-ANS300."""
from genlib2 import *

BLACK, WHITE, LGREY, GREY, CYAN, BLUE, RED, LIME, YELLOW, ORANGE, BROWN = (
    hclay(15), hclay(0), hclay(8), hclay(7), hclay(9), hclay(11), hclay(14), hclay(5), hclay(4), hclay(1), hclay(12))


def street(b, z0, z1, x0=0, x1=None):
    x1 = b.w - 1 if x1 is None else x1
    b.path(x0, z0, x1, z1, wool(15))
    for x in range(x0 + 1, x1, 4):
        b.path(x, (z0 + z1) // 2, min(x + 1, x1), (z0 + z1) // 2, wool(4))


def car(b, x, z, c, y=1):
    b.fill(x, y, z, x + 3, y, z + 1, hclay(c))
    b.fill(x + 1, y + 1, z, x + 2, y + 1, z + 1, glass(3))
    b.set(x, y, z, COALB), b.set(x + 3, y, z + 1, COALB), b.set(x, y, z + 1, COALB), b.set(x + 3, y, z, COALB)


def planter(b, x, z, y=1):
    b.put(x, y, z, BRICK)
    b.put(x, y + 1, z, leaves(0))


def villa():
    b = B(31, 15, 25)
    b.shell(3, 3, 17, 13, 0, 4, QUARTZ, planks(2))
    b.windows(3, 3, 17, 13, 1, "s", 2, glaze=PANE, tall=3, start=1)
    b.windows(3, 3, 17, 13, 2, "nw", 4)
    b.door(10, 1, 13, "s")
    b.flat(3, 3, 17, 13, 5, QUARTZ, edge=slab(7, True))
    b.shell(8, 3, 23, 11, 5, 4, WHITE, planks(2))
    b.windows(8, 3, 23, 11, 6, "se", 2, glaze=glass(3), tall=3, start=1)
    b.flat(8, 3, 23, 11, 10, LGREY, edge=slab(7, True))
    for x in (19, 23):
        b.fill(x, 1, 10, x, 4, 10, QPILLAR)
    b.walls(3, 6, 3, 7, 6, 13, PANE)
    b.clear(8, 6, 4, 8, 6, 10), b.walls(8, 6, 3, 8, 6, 3, WHITE)
    b.flight(16, 0, 4, "w", 5, S_QUARTZ)
    b.lounge(4, 7, 9, 12, 1, 7)
    b.kitchen(4, 4, 9, 7, 1)
    b.bedroom(15, 4, 22, 10, 6, 9)
    b.door(8, 6, 9, "w")
    b.goal(4, 4, 7, 10, 6)
    b.path(10, 14, 11, 24, QUARTZ)
    b.walls(19, 0, 14, 28, 0, 22, SANDSTONE)
    b.fill(20, 0, 15, 27, 0, 21, WATER)
    for x in (20, 23, 26):
        b.chair(x, 1, 23, "s", S_QUARTZ)
    car(b, 24, 4, 14)
    b.hedge(1, 1, 29, 1, 0, 1)
    b.oak(4, 19, 5)
    b.plants(0, 14, 18, 24)
    return b


def office_tower():
    b = B(23, 36, 23, LGREY)
    for f in range(6):
        y = f * 5
        b.shell(4, 4, 18, 18, y, 5, glass(3), GREY if f else QUARTZ, post=QUARTZ, goal=True, light=False)
        for k in (8, 14):
            b.fill(k, y + 1, 4, k, y + 5, 4, LGREY)
            b.fill(4, y + 1, k, 4, y + 5, k, LGREY)
            b.fill(18, y + 1, k, 18, y + 5, k, LGREY)
            b.fill(k, y + 1, 18, k, y + 5, 18, LGREY)
        b.walls(4, y + 5, 4, 18, y + 5, 18, QUARTZ)
        for x in (7, 11, 15):
            b.set(x, y + 5, 11, GLOW)
    for f in range(1, 6):
        y = f * 5
        for x in (6, 9, 12):
            for z in (8, 14):
                b.put(x, y + 1, z, planks(2))
                b.put(x, y + 2, z, (72, 0))
                b.chair(x, y + 1, z + 1, "s", S_QUARTZ)
    b.flat(4, 4, 18, 18, 30, GREY, parapet=QUARTZ)
    for f in range(6):
        d, z = ("s", 7) if f % 2 == 0 else ("n", 13)
        b.flight(16 if f % 2 == 0 else 17, f * 5, z, d, 5, S_QUARTZ)
    b.door(11, 1, 18, "s"), b.door(10, 1, 18, "s")
    b.fill(8, 4, 19, 14, 4, 20, slab(7, True))
    for x in range(8, 13):
        b.put(x, 1, 13, QCHIS)
    b.walls(7, 31, 7, 11, 32, 11, IRON)
    b.fill(15, 31, 15, 15, 34, 15, IRONBARS)
    for x in (2, 20):
        for z in (21,):
            planter(b, x, z)
    street(b, 21, 22)
    return b


def cafe():
    b = B(19, 12, 19, SBRICK)
    b.shell(3, 3, 15, 11, 0, 4, BRICK, planks(1))
    b.windows(3, 3, 15, 11, 1, "s", 2, tall=3, start=1)
    b.windows(3, 3, 15, 11, 2, "we", 3)
    b.door(9, 1, 11, "s")
    b.flat(3, 3, 15, 11, 5, planks(5), parapet=BRICK)
    for x in range(3, 16):
        b.set(x, 4, 12, stair(S_BRICK, "n", True) if x % 3 == 0 else wool(13 if x % 2 else 0))
        b.set(x, 3, 13, wool(13 if x % 2 else 0))
    for x in range(5, 12):
        b.put(x, 1, 5, planks(5))
    b.put(5, 2, 5, (92, 0)), b.put(11, 2, 5, (140, 0))
    b.furnace(4, 1, 4), b.put(5, 1, 4, CAULDRON), b.put(6, 1, 4, (117, 0)), b.shelf(8, 1, 4, 11, 4, 2)
    for x in (5, 13):
        for z in (8,):
            b.table(x, 1, z), b.chair(x - 1, 1, z, "w"), b.chair(x + 1, 1, z, "e")
    for x in (4, 8, 12):
        b.table(x, 1, 15)
        b.chair(x - 1, 1, 15, "w"), b.chair(x + 1, 1, 15, "e")
        b.fill(x, 3, 15, x, 3, 15, carpet(0)) if False else None
    for x in (4, 12):
        b.fill(x, 3, 15, x, 3, 15, FENCE)
        b.fill(x - 1, 4, 14, x + 1, 4, 16, wool(14))
    for x in (1, 17):
        planter(b, x, 17), planter(b, x, 12)
    b.lamp(16, 1, 15)
    street(b, 17, 18)
    return b


def fire_station():
    b = B(27, 22, 22, LGREY)
    b.shell(2, 2, 17, 13, 0, 6, BRICK, GREY)
    for x0 in (3, 10):
        b.clear(x0, 1, 13, x0 + 6, 4, 13)
        b.fill(x0, 5, 13, x0 + 6, 5, 13, IRON)
        car(b, x0 + 1, 7, 14)
        b.fill(x0 + 1, 2, 7, x0 + 3, 2, 8, RED)
        b.fill(x0 + 1, 3, 7, x0 + 4, 3, 7, IRONBARS)
    b.fill(9, 1, 13, 9, 6, 13, QUARTZ)
    b.windows(2, 2, 17, 13, 3, "nw", 3)
    b.flat(2, 2, 17, 13, 7, GREY, parapet=BRICK)
    b.shell(17, 2, 23, 8, 0, 5, BRICK, planks(1), goal=True)
    b.shell(17, 2, 23, 8, 5, 5, BRICK, planks(1))
    b.shell(17, 2, 23, 8, 10, 6, BRICK, planks(1))
    b.windows(17, 2, 23, 8, 2, "es", 2)
    b.windows(17, 2, 23, 8, 7, "es", 2)
    b.windows(17, 2, 23, 8, 12, "nesw", 2, tall=3, glaze=glass(14))
    b.door(20, 1, 8, "s")
    b.door(17, 1, 5, "w")
    b.fill(22, 1, 3, 22, 15, 3, (65, FACE["w"]))
    b.hip(17, 2, 23, 8, 17, S_NB, NBRICK)
    b.chest(18, 1, 3, "s"), b.chest(19, 1, 3, "s"), b.put(21, 1, 3, (145, 0))
    b.bed(18, 6, 4, "n"), b.bed(20, 6, 4, "n")
    b.table(19, 11, 5), b.chair(19, 11, 4, "n")
    for x in range(3, 17, 2):
        b.set(x, 0, 17, wool(4))
    street(b, 19, 21)
    b.put(25, 1, 14, RED), b.put(25, 2, 14, slab(0))
    return b


def diner():
    b = B(29, 14, 21, wool(7))
    b.shell(3, 3, 22, 10, 0, 4, QUARTZ, BLACK)
    for x in range(4, 22):
        for z in range(4, 10):
            b.set(x, 0, z, WHITE if (x + z) % 2 else BLACK)
    b.windows(3, 3, 22, 10, 2, "s", 2, tall=2, start=1)
    b.windows(3, 3, 22, 10, 2, "we", 2, tall=2)
    b.walls(3, 1, 3, 22, 1, 10, RED)
    b.door(12, 1, 10, "s")
    b.walls(3, 5, 3, 22, 5, 10, RED)
    b.fill(3, 5, 3, 22, 5, 10, IRON)
    b.walls(2, 5, 2, 23, 5, 11, slab(0, True))
    for x in range(4, 22):
        b.put(x, 1, 5, QUARTZ)
    b.clear(20, 1, 5, 21, 1, 5)
    for x in range(5, 20, 2):
        b.put(x, 1, 6, FENCE), b.put(x, 2, 6, carpet(14))
    for x in (4, 6, 14, 16, 18, 20):
        b.chair(x, 1, 9 if x > 8 else 8, "s", S_NB)
    b.furnace(4, 1, 4), b.furnace(5, 1, 4), b.put(7, 1, 4, CAULDRON), b.chest(8, 1, 4)
    b.fill(24, 1, 4, 24, 9, 4, IRON)
    b.walls(23, 9, 4, 27, 12, 4, RED)
    b.fill(24, 10, 4, 26, 11, 4, GLOW)
    b.set(25, 10, 4, wool(14))
    for x in (4, 10, 16):
        b.path(x, 13, x, 17, wool(0))
    car(b, 5, 14, 11), car(b, 17, 14, 4)
    street(b, 19, 20)
    return b


def school():
    b = B(35, 20, 24)
    b.shell(3, 3, 31, 12, 0, 4, BRICK, planks(2))
    b.shell(3, 3, 31, 12, 4, 4, BRICK, planks(2))
    for y in (2, 6):
        b.windows(3, 3, 31, 12, y, "ns", 3, tall=2, lintel=slab(5))
        b.windows(3, 3, 31, 12, y, "we", 3, tall=2)
    b.walls(3, 4, 3, 31, 4, 12, SBRICK)
    for x in (15, 19):
        b.fill(x, 1, 13, x, 8, 13, QPILLAR)
    b.fill(15, 9, 13, 19, 9, 13, QUARTZ)
    b.fill(16, 10, 13, 18, 10, 13, slab(7))
    b.door(17, 1, 12, "s", step=None)
    b.door(16, 1, 12, "s")
    b.gable(3, 3, 31, 12, 9, S_NB, NBRICK, BRICK)
    for y in (1, 5):
        for wx in (4, 22):
            b.fill(wx + 1, y + 1, 4, wx + 5, y + 2, 4, BLACK)
            for x in (wx + 1, wx + 3, wx + 5):
                for z in (7, 9):
                    b.put(x, y, z, (72, 0) if False else planks(1))
                    b.chair(x, y, z + 1, "s", S_OAK)
    for x in (13, 20):
        b.fill(x, 1, 4, x, 8, 11, BRICK)
        b.clear(x, 1, 9, x, 3, 10), b.clear(x, 5, 9, x, 7, 10)
        b.fill(x, 4, 4, x, 4, 11, planks(2))
    b.flight(15, 0, 9, "n", 4, S_OAK, width=2, under=planks(2))
    b.walls(1, 1, 13, 33, 1, 21, IRONBARS)
    b.clear(16, 1, 21, 17, 1, 21), b.clear(16, 1, 13, 17, 1, 13)
    b.path(16, 13, 17, 23, SBRICK)
    b.oak(7, 17, 5), b.oak(27, 17, 5, 2)
    b.fill(22, 1, 18, 22, 4, 18, IRONBARS), b.set(22, 5, 18, wool(4)), b.set(23, 5, 18, wool(11))
    for x in (11, 12):
        b.chair(x, 1, 16, "n", S_SPRUCE)
    b.plants(2, 14, 32, 20)
    return b


def hospital():
    b = B(31, 22, 25, LGREY)
    for x0, z0, x1, z1, floors in ((3, 3, 27, 11, 3), (11, 11, 19, 18, 2)):
        for f in range(floors):
            y = f * 4
            b.shell(x0, z0, x1, z1, y, 4, QUARTZ, WHITE, goal=False)
            b.windows(x0, z0, x1, z1, y + 2, "nwe" + ("s" if z0 == 3 else ""), 3, glaze=glass(3))
        b.flat(x0, z0, x1, z1, floors * 4 + 1, LGREY, parapet=QUARTZ)
    b.windows(11, 11, 19, 18, 6, "s", 2)
    for y in (0, 4):
        b.clear(12, y + 1, 11, 18, y + 3, 11)
    b.door(15, 1, 18, "s"), b.door(14, 1, 18, "s")
    b.fill(12, 4, 19, 18, 4, 21, slab(7, True))
    for x in (12, 18):
        b.fill(x, 1, 21, x, 3, 21, QPILLAR)
    for x, y in ((15, 7), (14, 7), (16, 7), (15, 6), (15, 8)):
        b.set(x, y, 18, RED)
    b.flight(4, 0, 4, "e", 4, S_QUARTZ, width=2)
    b.flight(9, 4, 4, "e", 4, S_QUARTZ, width=2)
    for y in (1, 5, 9):
        for x in (15, 18, 21, 24):
            b.bed(x, y, 5, "n")
            b.put(x + 1, y, 4, planks(2)), b.put(x + 1, y + 1, 4, (140, 0))
        b.hang(21, y + 3, 8, 0), b.hang(8, y + 3, 9, 0)
        b.goal(4, 7, 26, 10, y)
    for x in range(13, 18):
        b.put(x, 1, 13, QCHIS)
    b.chair(12, 1, 16, "w", S_QUARTZ), b.chair(18, 1, 16, "e", S_QUARTZ)
    b.walls(5, 13, 5, 9, 13, 9, wool(0))
    for x, z in ((6, 6), (6, 7), (6, 8), (8, 6), (8, 7), (8, 8), (7, 7)):
        b.set(x, 13, z, wool(14))
    street(b, 23, 24)
    b.hedge(3, 14, 8, 15), b.hedge(22, 14, 27, 15)
    b.flowerbed(3, 16, 8, 17)
    return b


def gas_station():
    b = B(29, 14, 23, wool(7))
    b.shell(2, 2, 11, 10, 0, 4, WHITE, LGREY)
    b.windows(2, 2, 11, 10, 1, "e", 2, tall=3, start=1)
    b.windows(2, 2, 11, 10, 1, "s", 2, tall=3, start=1)
    b.door(8, 1, 10, "s")
    b.flat(2, 2, 11, 10, 5, LGREY, parapet=GREY)
    b.shelf(3, 1, 3, 8, 3, 2)
    b.shelf(5, 1, 6, 5, 8, 2)
    for x in (9, 10):
        b.put(x, 1, 6, QUARTZ)
    b.chest(10, 1, 3), b.put(3, 1, 9, CAULDRON)
    b.path(13, 3, 26, 17, SBRICK)
    for x, z in ((15, 6), (24, 6), (15, 14), (24, 14)):
        b.fill(x, 1, z, x, 5, z, IRON)
    b.fill(14, 6, 4, 25, 6, 16, QUARTZ)
    b.walls(14, 6, 4, 25, 6, 16, RED)
    for x in (17, 22):
        for z in (8, 12):
            b.set(x, 6, z, GLOW)
        b.fill(x, 1, 9, x, 1, 11, QUARTZ)
        b.set(x, 2, 9, (61, 3)), b.set(x, 2, 11, (61, 2))
        b.set(x, 3, 9, RED), b.set(x, 3, 11, RED)
    car(b, 18, 10, 11)
    b.fill(27, 1, 19, 27, 7, 19, IRONBARS)
    b.fill(25, 8, 19, 28, 10, 19, RED), b.fill(26, 9, 19, 27, 9, 19, GLOW)
    street(b, 20, 22)
    b.hedge(1, 13, 10, 13)
    return b


def bank():
    b = B(23, 18, 20, SBRICK)
    b.path(2, 2, 20, 15, QUARTZ)
    b.shell(3, 3, 19, 12, 0, 7, SANDSTONE, QUARTZ, goal=False)
    b.walls(3, 1, 3, 19, 1, 12, SBRICK)
    b.windows(3, 3, 19, 12, 3, "we", 3, glaze=IRONBARS, tall=3)
    for x in range(4, 19, 2):
        if x not in (10, 12):
            b.fill(x, 1, 15, x, 7, 15, QPILLAR)
            b.set(x, 8, 15, QCHIS)
    b.fill(2, 8, 2, 20, 8, 16, slab(7, True))
    for k in range(5):
        b.fill(3 + 2 * k, 9 + k, 15, 19 - 2 * k, 9 + k, 15, SANDSTONE)
        b.fill(3 + 2 * k, 9 + k, 14, 19 - 2 * k, 9 + k, 3, slab(1) if k % 2 else (24, 2))
    b.door(11, 1, 12, "s"), b.door(10, 1, 12, "s")
    b.walls(12, 1, 3, 19, 4, 7, IRON)
    b.fill(12, 5, 3, 19, 5, 7, OBSIDIAN)
    b.clear(13, 1, 4, 18, 4, 6)
    b.door(15, 1, 7, "s", 71)
    for x in (13, 14, 17, 18):
        b.put(x, 1, 4, GOLD)
    b.put(13, 2, 4, GOLD), b.put(18, 2, 4, GOLD), b.put(16, 1, 4, (130, 3))
    for x in range(4, 10):
        b.put(x, 1, 6, QCHIS), b.put(x, 2, 6, IRONBARS if x % 2 else (0, 0))
    b.clear(9, 1, 6, 9, 2, 6)
    b.rug(9, 8, 13, 11, 1, 14, 4)
    b.goal(4, 7, 11, 11, 1)
    for x in (2, 20):
        b.lamp(x, 1, 18, 3, MWALL)
    return b


def apartments():
    b = B(25, 24, 20, LGREY)
    for f in range(4):
        y = f * 4
        b.shell(4, 3, 20, 12, y, 4, ORANGE if f % 2 else YELLOW, planks(1), post=WHITE)
        b.walls(4, y + 4, 3, 20, y + 4, 12, WHITE)
        b.windows(4, 3, 20, 12, y + 2, "nwe", 3)
        for x in (6, 8, 16, 18):
            b.fill(x, y + 2, 12, x, y + 3, 12, PANE)
        if f:
            for x0 in (5, 15):
                b.fill(x0, y, 13, x0 + 4, y, 14, slab(0, True))
                b.walls(x0, y + 1, 13, x0 + 4, y + 1, 14, IRONBARS)
                b.clear(x0 + 1, y + 1, 13, x0 + 3, y + 1, 13)
                b.put(x0, y + 1, 13, IRONBARS)
                b.door(x0 + 2, y + 1, 12, "s")
                b.goal(x0 + 1, 13, x0 + 3, 13, y + 1)
    b.flat(4, 3, 20, 12, 17, GREY, parapet=WHITE)
    for y in (1, 5, 9, 13):
        b.fill(10, y, 4, 10, y + 2, 11, WHITE), b.fill(14, y, 4, 14, y + 2, 11, WHITE)
        b.door(10, y, 8, "w"), b.door(14, y, 8, "e")
        b.bed(5, y, 5, "n"), b.chest(7, y, 4), b.furnace(9, y, 4)
        b.bed(19, y, 5, "n"), b.chest(17, y, 4), b.furnace(15, y, 4)
        b.table(7, y, 9), b.table(17, y, 9)
        b.set(12, y + 2, 4, GLOW)
    for f in range(3):
        b.flight(11 if f % 2 == 0 else 13, f * 4, 5 if f % 2 == 0 else 9, "s" if f % 2 == 0 else "n", 4, S_SB)
    b.door(12, 1, 12, "s")
    b.fill(10, 4, 13, 14, 4, 14, slab(7))
    b.walls(6, 18, 5, 9, 19, 8, planks(1))
    street(b, 18, 19)
    for x in (2, 22):
        b.oak(x, 15, 4)
    return b


def skate_park():
    b = B(31, 10, 23, LGREY)
    b.walls(0, 1, 0, 30, 1, 22, IRONBARS)
    b.clear(14, 1, 22, 16, 1, 22)
    for i in range(4):
        b.fill(1 + i, 1, 2, 1 + i, 4 - i, 12, QUARTZ)
        b.fill(29 - i, 1, 2, 29 - i, 4 - i, 12, QUARTZ)
        b.fill(1 + i, 4 - i, 2, 1 + i, 4 - i, 12, stair(S_QUARTZ, "w"))
        b.fill(29 - i, 4 - i, 2, 29 - i, 4 - i, 12, stair(S_QUARTZ, "e"))
    b.fill(12, 1, 5, 18, 1, 9, SBRICK)
    b.fill(11, 1, 5, 11, 1, 9, stair(S_SB, "e")), b.fill(19, 1, 5, 19, 1, 9, stair(S_SB, "w"))
    b.fill(12, 2, 7, 18, 2, 7, IRONBARS)
    b.fill(7, 1, 16, 13, 1, 16, slab(0))
    for x, c in ((2, 14), (5, 4), (8, 5), (11, 3)):
        b.fill(x, 1, 1, x + 2, 3, 1, hclay(c))
    b.fill(20, 1, 18, 26, 1, 20, SAND)
    for x in (21, 25):
        b.lamp(x, 1, 16, 4, IRONBARS)
    b.chair(3, 1, 18, "s", S_SPRUCE), b.chair(4, 1, 18, "s", S_SPRUCE)
    b.goal(8, 11, 22, 15, 1)
    return b


def modern_library_pavilion():
    """Glass gallery / art museum with skylights."""
    b = B(31, 14, 23, SBRICK)
    b.shell(3, 3, 27, 16, 0, 5, QUARTZ, QUARTZ)
    b.windows(3, 3, 27, 16, 1, "s", 2, glaze=PANE, tall=4, start=1)
    b.door(15, 1, 16, "s")
    b.flat(3, 3, 27, 16, 6, QUARTZ, edge=slab(7, True))
    for x0 in (6, 13, 20):
        b.fill(x0, 6, 6, x0 + 4, 6, 12, GLASS)
        b.walls(x0 - 1, 7, 5, x0 + 5, 7, 13, slab(7))
    for x in (10, 20):
        b.fill(x, 1, 4, x, 4, 10, WHITE)
    art = ((14, 4, 11), (11, 14, 5), (4, 1, 9))
    for n, x0 in enumerate((5, 13, 22)):
        for dx in range(4):
            for dy in range(2):
                b.set(x0 + dx, 2 + dy, 3, wool(art[n][(dx + dy) % 3]))
    for x, m in ((6, GOLD), (15, IRON), (24, OBSIDIAN)):
        b.put(x, 1, 9, QPILLAR), b.put(x, 2, 9, m)
    for x in (7, 14, 16, 23):
        b.chair(x, 1, 13, "s", S_QUARTZ)
    b.rug(14, 12, 16, 15, 1, 14)
    b.fill(3, 0, 18, 12, 0, 21, WATER), b.fill(18, 0, 18, 27, 0, 21, WATER)
    b.fill(7, 1, 20, 7, 3, 20, IRON), b.set(7, 4, 20, GOLD)
    b.hedge(1, 1, 29, 1)
    return b


def bus_terminal():
    b = B(33, 11, 23, wool(7))
    for z0 in (3, 13):
        b.path(2, z0, 30, z0 + 3, SBRICK)
        for x in range(4, 30, 5):
            b.fill(x, 1, z0 + 1, x, 4, z0 + 1, IRON)
        for x in range(3, 30):
            b.set(x, 5, z0, glass(3)), b.set(x, 5, z0 + 3, glass(3))
            b.set(x, 5, z0 + 1, QUARTZ), b.set(x, 5, z0 + 2, QUARTZ)
        for x in range(6, 28, 5):
            b.chair(x, 1, z0 + 1, "n", S_SPRUCE), b.chair(x + 1, 1, z0 + 1, "n", S_SPRUCE)
            b.set(x + 2, 4, z0 + 1, GLOW)
        b.fill(29, 1, z0 + 2, 29, 2, z0 + 2, BLUE), b.set(29, 3, z0 + 2, GLOW)
        b.goal(3, z0, 28, z0 + 3, 1)
    for x, c in ((4, 14), (19, 4)):
        b.fill(x, 1, 8, x + 9, 3, 11, hclay(c))
        b.walls(x, 2, 8, x + 9, 2, 11, glass(15))
        for wx in (x + 1, x + 8):
            b.set(wx, 1, 8, COALB), b.set(wx, 1, 11, COALB)
        b.fill(x, 4, 8, x + 9, 4, 11, slab(0))
    for x in range(1, 32, 4):
        b.set(x, 0, 19, wool(0)), b.set(x + 1, 0, 19, wool(0))
    b.shell(12, 18, 20, 22, 0, 3, GREY, QUARTZ, light=False)
    b.windows(12, 18, 20, 22, 2, "n", 2, start=1, tall=1)
    b.door(16, 1, 18, "n")
    b.flat(12, 18, 20, 22, 4, QUARTZ)
    b.chest(13, 1, 21, "n"), b.put(19, 1, 21, CRAFT), b.table(15, 1, 20)
    return b


def water_park_pool():
    b = B(31, 16, 25, SANDSTONE)
    b.fill(3, 0, 8, 20, 0, 21, WATER)
    b.walls(2, 0, 7, 21, 0, 22, QUARTZ)
    for x in range(6, 19, 4):
        for z in range(10, 21, 1):
            b.put(x, 1, z, carpet(14 if z % 2 else 0)) if False else b.set(x, 0, z, QUARTZ) if z % 6 == 0 else None
    # changing house
    b.shell(3, 1, 14, 5, 0, 3, WHITE, planks(2))
    b.door(6, 1, 5, "s"), b.door(12, 1, 5, "s")
    b.fill(9, 1, 2, 9, 3, 4, WHITE)
    b.windows(3, 1, 14, 5, 2, "n", 2, tall=1, glaze=glass(3))
    b.flat(3, 1, 14, 5, 4, BLUE)
    b.chest(4, 1, 2), b.chest(13, 1, 2)
    # slide tower
    for x in (25, 28):
        for z in (4, 7):
            b.fill(x, 1, z, x, 8, z, IRON)
    b.fill(25, 8, 4, 28, 8, 7, planks(2))
    b.walls(25, 9, 4, 28, 9, 7, FENCE)
    b.fill(29, 1, 7, 29, 8, 7, IRON)
    b.fill(29, 1, 6, 29, 8, 6, (65, FACE["e"]))
    b.fill(29, 1, 7, 29, 10, 7, AIR), b.fill(28, 1, 6, 28, 7, 6, IRON)
    b.clear(28, 9, 6, 28, 9, 6)
    for i in range(8):
        x, y = 24 - i, 8 - i
        b.set(x, max(y, 1), 8 + i // 2, glass(4))
        b.set(x, max(y, 1), 9 + i // 2, glass(4))
        b.set(x, max(y, 1) + 1, 7 + i // 2, pane(1))
        b.set(x, max(y, 1) + 1, 10 + i // 2, pane(1))
    b.goal(26, 5, 27, 6, 9)
    for z in (10, 14, 18):
        b.put(24, 1, z, stair(S_QUARTZ, "e")), b.put(25, 1, z, slab(7))
        b.fill(27, 1, z, 27, 3, z, FENCE)
        b.fill(26, 4, z - 1, 28, 4, z + 1, wool((14, 4, 11)[z % 3]))
    b.walls(0, 1, 0, 30, 1, 24, FENCE)
    b.clear(14, 1, 24, 16, 1, 24)
    for x in (1, 29):
        b.put(x, 1, 23, leaves(3))
    return b


def rooftop_penthouse():
    b = B(21, 26, 21, LGREY)
    b.shell(5, 5, 15, 15, 0, 14, GREY, QUARTZ, post=BLACK, light=False)
    for y in (2, 6, 10):
        b.windows(5, 5, 15, 15, y, "nsew", 2, glaze=glass(3), tall=3, start=1)
    b.door(10, 1, 15, "s")
    b.fill(3, 15, 3, 17, 15, 17, QUARTZ)
    b.walls(3, 16, 3, 17, 16, 17, PANE)
    b.fill(6, 1, 6, 6, 15, 6, (65, FACE["s"]))
    b.fill(6, 1, 5, 6, 15, 5, BLACK)
    b.shell(8, 4, 16, 11, 15, 4, BLACK, planks(5))
    b.windows(8, 4, 16, 11, 16, "swe", 2, glaze=PANE, tall=3, start=1)
    b.door(12, 16, 11, "s")
    b.flat(8, 4, 16, 11, 20, QUARTZ, edge=slab(7, True))
    b.bed(15, 16, 6, "n"), b.chest(9, 16, 5), b.furnace(10, 16, 5), b.table(9, 16, 9)
    b.fill(5, 15, 13, 8, 15, 16, WATER)
    b.walls(4, 16, 12, 9, 16, 17, slab(7))
    b.chair(12, 16, 15, "s", S_QUARTZ), b.chair(13, 16, 15, "s", S_QUARTZ)
    b.put(16, 16, 16, leaves(0)), b.put(16, 17, 16, leaves(0))
    b.goal(9, 12, 16, 16, 16)
    b.goal(6, 6, 14, 14, 1)
    b.fill(9, 20, 8, 9, 23, 8, IRONBARS)
    street(b, 19, 20)
    return b


def supermarket():
    b = B(33, 13, 25, wool(7))
    b.shell(2, 2, 30, 15, 0, 5, LGREY, QUARTZ)
    b.windows(2, 2, 30, 15, 1, "s", 1, glaze=PANE, tall=3, start=2)
    b.walls(2, 5, 2, 30, 5, 15, LIME)
    b.flat(2, 2, 30, 15, 6, GREY, parapet=LGREY)
    b.door(15, 1, 15, "s"), b.door(17, 1, 15, "s")
    b.fill(12, 4, 16, 20, 4, 18, slab(7, True))
    fill = (HAY, MELON, PUMPKIN, BOOKS, wool(14), wool(11))
    for n, x in enumerate(range(5, 27, 4)):
        for z in range(4, 10):
            b.put(x, 1, z, fill[n % 6])
            b.put(x, 2, z, fill[(n + z) % 6])
    for x in (6, 11, 20, 25):
        b.put(x, 1, 12, QCHIS), b.put(x + 1, 1, 12, QCHIS), b.put(x, 2, 12, (72, 0))
    for x in range(6, 30, 6):
        for z in (5, 11):
            b.set(x, 5, z, GLOW)
    b.walls(6, 7, 4, 10, 7, 7, IRONBARS), b.walls(22, 7, 8, 26, 8, 11, IRON)
    for x in range(3, 31, 4):
        b.path(x, 19, x, 23, wool(0))
    car(b, 4, 20, 14), car(b, 16, 20, 3), car(b, 24, 20, 0)
    return b


def metro_entrance():
    b = B(27, 17, 19, None)
    b.fill(0, 0, 0, 26, 7, 18, STONE)
    b.fill(0, 8, 0, 26, 8, 18, LGREY)
    # underground platform
    b.clear(2, 2, 3, 24, 6, 15)
    b.fill(2, 1, 3, 24, 1, 15, SBRICK)
    b.fill(2, 1, 4, 24, 1, 7, GRAVEL)
    for x in range(2, 25):
        b.set(x, 2, 5, (66, 1))
    b.walls(1, 2, 2, 25, 6, 16, WHITE)
    b.walls(1, 4, 2, 25, 4, 16, BLUE)
    for x in range(5, 24, 5):
        b.fill(x, 2, 9, x, 6, 9, QPILLAR)
        b.set(x, 7, 11, GLOW), b.set(x, 7, 5, GLOW)
        b.chair(x + 1, 2, 9, "w", S_QUARTZ)
    b.fill(6, 2, 4, 13, 4, 6, RED)
    b.walls(6, 3, 4, 13, 3, 6, glass(3))
    b.flight(14, 1, 12, "e", 7, S_SB, width=2)
    # surface pavilion
    b.walls(13, 9, 11, 22, 9, 14, IRONBARS)
    b.clear(22, 9, 12, 22, 9, 13)
    for x in (13, 23):
        for z in (10, 15):
            b.fill(x, 9, z, x, 12, z, IRON)
    b.fill(12, 13, 9, 24, 13, 16, glass(3))
    b.walls(12, 13, 9, 24, 13, 16, QUARTZ)
    b.lamp(11, 9, 16, 3, IRONBARS)
    b.walls(10, 14, 16, 11, 14, 16, BLUE) if False else None
    street(b, 0, 1)
    b.goal(3, 9, 12, 14, 2)
    # steps up from the walkability start level to street level
    b.clear(0, 1, 17, 8, 10, 18)
    b.fill(0, 0, 17, 8, 0, 18, STONE)
    b.flight(1, 0, 17, "e", 8, S_SB, width=2, under=STONE)
    return b


def observatory():
    b = B(23, 24, 23, GRASS)
    c = 11
    b.disc(c, 0, c, 8, SBRICK)
    for y in range(1, 9):
        b.disc(c, y, c, 7, QUARTZ, ring=True)
    b.disc(c, 9, c, 8, slab(7, True))
    b.disc(c, 9, c, 6, planks(1))
    b.dome(c, 10, c, 7, IRON)
    b.clear(c, 10, c - 8, c + 1, 17, c - 2)
    for i in range(8):
        b.set(c, 11 + i, c - i - 1, IRONBARS if i < 2 else COALB)
    b.fill(c, 10, c, c, 11, c, IRON)
    b.door(c, 1, c + 7, "s")
    for dx, dz in ((7, 0), (-7, 0), (0, -7)):
        b.fill(c + dx, 3, c + dz, c + dx, 6, c + dz, glass(3))
    b.flight(c - 5, 0, c + 3, "n", 9, S_QUARTZ, width=2)
    b.goal(c - 3, c - 3, c + 3, c + 3, 1), b.goal(c - 3, c - 1, c + 3, c + 3, 10)
    b.shelf(c - 2, 1, c - 6, c + 2, c - 6, 3)
    b.table(c + 2, 1, c), b.chair(c + 2, 1, c + 1, "s")
    b.set(c, 8, c, GLOW)
    b.path(c, 20, c, 22, SBRICK)
    b.spruce(3, 19, 7), b.spruce(19, 19, 6), b.spruce(19, 3, 7)
    b.plants(0, 0, 22, 22)
    return b


def cinema():
    b = B(23, 17, 29, LGREY)
    b.shell(3, 3, 19, 22, 0, 9, BLACK, wool(14), light=False, goal=False)
    b.fill(5, 3, 3, 17, 8, 3, wool(0))
    b.walls(4, 2, 3, 18, 9, 3, BLACK) if False else None
    for i, z in enumerate(range(9, 19, 2)):
        y = i // 2 + 1
        for x0, x1 in ((4, 9), (13, 18)):
            if y > 1:
                b.fill(x0, 1, z, x1, y - 1, z + 1, wool(15))
        for x in (5, 6, 7, 8, 9, 13, 14, 15, 16, 17):
            b.put(x, y, z + 1, stair(S_NB, "s"))
    for z in range(6, 21, 5):
        for x, s in ((4, "w"), (18, "e")):
            b.set(x, 7, z, GLOW)
    b.flat(3, 3, 19, 22, 10, GREY, parapet=BLACK)
    b.door(11, 1, 22, "s")
    b.fill(3, 5, 23, 19, 5, 25, RED)
    b.walls(3, 5, 23, 19, 5, 25, GLOW)
    for x in (6, 16):
        b.fill(x, 1, 25, x, 4, 25, IRON)
    b.walls(8, 6, 22, 14, 9, 22, RED)
    b.fill(9, 7, 22, 13, 8, 22, GLOW)
    b.put(8, 1, 23, QCHIS), b.put(14, 1, 23, QCHIS)
    b.goal(5, 4, 17, 8, 1), b.goal(5, 20, 17, 21, 1)
    street(b, 27, 28)
    return b


def highrise_crane():
    b = B(31, 30, 23, DIRT)
    for f in range(4):
        y = f * 5
        b.fill(3, y, 3, 17, y, 15, (159, 8) if f else SBRICK)
        for x in (3, 10, 17):
            for z in (3, 9, 15):
                if f < 3 or x == 3:
                    b.fill(x, y + 1, z, x, y + 4, z, IRON)
        if f:
            b.goal(5, 5, 12, 13, y + 1)
    b.fill(12, 15, 3, 17, 15, 15, IRONBARS)
    for f in range(3):
        b.flight(5 + f * 3, f * 5, 5 if f != 1 else 11, "s" if f != 1 else "n", 5, S_SB, width=2)
    b.walls(3, 1, 3, 17, 2, 3, BRICK)
    b.walls(3, 6, 3, 10, 7, 3, BRICK)
    b.fill(24, 1, 8, 24, 25, 8, wool(4))
    b.fill(8, 25, 8, 29, 25, 8, wool(4))
    b.fill(27, 23, 7, 29, 24, 9, COALB)
    b.fill(24, 26, 8, 24, 27, 8, wool(4))
    b.fill(12, 19, 8, 12, 24, 8, IRONBARS)
    b.fill(11, 18, 7, 13, 18, 9, IRON)
    b.shell(20, 17, 27, 21, 0, 3, YELLOW, planks(1))
    b.door(23, 1, 17, "n")
    b.windows(20, 17, 27, 21, 2, "s", 2, tall=1)
    b.flat(20, 17, 27, 21, 4, LGREY)
    b.table(22, 1, 19), b.chest(26, 1, 20, "n")
    for x in (4, 5, 6):
        b.put(x, 1, 19, BRICK), b.put(x, 2, 19, BRICK)
    b.put(8, 1, 19, SAND), b.put(9, 1, 19, SAND), b.put(8, 2, 19, SAND)
    car(b, 12, 19, 4)
    b.walls(0, 1, 0, 30, 1, 22, FENCE)
    b.clear(16, 1, 22, 19, 1, 22)
    return b


BUILDS = [
    ("Villa z baseinom - pool villa", villa), ("Ofisna vezha - glass office tower", office_tower),
    ("Kaviarnia - corner cafe", cafe), ("Pozhezhna chastyna - fire station", fire_station),
    ("Zakusochna - roadside diner", diner), ("Shkola - school", school), ("Likarnia - hospital", hospital),
    ("AZS - gas station", gas_station), ("Bank z seifom - bank and vault", bank),
    ("Bahatopoverkhivka - apartment block", apartments), ("Skeitpark", skate_park),
    ("Halereia - art gallery", modern_library_pavilion), ("Avtostantsiia - bus terminal", bus_terminal),
    ("Akvapark - pool and slide", water_park_pool), ("Penthaus - penthouse tower", rooftop_penthouse),
    ("Supermarket", supermarket), ("Metro - station with entrance", metro_entrance),
    ("Observatoriia - observatory", observatory), ("Kinoteatr - cinema", cinema),
    ("Budova z kranom - construction site", highrise_crane),
]
