"""Generate 16x16 pixel-art prototypes for the bag upgrade icons.

These are discussion prototypes only; they are not mod resources yet.
Run:  python make_icons.py
Outputs: png/<name>.png (16x16) and preview.png (8x contact sheet).
"""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

OUT = Path(__file__).resolve().parent
(OUT / "png").mkdir(exist_ok=True)

# Palette: dark outline, leather browns, cream string, iron greys.
PAL = {
    ".": (0, 0, 0, 0),
    "o": (35, 22, 14, 255),
    "g": (56, 35, 20, 255),
    "d": (78, 48, 27, 255),
    "b": (107, 68, 38, 255),
    "m": (138, 91, 50, 255),
    "l": (169, 116, 66, 255),
    "h": (198, 147, 90, 255),
    "s": (226, 210, 168, 255),
    "t": (176, 155, 112, 255),
    "i": (70, 72, 80, 255),
    "I": (150, 153, 162, 255),
    "r": (205, 207, 218, 255),
}

ICONS = {}

# ---------------------------------------------------------------- small pouch
# Drawstring pouch: tied bow on top, cinched neck, round body, no hardware.
ICONS["small_pouch"] = [
    "................",
    "................",
    "......s..s......",
    ".....s.ss.s.....",
    "......ssss......",
    ".....obbbbo.....",
    "....obmllmbo....",
    "...obmllllmbo...",
    "...obmlhhlmbo...",
    "...obmlhhlmbo...",
    "...obmllllmbo...",
    "...obmllllmbo...",
    "....obmllmbo....",
    ".....oooooo.....",
    "................",
    "................",
]

# -------------------------------------------------------------- traveler bag
# Medium handbag: short handle, flap with one iron clasp.
ICONS["traveler_bag"] = [
    "................",
    "......oooo......",
    ".....oo..oo.....",
    ".....o....o.....",
    "..oooooooooooo..",
    "..obbbbbbbbbbo..",
    "..obmmmllmmmbo..",
    "..obmmllllmmbo..",
    "..oddddIIddddo..",
    "..obmmmmmmmmbo..",
    "..obmmllllmmbo..",
    "..obmllhhllmbo..",
    "..obmllllllmbo..",
    "..obmmllllmmbo..",
    "..oooooooooooo..",
    "................",
]

# ----------------------------------------------------------- explorer satchel
# Long diagonal shoulder strap, wide satchel, flap with two iron buckles,
# side pocket on the left. Darker than the traveler bag.
ICONS["explorer_satchel"] = [
    ".ts.............",
    "..ts............",
    "...ts...........",
    "....II..........",
    ".....ts.........",
    "......ts........",
    ".......ts.......",
    "...ooooooooooo..",
    "...obmmmmmmmbo..",
    "...odIdddddIdo..",
    ".ooobmlllllmbo..",
    ".omobmlhhhlmbo..",
    ".olobmlllllmbo..",
    ".omobmlllllmbo..",
    ".ooooooooooooo..",
    "................",
]

# ---------------------------------------------------------- expedition pack
# Tall rounded pack: haul loop, lid, two front straps with iron buckles,
# side pockets, full canvas height. Darkest of the four.
ICONS["expedition_backpack"] = [
    "......oooo......",
    ".....o....o.....",
    "....oooooooo....",
    "...obmmmmmmbo...",
    "..obmmllllmmbo..",
    "..obmllllllmbo..",
    "..oddddddddddo..",
    "..obmmmmmmmmbo..",
    "..obmmllllmmbo..",
    "ooobmoooooombooo",
    "odobmllIIllmbodo",
    "obobmllllllmbobo",
    "obobmllllllmbobo",
    "ooobmoooooombooo",
    "...obmmmmmmbo...",
    "....oooooooo....",
]

# ----------------------------------------------------------- reinforced leather
# Stacked/folded leather sheets, diagonal iron rivets, stitched seam.
ICONS["reinforced_leather"] = [
    "................",
    "................",
    "................",
    "....ooooooooooo.",
    "....ogggggggIIo.",
    "....ogggggggIIo.",
    ".ooooooooooo....",
    ".obmmmmmmmbo....",
    ".oIImmmmmmmo....",
    ".oIImmmmmmmo....",
    ".obmmmmmmmbo....",
    ".obmmmmmmmbo....",
    ".obsmsmsmsbo....",
    ".obmmmmmmmbo....",
    ".ooooooooooo....",
    "................",
]


# Per-icon color-level remaps: a four-step value ladder (light -> dark).
REMAP = {
    "small_pouch": {"b": "m", "m": "l", "l": "h", "h": "h"},
    "traveler_bag": {"h": "l"},
    "explorer_satchel": {"b": "d", "m": "b", "l": "m", "h": "m"},
    "expedition_backpack": {"b": "g", "d": "b", "m": "d", "l": "m", "h": "h"},
    "reinforced_leather": {},
}


def build(rows, remap=None):
    assert len(rows) == 16, f"expected 16 rows, got {len(rows)}"
    for i, row in enumerate(rows):
        assert len(row) == 16, f"row {i} has {len(row)} chars: {row!r}"
    remap = remap or {}
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            px[x, y] = PAL[remap.get(ch, ch)]
    return img


def make_preview(images, labels):
    scale = 8
    card_w, card_h = 150, 160
    pad = 16
    width = pad + len(images) * (card_w + pad)
    height = pad + card_h + pad + 70
    sheet = Image.new("RGBA", (width, height), (40, 40, 46, 255))
    draw = ImageDraw.Draw(sheet)
    try:
        font = ImageFont.truetype("C:/Windows/Fonts/msyh.ttc", 16)
        small = ImageFont.truetype("C:/Windows/Fonts/msyh.ttc", 12)
    except OSError:
        font = ImageFont.load_default()
        small = font

    for idx, (img, label) in enumerate(zip(images, labels)):
        x0 = pad + idx * (card_w + pad)
        y0 = pad
        draw.rectangle([x0, y0, x0 + card_w, y0 + card_h], fill=(90, 90, 98, 255))
        big = img.resize((16 * scale, 16 * scale), Image.NEAREST)
        sheet.alpha_composite(big, (x0 + (card_w - 128) // 2, y0 + 8))
        draw.text((x0 + 6, y0 + card_h - 22), label, fill=(240, 240, 240, 255), font=small)

    # Actual size strip on Minecraft-like GUI grey and dark backgrounds.
    strip_y = pad + card_h + pad
    draw.rectangle([pad, strip_y, width - pad, strip_y + 28], fill=(139, 139, 139, 255))
    for idx, img in enumerate(images):
        sheet.alpha_composite(img, (pad + 12 + idx * 40, strip_y + 6))
    draw.rectangle([pad, strip_y + 30, width - pad, strip_y + 58], fill=(55, 55, 60, 255))
    for idx, img in enumerate(images):
        sheet.alpha_composite(img, (pad + 12 + idx * 40, strip_y + 36))
    return sheet


def main():
    labels = {
        "small_pouch": "小皮包",
        "traveler_bag": "旅行皮包",
        "explorer_satchel": "探险挎包",
        "expedition_backpack": "远行背包",
        "reinforced_leather": "加固皮革",
    }
    order = list(ICONS)
    images = []
    for name in order:
        img = build(ICONS[name], REMAP.get(name))
        img.save(OUT / "png" / f"{name}.png")
        images.append(img)
    make_preview(images, [labels[n] for n in order]).save(OUT / "preview.png")
    print("wrote", OUT / "preview.png")


if __name__ == "__main__":
    main()
