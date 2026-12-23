#!/usr/bin/env python3
"""Generate legacy (API 24-25) launcher PNGs for B.I.Lab.

Mirrors the adaptive-icon vector geometry (108x108 viewport) with PIL so
pre-Android-8 devices get the same mark. Run from the repo root:
    python3 tools/make_legacy_icons.py
"""
from PIL import Image, ImageDraw

ROOT = "app/src/main/res"
DENSITIES = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
SS = 4  # supersample factor


def lerp(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def make_icon(size):
    S = size * SS
    k = S / 108.0
    img = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)

    # Diagonal gradient background
    top = (0x1E, 0x56, 0xCC)
    bot = (0x0A, 0x23, 0x57)
    grad = Image.new("RGB", (S, S))
    gp = grad.load()
    for y in range(S):
        for x in range(S):
            gp[x, y] = lerp(top, bot, (x + y) / (2.0 * S - 2))
    grad = grad.convert("RGBA")

    # Rounded-square mask
    mask = Image.new("L", (S, S), 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, S - 1, S - 1], radius=int(S * 0.22), fill=255)
    img.paste(grad, (0, 0), mask)

    # Soft inner glow circle
    glow = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    ImageDraw.Draw(glow).ellipse(
        [int(8 * k), int(8 * k), int(100 * k), int(100 * k)], fill=(255, 255, 255, 20)
    )
    img = Image.alpha_composite(img, Image.composite(glow, Image.new("RGBA", (S, S)), mask))
    d = ImageDraw.Draw(img)

    def P(x, y):
        return (x * k, y * k)

    # Liquid
    liquid = [P(38.5, 68), P(69.5, 68), P(76, 82), P(73, 86), P(35, 86), P(32, 82)]
    d.polygon(liquid, fill=(255, 255, 255, 38))

    w = max(2, int(4.5 * k))
    white = (255, 255, 255, 255)
    # Flask outline
    d.line([P(49, 28), P(59, 28)], fill=white, width=w)
    d.line([P(49, 28), P(49, 46)], fill=white, width=w)
    d.line([P(59, 28), P(59, 46)], fill=white, width=w)
    d.line([P(49, 46), P(32, 82)], fill=white, width=w)
    d.line([P(59, 46), P(76, 82)], fill=white, width=w)
    d.line([P(32, 82), P(76, 82)], fill=white, width=w)
    # Round the joints
    for (x, y) in [(49, 28), (59, 28), (49, 46), (59, 46), (32, 82), (76, 82)]:
        r = w / 2.0
        d.ellipse([x * k - r, y * k - r, x * k + r, y * k + r], fill=white)

    # Pulse
    gold = (0xEC, 0xC2, 0x32, 255)
    pts = [P(41, 76), P(47, 76), P(51, 67), P(56, 83), P(60, 73), P(67, 73)]
    d.line(pts, fill=gold, width=w, joint="curve")
    for (x, y) in pts:
        r = w / 2.0
        d.ellipse([x * k - r, y * k - r, x * k + r, y * k + r], fill=gold)

    return img.resize((size, size), Image.LANCZOS)


for density, size in DENSITIES.items():
    icon = make_icon(size)
    out = f"{ROOT}/mipmap-{density}/ic_launcher.png"
    import os

    os.makedirs(os.path.dirname(out), exist_ok=True)
    icon.save(out)
    print("wrote", out, size)
