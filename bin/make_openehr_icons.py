#!/usr/bin/env python3
"""
Redraws some of the icons of the openEHR RM classes, published in the openEHR BMM repository
(openehr-bmm/resources/icons, with light/<name>.svg and dark/<name>_dark.svg): composition, entry,
care_entry, section, item, item_structure, item_tree, history, event, point_event, interval_event,
slot (a question mark in the box of slots); and puts the other slot icons (cluster-slot,
element-slot) in the box of slots (3-sided, open on the right), removing their arrow (once: a slot
icon already boxed is left as it is).
Needs Python 3 with PyGObject (GdkPixbuf, with its SVG loader) and Pillow.
Usage: make_openehr_icons.py <icons dir>
"""
import os, re, sys, io
import gi
gi.require_version('GdkPixbuf', '2.0')
from gi.repository import GdkPixbuf
from PIL import Image

D = sys.argv[1]
SLOT_BOX_MARK = '<!-- slot box -->'
THEMES = {
    'light': dict(B='#385d8a', P='#a9c4e6', N='#1f3a5f', T='#2f7d92', G='#9aa0aa', E='#2f8cff'),
    'dark':  dict(B='#8DB2E3', P='#8DB2E3', N='#1f3a5f', T='#79c1d4', G='#8a909a', E='#5fb0ff'),
}
HEADER = '<svg xmlns="http://www.w3.org/2000/svg" width="64" height="64" viewBox="0 0 64 64" fill="none" stroke-linecap="round" stroke-linejoin="round">'

# the page of a composition (the CKM path, 15% bigger), in fill colour {fill}
PAGE = ('<g transform="translate(32 32) scale(1.15) translate(-32 -32)"><g transform="translate(0,64) scale(0.1,-0.1)" fill="{fill}" stroke="none">'
        '<path d="M120 337 l0 -274 26 -12 c68 -31 103 -26 206 28 53 28 114 53 137 57 l41 7 0 233 0 234 -205 0 -205 0 0 -273z"/></g></g>')

CLUSTER = ('<g transform="translate(3,0)"><g transform="translate(0,64) scale(0.1,-0.1)" fill="{fill}" stroke="none"><path d="M25 585 c-17 -16 -25 -35 -25 -60 0 -35 35 -85 60 -85 6 0 10 -60 10 '
           '-174 0 -149 2 -175 16 -180 9 -3 65 -6 126 -6 95 0 113 -3 135 -20 36 -28 93 -27 121 3 51 55 12 147 -63 147 -35 0 -85 -35 -85 -60 0 -6 -37 -10 -100 -10 '
           'l-100 0 0 90 0 90 100 0 c92 0 101 -2 124 -25 56 -56 146 -20 146 59 0 77 -91 116 -145 61 -14 -13 -25 -29 -25 -35 0 -6 -37 -10 -100 -10 l-100 0 0 33 c0 '
           '23 8 41 25 57 56 53 17 150 -60 150 -25 0 -44 -8 -60 -25z"/></g></g>')

# the events of a history on its time axis: (x, top, width); the axis is at y = 52
EVENTS = [(11, 26, 3), (21, 14, 2), (32, 30, 7), (43, 20, 4)]


def history(c, highlighted=None):
    """A time axis (blue, with an arrow) with events on it (grey; the one at [highlighted] in bright blue)."""
    lines = ''.join(f'<path d="M{x} 47 V{top}" stroke="{c["E"] if i == highlighted else c["G"]}" stroke-width="{w}" stroke-linecap="butt"/>'
                    for i, (x, top, w) in enumerate(EVENTS))
    axis = f'<path d="M5 52 H56 M50 46 L57 52 L50 58" stroke="{c["B"]}" stroke-width="4"/>'
    return lines + axis


def outline_cluster(colour):
    return (f'<g stroke="{colour}" stroke-width="4"><circle cx="13" cy="10" r="7"/><circle cx="49" cy="32" r="7"/><circle cx="49" cy="54" r="7"/>'
            f'<path d="M13 17 V54 H42 M13 32 H42"/></g>')


def icons(c):
    page = PAGE.format(fill=c['B'])
    light_page = PAGE.format(fill=c['P'])
    box = f'<rect x="17" y="12" width="30" height="32" rx="2" stroke="{c["N"]}" stroke-width="3"/>'
    rx = (f'<path d="M24.5 18 V39 M24.5 18 H31 C37 18 37 29 31 29 H24.5 M29 29 L41 41 M34 41 L40.5 34.5" stroke="{c["N"]}" stroke-width="3"/>')
    lines = ''.join(f'<path d="M16 {y} H{x}" stroke="{c["N"]}" stroke-width="4"/>' for y, x in [(17, 47), (28, 38), (39, 43)])
    return {
        'composition': page,
        'entry': light_page + box,
        'care_entry': light_page + box + rx,
        'section': light_page + lines,
        'item': outline_cluster(c['B']),
        # abstract: as ITEM, in grey
        'item_structure': outline_cluster(c['G']),
        'history': history(c),
        'event': history(c, highlighted=3),
        'point_event': history(c, highlighted=1),
        'interval_event': history(c, highlighted=2),
        # a slot of any class: a question mark in the box of slots
        'slot': SLOT_BOX_MARK + (f'<path d="M24 25 Q24 15 32 15 Q41 15 41 23 Q41 29 34 32 Q32 33.5 32 38" stroke="{c["B"]}" stroke-width="4"/>'
                                 f'<circle cx="32" cy="46" r="2.8" fill="{c["B"]}"/>' + slot_bracket(c['B'])),
        'item_tree': CLUSTER.format(fill=c['T']),
    }

def write(path, body):
    with open(path, 'w') as f:
        f.write(HEADER + '\n' + body + '\n</svg>\n')

def render(svg_text, size=256):
    loader = GdkPixbuf.PixbufLoader.new_with_type('svg')
    loader.set_size(size, size)
    loader.write(svg_text.encode()); loader.close()
    pb = loader.get_pixbuf()
    if not pb.get_has_alpha():
        pb = pb.add_alpha(False, 0, 0, 0)
    return Image.frombytes('RGBA', (pb.get_width(), pb.get_height()), pb.get_pixels(), 'raw', 'RGBA', pb.get_rowstride())

def reslot(path):
    """Remove the orange arrow of a slot icon, fit the rest in a box with a bracket, open on the right."""
    s = open(path).read()
    if SLOT_BOX_MARK in s:
        return None
    s = re.sub(r'<path\b[^>]*fill:#ff7f2a[^>]*/>', '', s, flags=re.S)
    root = re.search(r'<svg\b[^>]*>', s, flags=re.S)
    vb = [float(v) for v in re.search(r'viewBox="([^"]*)"', root.group(0)).group(1).replace(',', ' ').split()]
    body = s[root.end():s.rindex('</svg>')]
    body = re.sub(r'<metadata.*?</metadata>', '', body, flags=re.S)
    body = re.sub(r'<sodipodi:namedview.*?(/>|</sodipodi:namedview>)', '', body, flags=re.S)
    body = re.sub(r'\s(sodipodi|inkscape):[A-Za-z_-]+="[^"]*"', '', body)
    # the extent of what is left, in the units of its view box
    probe = render(s[:root.end()] + body + '</svg>', 256)
    l, t, r, b = probe.getchannel('A').point(lambda a: 255 if a > 20 else 0).getbbox()
    k = vb[2] / 256
    l, t, r, b = vb[0] + l * k, vb[1] + t * k, vb[0] + r * k, vb[1] + b * k
    # fitted in [16,56] x [14,50] of 64
    scale = min(40 / (r - l), 36 / (b - t))
    tx = 16 + (40 - (r - l) * scale) / 2 - l * scale
    ty = 14 + (36 - (b - t) * scale) / 2 - t * scale
    colour = THEMES['dark' if path.endswith('_dark.svg') else 'light']['B']
    return SLOT_BOX_MARK + f'<g transform="translate({tx:.2f} {ty:.2f}) scale({scale:.4f})">{body}</g>' + slot_bracket(colour)


def slot_bracket(colour):
    """The box of slots: 3-sided, open on the right."""
    return f'<path d="M60 6 H6 V58 H60" stroke="{colour}" stroke-width="4"/>'

for theme, c in THEMES.items():
    suffix = '' if theme == 'light' else '_dark'
    for name, body in icons(c).items():
        write(f'{D}/{theme}/{name}{suffix}.svg', body)
    for slot in ['cluster-slot', 'element-slot']:
        p = f'{D}/{theme}/{slot}{suffix}.svg'
        boxed = reslot(p)
        if boxed is not None:
            write(p, boxed)
