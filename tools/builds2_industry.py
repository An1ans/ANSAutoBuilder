"""Industrial halls with clear floor space for GTNH machines: ANS301-ANS320."""
from genlib2 import *

STEEL, DARK, PALE, WARN = hclay(9), hclay(15), hclay(8), (35, 4)


def pad(b, x0, z0, x1, z1, y=0, c=None):
    """Marked machine pad: hazard border in the floor, nothing above."""
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            edge = x in (x0, x1) or z in (z0, z1)
            b.set(x, y, z, (c or (WARN if (x + z) % 2 else wool(15))) if edge else IRON)


def lights(b, x0, z0, x1, z1, y, step=6):
    """Glowstone set into the ceiling/roof deck."""
    for x in range(x0 + 2, x1 - 1, step):
        for z in range(z0 + 2, z1 - 1, step):
            b.set(x, y, z, GLOW)


def shed(b, x0, z0, x1, z1, h, wall, frame, floor, step=6, glaze=PANE, win=(3, 3)):
    """Framed hall: floor, walls, buttressing pilasters and clerestory bays."""
    b.shell(x0, z0, x1, z1, 0, h, wall, floor, light=False)
    for x in list(range(x0, x1, step)) + [x1]:
        for z, o in ((z0, z0 - 1), (z1, z1 + 1)):
            b.fill(x, 1, z, x, h, z, frame)
            b.fill(x, 1, o, x, h - 2, o, frame)
    for z in list(range(z0, z1, step)) + [z1]:
        for x, o in ((x0, x0 - 1), (x1, x1 + 1)):
            b.fill(x, 1, z, x, h, z, frame)
            b.fill(o, 1, z, o, h - 2, z, frame)
    y, t = win
    for x in range(x0 + 1, x1):
        if (x - x0) % step not in (0, 1, step - 1):
            for z in (z0, z1):
                b.fill(x, y, z, x, min(h - 1, y + t - 1), z, glaze)
    b.walls(x0, h, z0, x1, h, z1, frame)
    for x in range(x0 + 3, x1 - 1, step):
        b.torch(x, 3, z0 + 1, "n"), b.torch(x, 3, z1 - 1, "s")
        b.set(x, 2, z0, GLOW), b.set(x, 2, z1, GLOW)


def gate(b, x, z, side, w=3, h=4, frame=(35, 4)):
    """Open roll-up doorway centred on (x, z) in wall 'side'."""
    ax, az = (1, 0) if side in "ns" else (0, 1)
    dx, dz = DIRS[side]
    for k in range(-(w // 2) - 1, w // 2 + 2):
        for y in range(1, h + 2):
            edge = abs(k) == w // 2 + 1 or y == h + 1
            b.set(x + ax * k, y, z + az * k, frame if edge else AIR)
            if not edge:
                b.set(x + ax * k + dx, y, z + az * k + dz, AIR)


def stack(b, x, z, h, block=BRICK, r=1, y=0, band=(35, 14)):
    b.fill(x - r, y + 1, z - r, x + r, y + h, z + r, block)
    b.fill(x - r + 1, y + 1, z - r + 1, x + r - 1, y + h, z + r - 1, AIR)
    b.walls(x - r, y + h - 2, z - r, x + r, y + h - 2, z + r, band)
    b.walls(x - r, y + h - 6, z - r, x + r, y + h - 6, z + r, band)


def tank(b, cx, cz, r, h, shellb, band, y=0):
    for yy in range(y + 1, y + h + 1):
        b.disc(cx, yy, cz, r, band if (yy - y) % 4 == 0 else shellb, ring=True)
    b.dome(cx, y + h + 1, cz, r, shellb)


def machine_hall():
    b = B(35, 24, 27, DIRT)
    shed(b, 3, 4, 31, 22, 11, PALE, STEEL, SBRICK)
    for x in (6, 14, 22):
        for z in (7, 15):
            pad(b, x, z, x + 6, z + 5)
    gate(b, 3, 13, "w"), gate(b, 31, 13, "e"), gate(b, 17, 22, "s", 5, 5)
    b.gable(3, 4, 31, 22, 12, S_NB, NBRICK, STEEL)
    for x in range(6, 30, 6):
        b.fill(x, 11, 5, x, 11, 21, IRONBARS)
        b.set(x, 10, 9, GLOW), b.set(x, 10, 17, GLOW)
    b.path(16, 23, 18, 26, SBRICK)
    return b


def cleanroom():
    """Sealed white cube with an airlock, for GT cleanroom setups."""
    b = B(25, 14, 27, SBRICK)
    b.shell(3, 3, 17, 17, 0, 9, QUARTZ, IRON, light=False)
    for x in (3, 7, 13, 17):
        for z in (3, 17):
            b.fill(x, 1, z, x, 9, z, IRON)
    for a in (5, 9, 13, 15):
        b.fill(3, 4, a, 3, 6, a, glass(3)), b.fill(17, 4, a, 17, 6, a, glass(3))
        b.fill(a, 4, 3, a, 6, 3, glass(3))
    b.flat(3, 3, 17, 17, 10, QUARTZ, parapet=IRON)
    lights(b, 3, 3, 17, 17, 10, 4)
    b.shell(8, 17, 12, 21, 0, 4, QUARTZ, IRON, light=False)
    b.door(10, 1, 21, "s", 64), b.door(10, 1, 17, "s", 64)
    b.flat(8, 18, 12, 21, 5, QUARTZ)
    b.set(10, 4, 19, GLOW)
    pad(b, 7, 6, 13, 12)
    b.chest(4, 1, 4), b.chest(5, 1, 4), b.put(6, 1, 4, CRAFT)
    stack(b, 21, 6, 12, IRON, 1)
    b.fill(18, 8, 6, 20, 8, 6, IRONBARS)
    for z in (11, 15):
        tank(b, 21, z, 2, 4, IRON, STEEL)
    b.path(10, 22, 10, 26, QUARTZ)
    return b


def foundry_ebf():
    """Two-bay foundry with tall furnace bay and casting channels."""
    b = B(39, 30, 27, COBBLE)
    shed(b, 3, 4, 19, 22, 8, BRICK, SBRICK, SBRICK, 4, IRONBARS)
    shed(b, 19, 4, 35, 22, 15, NBRICK, SBRICK, SBRICK, 4, glass(1), (4, 8))
    gate(b, 19, 13, "w", 7, 5), gate(b, 11, 22, "s", 5, 5), gate(b, 27, 22, "s", 5, 6), gate(b, 35, 13, "e")
    b.gable(3, 4, 18, 22, 9, S_BRICK, slab(4), BRICK, axis="z", over=0)
    b.flat(19, 4, 35, 22, 16, DARK, parapet=NBRICK, merlon=True)
    lights(b, 19, 4, 35, 22, 16, 5)
    for x in (23, 31):
        stack(b, x, 7, 12, BRICK, 1, 16)
    pad(b, 23, 8, 31, 16)
    for z in (9, 17):
        b.path(6, z, 17, z, NETHERRACK)
        for x in range(6, 18, 3):
            b.set(x, 1, z, CAULDRON)
    b.furnace(5, 1, 5), b.furnace(6, 1, 5), b.furnace(7, 1, 5), b.put(9, 1, 5, (145, 0)), b.chest(11, 1, 5)
    b.path(11, 23, 11, 26, SBRICK), b.path(27, 23, 27, 26, SBRICK)
    return b


def boiler_house():
    b = B(31, 30, 23, DIRT)
    shed(b, 3, 5, 21, 17, 9, BRICK, COBBLE, SBRICK, 6)
    for x in (6, 11, 16):
        b.fill(x, 1, 6, x + 2, 4, 9, IRON)
        for k in range(3):
            b.set(x + k, 1, 9, (61, 3))
        b.fill(x + 1, 5, 7, x + 1, 9, 7, IRONBARS)
        stack(b, x + 1, 2, 22, BRICK, 1)
        b.fill(x + 1, 7, 4, x + 1, 7, 6, IRON)
    gate(b, 12, 17, "s"), gate(b, 21, 11, "e")
    b.flat(3, 5, 21, 17, 10, PALE, parapet=BRICK)
    lights(b, 3, 5, 21, 17, 10, 5)
    pad(b, 6, 12, 18, 15)
    tank(b, 26, 9, 3, 7, IRON, (35, 14))
    b.fill(22, 3, 9, 23, 3, 9, IRONBARS)
    for x in range(24, 29):
        for z in range(14, 19):
            for y in range(1, 4 - max(abs(x - 26), abs(z - 16))):
                b.set(x, y, z, COALB)
    b.fill(3, 1, 20, 8, 1, 21, log(0, "x")), b.fill(3, 2, 20, 8, 2, 20, log(0, "x"))
    b.path(12, 18, 12, 22, GRAVEL)
    return b


def refinery():
    """Open-air petrochemical yard: column, spheres, pipe rack, control hut."""
    b = B(37, 32, 29, SBRICK)
    b.walls(0, 1, 0, 36, 1, 28, IRONBARS)
    b.clear(16, 1, 28, 20, 1, 28)
    for x, h in ((7, 24), (13, 18)):
        for y in range(1, h):
            b.disc(x, y, 7, 2, IRON if y % 6 else STEEL, ring=True)
        b.disc(x, h, 7, 2, IRON)
        for y in range(6, h, 6):
            b.disc(x, y, 7, 3, slab(0, True), ring=True)
        b.fill(x, 1, 10, x, h, 10, (65, 3))
        b.set(x, h + 1, 7, IRONBARS), b.set(x, h + 2, 7, GLOW)
    for cx in (25, 32):
        b.dome(cx, 6, 7, 3, QUARTZ)
        for dy in range(1, 4):
            b.disc(cx, 6 - dy, 7, (3, 2.6, 1.5)[dy - 1], QUARTZ, ring=dy < 3)
        for dx, dz in ((2, 2), (-2, 2), (2, -2), (-2, -2)):
            b.fill(cx + dx, 1, 7 + dz, cx + dx, 5, 7 + dz, IRONBARS)
    for x in range(4, 34, 6):
        b.fill(x, 1, 13, x, 5, 13, IRON), b.fill(x, 1, 17, x, 5, 17, IRON)
        b.fill(x, 5, 13, x, 5, 17, STEEL)
    for z, c in ((14, (35, 14)), (15, (35, 4)), (16, (35, 13))):
        b.fill(3, 6, z, 33, 6, z, c)
    for x in (5, 14, 23):
        pad(b, x, 20, x + 6, 25)
    b.shell(30, 20, 35, 26, 0, 4, PALE, planks(1))
    b.door(30, 1, 23, "w")
    b.windows(30, 20, 35, 26, 2, "sw", 2, tall=1)
    b.flat(30, 20, 35, 26, 5, DARK)
    b.table(33, 1, 22), b.chair(33, 1, 23, "s"), b.chest(34, 1, 21)
    stack(b, 2, 24, 26, IRON, 1)
    b.set(2, 27, 24, NETHERRACK)
    return b


def warehouse():
    b = B(33, 18, 29, GRAVEL)
    shed(b, 3, 3, 29, 21, 8, hclay(3), IRON, SBRICK, 7, glass(0), (6, 2))
    for x in (6, 11, 20, 25):
        for z in range(6, 19):
            if z % 6 == 0:
                for y in range(1, 6):
                    b.set(x, y, z, FENCE), b.set(x + 1, y, z, FENCE)
            else:
                for y in (1, 3, 5):
                    b.set(x, y, z, (54, 4) if y == 1 else planks(1)), b.set(x + 1, y, z, (54, 5) if y == 1 else planks(1))
                    if (x + y + z) % 3 == 0:
                        b.set(x, y + 1, z, HAY if x < 15 else BOOKS)
    gate(b, 16, 21, "s", 5, 5)
    b.vault(3, 3, 29, 21, 9, 4, IRON, STEEL, STEEL, 7)
    for x in (10, 16, 23):
        b.hang(x, 12, 12, 2, IRONBARS)
    b.fill(8, 1, 22, 24, 1, 24, SBRICK), b.fill(14, 1, 22, 18, 1, 24, AIR)
    b.fill(7, 1, 22, 7, 1, 24, stair(S_SB, "e"))
    for x, c in ((8, 14), (20, 11)):
        b.fill(x, 2, 26, x + 4, 3, 27, wool(c)), b.fill(x + 5, 2, 26, x + 6, 3, 27, wool(0))
        b.fill(x, 1, 26, x, 1, 27, COALB), b.fill(x + 5, 1, 26, x + 5, 1, 27, COALB)
    return b


def assembly_line():
    """Long narrow hall with side mezzanine, sized for a GT assembly line."""
    b = B(51, 18, 19, DIRT)
    shed(b, 2, 2, 48, 16, 11, QUARTZ, hclay(11), STEEL, 8, glass(3), (7, 3))
    pad(b, 5, 8, 45, 11)
    b.fill(3, 5, 3, 47, 5, 5, slab(0, True))
    b.fill(3, 6, 5, 47, 6, 5, IRONBARS)
    for x in range(10, 46, 8):
        b.fill(x, 1, 3, x, 4, 3, IRON)
    b.flight(3, 0, 6, "e", 5, S_SB)
    b.clear(7, 6, 5, 8, 7, 5)
    b.goal(10, 3, 46, 4, 6)
    for x in range(5, 46, 4):
        b.chest(x, 1, 14, "n")
    gate(b, 2, 9, "w"), gate(b, 48, 9, "e"), gate(b, 26, 16, "s", 5, 5)
    for x in range(2, 48, 6):
        for k in range(6):
            b.fill(x + k, 12 + k // 2, 2, x + k, 12 + k // 2, 16, PALE)
        b.fill(x + 5, 12, 3, x + 5, 13, 15, GLASS)
    b.fill(3, 11, 9, 47, 11, 9, IRONBARS)
    for x in range(8, 45, 8):
        b.set(x, 10, 9, GLOW)
    return b


def silo_yard():
    b = B(33, 34, 23, DIRT)
    for i, x in enumerate((6, 15, 24)):
        tank(b, x, 7, 4, 20 + i * 2, (IRON, PALE, IRON)[i], STEEL)
        b.fill(x, 1, 12, x, 20, 12, (65, 3))
        b.fill(x, 1, 11, x, 20, 11, STEEL)
        b.door(x, 1, 3, "n")
    b.fill(6, 30, 7, 24, 30, 7, IRONBARS)
    for x in (6, 15, 24):
        b.fill(x, 24, 7, x, 29, 7, IRONBARS)
    b.path(2, 14, 30, 16, GRAVEL)
    for x in (4, 13, 22):
        pad(b, x, 17, x + 6, 21)
        b.chest(x + 3, 1, 18, "s")
    b.fill(29, 1, 2, 31, 3, 4, BRICK), b.fill(30, 4, 3, 30, 12, 3, IRONBARS)
    return b


def water_pump():
    b = B(29, 16, 25, GRASS)
    b.pond(2, 2, 17, 22, COBBLE)
    for x in (5, 10):
        b.fill(x, 0, 6, x, 0, 18, IRON)
        b.fill(x, 1, 7, x, 1, 18, IRONBARS)
    shed(b, 17, 5, 25, 19, 7, SBRICK, BRICK, planks(1), 4, pane(9))
    for z in (8, 14):
        b.fill(19, 1, z, 21, 2, z + 2, IRON)
        b.set(20, 3, z + 1, (118, 3))
    b.fill(11, 1, 12, 17, 1, 12, IRON)
    gate(b, 25, 12, "e"), b.door(21, 1, 19, "s")
    b.gable(17, 5, 25, 19, 8, S_SB, SBRICK, SBRICK, axis="z")
    b.set(21, 7, 12, GLOW)
    b.fill(19, 1, 20, 23, 1, 20, AIR)
    b.path(21, 20, 21, 24), b.path(26, 12, 28, 12)
    b.plants(0, 0, 28, 24)
    b.oak(25, 22, 4)
    return b


def reactor_hall():
    b = B(31, 24, 31, SBRICK)
    c = 15
    b.disc(c, 0, c, 12, IRON)
    for y in range(1, 9):
        b.disc(c, y, c, 11, QUARTZ if y not in (3, 4) else glass(5), ring=True)
    b.disc(c, 9, c, 12, DARK, ring=True)
    b.dome(c, 9, c, 11, PALE)
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        for y in range(9, 21):
            x, z = c + dx * round(math.sqrt(max(0, 121 - (y - 9) ** 2))), c + dz * round(math.sqrt(max(0, 121 - (y - 9) ** 2)))
            b.set(x, y, z, IRON)
    gate(b, c, c + 11, "s", 3, 4), gate(b, c, c - 11, "n", 3, 4)
    b.disc(c, 0, c, 6, WARN, ring=True)
    for dx, dz in ((8, 8), (-8, 8), (8, -8), (-8, -8)):
        b.set(c + dx, 0, c + dz, GLOW)
        b.fill(c + dx * 7 // 8, 1, c + dz * 7 // 8, c + dx * 7 // 8, 2, c + dz * 7 // 8, IRON)
    b.hang(c, 20, c, 4, IRONBARS)
    b.goal(c - 6, c - 6, c + 6, c + 6, 1)
    b.path(c - 1, c + 12, c + 1, 30, IRON)
    return b


def ore_processing():
    """Stepped hall: ore dump on top, processing floors cascading down."""
    b = B(37, 26, 23, DIRT)
    for i, (x0, h) in enumerate(((3, 16), (13, 11), (23, 7))):
        shed(b, x0, 4, x0 + 10, 18, h, (hclay(12), hclay(1), hclay(4))[i], log(1), COBBLE, 5, IRONBARS)
        b.gable(x0, 4, x0 + 10, 18, h + 1, (S_DARK, S_SPRUCE, S_OAK)[i], planks((5, 1, 0)[i]), (hclay(12), hclay(1), hclay(4))[i],
                axis="z", over=0)
        pad(b, x0 + 2, 7, x0 + 8, 14)
        b.set(x0 + 5, h - 1, 11, GLOW)
    for x in (13, 23):
        gate(b, x, 11, "w", 5, 4)
    gate(b, 3, 11, "w"), gate(b, 33, 11, "e"), gate(b, 18, 18, "s")
    for i in range(20):
        b.set(8 + i, max(3, 14 - i // 2), 16, IRON)
        b.set(8 + i, max(3, 14 - i // 2) + 1, 16, (66, 1))
    for x in range(34, 37):
        b.fill(x, 1, 3, x, 37 - x, 8, GRAVEL)
    b.path(18, 19, 18, 22, COBBLE)
    return b


def power_substation():
    b = B(29, 18, 23, GRAVEL)
    b.walls(1, 1, 1, 27, 2, 21, IRONBARS)
    b.clear(13, 1, 21, 15, 2, 21)
    for x in (5, 12, 19):
        b.fill(x, 0, 5, x + 3, 0, 9, SBRICK)
        b.fill(x, 1, 5, x + 3, 3, 8, STEEL)
        for k in range(x, x + 4, 2):
            b.fill(k, 1, 9, k, 2, 9, IRONBARS)
            b.fill(k, 4, 6, k, 5, 6, QUARTZ), b.set(k, 6, 6, GOLD)
    for x in (3, 25):
        for y in range(1, 15):
            k = 1 if y > 9 else 2
            for dx, dz in ((-k, -k), (k, -k), (-k, k), (k, k)):
                b.set(x + dx if k < 2 else x + dx // 2 * 1, y, 12 + dz if k < 2 else 12 + dz // 2, IRONBARS)
        b.fill(x, 15, 9, x, 15, 15, IRON)
    b.fill(4, 15, 9, 24, 15, 9, IRONBARS), b.fill(4, 15, 15, 24, 15, 15, IRONBARS)
    b.shell(10, 13, 18, 19, 0, 4, BRICK, SBRICK)
    b.door(14, 1, 19, "s", 64)
    b.windows(10, 13, 18, 19, 2, "we", 2, tall=1)
    b.flat(10, 13, 18, 19, 5, PALE, edge=slab(0, True))
    for x in range(11, 18):
        b.put(x, 1, 14, IRON), b.put(x, 2, 14, pane(14) if x % 2 else pane(5))
    b.chest(17, 1, 18, "n")
    b.path(14, 20, 14, 22)
    return b


def hangar_workshop():
    """Arched vehicle hangar, fully open front."""
    b = B(31, 21, 31, SBRICK)
    for z in range(3, 28):
        for x in range(3, 28):
            h = round(math.sqrt(max(0, 1 - ((x - 15) / 12.5) ** 2)) * 14)
            hn = min(round(math.sqrt(max(0, 1 - ((x + d - 15) / 12.5) ** 2)) * 14) for d in (-1, 0, 1))
            b.fill(x, max(1, min(h, hn + 1)), z, x, max(h, 1), z, IRON if z % 6 == 3 else PALE)
            if z == 3 and h > 1:
                b.fill(x, 1, z, x, h - 1, z, hclay(9) if x % 4 else IRON)
    for x in (3, 27):
        for z in range(6, 27, 6):
            b.fill(x, 1, z, x, 4, z + 1, glass(3))
    pad(b, 7, 8, 23, 22)
    for x in range(8, 24, 5):
        b.set(x, 0, 25, wool(0))
    b.shelf(8, 1, 4, 12, 4, 1, (58, 0)), b.put(14, 1, 4, (145, 0)), b.chest(16, 1, 4), b.chest(17, 1, 4)
    b.furnace(19, 1, 4), b.furnace(20, 1, 4)
    for z in (9, 15, 21):
        b.hang(15, 14, z, 2, IRONBARS)
    b.goal(8, 6, 22, 24, 1)
    b.path(14, 28, 16, 30, wool(0))
    return b


def distillery_tower():
    """Open steel frame with four platforms, ready for tall GT multiblocks."""
    b = B(23, 34, 23, SBRICK)
    for x in (4, 18):
        for z in (4, 18):
            b.fill(x, 1, z, x, 30, z, IRON)
    for n, y in enumerate((7, 14, 21, 28)):
        b.fill(4, y, 4, 18, y, 18, slab(0, True))
        b.walls(4, y + 1, 4, 18, y + 1, 18, IRONBARS)
        b.clear(8, y, 8, 14, y, 14)
        b.walls(7, y + 1, 7, 15, y + 1, 15, IRONBARS)
        for x, z in ((4, 4), (18, 4), (4, 18), (18, 18)):
            b.fill(x, y - 6, z, x, y + 1, z, IRON)
            b.set(x, y + 2, z, GLOW)
        b.goal(5, 5, 17, 6, y + 1)
    for n, y in enumerate((0, 7, 14, 21)):
        x, d, z = (5, "s", 7) if n % 2 == 0 else (17, "n", 15)
        b.flight(x, y, z, d, 7, S_SB)
    pad(b, 8, 8, 14, 14)
    for y in (7, 14, 21, 28):
        for x in (5, 17):
            b.line(x, y - 6, 4, 23 - x - 1 if False else x, y - 1, 4, IRONBARS)
        b.line(5, y - 6, 4, 17, y - 1, 4, IRONBARS)
    b.fill(11, 29, 4, 11, 32, 4, IRON), b.fill(11, 32, 4, 11, 32, 11, IRON), b.fill(11, 29, 11, 11, 31, 11, IRONBARS)
    return b


def workshop_brick():
    """Two-storey craftsman workshop with offices."""
    b = B(27, 20, 21, COBBLE)
    b.shell(3, 3, 23, 15, 0, 5, BRICK, planks(1), log(1))
    b.shell(3, 3, 23, 15, 5, 4, BRICK, planks(0), log(1))
    for x in (8, 13, 18):
        b.fill(x, 1, 3, x, 9, 3, log(1)), b.fill(x, 1, 15, x, 9, 15, log(1))
    b.windows(3, 3, 23, 15, 2, "nwe", 5, glaze=IRONBARS, tall=3, start=2)
    b.windows(3, 3, 23, 15, 7, "nswe", 3, tall=2, start=1)
    gate(b, 8, 15, "s", 5, 4, log(1)), b.door(19, 1, 15, "s")
    b.windows(14, 15, 18, 15, 2, "s", 2, start=1, tall=2)
    b.gable(3, 3, 23, 15, 10, S_DARK, planks(5), BRICK)
    pad(b, 5, 7, 11, 13)
    b.furnace(4, 1, 4), b.furnace(5, 1, 4), b.furnace(6, 1, 4), b.put(8, 1, 4, (145, 1)), b.put(10, 1, 4, CRAFT)
    b.chest(11, 1, 4), b.chest(12, 1, 4), b.shelf(14, 1, 4, 16, 4, 2, planks(5))
    b.flight(22, 0, 8, "n", 5, S_SPRUCE, under=planks(1))
    b.fill(13, 6, 4, 13, 9, 14, planks(1)), b.clear(13, 6, 9, 13, 7, 9)
    b.study(4, 4, 12, 10, 6)
    b.table(16, 6, 9), b.chair(15, 6, 9, "w"), b.chair(17, 6, 9, "e"), b.chest(18, 6, 4)
    for z in (6, 12):
        b.set(13, 5, z, GLOW)
    stack(b, 25, 5, 18, BRICK, 1)
    b.path(8, 16, 8, 20, SBRICK)
    return b


def loading_dock():
    b = B(35, 18, 27, wool(7))
    shed(b, 3, 3, 23, 13, 7, hclay(7), hclay(4), SBRICK, 5, glass(4), (5, 2))
    for x in (7, 13, 19):
        gate(b, x, 13, "s", 3, 4)
    b.flat(3, 3, 23, 13, 8, DARK, parapet=hclay(7))
    lights(b, 3, 3, 23, 13, 8, 5)
    pad(b, 6, 5, 20, 10)
    b.fill(3, 6, 14, 23, 6, 17, slab(0, True))
    for x in (4, 10, 16, 22):
        b.fill(x, 1, 17, x, 5, 17, IRON)
        b.chest(x + 1, 1, 15, "s"), b.put(x + 1, 2, 15, HAY)
    for x, c in ((26, 14), (26, 11), (26, 13)):
        pass
    for n, (z, y) in enumerate(((3, 1), (3, 4), (7, 1), (11, 1), (11, 4))):
        col = (14, 11, 13, 1, 4)[n]
        b.fill(26, y, z, 33, y + 2, z + 2, hclay(col))
        for x in range(27, 33, 2):
            b.fill(x, y, z + 2, x, y + 2, z + 2, wool(col))
    # gantry crane
    for z in (16, 24):
        b.fill(25, 1, z, 25, 12, z, wool(4)), b.fill(33, 1, z, 33, 12, z, wool(4))
        b.fill(25, 13, z, 33, 13, z, wool(4))
    b.fill(29, 14, 16, 29, 14, 24, COALB), b.fill(29, 9, 20, 29, 13, 20, IRONBARS)
    b.fill(27, 6, 19, 31, 8, 21, hclay(9))
    for x in range(4, 23, 6):
        b.path(x, 22, x, 26, wool(0))
    return b


def cooling_towers():
    b = B(41, 28, 25, GRAVEL)
    for cx in (10, 30):
        for y in range(1, 25):
            r = 6 + round(((y - 17) / 10) ** 2 * 1.6)
            b.disc(cx, y, 12, r, (35, 14) if y in (22, 23) else PALE if y > 2 else IRONBARS, ring=True)
        b.disc(cx, 0, 12, 7, WATER)
        b.disc(cx, 0, 12, 8, SBRICK, ring=True)
        b.clear(cx - 1, 1, 18, cx + 1, 2, 21)
        for k, dy in enumerate((24, 25, 26)):
            b.disc(cx + k, dy, 12, 3 - k, WEB, ring=True)
    b.fill(17, 3, 12, 23, 3, 12, IRON)
    b.fill(20, 1, 12, 20, 2, 12, IRON)
    b.shell(17, 18, 23, 23, 0, 3, BRICK, SBRICK)
    b.door(20, 1, 23, "s")
    b.windows(17, 18, 23, 23, 2, "we", 2, tall=1)
    b.flat(17, 18, 23, 23, 4, STEEL)
    b.table(19, 1, 20), b.chest(22, 1, 19)
    return b


def mine_headframe():
    b = B(29, 30, 25, DIRT)
    b.walls(6, 1, 6, 12, 1, 12, SBRICK)
    b.fill(8, 0, 8, 10, 0, 10, OBSIDIAN)
    for y in range(1, 22):
        k = 4 - y // 8
        for dx in (-k, k):
            for dz in (-k, k):
                b.set(9 + dx, y, 9 + dz, log(1))
        if y % 5 == 0:
            b.walls(9 - k, y, 9 - k, 9 + k, y, 9 + k, planks(1))
    b.fill(6, 22, 8, 13, 22, 10, planks(5))
    for dx, dy in ((0, -2), (0, 2), (2, 0), (-2, 0), (1, 1), (1, -1), (-1, 1), (-1, -1)):
        b.set(9 + dx, 25 + dy, 9, IRON)
    b.fill(9, 23, 9, 9, 25, 9, log(1))
    b.fill(9, 2, 9, 9, 21, 9, IRONBARS)
    b.line(11, 24, 9, 17, 6, 9, COALB)
    shed(b, 17, 5, 25, 13, 6, planks(1), log(1), COBBLE, 4)
    b.door(21, 1, 13, "s"), b.door(17, 1, 11, "w")
    b.gable(17, 5, 25, 13, 7, S_SPRUCE, planks(1), planks(1), axis="z")
    b.fill(20, 1, 6, 22, 2, 8, IRON), b.set(21, 5, 9, GLOW)
    for x in range(2, 27):
        b.set(x, 0, 17, COBBLE), b.set(x, 1, 17, (66, 1))
    for x in (4, 5, 6):
        b.fill(x, 1, 19, x, 7 - x, 22, COALB)
    for x in (12, 13, 14):
        b.fill(x, 1, 20, x, 1, 22, GRAVEL)
    b.put(14, 2, 21, GRAVEL)
    for x in (20, 23):
        b.chest(x, 1, 21, "n"), b.put(x + 1, 1, 21, planks(1))
    return b


def server_datacenter():
    b = B(31, 12, 23, LGREY if False else PALE)
    b.shell(3, 3, 27, 17, 0, 6, DARK, SBRICK, light=False)
    for x in range(4, 27, 3):
        b.fill(x, 1, 17, x, 6, 17, PALE)
        b.fill(x, 2, 3, x, 5, 3, glass(9))
    for z in (6, 10, 14):
        for x in list(range(6, 13)) + list(range(18, 25)):
            b.set(x, 1, z, COALB), b.set(x, 2, z, glass(5 if x % 2 else 9)), b.set(x, 3, z, COALB)
    b.rug(14, 4, 16, 16, 1, 9)
    b.door(15, 1, 17, "s", 64)
    b.flat(3, 3, 27, 17, 7, PALE, parapet=DARK)
    for x in range(6, 27, 6):
        for z in (8, 12):
            b.set(x, 7, z, GLOW)
    for x in range(5, 24, 6):
        b.walls(x, 8, 5, x + 3, 8, 8, IRON), b.fill(x + 1, 8, 6, x + 2, 8, 7, IRONBARS)
    b.fill(29, 1, 6, 29, 3, 14, IRON)
    b.walls(0, 1, 0, 30, 1, 22, IRONBARS)
    b.clear(14, 1, 22, 16, 1, 22)
    b.path(15, 18, 15, 22, SBRICK)
    return b


BUILDS = [
    ("Mashynna zala - GTNH machine hall", machine_hall), ("Chysta kimnata - cleanroom", cleanroom),
    ("Lyvarnia - blast furnace foundry", foundry_ebf), ("Kotelnia - boiler house", boiler_house),
    ("Naftopererobka - refinery yard", refinery), ("Sklad stelazhnyi - racked warehouse", warehouse),
    ("Skladalnyi tsekh - assembly line hall", assembly_line), ("Sylosy - silo tank farm", silo_yard),
    ("Nasosna - water pumping station", water_pump), ("Reaktornyi kupol - reactor dome", reactor_hall),
    ("Zbahachuvalna - ore processing cascade", ore_processing), ("Pidstantsiia - power substation", power_substation),
    ("Anhar - arched hangar workshop", hangar_workshop), ("Etazherka - multiblock tower frame", distillery_tower),
    ("Maisternia - two storey workshop", workshop_brick), ("Termin - loading dock and crane", loading_dock),
    ("Hradyrni - cooling towers", cooling_towers), ("Shakhta - mine headframe", mine_headframe),
    ("Servernyi tsentr - data hall", server_datacenter),
]


def greenhouse_lab():
    """Bio lab: sawtooth skylights over crop bays and a bench row, for GT bio lines."""
    b = B(33, 16, 25, SBRICK)
    shed(b, 3, 3, 29, 21, 6, QUARTZ, hclay(13), QUARTZ, 5, glass(5), (2, 3))
    for x0 in (5, 12, 19):
        b.fill(x0, 0, 6, x0 + 4, 0, 13, (60, 7))
        b.fill(x0 + 2, 0, 6, x0 + 2, 0, 13, WATER)
        for x in (x0, x0 + 1, x0 + 3, x0 + 4):
            for z in range(6, 14):
                b.set(x, 1, z, (59, 7) if x0 != 12 else (141, 7))
    pad(b, 6, 16, 18, 19)
    for x in range(22, 28):
        b.put(x, 1, 18, QCHIS)
    b.put(23, 2, 18, (117, 0)), b.put(25, 2, 18, (117, 0))
    b.chest(27, 1, 4), b.put(26, 1, 4, CAULDRON)
    gate(b, 16, 21, "s", 3, 4, hclay(13))
    for x0 in range(3, 28, 9):
        for k in range(8 if x0 < 21 else 9):
            b.fill(x0 + k, 7 + k // 3, 3, x0 + k, 7 + k // 3, 21, QUARTZ)
        b.fill(x0 + 7, 7, 4, x0 + 7, 8, 20, glass(3))
    for x in (8, 16, 24):
        b.set(x, 6, 12, GLOW)
    b.path(16, 22, 16, 24, QUARTZ)
    b.goal(5, 15, 27, 19, 1)
    return b


BUILDS.append(("Biolaboratoriia - bio lab greenhouse", greenhouse_lab))
