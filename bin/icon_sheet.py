#!/usr/bin/env python3
"""
A contact sheet (PNG) of SVG icons, to check them: each icon of <icons dir> (light/<name>.svg, and
its variant dark/<name>_dark.svg) at 16 and 64 px, and at 16 px enlarged, on a light and a dark
background. Needs Python 3 with PyGObject (GdkPixbuf, with its SVG loader) and Pillow.
Usage: icon_sheet.py <out.png> <icons dir> <name>...
"""
import os, sys
import gi
gi.require_version('GdkPixbuf', '2.0')
from gi.repository import GdkPixbuf
from PIL import Image, ImageDraw

def load(path, size):
    pb = GdkPixbuf.Pixbuf.new_from_file_at_size(path, size, size)
    if not pb.get_has_alpha():
        pb = pb.add_alpha(False, 0, 0, 0)
    return Image.frombytes('RGBA', (pb.get_width(), pb.get_height()), pb.get_pixels(), 'raw', 'RGBA', pb.get_rowstride())

out, d, names = sys.argv[1], sys.argv[2], sys.argv[3:]
cellw, cellh = 230, 90
sheet = Image.new('RGB', (cellw * 2, cellh * len(names)), 'white')
draw = ImageDraw.Draw(sheet)
for i, n in enumerate(names):
    for j, (variant, bg) in enumerate([(f'{d}/light/{n}.svg', (255, 255, 255)), (f'{d}/dark/{n}_dark.svg', (30, 30, 36))]):
        x, y = j * cellw, i * cellh
        draw.rectangle([x, y, x + cellw - 1, y + cellh - 1], fill=bg)
        if os.path.exists(variant):
            for size, ox in [(16, 6), (64, 40)]:
                im = load(variant, size)
                sheet.paste(im, (x + ox, y + 4), im)
            big = load(variant, 16).resize((64, 64), Image.NEAREST)
            sheet.paste(big, (x + 112, y + 4), big)
        draw.text((x + 4, y + 74), n, fill=(128, 128, 128))
sheet.save(out)
