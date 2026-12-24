"""Minimal .schematic (MCEdit, 1.7.10) reader/writer. Reader treats input as untrusted."""
import gzip, io, struct

MAX_RAW = 64 * 1024 * 1024

def read(data):
    """Returns the root compound of a gzipped NBT blob."""
    raw = gzip.GzipFile(fileobj=io.BytesIO(data)).read(MAX_RAW + 1)
    if len(raw) > MAX_RAW:
        raise ValueError("too large")
    f = io.BytesIO(raw)

    def take(n):
        b = f.read(n)
        if n < 0 or len(b) != n:
            raise ValueError("truncated")
        return b

    def num(fmt):
        return struct.unpack(">" + fmt, take(struct.calcsize(fmt)))[0]

    def payload(t, depth):
        if depth > 32:
            raise ValueError("too deep")
        if 1 <= t <= 6:
            return num("bhiqfd"[t - 1])
        if t == 7:
            return take(num("i"))
        if t == 8:
            return take(num("H")).decode("utf-8", "replace")
        if t == 9:
            item, n = num("b"), num("i")
            if n < 0 or n > len(raw):
                raise ValueError("bad list")
            return [payload(item, depth + 1) for _ in range(n)]
        if t == 10:
            out = {}
            while True:
                k = num("b")
                if k == 0:
                    return out
                name = payload(8, depth)
                out[name] = payload(k, depth + 1)
        if t == 11:
            return list(struct.iter_unpack(">i", take(4 * num("i"))))
        raise ValueError("bad tag %d" % t)

    if num("b") != 10:
        raise ValueError("not a compound")
    payload(8, 0)
    return payload(10, 0)

def check(data):
    """Validates a schematic; returns (w, h, l, blocks, meta) or raises ValueError."""
    r = read(data)
    w, h, l = (r.get(k, 0) for k in ("Width", "Height", "Length"))
    blocks, meta = r.get("Blocks", b""), r.get("Data", b"")
    if min(w, h, l) <= 0 or len(blocks) != w * h * l or len(meta) != len(blocks):
        raise ValueError("bad size")
    if r.get("Materials", "Alpha") != "Alpha":
        raise ValueError("not Alpha materials")
    if "AddBlocks" in r or max(blocks) > 175:
        raise ValueError("non-vanilla ids")
    if len(blocks) - blocks.count(0) < 150 or len(set(blocks) - {0}) <= 3:
        raise ValueError("trivial")
    return w, h, l, blocks, meta

def write(w, h, l, blocks, meta):
    def name(t, n):
        return struct.pack(">bH", t, len(n)) + n.encode()
    out = name(10, "Schematic")
    for k, v in (("Width", w), ("Height", h), ("Length", l)):
        out += name(2, k) + struct.pack(">h", v)
    out += name(8, "Materials") + struct.pack(">H", 5) + b"Alpha"
    for k, v in (("Blocks", blocks), ("Data", meta)):
        out += name(7, k) + struct.pack(">i", len(v)) + bytes(v)
    for k in ("Entities", "TileEntities"):
        out += name(9, k) + struct.pack(">bi", 10, 0)
    return gzip.compress(out + b"\0", mtime=0)
