#!/usr/bin/env python3
"""Builds the ore variant and nugget/shard textures from vanilla and existing mod textures.

Run from anywhere after Gradle has downloaded Minecraft:  python3 tools/generate_textures.py
Needs Pillow. The generated files are committed, so this is only needed when the sources change.
"""
import io
import sys
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
TEXTURES = ROOT / "src/main/resources/assets/oresandtools/textures"

# host name -> {face suffix: vanilla block texture}
HOSTS = {
    "stone": {"": "stone"},
    "deepslate": {"": "deepslate"},
    "granite": {"": "granite"},
    "diorite": {"": "diorite"},
    "andesite": {"": "andesite"},
    "tuff": {"": "tuff"},
    "dripstone": {"": "dripstone_block"},
    "sulfur": {"": "sulfur"},
    "cinnabar": {"": "cinnabar"},
    "netherrack": {"": "netherrack"},
    "basalt": {"": "basalt_side", "_top": "basalt_top"},
    "blackstone": {"": "blackstone", "_top": "blackstone_top"},
    "endstone": {"": "end_stone"},
}

OVERWORLD = ["coal", "iron", "copper", "gold", "redstone", "lapis", "diamond", "emerald",
             "obsidian", "xp", "uranium", "enderite"]
NETHER = [m for m in OVERWORLD if m != "gold"]

HOST_MINERALS = {
    # The other stone and deepslate ores are vanilla's or the mod's own textures
    "stone": ["quartz"],
    "deepslate": ["quartz"],
    **{host: OVERWORLD + ["quartz"] for host in ["granite", "diorite", "andesite", "tuff", "dripstone", "sulfur", "cinnabar"]},
    "netherrack": NETHER,
    "basalt": OVERWORLD + ["quartz"],
    "blackstone": OVERWORLD + ["quartz"],
    "endstone": ["gold", "diamond", "emerald", "obsidian"],
}

MOD_ORES = {"obsidian", "xp", "uranium", "enderite"}
# Coal disappears on dark hosts and quartz on diorite without a rim: by how much its brightness changes
RIMS = {("coal", "netherrack"): 1.35, ("coal", "basalt"): 1.35, ("coal", "blackstone"): 1.8, ("quartz", "diorite"): 0.68}


class Jar:
    def __init__(self):
        jars = sorted(ROOT.glob("build/moddev/artifacts/minecraft-patched-*-merged.jar"))
        if not jars:
            sys.exit("No Minecraft jar in build/moddev/artifacts, run ./gradlew build first")
        self.zip = zipfile.ZipFile(jars[-1])

    def texture(self, path):
        data = self.zip.read(f"assets/minecraft/textures/{path}.png")
        return Image.open(io.BytesIO(data)).convert("RGBA")


def mod_texture(path):
    return Image.open(TEXTURES / f"{path}.png").convert("RGBA")


def is_stone_gray(pixel):
    r, g, b = pixel[:3]
    return max(r, g, b) - min(r, g, b) <= 6 and r >= 88


def scale(pixel, factor):
    return tuple(min(255, round(c * factor)) for c in pixel[:3]) + (pixel[3],)


def overlay_of(jar, mineral, host):
    """The pixels that make up an ore, as {(x, y): ("ore", colour) | ("shade", factor)}."""
    base_name = "stone"
    if mineral == "quartz" or (mineral == "gold" and host in ("basalt", "blackstone")):
        ore = jar.texture("block/nether_quartz_ore" if mineral == "quartz" else "block/nether_gold_ore")
        base_name = "netherrack"
    elif mineral in MOD_ORES:
        ore = mod_texture(f"block/{mineral}_ore")
    else:
        ore = jar.texture(f"block/{mineral}_ore")
    base = jar.texture(f"block/{base_name}")

    overlay = {}
    for y in range(16):
        for x in range(16):
            pixel = ore.getpixel((x, y))
            if pixel == base.getpixel((x, y)):
                continue
            if mineral == "redstone" and pixel[:3] in ((105, 92, 92), (147, 140, 140)):
                # Redstone ore tints its stone slightly red, which shows as gray blotches elsewhere
                overlay[x, y] = ("shade", 0.8 if pixel[0] < 127 else 1.12)
            elif base_name == "stone" and is_stone_gray(pixel):
                if pixel[0] < 104:
                    overlay[x, y] = ("shade", 0.74)
                elif pixel[0] > 143:
                    overlay[x, y] = ("shade", 1.28)
            elif mineral == "quartz" and pixel[:3] == (114, 50, 50):
                # The netherrack-red shadow around quartz
                overlay[x, y] = ("shade", 0.7)
            else:
                overlay[x, y] = ("ore", pixel)
    return overlay


def ore_texture(jar, host_texture, mineral, host):
    image = jar.texture(f"block/{host_texture}").crop((0, 0, 16, 16))
    source = image.copy()
    overlay = overlay_of(jar, mineral, host)

    if (mineral, host) in RIMS:
        specks = {pos for pos, (kind, _) in overlay.items() if kind == "ore"}
        for x, y in specks:
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                rim = ((x + dx) % 16, (y + dy) % 16)
                if rim not in specks:
                    image.putpixel(rim, scale(source.getpixel(rim), RIMS[mineral, host]))
                    overlay.pop(rim, None)

    for pos, (kind, value) in overlay.items():
        image.putpixel(pos, value if kind == "ore" else scale(source.getpixel(pos), value))
    return image


def luminance(pixel):
    return 0.299 * pixel[0] + 0.587 * pixel[1] + 0.114 * pixel[2]


def recolor(shape, palette_source):
    """Redraws a sprite in the colours of another one, matching them by brightness."""
    palette = sorted({p for p in palette_source.get_flattened_data() if p[3] == 255}, key=luminance)
    shades = sorted({p for p in shape.get_flattened_data() if p[3] == 255}, key=luminance)
    mapping = {shade: palette[round(i * (len(palette) - 1) / max(1, len(shades) - 1))]
               for i, shade in enumerate(shades)}
    result = shape.copy()
    result.putdata([mapping.get(p, p) for p in shape.get_flattened_data()])
    return result


def main():
    jar = Jar()
    count = 0
    for host, minerals in HOST_MINERALS.items():
        for mineral in minerals:
            for suffix, host_texture in HOSTS[host].items():
                # Stone ores are named after the mineral alone, like vanilla's
                name = f"{mineral}_ore" if host == "stone" else f"{host}_{mineral}_ore"
                ore_texture(jar, host_texture, mineral, host).save(TEXTURES / f"block/{name}{suffix}.png")
                count += 1

    shard = mod_texture("item/obsidian_shard")
    recolor(shard, jar.texture("item/diamond")).save(TEXTURES / "item/diamond_shard.png")
    recolor(shard, jar.texture("item/emerald")).save(TEXTURES / "item/emerald_shard.png")
    recolor(jar.texture("item/iron_nugget"), mod_texture("item/uranium_ingot")).save(TEXTURES / "item/uranium_nugget.png")
    print(f"Wrote {count} block textures and 3 item textures")


if __name__ == "__main__":
    main()
