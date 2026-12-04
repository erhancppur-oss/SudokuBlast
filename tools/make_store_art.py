# -*- coding: utf-8 -*-
"""Builds the Google Play art in store/: icon-512.png, feature-1024x500.png and screenshots/.

Run:  python tools/make_store_art.py
Screenshots are cropped from emulator captures in store/raw (navigation bar removed, ratio <= 2:1).
"""
import math
import os
from PIL import Image, ImageDraw, ImageFont, ImageFilter

HERE = os.path.dirname(os.path.abspath(__file__))
STORE = os.path.join(HERE, '..', 'store')
FONT = 'C:/Windows/Fonts/ariblk.ttf'
COLS = ['#FF5E7E', '#FFA63D', '#FFDD4A', '#4FDB86', '#35C4F2', '#6C7BFF', '#C46BFF']


def hexrgb(h, a=255):
    h = h.lstrip('#')
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (a,)


def shade(c, k):
    return tuple(min(255, int(v * k)) for v in c[:3]) + (c[3],)


def gradient(w, h, stops, diagonal=True):
    img = Image.new('RGB', (w, h))
    px = img.load()
    for y in range(h):
        for x in range(w):
            t = ((x / w + y / h) / 2) if diagonal else y / h
            for i in range(len(stops) - 1):
                p0, c0 = stops[i]
                p1, c1 = stops[i + 1]
                if p0 <= t <= p1:
                    k = (t - p0) / (p1 - p0)
                    px[x, y] = tuple(int(c0[j] + (c1[j] - c0[j]) * k) for j in range(3))
                    break
    return img


def block(d, x, y, s, col, depth=0.16):
    c = hexrgb(col)
    r = s * 0.2
    dd = s * depth
    d.rounded_rectangle([x + dd * 0.2, y + dd * 0.3, x + s + dd * 0.2, y + s + dd * 0.3], r, fill=(0, 0, 0, 90))
    for k in range(5):
        f = k / 5
        d.rounded_rectangle([x - dd * 0.35 * f, y - dd * f, x + s - dd * 0.35 * f, y + s - dd * f], r, fill=shade(c, 0.45 + 0.1 * f))
    x -= dd * 0.35
    y -= dd
    d.rounded_rectangle([x, y, x + s, y + s], r, fill=c)
    d.rounded_rectangle([x, y + s * 0.55, x + s, y + s], r, fill=shade(c, 0.8))
    d.rounded_rectangle([x + s * 0.08, y + s * 0.08, x + s - s * 0.08, y + s - s * 0.14], r * 0.7, fill=c)
    d.rounded_rectangle([x + s * 0.13, y + s * 0.1, x + s - s * 0.13, y + s * 0.3], s * 0.1, fill=(255, 255, 255, 95))
    d.ellipse([x + s * 0.17, y + s * 0.15, x + s * 0.27, y + s * 0.25], fill=(255, 255, 255, 170))


def burst(d, cx, cy, r1, r2, n, col):
    pts = []
    for i in range(n * 2):
        a = -math.pi / 2 + i * math.pi / n
        r = r1 if i % 2 == 0 else r2
        pts.append((cx + r * math.cos(a), cy + r * math.sin(a)))
    d.polygon(pts, fill=col)


def outlined(d, xy, text, font, fill, stroke, width, anchor='mm'):
    d.text(xy, text, font=font, fill=fill, stroke_width=width, stroke_fill=stroke, anchor=anchor)


def icon():
    S = 512
    img = gradient(S, S, [(0, hexrgb('#3B1E8C')), (0.55, hexrgb('#8E2DE2')), (1, hexrgb('#FF4FA3'))])
    d = ImageDraw.Draw(img, 'RGBA')
    for k in range(16):
        a0 = k * 2 * math.pi / 16
        a1 = a0 + math.pi / 16
        d.polygon([(S / 2, S / 2), (S / 2 + 400 * math.cos(a0), S / 2 + 400 * math.sin(a0)),
                   (S / 2 + 400 * math.cos(a1), S / 2 + 400 * math.sin(a1))], fill=(255, 255, 255, 34))
    burst(d, S / 2, S / 2, 215, 150, 12, hexrgb('#FFD23F'))
    t, g = 86, 10
    ox = S / 2 - (3 * t + 2 * g) / 2
    d.rounded_rectangle([ox - 16, ox - 16, ox + 3 * t + 2 * g + 16, ox + 3 * t + 2 * g + 16], 26, fill=(30, 20, 64, 235))
    pattern = [1, 1, 0, 1, 1, 1, 0, 1, 1]
    ci = 0
    for j in range(9):
        x = ox + (j % 3) * (t + g)
        y = ox + (j // 3) * (t + g)
        if pattern[j]:
            block(d, x + 6, y + 10, t - 4, COLS[ci % 7], 0.12)
            ci += 1
        else:
            d.rounded_rectangle([x, y, x + t, y + t], 16, fill=(255, 255, 255, 40))
    for (x, y, s, c) in [(400, 120, 40, '#FFDD4A'), (95, 400, 34, '#35C4F2'), (420, 400, 28, '#FF5E7E'), (100, 110, 26, '#4FDB86')]:
        d.rounded_rectangle([x - s / 2, y - s / 2, x + s / 2, y + s / 2], s * 0.22, fill=hexrgb(c))
    img.convert('RGB').save(os.path.join(STORE, 'icon-512.png'))


def feature():
    W, H = 1024, 500
    img = gradient(W, H, [(0, hexrgb('#2A1B6B')), (1, hexrgb('#B43C8F'))])
    d = ImageDraw.Draw(img, 'RGBA')
    for k in range(14):
        a0 = k * 2 * math.pi / 14
        a1 = a0 + math.pi / 14
        d.polygon([(W * 0.36, H * 0.5), (W * 0.36 + 900 * math.cos(a0), H * 0.5 + 900 * math.sin(a0)),
                   (W * 0.36 + 900 * math.cos(a1), H * 0.5 + 900 * math.sin(a1))], fill=(255, 255, 255, 20))
    burst(d, 300, 255, 190, 140, 14, (255, 210, 63, 60))
    # title tiles
    f = ImageFont.truetype(FONT, 52)
    tile = 70
    x0 = 60
    for i, ch in enumerate('SUDOKU'):
        x = x0 + i * (tile + 8)
        y = 70 + (12 if i % 2 else 0)
        block(d, x, y, tile, COLS[i % 7])
        outlined(d, (x - 4 + tile / 2, y - 10 + tile / 2 + 2), ch, f, (255, 255, 255), (60, 30, 80), 3)
    fb = ImageFont.truetype(FONT, 118)
    outlined(d, (300, 255), 'BLAST!', fb, hexrgb('#FFB52E'), (26, 15, 58), 10)
    fs = ImageFont.truetype('C:/Windows/Fonts/seguibl.ttf', 30)
    outlined(d, (300, 380), 'Drag · Fill · Blast!', fs, (255, 255, 255), (26, 15, 58), 4)
    # board + phone screenshot on the right
    raw = os.path.join(STORE, 'raw', '02-blast.png')
    if os.path.exists(raw):
        shot = Image.open(raw).convert('RGBA').crop((0, 0, 1080, 2088))
        sh = 440
        sw = int(1080 * sh / 2088)
        shot = shot.resize((sw, sh), Image.LANCZOS)
        frame = Image.new('RGBA', (sw + 24, sh + 24), (0, 0, 0, 0))
        fd = ImageDraw.Draw(frame)
        fd.rounded_rectangle([0, 0, sw + 23, sh + 23], 30, fill=(20, 12, 40, 255))
        mask = Image.new('L', (sw, sh), 0)
        ImageDraw.Draw(mask).rounded_rectangle([0, 0, sw - 1, sh - 1], 20, fill=255)
        frame.paste(shot, (12, 12), mask)
        img = img.convert('RGBA')
        shadow = Image.new('RGBA', img.size, (0, 0, 0, 0))
        ImageDraw.Draw(shadow).rounded_rectangle([W - sw - 90, 40, W - 50, 40 + sh + 24], 30, fill=(0, 0, 0, 120))
        img = Image.alpha_composite(img, shadow.filter(ImageFilter.GaussianBlur(12)))
        img.alpha_composite(frame.rotate(-5, expand=True, resample=Image.BICUBIC), (W - sw - 120, 10))
        img = img.convert('RGB')
        d = ImageDraw.Draw(img, 'RGBA')
    for (x, y, s, c) in [(560, 70, 42, '#4FDB86'), (600, 420, 36, '#35C4F2'), (520, 300, 26, '#FF5E7E'), (980, 470, 30, '#FFDD4A')]:
        block(d, x, y, s, c)
    img.convert('RGB').save(os.path.join(STORE, 'feature-1024x500.png'))


def screenshots():
    src = os.path.join(STORE, 'raw')
    out = os.path.join(STORE, 'screenshots')
    os.makedirs(out, exist_ok=True)
    for f in sorted(os.listdir(src)):
        if not f.endswith('.png'):
            continue
        im = Image.open(os.path.join(src, f)).convert('RGB')
        w, h = im.size
        # drop the 3-button navigation bar (132 px at 1080x2220), then fit into an exact 9:16 frame
        im = im.crop((0, 0, w, h - 132))
        H, W = 1920, 1080
        sw = int(im.width * H / im.height)
        fg = im.resize((sw, H), Image.LANCZOS)
        bgim = im.resize((W, H), Image.LANCZOS).filter(ImageFilter.GaussianBlur(30))
        bgim.paste(fg, ((W - sw) // 2, 0))
        im = bgim
        im.save(os.path.join(out, f))


if __name__ == '__main__':
    icon()
    feature()
    screenshots()
    print('done')
