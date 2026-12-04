#!/usr/bin/env python3
"""Generate Dirt Slab's mod menu icon: a little hillside that steps up in half
blocks. Seen three-quarter from above the way a Minecraft inventory block is
drawn, four columns climb away from the viewer: a dirt path slab nearest, two
grass blocks either side of it, and at the back a grass block with a grass slab
on top, a poppy planted on the slab. Every step is half a block, so the half
height edges this mod adds are what the eye reads.

Every face is a vanilla texture at 2x (one texture pixel to a 2x2 block of
icon pixels), sheared to the view, never resampled or smoothed; faces are lit
top, left and right like the game's own block icons, and a dark rim keeps the
silhouette against the sky when the mod menu draws it at 32px.

Pure stdlib PNG reader and writer (zlib + struct) so it runs without Pillow,
the same script generated art approach as the rest of the suite.
Deterministic: re-running produces identical bytes. Source pixels are read
straight out of the vanilla Minecraft jar.

Usage: python3 generate_icon.py [path/to/minecraft.jar]
"""

import glob
import os
import struct
import sys
import zipfile
import zlib

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "src/main/resources/assets/dirt-slab-justfatlard/icon.png")

_JAR = None


def minecraft_version():
    """The version this mod targets, so the icon is cut from the same jar the
    mod is built against rather than whatever happens to be cached."""
    path = os.path.join(HERE, "gradle.properties")
    if not os.path.exists(path):
        return None
    for line in open(path):
        key, sep, value = line.partition("=")
        if sep and key.strip() == "minecraft_version":
            return value.strip()
    return None


def find_jar():
    """Loom caches the remapped Minecraft jars after a build; that is where the
    vanilla art comes from. Override with an argument or $MINECRAFT_JAR."""
    global _JAR
    if _JAR:
        return _JAR
    if len(sys.argv) > 1:
        _JAR = sys.argv[1]
        return _JAR
    if os.environ.get("MINECRAFT_JAR"):
        _JAR = os.environ["MINECRAFT_JAR"]
        return _JAR
    cache = os.path.expanduser("~/.gradle/caches/fabric-loom")
    names = ("minecraft-merged.jar", "minecraft-client.jar")
    found = []
    version = minecraft_version()
    if version:
        for name in names:
            found += glob.glob(os.path.join(cache, version, name))
    if not found:
        for name in names:
            found += glob.glob(os.path.join(cache, "*", name))
    if not found:
        sys.exit("no cached Minecraft jar found: build the mod once, "
                 "or pass a jar path as the first argument")
    _JAR = max(found, key=os.path.getmtime)
    return _JAR


def vanilla(name):
    """Read assets/minecraft/textures/<name> out of the vanilla jar."""
    with zipfile.ZipFile(find_jar()) as jar:
        return decode_png(jar.read("assets/minecraft/textures/" + name))


def decode_png(data):
    """Minimal PNG reader: no interlacing, every colour type and bit depth
    vanilla actually ships. Returns rows of RGBA tuples."""
    pos = 8
    idat = b""
    width = height = depth = ctype = None
    palette = trns = None
    while pos < len(data):
        (length,) = struct.unpack(">I", data[pos:pos + 4])
        tag = data[pos + 4:pos + 8]
        body = data[pos + 8:pos + 8 + length]
        pos += 12 + length
        if tag == b"IHDR":
            width, height, depth, ctype, _, _, interlace = struct.unpack(">IIBBBBB", body)
            assert interlace == 0, "interlaced PNG not supported"
        elif tag == b"PLTE":
            palette = body
        elif tag == b"tRNS":
            trns = body
        elif tag == b"IDAT":
            idat += body
        elif tag == b"IEND":
            break

    channels = {0: 1, 2: 3, 3: 1, 4: 2, 6: 4}[ctype]
    stride = (width * channels * depth + 7) // 8
    step = max(1, (channels * depth) // 8)
    raw = zlib.decompress(idat)
    out = bytearray(stride * height)
    prev = bytearray(stride)
    p = 0
    for y in range(height):
        filt = raw[p]
        p += 1
        line = bytearray(raw[p:p + stride])
        p += stride
        if filt == 1:
            for i in range(step, stride):
                line[i] = (line[i] + line[i - step]) & 0xFF
        elif filt == 2:
            for i in range(stride):
                line[i] = (line[i] + prev[i]) & 0xFF
        elif filt == 3:
            for i in range(stride):
                a = line[i - step] if i >= step else 0
                line[i] = (line[i] + ((a + prev[i]) >> 1)) & 0xFF
        elif filt == 4:
            for i in range(stride):
                a = line[i - step] if i >= step else 0
                b = prev[i]
                c = prev[i - step] if i >= step else 0
                pa, pb, pc = abs(b - c), abs(a - c), abs(a + b - 2 * c)
                pr = a if (pa <= pb and pa <= pc) else (b if pb <= pc else c)
                line[i] = (line[i] + pr) & 0xFF
        out[y * stride:(y + 1) * stride] = line
        prev = line

    pixels = []
    if depth < 8:
        per = 8 // depth
        mask = (1 << depth) - 1
        for y in range(height):
            base = y * stride
            row = []
            for x in range(width):
                i = x * channels
                value = (out[base + i // per] >> (8 - depth * (i % per + 1))) & mask
                if ctype == 3:
                    r, g, b = palette[value * 3:value * 3 + 3]
                    a = trns[value] if trns and value < len(trns) else 255
                    row.append((r, g, b, a))
                else:
                    v = value * 255 // mask
                    row.append((v, v, v, 255))
            pixels.append(row)
        return pixels

    for y in range(height):
        base = y * stride
        row = []
        for x in range(width):
            i = base + x * channels
            if ctype == 6:
                row.append(tuple(out[i:i + 4]))
            elif ctype == 2:
                row.append((out[i], out[i + 1], out[i + 2], 255))
            elif ctype == 4:
                row.append((out[i], out[i], out[i], out[i + 1]))
            elif ctype == 0:
                key = trns and out[i] == struct.unpack(">H", trns[:2])[0]
                row.append((out[i], out[i], out[i], 0 if key else 255))
            else:
                r, g, b = palette[out[i] * 3:out[i] * 3 + 3]
                a = trns[out[i]] if trns and out[i] < len(trns) else 255
                row.append((r, g, b, a))
        pixels.append(row)
    return pixels


def write_png(path, pixels):
    """pixels: rows of RGBA tuples."""
    height = len(pixels)
    width = len(pixels[0])
    raw = b"".join(b"\x00" + b"".join(bytes(px) for px in row) for row in pixels)

    def chunk(tag, body):
        c = tag + body
        return struct.pack(">I", len(body)) + c + struct.pack(">I", zlib.crc32(c))

    ihdr = struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0)
    png = (b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", ihdr)
           + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as f:
        f.write(png)
    print("wrote %s (%dx%d)" % (path, width, height))


def shade(px, factor):
    return (min(255, int(px[0] * factor)), min(255, int(px[1] * factor)),
            min(255, int(px[2] * factor)), px[3])



def tint(px, colour):
    return (px[0] * colour[0] // 255, px[1] * colour[1] // 255,
            px[2] * colour[2] // 255, px[3])



SIZE = 128
SKY = (0x8E, 0xB4, 0xEC, 0xFF)
RIM = (0x16, 0x17, 0x1C, 0xFF)
TOP, LEFT, RIGHT = 1.0, 0.82, 0.6


def shade(px, factor):
    return (min(255, int(px[0] * factor)), min(255, int(px[1] * factor)),
            min(255, int(px[2] * factor)), px[3])


def tint(px, colour):
    return (px[0] * colour[0] // 255, px[1] * colour[1] // 255,
            px[2] * colour[2] // 255, px[3])


def over(base, top):
    """Lay top over base where top is opaque (vanilla's overlays are 0 or 255)."""
    return [[t if t[3] else b for b, t in zip(rb, rt)] for rb, rt in zip(base, top)]


class Canvas:
    """A 128px square drawn in the isometric view of a Minecraft inventory
    block: x runs down to the right, z down to the left, y up. One texture
    pixel covers K screen units, so every face is a vanilla texture at a
    whole-number scale, sheared to the view but never resampled; a depth
    buffer sorts what hides what."""

    def __init__(self, ox, oy, k, ground=SKY):
        self.ox, self.oy, self.k = ox, oy, k
        self.px = [[ground] * SIZE for _ in range(SIZE)]
        self.depth = [[None] * SIZE for _ in range(SIZE)]

    def put(self, sx, sy, d, colour):
        if 0 <= sx < SIZE and 0 <= sy < SIZE and colour[3]:
            if self.depth[sy][sx] is None or d >= self.depth[sy][sx]:
                self.depth[sy][sx] = d
                self.px[sy][sx] = colour

    def box(self, x0, y0, z0, w, h, d, left, right=None, top=None):
        """A solid box in texture pixels from (x0, y0, z0), w along x, h up,
        d along z. left is the texture of the face toward +z, right toward +x;
        a face's texture is read from its top-left corner."""
        k = self.k
        right = right or left
        top = top or left
        x0, y0, z0 = x0 * k, y0 * k, z0 * k
        x1, y1, z1 = x0 + w * k, y0 + h * k, z0 + d * k
        xs = [x - z for x in (x0, x1) for z in (z0, z1)]
        ys = [(x + z) / 2 - y for x in (x0, x1) for z in (z0, z1) for y in (y0, y1)]
        for sy in range(int(min(ys)) + self.oy - 1, int(max(ys)) + self.oy + 2):
            for sx in range(int(min(xs)) + self.ox - 1, int(max(xs)) + self.ox + 1):
                X = sx - self.ox + 0.5
                Y = sy - self.oy + 0.5
                s = 2 * (Y + y1)
                x, z = (s + X) / 2, (s - X) / 2
                if top and x0 <= x < x1 and z0 <= z < z1:
                    self.face(sx, sy, x + y1 + z, top, (x - x0) // k, (z - z0) // k, TOP)
                    continue
                z = x1 - X
                y = (x1 + z) / 2 - Y
                if z0 <= z < z1 and y0 <= y < y1:
                    self.face(sx, sy, x1 + y + z, right, (z1 - z) // k, (y1 - y) // k, RIGHT)
                    continue
                x = X + z1
                y = (x + z1) / 2 - Y
                if x0 <= x < x1 and y0 <= y < y1:
                    self.face(sx, sy, x + y + z1, left, (x - x0) // k, (y1 - y) // k, LEFT)

    def face(self, sx, sy, d, tex, u, v, light):
        u, v = int(u), int(v)
        self.put(sx, sy, d, shade(tex[v % len(tex)][u % len(tex[0])], light))

    def sprite(self, cx, y0, cz, tex, scale=None, light=1.0):
        """A flat sprite standing on the plane x + z = cx + cz, which this view
        shows face on: a crossed plant's front quad, or an item in the air.
        (cx, y0, cz) is the middle of its bottom edge, in texture pixels."""
        k = scale or self.k
        X0, Z0, Y0 = cx * self.k, cz * self.k, y0 * self.k
        w, h = len(tex[0]), len(tex)
        bx = int(X0 - Z0) + self.ox - w * k // 2
        by = int((X0 + Z0) / 2 - Y0) + self.oy - h * k
        for v in range(h):
            for u in range(w):
                c = tex[v][u]
                if not c[3]:
                    continue
                for dy in range(k):
                    for dx in range(k):
                        self.put(bx + u * k + dx, by + v * k + dy, X0 + Z0 + Y0 + 1, shade(c, light))

    def rimmed(self, rim=RIM):
        out = [row[:] for row in self.px]
        for y in range(SIZE):
            for x in range(SIZE):
                if self.depth[y][x] is not None:
                    continue
                if any(0 <= y + dy < SIZE and 0 <= x + dx < SIZE
                       and self.depth[y + dy][x + dx] is not None
                       for dy, dx in ((-1, 0), (1, 0), (0, -1), (0, 1))):
                    out[y][x] = rim
        return out


GRASS = (0x91, 0xBD, 0x59)


def textures():
    names = ("grass_block_top", "grass_block_side", "grass_block_side_overlay",
             "dirt_path_top", "dirt_path_side", "poppy")
    t = {n: vanilla("block/%s.png" % n) for n in names}
    t["grass_top"] = [[tint(p, GRASS) for p in row] for row in t["grass_block_top"]]
    t["grass_side"] = over(t["grass_block_side"],
                           [[tint(p, GRASS) for p in row] for row in t["grass_block_side_overlay"]])
    return t


def build_icon():
    """Four columns, two blocks a side, each half a block taller than the one
    in front of it. A slab's side is the top half of the block's side, as the
    mod's models cut it; the path slab is a pixel lower still, as vanilla's
    path is."""
    t = textures()
    gs, gt = t["grass_side"], t["grass_top"]
    ps, pt = t["dirt_path_side"][1:8], t["dirt_path_top"]
    c = Canvas(64, 60, 2)
    c.box(0, 0, 0, 16, 24, 16, gs[:8] + gs, gs[:8] + gs, gt)   # block with a grass slab on it
    c.box(0, 0, 16, 16, 16, 16, gs, gs, gt)                     # grass block, left
    c.box(16, 0, 0, 16, 16, 16, gs, gs, gt)                     # grass block, right
    c.box(16, 0, 16, 16, 7, 16, ps, ps, pt)                     # path slab, nearest
    c.sprite(8, 24, 8, t["poppy"])                              # a poppy on the top slab
    return c.rimmed()


if __name__ == "__main__":
    write_png(OUT, build_icon())
