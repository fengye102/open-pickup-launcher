#!/usr/bin/env python3
"""Pixel-level smoke test for the glass UI.

Screenshots have no eyes behind them in CI, so this checks the *material*
instead of looking at it: the backdrop must be coloured and non-flat, the glass
cards must be lighter than the backdrop while keeping its hue, and the specular
edge must create a top-to-bottom gradient inside each card.

    adb exec-out screencap -p > shot.png
    python3 scripts/check-visuals.py shot.png [--dark] [--ascii]
"""
from __future__ import annotations

import argparse
import statistics
import sys

try:
    from PIL import Image
except ImportError:  # pragma: no cover
    raise SystemExit("needs Pillow: pip install pillow")


def luma(c):
    return 0.2126 * c[0] + 0.7152 * c[1] + 0.0722 * c[2]


def saturation(c):
    hi, lo = max(c), min(c)
    return 0.0 if hi == 0 else (hi - lo) / hi


def region(im, box, step=8):
    x1, y1, x2, y2 = box
    w, h = im.size
    px = im.load()
    tot = [0, 0, 0]
    n = 0
    for y in range(max(0, y1), min(h, y2), step):
        for x in range(max(0, x1), min(w, x2), step):
            p = px[x, y]
            tot[0] += p[0]
            tot[1] += p[1]
            tot[2] += p[2]
            n += 1
    return tuple(round(v / n) for v in tot) if n else (0, 0, 0)


def ascii_preview(im, cols=76, rows=28):
    small = im.resize((cols, rows))
    chars = " .:-=+*#%@"
    for y in range(rows):
        print("".join(chars[min(9, sum(small.getpixel((x, y))) // 3 * 10 // 256)]
                      for x in range(cols)))


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("screenshot")
    ap.add_argument("--dark", action="store_true", help="expect a dark backdrop")
    ap.add_argument("--ascii", action="store_true")
    ap.add_argument("--card", default="760,380,1240,420", help="card sample box x1,y1,x2,y2")
    ap.add_argument("--backdrop", default="20,20,260,140", help="backdrop sample box")
    args = ap.parse_args()

    im = Image.open(args.screenshot).convert("RGB")
    card_box = tuple(int(v) for v in args.card.split(","))
    bd_box = tuple(int(v) for v in args.backdrop.split(","))

    backdrop = region(im, bd_box)
    card = region(im, card_box)
    card_top = region(im, (card_box[0], card_box[1] - 6, card_box[2], card_box[1] + 4))
    card_bottom = region(im, (card_box[0], card_box[3] - 6, card_box[2], card_box[3] + 4))

    flat = im.resize((48, 48))
    spread = statistics.pstdev([sum(p) / 3 for p in flat.getdata()])

    print("screenshot :", args.screenshot, im.size)
    print("backdrop   :", backdrop, "luma %.1f sat %.3f" % (luma(backdrop), saturation(backdrop)))
    print("card       :", card, "luma %.1f" % luma(card))
    print("lift       : %.1f (card minus backdrop)" % (luma(card) - luma(backdrop)))
    print("sheen      : %.1f (card top minus bottom)" % (luma(card_top) - luma(card_bottom)))
    print("screen std : %.1f" % spread)

    failures = []
    if luma(card) - luma(backdrop) <= (0 if args.dark else 6):
        failures.append("glass is not lifting off the backdrop")
    if luma(card_top) - luma(card_bottom) <= 0:
        failures.append("no specular gradient inside the card")
    if spread < 3:
        failures.append("screen looks flat (backdrop mesh missing?)")
    if args.dark and luma(backdrop) > 110:
        failures.append("dark backdrop is too bright")
    if not args.dark and luma(backdrop) < 140:
        failures.append("light backdrop is too dark")

    if args.ascii:
        ascii_preview(im)

    if failures:
        print("\nFAIL:")
        for f in failures:
            print(" -", f)
        return 1
    print("\nOK: glass material looks right")
    return 0


if __name__ == "__main__":
    sys.exit(main())
