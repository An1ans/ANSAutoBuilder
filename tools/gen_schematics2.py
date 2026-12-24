#!/usr/bin/env python3
"""Regenerates the 100 GENERATED schematics ANS261-ANS360 inside ans-library.zip. Deterministic.

    python3 -I tools/gen_schematics2.py          # check and write
    python3 -I tools/gen_schematics2.py --check  # check only
"""
import hashlib, importlib, pathlib, sys, zipfile

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import schemlib, genlib2
from gen_schematics import ZIP, PREFIX, shape_key

THEMES = ("medieval", "modern", "industry", "farm", "landmark")
FIRST = 261
SOURCE = "tools/gen_schematics2.py (GENERATED)"


def catalogue():
    out = []
    for theme in THEMES:
        builds = importlib.import_module("builds2_" + theme).BUILDS
        assert len(builds) == 20, (theme, len(builds))
        out += builds
    return out


def main():
    failed, rows, made, seen = [], [], {}, set()
    with zipfile.ZipFile(ZIP) as z:
        old = {n: z.read(n) for n in z.namelist()}
    for name in list(old):
        short = name[len(PREFIX):]
        if name.endswith(".schematic"):
            if int(short[3:6]) >= FIRST:
                del old[name]
            else:
                seen.add(shape_key(*schemlib.check(old[name])))
    for number, (title, make) in enumerate(catalogue(), FIRST):
        b = make()
        failed += ["%d %s: %s" % (number, title, p) for p in genlib2.problems(b)[:6]]
        data = schemlib.write(b.w, b.h, b.l, b.b, b.m)
        key = shape_key(*schemlib.check(data))
        assert key not in seen, title
        seen.add(key)
        name = "ANS%03d GENERATED - %s.schematic" % (number, title)
        made[PREFIX + name] = data
        rows.append("%s,%s,%d,%d,%d,%s" % (name, SOURCE, b.w, b.h, b.l, hashlib.sha256(data).hexdigest()))
    print("\n".join(failed))
    if failed or "--check" in sys.argv:
        sys.exit(bool(failed))
    csv_name = next(n for n in old if n.endswith("sources.csv"))
    lines = [x for x in old[csv_name].decode("utf-8-sig").splitlines() if SOURCE not in x]
    old[csv_name] = ("\ufeff" + "\r\n".join(lines + rows) + "\r\n").encode()
    old.update(made)
    with zipfile.ZipFile(ZIP, "w", zipfile.ZIP_DEFLATED) as z:
        for name in sorted(old):
            info = zipfile.ZipInfo(name, (2020, 1, 1, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            z.writestr(info, old[name])
    print("added %d, total schematics: %d" % (len(made), sum(n.endswith(".schematic") for n in old)))


if __name__ == "__main__":
    main()
