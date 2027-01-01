#!/usr/bin/env python3
"""Builds the ore, storage block, nugget/shard, radiation, armor bar, anvil, uranium gear, spear, animal, wolf and baby armor, tome, arrow and armor trim textures and those of the Enderite Elytra from vanilla and existing mod textures.

Run from anywhere after Gradle has downloaded Minecraft:  python3 tools/generate_textures.py
Needs Pillow. The generated files are committed, so this is only needed when the sources change.
"""
import io
import math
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


RADIATION = (120, 255, 0, 255)
RADIATION_DARK = (22, 40, 0, 255)
# Vanilla's poisoned hearts give the shape and shading
HEART_SHADES = [(56, 120, 0), (84, 170, 0), (RADIATION[0], RADIATION[1], RADIATION[2]), (215, 255, 165)]
# A tiny trefoil: two blades above the centre and one below
HEART_MARK = [(2, 2), (3, 3), (6, 2), (5, 3), (4, 4), (4, 5)]


def radiation_heart(jar, variant):
    sprite = jar.texture(f"gui/sprites/hud/heart/poisoned_{variant}")
    shades = sorted({p for p in sprite.get_flattened_data() if p[3]}, key=luminance)
    mapping = {shade: HEART_SHADES[round(i * (len(HEART_SHADES) - 1) / max(1, len(shades) - 1))] + (255,)
               for i, shade in enumerate(shades)}
    result = sprite.copy()
    result.putdata([mapping.get(p, p) for p in sprite.get_flattened_data()])
    # Vanilla's hardcore hearts have their own face
    if not variant.startswith("hardcore"):
        for pos in HEART_MARK:
            if result.getpixel(pos)[3]:
                result.putpixel(pos, RADIATION_DARK)
    return result


# Vanilla's iron armor icon colours and the diamond ones that replace them; the outline stays
DIAMOND_ARMOR = {
    (230, 231, 242, 255): (213, 255, 246, 255),
    (184, 185, 196, 255): (74, 237, 217, 255),
    (105, 106, 112, 255): (28, 145, 154, 255),
}


def diamond_armor(jar, variant):
    sprite = jar.texture(f"gui/sprites/hud/armor_{variant}")
    result = sprite.copy()
    result.putdata([DIAMOND_ARMOR.get(p, p) for p in sprite.get_flattened_data()])
    if variant == "half":
        # Drawn over a full iron icon, which has to show where vanilla's half icon is empty
        result.paste((0, 0, 0, 0), (5, 0, 9, 9))
    return result


# Brightness of vanilla's anvil textures -> colour
MOLTEN = [(42, 6, 2), (84, 16, 3), (134, 26, 3), (184, 44, 6), (232, 76, 14)]
# Column -> how far the liquid has run down
MOLTEN_DRIPS = {2: 3, 3: 5, 4: 2, 5: 1, 6: 1, 7: 4, 8: 7, 9: 2, 10: 1, 11: 3, 12: 2, 13: 1}

# Spines of the tomes: light, middle and dark side. Dark, so that they go with the Advanced Enchanting Table
VIOLET_TOME = [(108, 52, 140), (80, 36, 108), (52, 22, 74)]
BLACK_TOME = [(52, 40, 68), (34, 26, 46), (20, 14, 28)]
PLUM_TOME = [(78, 30, 66), (56, 20, 50), (36, 12, 34)]
# The orange of the table's molten corners
MOLTEN_GEM = (255, 128, 36)
# First row of a shelf -> books as (width, how much lower than the shelf, spine, whether it has a gem)
SHELVES = {
    1: [(3, 0, VIOLET_TOME, True), (2, 1, PLUM_TOME, False), (3, 0, BLACK_TOME, False), (2, 0, PLUM_TOME, True),
        (1, 2, VIOLET_TOME, False), (3, 1, VIOLET_TOME, True)],
    9: [(2, 0, PLUM_TOME, False), (3, 1, BLACK_TOME, True), (2, 0, VIOLET_TOME, False), (1, 2, PLUM_TOME, False),
        (3, 0, VIOLET_TOME, True), (3, 0, BLACK_TOME, False)],
}

# The Advanced Enchanting Table: corners of molten metal and a cloth as black as the egg, with its purple
TABLE_CORNERS = [(184, 44, 6), (232, 76, 14), (255, 128, 36), (255, 184, 80)]
TABLE_CLOTH = [(60, 18, 84), (42, 20, 56), (24, 17, 32)]

# The Dragon Hatchling: the Ender Dragon's black, with a belly in which some purple shows
DRAGON_PET_SKIN = [(30, 28, 36), (36, 34, 43), (26, 24, 31), (33, 31, 39)]
DRAGON_PET_BELLY = [(66, 46, 80), (74, 52, 90), (60, 42, 72)]
DRAGON_PET_MEMBRANE = [(52, 30, 66), (46, 26, 60), (56, 33, 70)]

STEEL_ANVIL = [(56, (37, 38, 41)), (74, (50, 52, 55)), (90, (63, 65, 69)), (114, (100, 102, 107))]
ENDERITE_ANVIL = [(56, (42, 24, 45)), (74, (80, 46, 87)), (90, (112, 65, 120)), (114, (162, 102, 172))]


def ramp(sprite, stops):
    """Recolours a sprite by brightness, blending between the stops. The same shade always gets the same colour."""
    def colour(pixel):
        value = min(max(luminance(pixel), stops[0][0]), stops[-1][0])
        for (low, a), (high, b) in zip(stops, stops[1:]):
            if value <= high:
                part = (value - low) / (high - low)
                return tuple(round(x + (y - x) * part) for x, y in zip(a, b)) + (pixel[3],)

    result = sprite.copy()
    result.putdata([colour(p) for p in sprite.get_flattened_data()])
    return result


def rim(top):
    """Adds a light frame around an anvil's working surface, which the model maps to columns 3-12.

    Steel is darker than iron in this mod, so this is what tells the Steel Anvil apart from vanilla's."""
    result = top.copy()
    lit = [(3, y) for y in range(16)] + [(x, 0) for x in range(4, 12)]
    shaded = [(12, y) for y in range(16)] + [(x, 15) for x in range(4, 12)]
    for positions, amount in ((lit, 46), (shaded, 30)):
        for pos in positions:
            pixel = result.getpixel(pos)
            result.putpixel(pos, tuple(min(255, c + amount) for c in pixel[:3]) + (pixel[3],))
    return result


def rim(top, lit, shaded):
    """Adds a light frame around an anvil's working surface, which the model maps to columns 3-12.

    Steel is darker than iron in this mod, so this is part of what tells the mod's anvils apart from vanilla's."""
    result = top.copy()
    sides = [([(3, y) for y in range(16)] + [(x, 0) for x in range(4, 12)], lit),
             ([(12, y) for y in range(16)] + [(x, 15) for x in range(4, 12)], shaded)]
    for positions, amounts in sides:
        for pos in positions:
            pixel = result.getpixel(pos)
            result.putpixel(pos, tuple(min(255, c + a) for c, a in zip(pixel, amounts)) + (pixel[3],))
    return result


# Per anvil: its colours, what is added to the rim and which of vanilla's tops it has a stage for
ANVILS = {
    "steel": {
        "ramp": STEEL_ANVIL,
        "rim": [(46, 46, 46), (30, 30, 30)],
        "tops": ["anvil_top", "chipped_anvil_top", "damaged_anvil_top"],
    },
    "enderite": {
        "ramp": ENDERITE_ANVIL,
        "rim": [(42, 25, 45), (27, 16, 29)],
        "tops": ["anvil_top"],
    },
}
# Armor trim palettes, lightest to darkest as in vanilla. Each follows the color of its item while staying
# clear of the vanilla materials, e.g. uranium is yellower than emerald and hardened diamond lighter than lapis
TRIMS = {
    "steel": "a9a9a9 8a8a8a 717171 5c5c5c 4a4a4a 404040 343434 1c1c1c",
    "uranium": "c4f238 9ccc20 7fa61f 66861f 556d1f 46591c 34431a 212b10",
    "molten": "ff9a14 ff6a08 ea4c04 bc3404 6a1c08 30100a 1c0a08 0a0707",
    "hardened_diamond": "9cd0ff 62a4f4 4f82e0 4568d4 3f4cc4 3a33b0 332582 241a5c",
    "enderite": "bc66b0 994a91 7c3a78 63305f 4c264b 3a1d3a 29152a 170c18",
    "obsidian": "4f25bd 37208f 2b1a6a 22154c 1b1138 150e29 100b1d 09060f",
}
# Materials with an armor set of their own get a darker trim on it, so the trim stays visible
DARKER_TRIMS = ["steel", "uranium", "emerald", "molten", "hardened_diamond", "enderite", "obsidian"]


def trim_palette(colors):
    palette = Image.new("RGBA", (len(colors), 1))
    for x, color in enumerate(colors):
        palette.putpixel((x, 0), (*color, 255))
    return palette


def trim_palettes(jar):
    """Name -> palette. The mod id prefix keeps the names apart from other mods' trim materials."""
    colors = {name: [tuple(bytes.fromhex(color)) for color in line.split()] for name, line in TRIMS.items()}
    result = {f"oresandtools_{name}": trim_palette(palette) for name, palette in colors.items()}
    vanilla = jar.texture("palettes/trim/emerald")
    colors["emerald"] = [vanilla.getpixel((x, 0))[:3] for x in range(vanilla.width)]
    for name in DARKER_TRIMS:
        palette = colors[name]
        # Two shades down, like vanilla's darker palettes
        darker = palette[2:] + [tuple(int(value * factor) for value in palette[-1]) for factor in (0.8, 0.6)]
        result[f"oresandtools_{name}_darker"] = trim_palette(darker)
    return result


# The uranium gear is upgraded steel gear: its gray metal takes on the colors of the uranium ingot
URANIUM_METAL = [(28, (30, 39, 16)), (50, (50, 64, 30)), (70, (73, 87, 32)), (97, (85, 109, 85)),
                 (111, (105, 133, 109)), (140, (125, 156, 133)), (185, (163, 185, 173)), (235, (237, 241, 239))]
URANIUM_GEAR = [f"item/{{}}_{name}" for name in ["sword", "pickaxe", "axe", "shovel", "hoe", "hammer",
                                                 "helmet", "chestplate", "leggings", "boots"]]
URANIUM_GEAR += [f"entity/equipment/{layer}/{{}}" for layer in ["humanoid", "humanoid_leggings"]]


def uranium_gear(steel):
    """Recolors the metal of a steel texture, which is the gray part, and leaves handles as they are."""
    recolored = ramp(steel, URANIUM_METAL)
    result = steel.copy()
    result.putdata([new if old[0] == old[1] == old[2] else old
                    for old, new in zip(steel.get_flattened_data(), recolored.get_flattened_data())])
    return result


SPEAR_SETS = ["steel", "emerald", "uranium", "molten", "hardened_diamond", "obsidian", "enderite"]
WOOD = [(40, 30, 11), (73, 54, 21), (104, 78, 30), (137, 103, 39)]


def is_gray(pixel):
    return max(pixel[:3]) - min(pixel[:3]) <= 8


def sprite_of(colors):
    """A sprite holding the colors, to recolor another one with."""
    sprite = Image.new("RGBA", (len(colors), 1))
    sprite.putdata(sorted(colors))
    return sprite


def set_colors(jar, material):
    """The colors of the head and of the handle of a set's tools. The handle is empty if it is the usual wood."""
    head, handle = set(), set()
    for tool in ["shovel", "pickaxe"]:
        shape = jar.texture(f"item/iron_{tool}").get_flattened_data()
        for vanilla, pixel in zip(shape, mod_texture(f"item/{material}_{tool}").get_flattened_data()):
            if pixel[3] == 255:
                (handle if vanilla[:3] in WOOD else head).add(pixel)
    return head, set() if any(pixel[:3] in WOOD for pixel in handle) else handle


def spear(jar, material, suffix):
    """Vanilla's iron spear, whose head is its gray part, in the colors of a set's tools."""
    shape = jar.texture(f"item/iron_spear{suffix}")
    head_colors, handle_colors = set_colors(jar, material)

    def part(gray):
        sprite = shape.copy()
        sprite.putdata([p if p[3] and is_gray(p) == gray else (0, 0, 0, 0) for p in shape.get_flattened_data()])
        return sprite

    result = recolor(part(True), sprite_of(head_colors))
    result.alpha_composite(recolor(part(False), sprite_of(handle_colors)) if handle_colors else part(False))
    return result


# The color of the saddle blanket of each set's horse armor
BLANKETS = {
    "steel": (36, 52, 110),
    "emerald": (112, 70, 38),
    "uranium": (214, 186, 24),
    "molten": (58, 50, 52),
    "hardened_diamond": (52, 62, 170),
    "obsidian": (128, 24, 40),
    "enderite": (22, 122, 104),
}


def animal_part(pixel):
    """Which part of vanilla's diamond horse armor a pixel belongs to."""
    r, g, b = pixel[:3]
    # The white highlights belong to the metal too
    if (g - r > 20 and b - r > 20) or r == g == b == 255:
        return "metal"
    if r - b > 40 and g - b > 40:
        return "blanket"
    return "rest"


def spread_like(shape, reference):
    """Redraws a sprite with the colors of another one, each about as often as there: the darkest tenth of the
    sprite gets the colors of the darkest tenth of the other, and so on."""
    def pixels(image):
        return sorted((p for p in image.get_flattened_data() if p[3] == 255), key=lambda p: (luminance(p), p))

    source, target = pixels(shape), pixels(reference)
    mapping = {}
    for shade in set(source):
        middle = (source.index(shade) + source.count(shade) / 2) / len(source)
        mapping[shade] = target[int(middle * len(target))]
    result = shape.copy()
    result.putdata([mapping.get(p, p) for p in shape.get_flattened_data()])
    return result


def animal_armor(shape, metal_colors, blanket):
    """Vanilla's diamond animal armor with the metal and the blanket in other colors; straps and rivets stay."""
    pixels = shape.get_flattened_data()

    def part(name):
        sprite = shape.copy()
        sprite.putdata([p if p[3] and animal_part(p) == name else (0, 0, 0, 0) for p in pixels])
        return sprite

    # As light and dark as the armor of the player, evenly spread colors come out much lighter than that
    metal = spread_like(part("metal"), metal_colors)
    # The blanket keeps its shading, relative to its middle brightness
    cloth = part("blanket")
    values = sorted(luminance(p) for p in cloth.get_flattened_data() if p[3])
    if values:
        middle = values[len(values) // 2]
        cloth.putdata([scale(blanket + (p[3],), luminance(p) / middle) if p[3] else p for p in cloth.get_flattened_data()])

    result = part("rest")
    result.alpha_composite(metal)
    result.alpha_composite(cloth)
    return result


def animal_armors(jar, material):
    """(path, texture) of the horse and nautilus armor of a set."""
    worn = mod_texture(f"entity/equipment/humanoid/{material}")
    icon = mod_texture(f"item/{material}_chestplate")
    for kind in ["horse", "nautilus"]:
        yield (f"entity/equipment/{kind}_body/{material}",
               animal_armor(jar.texture(f"entity/equipment/{kind}_body/diamond"), worn, BLANKETS[material]))
        yield (f"item/{material}_{kind}_armor",
               animal_armor(jar.texture(f"item/diamond_{kind}_armor"), icon, BLANKETS[material]))


# Brightness of vanilla's wolf armor -> gray of the worn Steel Wolf Armor. Its large flat plates catch a lot of
# light in game, with the colors of the player's armor it looks like iron
STEEL_WOLF = [(59, (52, 52, 52)), (87, (68, 68, 68)), (117, (84, 84, 84)), (141, (99, 99, 99)), (155, (118, 118, 118))]


def wolf_armor(jar):
    """(path, texture) of the Steel Wolf Armor: vanilla's with steel plates, the straps stay."""
    for path, source, recolored in [
            ("entity/equipment/wolf_body/steel", "entity/equipment/wolf_body/armadillo_scute",
             lambda plates: ramp(plates, STEEL_WOLF)),
            ("item/steel_wolf_armor", "item/wolf_armor",
             lambda plates: recolor(plates, mod_texture("item/steel_chestplate")))]:
        shape = jar.texture(source)
        pixels = shape.get_flattened_data()

        def part(plate):
            # The plates are reddish, the straps tan
            sprite = shape.copy()
            sprite.putdata([p if p[3] and (p[1] - p[2] <= 10) == plate else (0, 0, 0, 0) for p in pixels])
            return sprite

        result = recolored(part(True))
        result.alpha_composite(part(False))
        yield path, result
    # The dyed part of the icon
    yield "item/steel_wolf_armor_overlay", jar.texture("item/wolf_armor_overlay")


# A horseshoe magnet: O outline, L, S and D light to dark steel, R and r its red tips
MAGNET = [
    "................",
    "................",
    "..OOOO....OOOO..",
    "..ORRO....ORRO..",
    "..OrRO....OrRO..",
    "..OrRO....OrRO..",
    "..OLSO....OSDO..",
    "..OLSO....OSDO..",
    "..OLSO....OSDO..",
    "..OLSSO..OSSDO..",
    "..OLSSSOOSSSDO..",
    "...OLSSSSSSDO...",
    "....OLSSSSDO....",
    ".....ODDDDO.....",
    "......OOOO......",
    "................",
]
MAGNET_STEEL = {"O": (29, 29, 29), "L": (185, 185, 185), "S": (111, 111, 111), "D": (81, 81, 81)}


def arrow(shape, shard, head):
    """Vanilla's arrow with the gray pixels of its head in the colours of a shard, brightest to brightest."""
    image = shape.copy()
    pixels = [(x, y) for y in range(image.height) for x in range(image.width)
              if head(x, y) and image.getpixel((x, y))[3] and is_gray(image.getpixel((x, y)))]
    shades = sorted({image.getpixel(pos) for pos in pixels}, key=luminance)
    palette = sorted({p for p in shard.get_flattened_data() if p[3] == 255}, key=luminance)
    for pos in pixels:
        rank = shades.index(image.getpixel(pos)) / (len(shades) - 1)
        image.putpixel(pos, palette[round(rank * (len(palette) - 1))])
    return image


def tome(jar, cover, gem):
    """Vanilla's book with another cover and a gem set into it."""
    image = jar.texture("item/book")
    # The cover and its outline are the brown pixels, the pages are gray
    pixels = [(x, y) for y in range(16) for x in range(16)
              if image.getpixel((x, y))[3] and not is_gray(image.getpixel((x, y)))]
    shades = sorted({image.getpixel(pos) for pos in pixels}, key=luminance)
    for pos in pixels:
        image.putpixel(pos, (*cover[shades.index(image.getpixel(pos))], 255))
    for pos, color in zip([(8, 4), (7, 5), (8, 5), (9, 5), (8, 6)], [gem[1], gem[1], gem[2], gem[0], gem[0]]):
        image.putpixel(pos, (*color, 255))
    return image


def shade(color, pixel, reference):
    """The colour as much darker or lighter as the pixel is than the reference."""
    return scale((*color, 255), luminance(pixel) / luminance(reference))


def tome_gui(jar, cover, stitches, metal):
    """An open book made of two of vanilla's book pages, in another cover and with metal corners."""
    # One page of vanilla's book without the edge of the cover at its spine
    page = jar.texture("gui/book").crop((26, 1, 166, 181))
    width, height = page.width * 2, page.height
    book = Image.new("RGBA", (width, height))
    book.paste(page.transpose(Image.Transpose.FLIP_LEFT_RIGHT), (0, 0))
    book.paste(page, (page.width, 0))
    for y in range(height):
        for x in range(width):
            pixel = book.getpixel((x, y))
            r, g, b, a = pixel
            if not a:
                continue
            spine = abs(x - (page.width - 0.5))
            if spine < 12 and r > 2 * g:
                book.putpixel((x, y), shade(stitches, pixel, (170, 30, 22)))
            elif r > 1.5 * g and b < 80:
                corner = min(x, width - 1 - x) + min(y, height - 1 - y)
                color = metal if corner < 19 else cover
                if corner in (19, 20):
                    color = tuple(c // 2 for c in cover)
                book.putpixel((x, y), shade(color, pixel, (101, 40, 22)))
            elif spine < 3:
                # The fold between the pages
                book.putpixel((x, y), scale(pixel, 0.82 if spine < 1 else 0.9))
    canvas = Image.new("RGBA", (512, 256))
    canvas.paste(book, (0, 0))
    return canvas


# Where the pages are on the texture of the book model, each 5 pixels wide and 8 high
BOOK_PAGES = [(1, 11), (7, 11), (13, 11), (19, 11), (24, 10), (29, 10)]


def lectern_book(jar, cover, metal, binding, emblem, paper=None):
    """The texture of the book on a lectern: another cover and something drawn onto the pages."""
    image = jar.texture("entity/enchantment/enchanting_table_book")
    for y in range(10):
        for x in range(28):
            pixel = image.getpixel((x, y))
            r, g, b, a = pixel
            if not a or r + g + b == 0:
                continue
            if r > 250 and g > 150:
                image.putpixel((x, y), shade(metal, pixel, (255, 200, 0)))
            elif g > 200:
                image.putpixel((x, y), shade(binding, pixel, (240, 228, 215)))
            else:
                image.putpixel((x, y), shade(cover, pixel, (135, 86, 34)))
    if paper:
        for y in range(10, 19):
            for x in range(34):
                pixel = image.getpixel((x, y))
                if pixel[3] and sum(pixel[:3]) > 100:
                    image.putpixel((x, y), shade(paper, pixel, (223, 211, 166)))
    for left, top in BOOK_PAGES:
        for (x, y), color in emblem.items():
            image.putpixel((left + x, top + y), (*color, 255))
    return image


# The Ender Bucket: brightness of vanilla's iron -> Enderite, and the Ender Pearl on its front
ENDERITE_BUCKET = [(54, (25, 14, 27)), (100, (52, 29, 56)), (170, (92, 52, 98)), (215, (124, 72, 133)),
                   (255, (190, 130, 200))]
BUCKET_PEARL = {(7, 8): (44, 150, 128), (8, 8): (44, 150, 128),
                (6, 9): (44, 150, 128), (7, 9): (176, 250, 232), (8, 9): (72, 202, 172), (9, 9): (28, 112, 98),
                (6, 10): (44, 150, 128), (7, 10): (72, 202, 172), (8, 10): (44, 150, 128), (9, 10): (12, 72, 64),
                (7, 11): (28, 112, 98), (8, 11): (12, 72, 64)}


def ender_bucket(jar, content):
    """Vanilla's bucket, empty or filled, with its iron turned to Enderite and a pearl set into it."""
    image = jar.texture(f"item/{content}bucket")
    metal = ramp(image, ENDERITE_BUCKET)
    for y in range(16):
        for x in range(16):
            pixel = image.getpixel((x, y))
            if pixel[3] and is_gray(pixel):
                image.putpixel((x, y), metal.getpixel((x, y)))
    for pos, color in BUCKET_PEARL.items():
        image.putpixel(pos, (*color, 255))
    return image


def magnet(tips):
    """The magnet's icon with the given colors of the tips, R and r."""
    colors = MAGNET_STEEL | tips
    icon = Image.new("RGBA", (16, 16))
    for y, row in enumerate(MAGNET):
        for x, key in enumerate(row):
            if key != ".":
                icon.putpixel((x, y), colors[key] + (255,))
    return icon


# The Enderite Elytra's icon and the Dragon Wings', the left half each: P claw, L and S light and shaded bone,
# M and m membrane
ELYTRA_ICON = [
    "........",
    "..P.....",
    "..LL....",
    ".LSSLL..",
    ".LMMSSL.",
    "LSMMMMSL",
    "LMSMMMmL",
    "LMSMMMmS",
    "LMMSMMm.",
    "LMMSMMM.",
    ".LMMSMm.",
    ".mMMMMm.",
    ".m.mMM..",
    "....mM..",
    "....m...",
    "........",
]
WINGS_ICON = [
    "........",
    "........",
    "P.......",
    "LP......",
    "LSL.....",
    "LMSLL...",
    "LMMSSLL.",
    "LMMSMSSP",
    "LMSMMMSL",
    "LMSMMSML",
    "mMSMMSMm",
    "m.mMm.mm",
    "...m....",
    "........",
    "........",
    "........",
]
# Where the worn out Elytra is torn
TEARS = [(3, 6), (4, 6), (4, 7), (2, 9), (5, 8), (5, 9), (3, 11), (4, 11)]
# The colours of the Ender Dragon's wings, with the Enderite's purple for the claws
DRAGON_MEMBRANE = [(15, 15, 15), (14, 14, 14), (15, 15, 15), (11, 11, 11)]
DRAGON_BONE = [(125, 125, 125), (133, 133, 133), (112, 112, 112), (105, 105, 105), (138, 138, 138)]
CLAW = [(224, 121, 250), (162, 102, 172)]
# Lighter and darker than the dragon's bones, which would vanish on the gray of an inventory slot
WING_ICON_COLORS = {"P": CLAW[0], "L": (190, 190, 196), "S": (82, 82, 90), "M": (15, 15, 15), "m": (44, 34, 50)}


def wing_icon(half, tears=()):
    """An icon from its left half, mirrored for the right one."""
    icon = Image.new("RGBA", (16, 16))
    for y, row in enumerate(half):
        for x, key in enumerate(row):
            if key == "." or (x, y) in tears:
                continue
            icon.putpixel((x, y), WING_ICON_COLORS[key] + (255,))
            icon.putpixel((15 - x, y), WING_ICON_COLORS[key] + (255,))
    return icon


# The harness holding the wings, the left half of each side of the body: D, M and L from dark to the lightest
# part of the Enderite Chestplate. Straps over the shoulders meet in a buckle, the plate on the back carries the wings
HARNESS_FRONT = ["ML..", "ML..", "DML.", ".DML", "..DL", "..ML", "...D", "...M", "...D", "MMML", "DDDM", "...."]
HARNESS_BACK = ["MMLD", "MLLM", "MLMD", "DMML", "DDML", "..DM", "...L", "...M", "...L", "MMML", "DDDM", "...."]


def harness():
    """The part of the Enderite Elytra on the body, in the humanoid armor layout."""
    colors = harness_colors()
    image = Image.new("RGBA", (64, 32))
    # Front and back of the body start at these columns, both 8 wide and 12 high
    draw_half(image, 20, 20, HARNESS_FRONT, colors)
    draw_half(image, 32, 20, HARNESS_BACK, colors)
    # The straps go over the shoulders
    for y in range(16, 20):
        for x, key in enumerate("ML"):
            image.putpixel((20 + x, y), colors[key])
            image.putpixel((27 - x, y), colors[key])
    # And the belt around the sides
    for left in [16, 28]:
        for x in range(4):
            image.putpixel((left + x, 29), colors["M"])
            image.putpixel((left + x, 30), colors["D"])
    return image


# Each set's armor has the shape of one of vanilla's, in other colours
BABY_ARMOR = {"steel": "iron", "uranium": "iron", "emerald": "diamond", "hardened_diamond": "diamond",
              "obsidian": "diamond", "molten": "netherite", "enderite": "netherite"}
# The harness on a baby, whose body is 6 wide and 5 high
BABY_HARNESS_FRONT = ["ML.", ".ML", "..L", "..M", "DDM"]
BABY_HARNESS_BACK = ["MML", "DML", "..L", "..M", "DDM"]


def like_the_adults(vanilla, own):
    """For each colour of vanilla's baby armor the colour which is as far up in the set's adult armor, sorted by
    brightness, so that the baby's armor is as dark and as light as the adult's."""
    shades = sorted((p for image in own for p in image.get_flattened_data() if p[3]), key=luminance)
    pixels = sorted((p for p in vanilla.get_flattened_data() if p[3]), key=luminance)
    colors = {}
    for color in set(pixels):
        middle = pixels.index(color) + pixels.count(color) / 2
        colors[color] = shades[int(middle / len(pixels) * len(shades))]
    return colors


def baby_armor(jar, material, base):
    """Vanilla's armor for babies in the colours of a set, learned from the adult armor of the same shape."""
    seen = {}
    for layer in ["humanoid", "humanoid_leggings"]:
        vanilla = jar.texture(f"entity/equipment/{layer}/{base}")
        own = mod_texture(f"entity/equipment/{layer}/{material}")
        for old, new in zip(vanilla.get_flattened_data(), own.get_flattened_data()):
            if old[3] and new[3]:
                seen.setdefault(old, []).append(new)
    colors = {old: max(sorted(set(new)), key=new.count) for old, new in seen.items()}
    image = jar.texture(f"entity/equipment/humanoid_baby/{base}")
    # Vanilla's Netherite is a good deal brighter on babies than on adults, taking its colours over would be too
    if base == "netherite":
        colors = like_the_adults(image, [mod_texture(f"entity/equipment/{layer}/{material}")
                                         for layer in ["humanoid", "humanoid_leggings"]])
    for x in range(image.width):
        for y in range(image.height):
            pixel = image.getpixel((x, y))
            if pixel[3]:
                # A colour which only the baby's armor has gets that of the closest brightness
                closest = pixel if pixel in colors else min(sorted(colors), key=lambda c: abs(luminance(c) - luminance(pixel)))
                image.putpixel((x, y), colors[closest])
    return image


def harness_colors():
    """D, M and L of the harness, from the colours of the Enderite Chestplate."""
    chestplate = mod_texture("entity/equipment/humanoid/enderite")
    shades = sorted({p for p in chestplate.get_flattened_data() if p[3] == 255}, key=luminance)
    return {key: shades[round(rank * (len(shades) - 1))] for key, rank in {"D": 0.25, "M": 0.6, "L": 0.85}.items()}


def draw_half(image, left, top, half, colors):
    """One side of the body from its left half, mirrored for the right one."""
    for y, row in enumerate(half):
        for x, key in enumerate(row):
            if key != ".":
                image.putpixel((left + x, top + y), colors[key])
                image.putpixel((left + 2 * len(row) - 1 - x, top + y), colors[key])


def baby_harness():
    """The harness in the layout of vanilla's baby armor."""
    colors = harness_colors()
    image = Image.new("RGBA", (64, 64))
    draw_half(image, 3, 20, BABY_HARNESS_FRONT, colors)
    draw_half(image, 12, 20, BABY_HARNESS_BACK, colors)
    # Over the shoulders and around the sides
    for y in range(17, 20):
        image.putpixel((3, y), colors["M"])
        image.putpixel((8, y), colors["M"])
    for x in [0, 1, 2, 9, 10, 11]:
        image.putpixel((x, 24), colors["D"])
    return image


def pick(colors, x, y):
    """A colour for a speckled surface, the same on every run."""
    return colors[(x * 7 + y * 13 + x * y * 3) % len(colors)] + (255,)


def dragon_wings():
    """The texture of the DragonWingsModel: bones, claw and the membranes of arm and tip."""
    image = Image.new("RGBA", (64, 64))

    def box(u, v, width, height, depth, colors):
        for x in range(u, u + 2 * (width + depth)):
            for y in range(v, v + depth + height):
                if y >= v + depth or u + depth <= x < u + depth + 2 * width:
                    image.putpixel((x, y), pick(colors, x, y))

    box(0, 0, 2, 11, 2, DRAGON_BONE)
    box(8, 0, 1, 16, 1, DRAGON_BONE)
    box(12, 0, 1, 3, 1, CLAW)

    def membrane(u, v, width, length, reach, fingers):
        # A flat box shows its back face right of the front one. There x counts away from the bone, y along it
        for y in range(length):
            for x in range(reach(y)):
                image.putpixel((u + width + x, v + y), pick(DRAGON_MEMBRANE, x, y))
        for end_x, end_y in fingers:
            steps = max(end_x, end_y)
            for i in range(steps + 1):
                x, y = round(end_x * i / steps), round(end_y * i / steps)
                image.putpixel((u + width + x, v + y), pick(DRAGON_BONE[2:4], x, y))

    # The far edge hangs in between the points, like the Ender Dragon's
    membrane(16, 0, 10, 11, lambda y: 10 - round(3 * math.sin(math.pi * (y + 0.5) / 11)), [])

    def tip_reach(y):
        return max(1, round(11 - 9 * ((y + 0.5) / 16) ** 1.5 - 3 * abs(math.sin(math.pi * (y + 0.5) / 8))))

    # The finger bones end in the points of the edge
    membrane(16, 20, 11, 16, tip_reach, [(tip_reach(y) - 1, y) for y in (7, 12)])
    return image


# The ribs of the nuke's casing. Mirrored they stay where they are, so that they meet at every edge of the block
RIBS = (3, 4, 7, 8, 11, 12)


def nuke_block():
    """A dark ribbed casing with warning tape around it, and on top the green glow of the uranium core."""
    casing, dark, light, black = (62, 68, 60), (44, 48, 44), (96, 104, 92), (22, 22, 20)
    yellow = (236, 200, 28)
    green, bright = (96, 200, 16), (170, 255, 80)

    def fill(image, x0, y0, x1, y1, color):
        for x in range(x0, x1):
            for y in range(y0, y1):
                image.putpixel((x, y), color + (255,))

    def plate():
        """A face whose ribs run in from all four edges."""
        image = Image.new("RGBA", (16, 16), casing + (255,))
        for rib in RIBS:
            for depth in (0, 1):
                for pos in [(rib, depth), (rib, 15 - depth), (depth, rib), (15 - depth, rib)]:
                    image.putpixel(pos, light + (255,))
        return image

    # On the sides the ribs run from top to bottom, under the tape. Its stripes go on around the corners
    side = Image.new("RGBA", (16, 16), casing + (255,))
    for rib in RIBS:
        fill(side, rib, 0, rib + 1, 16, light)
    fill(side, 0, 4, 16, 12, black)
    for x in range(16):
        for y in range(5, 11):
            if (x + y) % 8 < 4:
                side.putpixel((x, y), yellow + (255,))

    top = plate()
    fill(top, 2, 2, 14, 14, black)
    fill(top, 3, 3, 13, 13, light)
    fill(top, 4, 4, 12, 12, dark)
    fill(top, 5, 5, 11, 11, green)
    fill(top, 7, 7, 9, 9, bright)

    bottom = plate()
    fill(bottom, 2, 2, 14, 14, black)
    fill(bottom, 3, 3, 13, 13, dark)
    for x in [4, 11]:
        for y in [4, 11]:
            bottom.putpixel((x, y), light + (255,))
    fill(bottom, 6, 6, 10, 10, casing)
    return {"side": side, "top": top, "bottom": bottom}


def molten_block(jar):
    """Netherite's block in glowing colors, with the top still liquid and running down the face."""
    base = jar.texture("block/netherite_block")
    brightness = [luminance(pixel) for pixel in base.get_flattened_data()]
    low, high = min(brightness), max(brightness)

    def glow(pixel):
        place = (luminance(pixel) - low) / (high - low) * (len(MOLTEN) - 1)
        step = min(int(place), len(MOLTEN) - 2)
        part = place - step
        return tuple(round(a * (1 - part) + b * part) for a, b in zip(MOLTEN[step], MOLTEN[step + 1])) + (255,)

    block = base.copy()
    block.putdata([glow(pixel) for pixel in base.get_flattened_data()])
    hot, warm, tip = (255, 128, 36, 255), (236, 86, 14, 255), (255, 184, 80, 255)
    for x, length in MOLTEN_DRIPS.items():
        for y in range(1, 1 + length):
            block.putpixel((x, y), hot if y < 3 else warm)
        if length > 2:
            block.putpixel((x, length), tip)
    for x in range(1, 15):
        block.putpixel((x, 1), tip if x in (3, 8, 9, 11) else hot)
    return block


def in_purpur(jar, path):
    """A vanilla oak texture in purpur: the colors of the planks are swapped by brightness."""
    oak = sorted(luminance(pixel) for pixel in jar.texture("block/oak_planks").get_flattened_data())
    purpur = sorted(jar.texture("block/purpur_block").get_flattened_data(), key=luminance)

    def colour(pixel):
        light = luminance(pixel)
        if light < oak[0]:
            return tuple(round(c * light / oak[0]) for c in purpur[0][:3]) + (pixel[3],)
        rank = sum(1 for value in oak if value < light) + sum(1 for value in oak if value == light) / 2
        return purpur[min(len(purpur) - 1, int(rank / len(oak) * len(purpur)))][:3] + (pixel[3],)

    result = jar.texture(path)
    result.putdata([colour(pixel) if pixel[3] else pixel for pixel in result.get_flattened_data()])
    return result


def ender_bookshelf(jar):
    """Vanilla's bookshelf in purpur, filled with dark tomes."""
    shelf = in_purpur(jar, "block/bookshelf")
    for top, books in SHELVES.items():
        for y in range(top, top + 6):
            for x in range(1, 15):
                shelf.putpixel((x, y), (36, 22, 40, 255))
        x = 1
        for width, gap, (light, middle, dark), gem in books:
            for i in range(width):
                color = light if i == 0 else dark if i == width - 1 else middle
                for y in range(top + gap, top + 6):
                    shelf.putpixel((x + i, y), color + (255,))
            # The golden binding of a tome
            for i in range(width - 1):
                shelf.putpixel((x + i, top + gap + 1), (206, 164, 62, 255) if i == 0 else (146, 110, 36, 255))
            if gem:
                shelf.putpixel((x + (width - 1) // 2, top + gap + 3), MOLTEN_GEM + (255,))
            x += width
    return shelf


def chiseled_ender_bookshelf(jar):
    """Name suffix -> texture. The books on it stay vanilla's, only the wood is another one."""
    textures = {suffix: in_purpur(jar, f"block/chiseled_bookshelf{suffix}") for suffix in ["_empty", "_top", "_side"]}
    empty = jar.texture("block/chiseled_bookshelf_empty")
    occupied = jar.texture("block/chiseled_bookshelf_occupied")
    full = textures["_empty"].copy()
    for x in range(16):
        for y in range(16):
            if empty.getpixel((x, y)) != occupied.getpixel((x, y)):
                full.putpixel((x, y), occupied.getpixel((x, y)))
    textures["_occupied"] = full
    return textures


def enchanting_table(jar, side):
    """Vanilla's table with molten corners for the diamonds, a black cloth for the red one and enderite for obsidian."""
    base = mod_texture("block/enderite_block")
    result = jar.texture(f"block/enchanting_table_{side}")
    for x in range(16):
        for y in range(16):
            r, g, b, a = result.getpixel((x, y))
            if not a:
                continue
            if g > 150 and b > 150:
                shade = 0 if g < 225 else 1 if g < 240 else 2 if g < 250 else 3
                color = TABLE_CORNERS[shade]
            elif r > 60 and g < 60:
                color = TABLE_CLOTH[0 if r < 100 else 1 if r < 140 else 2]
            else:
                # The lower part stands on enderite, a little darker than the block itself
                color = scale(base.getpixel((x, y)), 0.8)[:3]
            result.putpixel((x, y), tuple(color) + (255,))
    return result


def enchanting_gui():
    """A dark panel in the colors of enderite: two slots, the list with its scrollbar, the levels and the inventory."""
    image = Image.new("RGBA", (256, 256), (0, 0, 0, 0))

    def fill(x, y, width, height, color):
        for i in range(x, x + width):
            for j in range(y, y + height):
                image.putpixel((i, j), color + (255,))

    def well(x, y, width, height, color=(20, 14, 27)):
        fill(x - 1, y - 1, width + 2, height + 2, (110, 74, 128))
        fill(x - 1, y - 1, width + 1, height + 1, (12, 8, 16))
        fill(x, y, width, height, color)

    width, height = 248, 222
    fill(0, 0, width, height, (14, 9, 19))
    fill(1, 1, width - 2, height - 2, (124, 82, 144))
    fill(3, 3, width - 4, height - 4, (27, 19, 36))
    fill(3, 3, width - 6, height - 6, (48, 36, 60))
    # Rounded corners, like vanilla's panels
    for x, y in [(0, 0), (1, 0), (0, 1), (width - 1, 0), (width - 2, 0), (width - 1, 1), (0, height - 1),
                 (1, height - 1), (0, height - 2), (width - 1, height - 1), (width - 2, height - 1),
                 (width - 1, height - 2)]:
        image.putpixel((x, y), (0, 0, 0, 0))

    for y in [31, 57]:
        well(14, y, 16, 16)
    well(40, 18, 118, 110)
    well(160, 18, 6, 110)
    for row in range(3):
        for column in range(9):
            well(44 + column * 18, 140 + row * 18, 16, 16)
    for column in range(9):
        well(44 + column * 18, 198, 16, 16)
    return image


def dragon_pet_hatchling():
    """The textures of the DragonPetHatchlingModel: its skin, and the eyes which glow on top of it."""
    skin = Image.new("RGBA", (64, 64))
    eyes = Image.new("RGBA", (64, 64))

    def paint(x, y, width, height, colors):
        for i in range(x, x + width):
            for j in range(y, y + height):
                skin.putpixel((i, j), pick(colors, i, j))

    def box(u, v, width, height, depth, colors=DRAGON_PET_SKIN, belly=None):
        paint(u + depth, v, 2 * width, depth, colors)
        paint(u, v + depth, 2 * (width + depth), height, colors)
        if belly:
            # The underside, and the lowest row around the sides
            paint(u + depth + width, v, width, depth, belly)
            paint(u, v + depth + height - 1, 2 * (width + depth), 1, belly)

    box(0, 0, 9, 7, 7)
    box(32, 0, 5, 3, 3, belly=DRAGON_PET_BELLY)
    box(48, 0, 1, 1, 3, DRAGON_BONE)
    box(48, 4, 1, 1, 1)
    skin.putpixel((49, 5), DRAGON_PET_BELLY[1] + (255,))
    box(0, 14, 6, 6, 8, belly=DRAGON_PET_BELLY)
    # Legs with gray claws
    for u, depth in [(28, 2), (36, 3)]:
        box(u, 14, 2, 3, depth)
        paint(u, 14 + depth + 2, 2 * (2 + depth), 1, DRAGON_BONE[2:4])
    box(46, 14, 1, 2, 2, DRAGON_BONE)
    box(0, 28, 4, 4, 4, belly=DRAGON_PET_BELLY)
    box(16, 28, 3, 3, 4, belly=DRAGON_PET_BELLY)
    box(30, 28, 2, 2, 4, belly=DRAGON_PET_BELLY)
    box(0, 36, 6, 1, 1, DRAGON_BONE)
    box(14, 36, 6, 1, 1, DRAGON_BONE)

    # The membranes are flat boxes: the upper face right of the depth, the lower one next to it. Their far edge
    # hangs in between the points, like the Ender Dragon's
    for u, length, reach in [(0, 6, [6, 5, 5, 6, 5, 6]), (24, 5, [3, 4, 5, 5, 5, 5])]:
        for x in range(6):
            column = reach[x]
            for y in range(column):
                for face in [0, 6]:
                    skin.putpixel((u + length + face + x, 38 + y), pick(DRAGON_PET_MEMBRANE, x, y))
        # A finger bone
        for i in range(length - 1):
            for face in [0, 6]:
                skin.putpixel((u + length + face + 2 + i // 3, 38 + i), pick(DRAGON_BONE[2:4], i, i))

    # Large eyes on the front of the head, 3 by 4, which also show in profile
    def eye(x, y, color):
        skin.putpixel((x, y), color + (255,))
        eyes.putpixel((x, y), color + (255,))

    light, iris, pupil, shine = CLAW[0], CLAW[1], (30, 8, 40), (255, 240, 255)
    pattern = [[light, light, light], [light, shine, pupil], [iris, pupil, pupil], [iris, iris, iris]]
    front_x, front_y = 7, 7
    for row, line in enumerate(pattern):
        for column, color in enumerate(line):
            for offset in [0, 6]:
                eye(front_x + offset + column, front_y + 1 + row, color)
        for x, color in [(5, iris), (6, iris), (16, pupil), (17, iris)]:
            eye(x, front_y + 1 + row, light if row == 0 else color if row < 3 else iris)
    return skin, eyes


# The eye of the grown dragon pet: L light and I darker violet, S glint, P pupil
GROWN_EYES = ["LLL", "LSP", "IPP"]


def dragon_eye_colors():
    return {"L": CLAW[0], "I": CLAW[1], "S": (255, 240, 255), "P": (30, 8, 40)}


def dragon_pet():
    """The textures of the DragonPetModel, painted like the hatchling's."""
    skin = Image.new("RGBA", (128, 128))
    eyes = Image.new("RGBA", (128, 128))

    def paint(x, y, width, height, colors):
        for i in range(x, x + width):
            for j in range(y, y + height):
                skin.putpixel((i, j), pick(colors, i, j))

    def box(u, v, width, height, depth, colors=DRAGON_PET_SKIN, belly=None):
        paint(u + depth, v, 2 * width, depth, colors)
        paint(u, v + depth, 2 * (width + depth), height, colors)
        if belly:
            paint(u + depth + width, v, width, depth, belly)
            paint(u, v + depth + height - 1, 2 * (width + depth), 1, belly)

    box(0, 0, 8, 7, 8)
    box(32, 0, 6, 3, 5)
    box(54, 0, 6, 1, 5, DRAGON_PET_BELLY)
    box(76, 0, 2, 2, 5, DRAGON_BONE)
    box(90, 0, 1, 1, 1)
    skin.putpixel((91, 1), DRAGON_PET_BELLY[1] + (255,))
    box(96, 0, 2, 2, 3, DRAGON_BONE)
    box(0, 16, 10, 9, 14, belly=DRAGON_PET_BELLY)
    box(48, 16, 5, 5, 8, belly=DRAGON_PET_BELLY)
    box(74, 16, 5, 5, 8, belly=DRAGON_PET_BELLY)
    box(100, 16, 4, 4, 8, belly=DRAGON_PET_BELLY)
    box(30, 40, 3, 3, 8, belly=DRAGON_PET_BELLY)
    # Legs with gray claws
    for u, width, depth in [(0, 3, 3), (12, 4, 5)]:
        box(u, 40, width, 7, depth)
        paint(u, 40 + depth + 6, 2 * (width + depth), 1, DRAGON_BONE[2:4])
    box(52, 40, 10, 2, 2, DRAGON_BONE)
    box(52, 44, 10, 1, 1, DRAGON_BONE)

    # The membranes, scalloped along their far edge, with two finger bones each
    for u, depth, reach in [(0, 11, [11, 10, 9, 10, 11, 10, 9, 9, 10, 11]), (42, 9, [5, 6, 6, 7, 8, 8, 7, 8, 9, 9])]:
        for x in range(10):
            for y in range(reach[x]):
                for face in [0, 10]:
                    skin.putpixel((u + depth + face + x, 56 + y), pick(DRAGON_PET_MEMBRANE, x, y))
        for start in [3, 7]:
            for i in range(reach[start] - 2):
                for face in [0, 10]:
                    skin.putpixel((u + depth + face + start - i // 4, 56 + i), pick(DRAGON_BONE[2:4], i, start))

    # Rounder than a grown animal's would be, with a glint, but smaller than the hatchling's. Like the hatchling's they
    # look to the same side, and in profile only the eye on that side shows its pupil
    colors = dragon_eye_colors()
    front_x, front_y = 8, 8
    for row, line in enumerate(GROWN_EYES):
        iris = colors["L" if row == 0 else "I"]
        side = colors[line[-1]]
        pixels = [(left + column, colors[code]) for left in [0, 5] for column, code in enumerate(line)]
        # Columns of the whole texture: two on each side face, next to the front
        pixels += [(-2, iris), (-1, iris), (8, side), (9, iris)]
        for x, color in pixels:
            for image in (skin, eyes):
                image.putpixel((front_x + x, front_y + 1 + row), color + (255,))
    return skin, eyes


# The dragon armor's icon, a horned helm: o outline, d, m, l and h its shades from dark to light
DRAGON_ARMOR_ICON = [
    "................",
    "..o..........o..",
    "..oh........ho..",
    "..olh......hlo..",
    "...olo....olo...",
    "...olloooollo...",
    "...olhhhhhhlo...",
    "..olhmmmmmmhlo..",
    "..olmoommoomlo..",
    "..olmoommoomlo..",
    "...olmmhhmmlo...",
    "...odmmhhmmdo...",
    "....odmhhmdo....",
    "....odmmmmdo....",
    ".....oddddo.....",
    "......oooo......",
]


# The player's steel colours are so dark that the worn armor would hardly show on the dragon's black skin
DRAGON_STEEL = [(44, 44, 46), (68, 68, 70), (94, 94, 98), (120, 120, 124), (146, 146, 150), (180, 180, 186)]
# The saddle cloth of vanilla's diamond and netherite horse armor, the others are the BLANKETS of the mod's
DRAGON_CLOTHS = {**BLANKETS, "diamond": (192, 180, 12), "netherite": (204, 112, 8)}
LEATHER = [(34, 22, 18), (62, 42, 30)]


def steel_ramp():
    """DRAGON_STEEL with the steps in between."""
    result = []
    for low, high in zip(DRAGON_STEEL, DRAGON_STEEL[1:]):
        result += [tuple(round(a + (b - a) * k / 6) for a, b in zip(low, high)) for k in range(6)]
    return result + [DRAGON_STEEL[-1]]


def dragon_armor_metal(jar, material):
    """The colours of the dragon armor's metal, as often as the sprite they come from has them."""
    if material == "steel":
        return steel_ramp()
    if material in ("diamond", "netherite"):
        # Where the diamond horse armor is metal, the netherite one is too
        shape = jar.texture("entity/equipment/horse_body/diamond")
        colors = jar.texture(f"entity/equipment/horse_body/{material}")
        return [c[:3] for s, c in zip(shape.get_flattened_data(), colors.get_flattened_data())
                if s[3] and animal_part(s) == "metal"]
    return [p[:3] for p in mod_texture(f"entity/equipment/humanoid/{material}").get_flattened_data() if p[3] == 255]


def dragon_armor_worn(metal_colors, cloth_color, trim=None):
    """
    The worn armor on the DragonPetModel's texture layout: like the horse armor many shades of metal, a saddle cloth in
    a contrasting colour and leather straps. A box of the model with the texture offset (u, v) and the size w x h x d
    has its top at (u+d, v), below that its right side (u, v+d), front (u+d, v+d), left side (u+d+w, v+d) and back
    (u+2d+w, v+d). The front is at the bottom of the top face.
    """
    metal = sorted(metal_colors, key=luminance)
    worn = Image.new("RGBA", (128, 128))

    def shade(t):
        return metal[round(max(0, min(1, t)) * (len(metal) - 1))]

    trim = trim or shade(0.9)

    def dot(x, y, color):
        worn.putpixel((x, y), color + (255,))

    def cloth(x, y, factor):
        dot(x, y, scale(cloth_color + (255,), factor)[:3])

    def side(u, v, w, d, front, row):
        """The two side pixels of a box that are this far from its front and its top."""
        return (u + d - 1 - front, v + d + row), (u + d + w + front, v + d + row)

    def both_sides(u, v, w, d, front, row, color):
        for x, y in side(u, v, w, d, front, row):
            dot(x, y, color)

    # Plates that overlap each other from front to back, each with a light edge and the shadow of the next one
    lame = [0.9, 0.6, 0.2]

    # Helmet: the crown with a ridge and a gem
    for x in range(8):
        for front in range(8):
            t = lame[front % 3] + (0.12 if x in (3, 4) else -0.18 if x in (0, 7) else 0)
            dot(8 + x, 7 - front, shade(t))
    for (x, y), factor in {(11, 3): 1.6, (12, 3): 1.15, (11, 4): 1.15, (12, 4): 0.7}.items():
        cloth(x, y, factor)
    for x, y in [(10, 3), (10, 4), (13, 3), (13, 4), (11, 2), (12, 2), (11, 5), (12, 5)]:
        dot(x, y, trim)
    # The brow above the eyes and a guard between them
    for x in range(8):
        dot(8 + x, 8, shade(0.95 if 1 <= x <= 6 else 0.5))
    for row in range(3):
        dot(11, 9 + row, shade(0.8 - 0.15 * row))
        dot(12, 9 + row, shade(0.5 - 0.15 * row))
    # The sides leave the two columns next to the front free for the eyes
    for front in range(8):
        both_sides(0, 0, 8, 8, front, 0, shade(1 if front in (2, 5) else 0.6))
    for front in range(2, 8):
        for row, t in [(1, 0.75), (2, 0.5), (3, 0.2)]:
            both_sides(0, 0, 8, 8, front, row, shade(t - 0.04 * (front - 2)))
    both_sides(0, 0, 8, 8, 3, 2, shade(1))
    for front in range(5, 8):
        both_sides(0, 0, 8, 8, front, 4, shade(0.55))
        both_sides(0, 0, 8, 8, front, 5, shade(0.2))
    # The chin strap
    for row in (4, 5, 6):
        both_sides(0, 0, 8, 8, 3, row, LEATHER[1 if row == 4 else 0])
    for x in range(8):
        for row in range(4):
            dot(24 + x, 8 + row, shade([0.85, 0.6, 0.2, 0.5][row] - (0.15 if x in (0, 7) else 0)))
    # Down the snout with a band around the nose
    for x in range(4):
        for front in range(5):
            t = 0.95 if front == 0 else [0.3, 0.75][front % 2]
            dot(38 + x, 4 - front, shade(t + (0.12 if x in (1, 2) else -0.12)))
    for x, y in side(32, 0, 6, 5, 0, 0):
        dot(x, y, shade(0.85))
    for x, y in side(32, 0, 6, 5, 0, 1):
        dot(x, y, shade(0.45))
    for front in range(1, 5):
        both_sides(32, 0, 6, 5, front, 0, shade(0.6))
    for x in range(6):
        dot(37 + x, 5, shade(0.85 if 1 <= x <= 4 else 0.5))
    # Rings around the horns
    for x in (81, 82, 83, 84):
        dot(x, 4, shade(0.9))
        dot(x, 3, shade(0.3))
    for front, t in [(0, 0.9), (1, 0.3)]:
        for row in (0, 1):
            both_sides(76, 0, 2, 5, front, row, shade(t - 0.15 * row))
    # Metal caps on the spikes: the top, the sides, front and back
    for x in range(99, 101):
        for y in range(3):
            dot(x, y, shade(1 - 0.2 * y))
    for x in range(96, 106):
        dot(x, 3, shade(0.75))
        dot(x, 4, shade(0.35))

    # Neck: overlapping plates that end in scallops, and a collar with a buckle
    for front in range(8):
        collar = front in (5, 6)
        for x in range(5):
            y = 16 + 7 - front
            t = lame[front % 3] + (0.1 if x == 2 else -0.12 if x in (0, 4) else 0)
            if collar:
                cloth(56 + x, y, (1.25 if front == 5 else 0.85) * (0.85 if x in (0, 4) else 1))
            else:
                dot(56 + x, y, shade(t))
        for row in range(4):
            if collar:
                for x, y in side(48, 16, 5, 8, front, row):
                    cloth(x, y, (1.15 if front == 5 else 0.75) - 0.08 * row)
            elif row < 3 or front % 3 != 0:
                both_sides(48, 16, 5, 8, front, row, shade(lame[front % 3] - 0.09 * row))
    both_sides(48, 16, 5, 8, 5, 2, trim)

    # Back: plates at the shoulders and the hips, the saddle cloth between them and a ridge along the spine
    for front in range(14):
        y = 16 + 13 - front
        for x in range(10):
            ridge = x in (4, 5)
            if 4 <= front <= 11 and not ridge:
                if front in (4, 11) or x in (3, 6):
                    dot(14 + x, y, trim)
                else:
                    cloth(14 + x, y, [0.8, 0.95, 1.15][x if x < 3 else 9 - x] * (1.08 if front == 5 else 1))
            else:
                t = lame[front % 3] + (0.12 if ridge else -0.15 if x in (0, 9) else 0)
                dot(14 + x, y, shade(t))
    # Flanks, front to back: a pauldron, the saddle cloth and a plate over the hip
    for front in range(14):
        for row in range(9):
            if front <= 4:
                if row == 8 or row == 7 and front in (0, 4):
                    continue
                t = 0.95 - 0.09 * row - 0.07 * front
                if row == 7 or row == 6 and front in (0, 4):
                    t = 0.1
                elif front == 4 or row + front == 5:
                    t += 0.3 if front < 4 else -0.25
                if (front, row) in [(1, 1), (3, 1), (1, 5), (3, 5)]:
                    t = 1
                both_sides(0, 16, 10, 14, front, row, shade(t))
            elif front <= 10:
                if row < 6:
                    factor = (1.2 if row == 1 else 1) - 0.08 * row - (0.15 if front in (5, 10) else 0)
                    for x, y in side(0, 16, 10, 14, front, row):
                        cloth(x, y, factor)
                elif row == 6 or row == 7 and front % 2 == 1:
                    both_sides(0, 16, 10, 14, front, row, trim)
            elif row < 7:
                t = [0.9, 0.6, 0.2][row % 3] - 0.08 * (front - 11) - 0.03 * row
                both_sides(0, 16, 10, 14, front, row, shade(t))
    # The girth strap of the saddle
    for front in (7, 8):
        for row in (7, 8):
            both_sides(0, 16, 10, 14, front, row, LEATHER[front - 7])
        for x in range(10):
            dot(24 + x, 16 + front, LEATHER[front - 7])
    # Chest: plates in the shape of a V around a gem
    for x in range(10):
        for row in range(9):
            if row == 8 and x in (0, 1, 8, 9) or row == 7 and x in (0, 9):
                continue
            step = row + min(x, 9 - x)
            t = [0.85, 0.55, 0.2][step % 3] - 0.03 * row
            dot(14 + x, 30 + row, shade(t))
    for (x, y), factor in {(18, 35): 1.6, (19, 35): 1.15, (18, 36): 1.15, (19, 36): 0.7}.items():
        cloth(x, y, factor)
    for x, y in [(17, 35), (17, 36), (20, 35), (20, 36), (18, 34), (19, 34), (18, 37), (19, 37)]:
        dot(x, y, trim)
    # Rump
    for x in range(10):
        for row in range(6):
            dot(38 + x, 30 + row, shade([0.85, 0.55, 0.2][row % 3] - (0.15 if x in (0, 9) else 0)))

    # Legs: greaves above the claws, the hind legs with a plate over the thigh too
    for u, width, depth in [(0, 3, 3), (12, 4, 5)]:
        v = 40 + depth
        for x in range(2 * (width + depth)):
            corner = x in (0, depth, depth + width, 2 * depth + width)
            for row, t in [(3, 0.95), (4, 0.6), (5, 0.2)]:
                dot(u + x, v + row, shade(t - (0.15 if corner else 0)))
            if u == 12:
                dot(u + x, v, shade(0.7 - (0.15 if corner else 0)))
                dot(u + x, v + 1, shade(0.3))
        dot(u + depth + width // 2, v + 4, shade(1))

    # Tail: more overlapping plates, and a blade on its end
    for u, width in [(74, 5), (100, 4)]:
        for front in range(8):
            for x in range(width):
                t = lame[front % 3] + (0.1 if x in (width // 2, (width - 1) // 2) else -0.12)
                dot(u + 8 + x, 16 + 7 - front, shade(t))
            for row in range(3 if width == 5 else 2):
                if row == 0 or front % 3 != 0:
                    both_sides(u, 16, width, 8, front, row, shade(lame[front % 3] - 0.1 * row))
    for front, t in [(5, 0.4), (6, 0.75), (7, 1)]:
        for row in range(3):
            both_sides(30, 40, 3, 8, front, row, shade(t - 0.15 * row))
        for x in range(3):
            dot(38 + x, 40 + 7 - front, shade(t + (0.1 if x == 1 else -0.1)))
    for x in range(3):
        for row in range(3):
            dot(49 + x, 48 + row, shade(0.9 - 0.2 * row))

    # Wings: a guard on the bone at the shoulder and a cap at the elbow. The back of the bone is mirrored
    for x, t in [(0, 0.9), (1, 0.4), (6, 0.35), (7, 0.95), (8, 0.65), (9, 0.4)]:
        for left, y, change in [(54, 40, 0), (54, 41, -0.2), (54, 42, 0), (54, 43, -0.3)]:
            dot(left + x, y, shade(t + change))
        dot(66 + 9 - x, 42, shade(t))
        dot(66 + 9 - x, 43, shade(t - 0.3))
    return worn


def dragon_armor(chestplate, metal_colors, cloth_color, trim=None):
    """The worn armor of the dragon pet and the item, which has the colours of a chestplate's icon."""
    pixels = sorted((p[:3] for p in chestplate.get_flattened_data() if p[3] == 255), key=luminance)
    shades = dict(zip("odmlh", (pixels[int(q * (len(pixels) - 1))] for q in (0, 0.25, 0.5, 0.75, 0.95))))
    icon = Image.new("RGBA", (16, 16))
    for y, row in enumerate(DRAGON_ARMOR_ICON):
        for x, code in enumerate(row):
            if code != ".":
                icon.putpixel((x, y), shades[code] + (255,))
    return dragon_armor_worn(metal_colors, cloth_color, trim), icon


def dragon_pet_spawn_egg(jar, hatchling):
    """The eggs of the two stages: vanilla's Ender Dragon spawn egg with the grown pet's eyes, and for the hatchling a
    smaller one like those of vanilla's small animals, with large eyes."""
    colors = dragon_eye_colors()
    if hatchling:
        shades = {"k": (0, 0, 0), "o": (8, 8, 8), "d": (20, 20, 20), "m": (30, 29, 30), "l": (38, 37, 38),
                  "h": (60, 59, 61), "G": (82, 81, 82), "g": (138, 138, 138)}
        shape = ["gG.oooo.Gg", "GholllhohG", "ohhllmmmdo", "ohllmmmmdo", "ollmmmmmdo", "olmmmmmddo", "ommmmmmddk",
                 "ommmmmdddk", "kmmmdddddk", ".kddddddk.", "..kkkkkk.."]
        image = Image.new("RGBA", (16, 16))
        for y, line in enumerate(shape):
            for x, code in enumerate(line):
                if code != ".":
                    image.putpixel((3 + x, 3 + y), shades[code] + (255,))
        pattern, top, lefts = ["LLL", "LSP", "IPP"], 7, [4, 9]
    else:
        image = jar.texture("item/ender_dragon_spawn_egg")
        pattern, top, lefts = GROWN_EYES, 5, [3, 10]
    for row, line in enumerate(pattern):
        for column, code in enumerate(line):
            for left in lefts:
                image.putpixel((left + column, top + row), colors[code] + (255,))
    return image


def cracked_dragon_egg(jar, stage):
    """Vanilla's Dragon Egg with glowing cracks, the second stage with more of them than the first."""
    image = jar.texture("block/dragon_egg")
    cracks = [
        [[(4, 2), (5, 3), (5, 4), (6, 5), (7, 5), (7, 6)], [(12, 8), (11, 9), (11, 10), (10, 11), (10, 12)]],
        [[(7, 6), (8, 7), (8, 8), (7, 9), (6, 10), (6, 11), (5, 12)], [(13, 2), (12, 3), (12, 4), (11, 5), (12, 6)],
         [(2, 8), (3, 9), (3, 10), (2, 11), (2, 12), (3, 13)], [(10, 12), (11, 13), (12, 14)], [(5, 3), (3, 4)]],
    ]
    for lines in cracks[:stage]:
        for line in lines:
            for i, position in enumerate(line):
                image.putpixel(position, CLAW[0 if i % 3 else 1] + (255,))
    return image


def radiation_icon():
    """The radiation warning symbol as an 18x18 effect icon."""
    size, centre = 18, 9
    symbol = set()
    for x in range(size):
        for y in range(size):
            dx, dy = x + 0.5 - centre, centre - (y + 0.5)
            distance = math.hypot(dx, dy)
            # Blades of 60 degrees around 90, 210 and 330
            in_blade = (math.degrees(math.atan2(dy, dx)) - 60) % 120 < 60
            if distance < 1.9 or (4.2 < distance < 8.6 and in_blade):
                symbol.add((x, y))
    icon = Image.new("RGBA", (size, size))
    for x, y in symbol:
        for dx in (-1, 0, 1):
            for dy in (-1, 0, 1):
                if 0 <= x + dx < size and 0 <= y + dy < size:
                    icon.putpixel((x + dx, y + dy), RADIATION_DARK)
    for pos in symbol:
        icon.putpixel(pos, RADIATION)
    return icon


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
    recolor(jar.texture("block/iron_block"), mod_texture("item/uranium_ingot")).save(TEXTURES / "block/uranium_block.png")
    recolor(jar.texture("block/raw_iron_block"), mod_texture("item/raw_uranium")).save(TEXTURES / "block/raw_uranium_block.png")
    molten_block(jar).save(TEXTURES / "block/molten_block.png")
    for side, texture in nuke_block().items():
        texture.save(TEXTURES / f"block/nuke_{side}.png")
    ender_bookshelf(jar).save(TEXTURES / "block/ender_bookshelf.png")
    for suffix, texture in chiseled_ender_bookshelf(jar).items():
        texture.save(TEXTURES / f"block/chiseled_ender_bookshelf{suffix}.png")
    for side in ["top", "side"]:
        enchanting_table(jar, side).save(TEXTURES / f"block/advanced_enchanting_table_{side}.png")
    (TEXTURES / "gui").mkdir(exist_ok=True)
    enchanting_gui().save(TEXTURES / "gui/advanced_enchanting.png")
    skin, eyes = dragon_pet_hatchling()
    skin.save(TEXTURES / "entity/dragon_pet_hatchling.png")
    eyes.save(TEXTURES / "entity/dragon_pet_hatchling_eyes.png")
    skin, eyes = dragon_pet()
    skin.save(TEXTURES / "entity/dragon_pet.png")
    eyes.save(TEXTURES / "entity/dragon_pet_eyes.png")
    dragon_pet_spawn_egg(jar, False).save(TEXTURES / "item/dragon_pet_spawn_egg.png")
    dragon_pet_spawn_egg(jar, True).save(TEXTURES / "item/dragon_pet_hatchling_spawn_egg.png")
    for stage in [1, 2]:
        cracked_dragon_egg(jar, stage).save(TEXTURES / f"block/hatching_dragon_egg_{stage}.png")
    hearts = TEXTURES / "gui/sprites/hud/heart"
    hearts.mkdir(parents=True, exist_ok=True)
    for variant in ["full", "half", "hardcore_full", "hardcore_half"]:
        for name in [variant, f"{variant}_blinking"]:
            radiation_heart(jar, name).save(hearts / f"radiation_{name}.png")
    for variant in ["full", "half"]:
        diamond_armor(jar, variant).save(TEXTURES / f"gui/sprites/hud/armor_diamond_{variant}.png")
    for material, anvil in ANVILS.items():
        ramp(jar.texture("block/anvil"), anvil["ramp"]).save(TEXTURES / f"block/{material}_anvil.png")
        for source in anvil["tops"]:
            # anvil_top -> steel_anvil_top, chipped_anvil_top -> chipped_steel_anvil_top
            name = source.replace("anvil", f"{material}_anvil")
            top = rim(ramp(jar.texture(f"block/{source}"), anvil["ramp"]), *anvil["rim"])
            top.save(TEXTURES / f"block/{name}.png")
    (TEXTURES / "mob_effect").mkdir(exist_ok=True)
    radiation_icon().save(TEXTURES / "mob_effect/radiation.png")
    for material in SPEAR_SETS:
        for suffix in ["", "_in_hand"]:
            spear(jar, material, suffix).save(TEXTURES / f"item/{material}_spear{suffix}.png")
    for path in URANIUM_GEAR:
        uranium_gear(mod_texture(path.format("steel"))).save(TEXTURES / f"{path.format('uranium')}.png")
    for material in SPEAR_SETS:
        for path, texture in animal_armors(jar, material):
            (TEXTURES / path).parent.mkdir(parents=True, exist_ok=True)
            texture.save(TEXTURES / f"{path}.png")
    (TEXTURES / "entity/dragon_pet_armor").mkdir(parents=True, exist_ok=True)
    for material in [*SPEAR_SETS, "diamond", "netherite"]:
        vanilla = material in ["diamond", "netherite"]
        chestplate = jar.texture(f"item/{material}_chestplate") if vanilla else mod_texture(f"item/{material}_chestplate")
        trim = (250, 190, 60) if material == "netherite" else None
        worn, icon = dragon_armor(chestplate, dragon_armor_metal(jar, material), DRAGON_CLOTHS[material], trim)
        worn.save(TEXTURES / f"entity/dragon_pet_armor/{material}.png")
        icon.save(TEXTURES / f"item/{material}_dragon_armor.png")
    for path, texture in wolf_armor(jar):
        (TEXTURES / path).parent.mkdir(parents=True, exist_ok=True)
        texture.save(TEXTURES / f"{path}.png")
    wing_icon(ELYTRA_ICON).save(TEXTURES / "item/enderite_elytra.png")
    wing_icon(ELYTRA_ICON, TEARS).save(TEXTURES / "item/enderite_elytra_broken.png")
    wing_icon(WINGS_ICON).save(TEXTURES / "item/dragon_wings.png")
    (TEXTURES / "entity/equipment/wings").mkdir(parents=True, exist_ok=True)
    dragon_wings().save(TEXTURES / "entity/equipment/wings/enderite_elytra.png")
    harness().save(TEXTURES / "entity/equipment/humanoid/enderite_elytra.png")
    (TEXTURES / "entity/equipment/humanoid_baby").mkdir(exist_ok=True)
    for material, base in BABY_ARMOR.items():
        baby_armor(jar, material, base).save(TEXTURES / f"entity/equipment/humanoid_baby/{material}.png")
    baby_harness().save(TEXTURES / "entity/equipment/humanoid_baby/enderite_elytra.png")
    magnet({"R": (184, 24, 16), "r": (255, 96, 72)}).save(TEXTURES / "item/magnet.png")
    # Switched off the tips lose their color
    magnet({"R": (74, 58, 58), "r": (104, 88, 88)}).save(TEXTURES / "item/magnet_off.png")
    # Emerald green with a lapis, and the dark teal of the Ender Chest with an ender eye
    tome(jar, [(0, 26, 8), (2, 59, 17), (6, 92, 30), (10, 122, 40), (14, 140, 46), (23, 166, 58)],
         [(16, 52, 130), (38, 86, 190), (116, 160, 240)]).save(TEXTURES / "item/tome.png")
    tome(jar, [(6, 12, 14), (13, 26, 30), (21, 40, 45), (28, 52, 58), (34, 63, 69), (46, 82, 88)],
         [(20, 110, 84), (52, 180, 130), (190, 255, 210)]).save(TEXTURES / "item/ender_tome.png")
    ender_bucket(jar, "").save(TEXTURES / "item/ender_bucket.png")
    for content in ["water", "lava"]:
        ender_bucket(jar, f"{content}_").save(TEXTURES / f"item/ender_{content}_bucket.png")
    (TEXTURES / "gui").mkdir(exist_ok=True)
    tome_gui(jar, (20, 98, 44), (44, 92, 196), (206, 164, 62)).save(TEXTURES / "gui/tome.png")
    tome_gui(jar, (34, 62, 70), (40, 160, 118), (104, 196, 160)).save(TEXTURES / "gui/ender_tome.png")
    (TEXTURES / "entity/enchantment").mkdir(parents=True, exist_ok=True)
    # A green gem with a lapis on each page
    leaf, lapis = (16, 134, 46), (44, 92, 196)
    gem = {(2, 2): leaf, (1, 3): leaf, (2, 3): lapis, (3, 3): leaf, (1, 4): leaf, (2, 4): lapis, (3, 4): leaf,
           (2, 5): leaf}
    lectern_book(jar, (20, 98, 44), (206, 164, 62), (44, 92, 196), gem).save(
        TEXTURES / "entity/enchantment/tome_book.png")
    # Dark pages with an ender eye between two lines of script
    glow, deep = (110, 232, 170), (8, 40, 34)
    eye = {(1, 1): glow, (2, 1): glow, (2, 3): glow, (1, 4): glow, (2, 4): deep, (3, 4): glow, (2, 5): glow,
           (2, 6): glow, (3, 6): glow}
    lectern_book(jar, (34, 62, 70), (104, 196, 160), (40, 160, 118), eye, paper=(46, 44, 72)).save(
        TEXTURES / "entity/enchantment/ender_tome_book.png")
    (TEXTURES / "entity/projectiles").mkdir(parents=True, exist_ok=True)
    for material in ["obsidian", "diamond", "emerald"]:
        shard = mod_texture(f"item/{material}_shard")
        # The fletching is gray as well, so only the pixels at the front count: top right on the item,
        # the middle of the side view on the entity, which shows the arrow twice, tip to tip
        arrow(jar.texture("item/arrow"), shard, lambda x, y: y < 8).save(TEXTURES / f"item/{material}_arrow.png")
        arrow(jar.texture("entity/projectiles/arrow"), shard, lambda x, y: y < 5 and 8 <= x < 24).save(
            TEXTURES / f"entity/projectiles/{material}_arrow.png")
    (TEXTURES / "palettes/trim").mkdir(parents=True, exist_ok=True)
    for name, palette in trim_palettes(jar).items():
        palette.save(TEXTURES / f"palettes/trim/{name}.png")

    print(f"Wrote {count + 19} block textures, 3 item textures, the radiation icon and hearts, the armor icons, the uranium gear, the spears, the animal, wolf, dragon and baby armor, the magnet, the Ender Bucket, the tomes, the arrows, the Enderite Elytra, the enchanting screen, the dragon pet with its cracking egg and the trim palettes")


if __name__ == "__main__":
    main()
