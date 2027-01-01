#!/usr/bin/env python3
"""Draws the item/block icons and crafting images which README.md shows, into docs/images.

The recipe images are built from the recipe files in src/generated/resources, so run this again after
changing recipes or textures:  python3 tools/generate_readme_images.py
Needs Pillow and the Minecraft jar which Gradle downloads.
"""
import io
import json
import math
import shutil
import sys
import zipfile
from pathlib import Path

from PIL import Image, ImageDraw, ImageEnhance, ImageChops

ROOT = Path(__file__).resolve().parent.parent
RESOURCES = [ROOT / "src/main/resources", ROOT / "src/generated/resources"]
OUT = ROOT / "docs/images"
MOD = "oresandtools"

ICON = 64  # icon size, 4 pixels per texture pixel
SCALE = 4  # pixels per GUI pixel in the recipe images

# What to show for an item tag. The mod's own tags are read from its tag files.
VANILLA_TAGS = {
    "minecraft:coals": ["minecraft:coal", "minecraft:charcoal"],
    "minecraft:wooden_tool_materials": ["minecraft:oak_planks"],
    "minecraft:stone_tool_materials": ["minecraft:cobblestone"],
    "minecraft:copper_tool_materials": ["minecraft:copper_ingot"],
    "minecraft:iron_tool_materials": ["minecraft:iron_ingot"],
    "minecraft:gold_tool_materials": ["minecraft:gold_ingot"],
    "minecraft:diamond_tool_materials": ["minecraft:diamond"],
}

SETS = ["steel", "emerald", "uranium", "molten", "hardened_diamond", "obsidian", "enderite"]
CRAFTED_SETS = ["steel", "emerald", "hardened_diamond", "obsidian"]
TOOLS = ["shovel", "pickaxe", "axe", "hoe", "hammer", "sword", "spear"]
ARMOR = ["helmet", "chestplate", "leggings", "boots"]
ANIMAL_ARMOR = ["horse_armor", "nautilus_armor", "dragon_armor"]
HAMMERS = ["wooden", "stone", "copper", "iron", "golden", "diamond"]

HOSTS = ["stone", "deepslate", "granite", "diorite", "andesite", "tuff", "dripstone_block", "sulfur", "cinnabar",
         "netherrack", "basalt", "blackstone", "end_stone"]
MINERAL_ICONS = ["coal", "iron_ingot", "copper_ingot", "gold_ingot", "redstone", "lapis_lazuli", "diamond", "emerald",
                 "quartz", "experience_bottle"]


class Sources:
    def __init__(self):
        jars = sorted(ROOT.glob("build/moddev/artifacts/minecraft-patched-*-merged.jar"))
        if not jars:
            sys.exit("No Minecraft jar in build/moddev/artifacts, run ./gradlew build first")
        self.jar = zipfile.ZipFile(jars[-1])
        self.names = set(self.jar.namelist())

    def read(self, path):
        """A file from the mod, or else from Minecraft. None if neither has it."""
        for resources in RESOURCES:
            if (resources / path).is_file():
                return (resources / path).read_bytes()
        return self.jar.read(path) if path in self.names else None

    def json(self, path):
        data = self.read(path)
        return None if data is None else json.loads(data)

    def texture(self, reference):
        namespace, path = split(reference)
        data = self.read(f"assets/{namespace}/textures/{path}.png")
        if data is None:
            raise FileNotFoundError(f"No texture {reference}")
        return Image.open(io.BytesIO(data)).convert("RGBA")

    def frame(self, reference):
        """The first frame of a 16x16 texture, which may be animated."""
        return self.texture(reference).crop((0, 0, 16, 16))


def split(reference, default="minecraft"):
    namespace, _, path = reference.rpartition(":")
    return namespace or default, path


SOURCES = Sources()


# ---------------------------------------------------------------------------------------------- icons

def shade(image, factor):
    result = ImageEnhance.Brightness(image).enhance(factor)
    result.putalpha(image.getchannel("A"))
    return result


def parallelogram(canvas, texture, origin, across, down):
    """Draws the texture so that its corners are origin, origin + across and origin + down."""
    w, h = texture.size
    ax, ay = across[0] / w, across[1] / w
    bx, by = down[0] / h, down[1] / h
    det = ax * by - bx * ay
    # PIL wants the way back, from the canvas to the texture
    matrix = (by / det, -bx / det, (bx * origin[1] - by * origin[0]) / det,
              -ay / det, ax / det, (ay * origin[0] - ax * origin[1]) / det)
    face = texture.transform(canvas.size, Image.Transform.AFFINE, matrix, Image.Resampling.NEAREST,
                             fillcolor=(0, 0, 0, 0))
    canvas.alpha_composite(face)


def box(top, left, right, width=16, height=16, depth=16):
    """A block the way the inventory shows it."""
    size = ICON * 4
    unit = 0.625 * size / 16
    cos45, sin30, cos30 = math.sqrt(0.5), 0.5, math.sqrt(3) / 2
    across = (width * unit * cos45, -width * unit * cos45 * sin30)
    back = (depth * unit * cos45, depth * unit * cos45 * sin30)
    drop = (0, height * unit * cos30)

    total_height = height * unit * cos30 + (width + depth) * unit * cos45 * sin30
    x = (size - (width + depth) * unit * cos45) / 2
    y = (size - total_height) / 2 - across[1]
    front_left = (x, y)
    front = (x + back[0], y + back[1])

    canvas = Image.new("RGBA", (size, size))
    parallelogram(canvas, top, front_left, across, back)
    parallelogram(canvas, shade(left, 0.8), front_left, back, drop)
    parallelogram(canvas, shade(right, 0.6), front, across, drop)
    return canvas.resize((ICON, ICON), Image.Resampling.BOX)


def block_textures(namespace, name):
    textures = {}
    model = f"{namespace}:block/{name}"
    while model:
        model_namespace, path = split(model)
        data = SOURCES.json(f"assets/{model_namespace}/models/{path}.json")
        if data is None:
            break
        for key, value in data.get("textures", {}).items():
            textures.setdefault(key, value["sprite"] if isinstance(value, dict) else value)
        model = data.get("parent")
    if not textures:
        return None

    def face(*keys):
        for key in keys:
            value = textures.get(key)
            while value and value.startswith("#"):
                value = textures.get(value[1:])
            if value:
                return SOURCES.frame(value)
        raise KeyError(f"{name} has none of {keys}: {textures}")

    return face("up", "top", "end", "all"), face("north", "front", "side", "all"), face("east", "side", "all")


def model_data(namespace, name):
    """The textures and elements of a block model, including its parents'."""
    textures, elements = {}, None
    model = f"{namespace}:block/{name}"
    while model:
        model_namespace, path = split(model)
        data = SOURCES.json(f"assets/{model_namespace}/models/{path}.json")
        if data is None:
            break
        for key, value in data.get("textures", {}).items():
            textures.setdefault(key, value["sprite"] if isinstance(value, dict) else value)
        elements = elements or data.get("elements")
        model = data.get("parent")
    return textures, elements


def elements_icon(namespace, name):
    """A block made of several boxes, like an anvil, the way the inventory shows it."""
    textures, elements = model_data(namespace, name)
    size = ICON * 4
    unit = 0.625 * size / 16
    cos45, sin30, cos30 = math.sqrt(0.5), 0.5, math.sqrt(3) / 2
    # How far one pixel of the model moves on screen along x, along z and downwards
    along_x = (unit * cos45, unit * cos45 * sin30)
    along_z = (unit * cos45, -unit * cos45 * sin30)
    down = (0, unit * cos30)
    left_edge = (size - 32 * unit * cos45) / 2
    top_edge = (size - 16 * unit * cos30 - 32 * unit * cos45 * sin30) / 2 + 16 * unit * cos45 * sin30

    def point(x, y, z):
        return tuple((left_edge, top_edge)[i] + x * along_x[i] + z * along_z[i] + (16 - y) * down[i] for i in range(2))

    def edge(vector, length):
        return (vector[0] * length, vector[1] * length)

    def texture(face):
        image = SOURCES.frame(textures[face["texture"][1:]])
        u0, v0, u1, v1 = face["uv"]
        part = image.crop((min(u0, u1), min(v0, v1), max(u0, u1), max(v0, v1)))
        if u0 > u1:
            part = part.transpose(Image.Transpose.FLIP_LEFT_RIGHT)
        if v0 > v1:
            part = part.transpose(Image.Transpose.FLIP_TOP_BOTTOM)
        return part.rotate(-face.get("rotation", 0), expand=True)

    canvas = Image.new("RGBA", (size, size))
    for element in sorted(elements, key=lambda e: e["from"][1]):
        (x0, y0, z0), (x1, y1, z1) = element["from"], element["to"]
        faces = element["faces"]
        if "up" in faces:
            parallelogram(canvas, texture(faces["up"]).transpose(Image.Transpose.TRANSPOSE),
                          point(x0, y1, z0), edge(along_z, z1 - z0), edge(along_x, x1 - x0))
        parallelogram(canvas, shade(texture(faces["north"]), 0.8), point(x0, y1, z0), edge(along_x, x1 - x0), edge(down, y1 - y0))
        parallelogram(canvas, shade(texture(faces["east"]), 0.6), point(x1, y1, z0), edge(along_z, z1 - z0), edge(down, y1 - y0))
    return canvas.resize((ICON, ICON), Image.Resampling.BOX)


def cuboid_faces(texture, u, v, width, height, depth):
    """The top, front and side of an entity model cuboid."""
    return (texture.crop((u + depth, v, u + depth + width, v + depth)),
            texture.crop((u + depth, v + depth, u + depth + width, v + depth + height)),
            texture.crop((u, v + depth, u + depth, v + depth + height)))


def chest_icon(texture):
    flip = Image.Transpose.FLIP_TOP_BOTTOM
    top, lid_front, lid_side = cuboid_faces(texture, 0, 0, 14, 5, 14)
    _, base_front, base_side = cuboid_faces(texture, 0, 19, 14, 10, 14)

    def closed(lid, base):
        result = Image.new("RGBA", (14, 14))
        result.paste(lid.transpose(flip), (0, 0))
        result.paste(base.transpose(flip).crop((0, 1, 14, 10)), (0, 5))
        return result

    front = closed(lid_front, base_front)
    front.alpha_composite(texture.crop((1, 1, 3, 5)).transpose(flip), (6, 3))
    return box(top, front, closed(lid_side, base_side), 14, 14, 14)


def shulker_icon(texture):
    top, lid_front, lid_side = cuboid_faces(texture, 0, 0, 16, 12, 16)
    _, base_front, base_side = cuboid_faces(texture, 0, 28, 16, 8, 16)

    def closed(lid, base):
        result = Image.new("RGBA", (16, 16))
        result.alpha_composite(base, (0, 8))
        result.alpha_composite(lid, (0, 0))
        return result

    return box(top, closed(lid_front, base_front), closed(lid_side, base_side))


def flat(image):
    """A texture of any size, scaled by whole pixels and centred."""
    factor = ICON // max(16, *image.size)
    scaled = image.resize((image.width * factor, image.height * factor), Image.Resampling.NEAREST)
    canvas = Image.new("RGBA", (ICON, ICON))
    canvas.alpha_composite(scaled, ((ICON - scaled.width) // 2, (ICON - scaled.height) // 2))
    return canvas


def shield_front(tint=None):
    name = "obsidian_shield_base" if tint else "obsidian_shield_base_nopattern"
    front = SOURCES.texture(f"minecraft:entity/shield/{name}").crop((1, 1, 13, 23))
    if tint:
        colored = Image.new("RGBA", front.size, tint)
        front = Image.blend(front, colored, 0.45)
    canvas = Image.new("RGBA", (ICON, ICON))
    scaled = front.resize((34, 62), Image.Resampling.NEAREST)
    canvas.alpha_composite(scaled, ((ICON - scaled.width) // 2, 1))
    return canvas


def banner_icon():
    cloth = SOURCES.texture("minecraft:entity/banner/banner_base").crop((1, 1, 21, 41))
    cloth = Image.blend(cloth, Image.new("RGBA", cloth.size, (176, 46, 38, 255)), 0.8)
    canvas = Image.new("RGBA", (ICON, ICON))
    canvas.alpha_composite(cloth.resize((32, 60), Image.Resampling.NEAREST), (16, 3))
    ImageDraw.Draw(canvas).rectangle((12, 0, 51, 4), fill=(107, 84, 51, 255))
    return canvas


ICONS = {}


def icon(item):
    if item in ICONS:
        return ICONS[item]

    namespace, name = split(item)
    if item == f"{MOD}:enderite_chest":
        result = chest_icon(SOURCES.texture("minecraft:entity/chest/enderite"))
    elif item == "minecraft:chest":
        result = chest_icon(SOURCES.texture("minecraft:entity/chest/normal"))
    elif item == "minecraft:shulker_box":
        result = shulker_icon(SOURCES.texture("minecraft:entity/shulker/shulker"))
    elif name.endswith(("_anvil", "enchanting_table", "_slab")) or name == "dragon_egg":
        result = elements_icon(namespace, name)
    elif item == f"{MOD}:obsidian_shield":
        result = shield_front()
    elif item == "minecraft:red_banner":
        result = banner_icon()
    elif SOURCES.read(f"assets/{namespace}/textures/item/{name}.png"):
        result = flat(SOURCES.frame(f"{namespace}:item/{name}"))
    else:
        # A chiseled bookshelf only has a front in its inventory model
        faces = block_textures(namespace, f"{name}_inventory" if name.startswith("chiseled_") else name)
        if faces is None:
            raise FileNotFoundError(f"Don't know how to draw {item}")
        result = box(*faces)

    ICONS[item] = result
    return result


def save_icon(item, name=None):
    path = OUT / "icons" / f"{name or split(item)[1]}.png"
    path.parent.mkdir(parents=True, exist_ok=True)
    icon(item).save(path, optimize=True)


# --------------------------------------------------------------------------------------- recipe images

FONT = SOURCES.texture("minecraft:font/ascii")


def px(*values):
    return tuple(value * SCALE for value in values)


def panel(width, height):
    image = Image.new("RGBA", px(width, height), (0, 0, 0, 255))
    draw = ImageDraw.Draw(image)

    def fill(x0, y0, x1, y1, color):
        draw.rectangle((x0 * SCALE, y0 * SCALE, x1 * SCALE - 1, y1 * SCALE - 1), fill=color)

    fill(1, 1, width - 1, height - 1, (85, 85, 85))
    fill(1, 1, width - 3, height - 3, (255, 255, 255))
    fill(3, 3, width - 1, height - 1, (85, 85, 85))
    fill(3, 3, width - 3, height - 3, (198, 198, 198))
    return image


def slot(image, x, y, size=18, fill=(139, 139, 139)):
    draw = ImageDraw.Draw(image)
    for dx, dy, width, height, color in [(0, 0, size, size, (55, 55, 55)), (1, 1, size - 1, size - 1, (255, 255, 255)),
                                          (1, 1, size - 2, size - 2, fill)]:
        draw.rectangle(((x + dx) * SCALE, (y + dy) * SCALE, (x + dx + width) * SCALE - 1,
                        (y + dy + height) * SCALE - 1), fill=color)


def item(image, name, x, y):
    if name:
        image.alpha_composite(icon(name).resize(px(16, 16), Image.Resampling.BOX), px(x, y))


def number(image, count, x, y):
    """The stack size in the bottom right corner of the item at x, y."""
    text = str(count)
    left = x + 17 - 6 * len(text)
    for offset, color in [(1, (63, 63, 63, 255)), (0, (255, 255, 255, 255))]:
        for index, char in enumerate(text):
            code = ord(char)
            glyph = FONT.crop(((code % 16) * 8, (code // 16) * 8, (code % 16) * 8 + 8, (code // 16) * 8 + 8))
            mask = glyph.getchannel("A").resize(px(8, 8), Image.Resampling.NEAREST)
            image.paste(color, px(left + 6 * index + offset, y + 9 + offset), mask)


def arrow(image, x, y):
    gui = SOURCES.texture("minecraft:gui/container/crafting_table")
    part = gui.crop((90, 35, 112, 50))
    image.alpha_composite(part.resize(px(*part.size), Image.Resampling.NEAREST), px(x, y))


def result_slot(image, name, count, x, y):
    slot(image, x, y, 26)
    item(image, name, x + 5, y + 5)
    if count > 1:
        number(image, count, x + 5, y + 5)


def crafting(grid, result, count=1):
    image = panel(134, 70)
    for row in range(3):
        for column in range(3):
            x, y = 8 + column * 18, 8 + row * 18
            slot(image, x, y)
            item(image, grid.get((column, row)), x + 1, y + 1)
    arrow(image, 70, 28)
    result_slot(image, result, count, 100, 22)
    return image


def smelting(ingredient, result):
    image = panel(98, 70)
    slot(image, 8, 8)
    item(image, ingredient, 9, 9)
    flame = SOURCES.texture("minecraft:gui/sprites/container/furnace/lit_progress")
    image.alpha_composite(flame.resize(px(*flame.size), Image.Resampling.NEAREST), px(10, 28))
    slot(image, 8, 44)
    item(image, "minecraft:coal", 9, 45)
    arrow(image, 34, 28)
    result_slot(image, result, 1, 64, 22)
    return image


def smithing(template, base, addition, result):
    image = panel(134, 42)
    for index, name in enumerate([template, base, addition]):
        slot(image, 8 + index * 18, 12)
        item(image, name, 9 + index * 18, 13)
    arrow(image, 70, 14)
    result_slot(image, result, 1, 100, 8)
    return image


def lava_process():
    image = panel(166, 34)
    lava = SOURCES.frame("minecraft:block/lava_still").resize(px(16, 16), Image.Resampling.NEAREST)
    slot(image, 8, 8)
    item(image, "minecraft:netherite_ingot", 9, 9)
    arrow(image, 30, 10)
    for index, name in enumerate(["heating_ingot_1", "heating_ingot_2", "heating_ingot_3"]):
        x = 56 + index * 18
        slot(image, x, 8)
        image.alpha_composite(lava, px(x + 1, 9))
        item(image, f"{MOD}:{name}", x + 1, 9)
    arrow(image, 114, 10)
    slot(image, 140, 8)
    item(image, f"{MOD}:molten_ingot", 141, 9)
    return image


def save_recipe(name, frames):
    """One image, or an animation which shows one recipe after the other."""
    directory = OUT / "recipes"
    directory.mkdir(parents=True, exist_ok=True)
    if len(frames) == 1:
        frames[0].save(directory / f"{name}.png", optimize=True)
    else:
        first, *rest = [frame.convert("RGB") for frame in frames]
        first.save(directory / f"{name}.gif", save_all=True, append_images=rest, duration=1200, loop=0)


# -------------------------------------------------------------------------------------------- recipes

def recipe(name, namespace=MOD):
    data = SOURCES.json(f"data/{namespace}/recipe/{name}.json")
    if data is None:
        sys.exit(f"No recipe {namespace}:{name}")
    return data


def alternatives(ingredient):
    """The items which can be shown for an ingredient."""
    if isinstance(ingredient, dict):
        # The mod's own ingredient which only takes a tome without experience
        if ingredient.get("neoforge:ingredient_type") != f"{MOD}:empty_tome":
            sys.exit(f"Unknown ingredient {ingredient}")
        return [f"{MOD}:tome"]
    if isinstance(ingredient, list):
        return [name for entry in ingredient for name in alternatives(entry)]
    if not ingredient.startswith("#"):
        return [ingredient]

    tag = ingredient[1:]
    if tag in VANILLA_TAGS:
        return VANILLA_TAGS[tag]
    namespace, path = split(tag)
    data = SOURCES.json(f"data/{namespace}/tags/item/{path}.json")
    if data is None:
        sys.exit(f"Add the tag {tag} to VANILLA_TAGS")
    return [name for entry in data["values"] for name in alternatives(entry)]


def layout(data):
    """The ingredients of a crafting recipe as {(column, row): ingredient}."""
    if data["type"] == "minecraft:crafting_shapeless":
        return {(index % 3, index // 3): entry for index, entry in enumerate(data["ingredients"])}

    offset = 1 if max(map(len, data["pattern"])) == 1 else 0
    return {(column + offset, row): data["key"][char]
            for row, line in enumerate(data["pattern"])
            for column, char in enumerate(line) if char != " "}


def crafting_frames(data):
    grid = {position: alternatives(entry) for position, entry in layout(data).items()}
    result = data["result"]
    length = max(len(options) for options in grid.values())
    return [crafting({position: options[index % len(options)] for position, options in grid.items()},
                     result["id"], result.get("count", 1))
            for index in range(length)]


def draw_recipes():
    def single(image_name, *recipes):
        save_recipe(image_name, [frame for name in recipes for frame in crafting_frames(recipe(name))])

    single("steel_chunk_from_raw_iron", "steel_chunk")
    single("steel_chunk_from_nuggets", "steel_chunk_2")
    single("hardened_diamond", "hardened_diamond_shaped")
    single("enderite_ingot", "enderite_ingot_2")
    single("enderite_leather", "enderite_leather")
    single("dragon_wings", "dragon_wings")
    single("steel_anvil", "steel_anvil")
    single("enderite_anvil", "enderite_anvil")
    single("obsidian_shards", "obsidian_shard")
    single("template_copy", "enderite_upgrade_smithing_template")
    single("compact", "steel_block", "hardened_diamond_block", "enderite_block", "molten_block", "uranium_ingot_from_nuggets",
           "uranium_block", "raw_uranium_block",
           "diamond_from_shards", "emerald_from_shards", "obsidian")
    single("split", "steel_ingot", "hardened_diamond", "enderite_ingot", "molten_ingot", "uranium_nugget", "uranium_ingot", "raw_uranium", "diamond_shard",
           "emerald_shard", "obsidian_shard")
    save_recipe("crying_obsidian", crafting_frames(recipe("crying_obsidian", "minecraft")))

    for name in ["shulker_backpack", "enderite_chest", "enderite_chest_upgrade", "enderite_bow", "obsidian_shield",
                 "dragons_apple", "improvised_reactor", "magnet"]:
        single(name, name)
    single("tome", "tome")
    single("ender_bucket", "ender_bucket")
    for name in ["advanced_enchanting_table", "ender_bookshelf", "chiseled_ender_bookshelf", "nuke"]:
        single(name, name)
    single("dragon_egg_back", "dragon_egg_from_advanced_enchanting_table")
    single("ender_tome", "ender_tome")
    single("arrows", "obsidian_arrow", "diamond_arrow", "emerald_arrow")

    for shape in ["shovel", "pickaxe", "axe", "hoe", "sword", "spear", *ARMOR, *ANIMAL_ARMOR]:
        # Dragon armor is also crafted from diamonds
        materials = [*CRAFTED_SETS, "diamond"] if shape == "dragon_armor" else CRAFTED_SETS
        single(f"shape_{shape}", *[f"{material}_{shape}" for material in materials])
    single("hammer", *[f"{material}_hammer" for material in [*HAMMERS, *CRAFTED_SETS]])

    save_recipe("steel_ingot", [smelting(f"{MOD}:steel_chunk", f"{MOD}:steel_ingot")])
    save_recipe("uranium_ingot", [smelting(f"{MOD}:raw_uranium", f"{MOD}:uranium_ingot")])

    save_recipe("decorated_shield", [decorated_shield()])
    save_recipe("lava_process", [lava_process()])

    def smithing_frames(names, namespace="minecraft"):
        frames = []
        for name in names:
            data = recipe(name, namespace)
            # Upgrading with uranium needs no template, its slot stays empty
            frames.append(smithing(*(alternatives(data[key])[0] if key in data else None
                                     for key in ["template", "base", "addition"]), data["result"]["id"]))
        return frames

    for material in ["molten", "enderite"]:
        save_recipe(f"smithing_{material}", smithing_frames(f"{material}_{piece}_smithing"
                                                            for piece in [*TOOLS, *ARMOR, *ANIMAL_ARMOR]))
    save_recipe("smithing_uranium", smithing_frames((f"uranium_{piece}_smithing" for piece in [*TOOLS, *ARMOR, *ANIMAL_ARMOR]), MOD))
    save_recipe("smithing_steel_wolf_armor", smithing_frames(["steel_wolf_armor_smithing"], MOD))
    save_recipe("smithing_enderite_elytra", smithing_frames(["enderite_elytra_smithing"], MOD))
    save_recipe("smithing_netherite", smithing_frames(["netherite_hammer_smithing", "netherite_dragon_armor_smithing"]))


def decorated_shield():
    ICONS["decorated_shield"] = shield_front((176, 46, 38, 255))
    return crafting({(0, 0): f"{MOD}:obsidian_shield", (1, 0): "minecraft:red_banner"}, "decorated_shield")


def draw_icons():
    lang = SOURCES.json(f"assets/{MOD}/lang/en_us.json")
    for key in lang:
        kind, _, rest = key.partition(f".{MOD}.")
        # The hatching egg is no item, nothing shows it
        if kind == "block" and "." not in rest and rest != "hatching_dragon_egg":
            save_icon(f"{MOD}:{rest}")
    for name in ["steel_chunk", "steel_ingot", "hardened_diamond", "molten_ingot", "obsidian_shard", "raw_uranium",
                 "uranium_nugget", "uranium_ingot", "enderite_dust", "enderite_ingot", "enderite_leather",
                 "enderite_upgrade_smithing_template", "diamond_shard", "emerald_shard", "shulker_backpack",
                 "enderite_chest_upgrade", "enderite_bow", "dragon_wings", "enderite_elytra", "obsidian_shield", "dragons_apple", "improvised_reactor",
                 "steel_wolf_armor", "magnet", "tome", "ender_tome",
                 "ender_bucket", "ender_water_bucket", "ender_lava_bucket",
                 "obsidian_arrow", "diamond_arrow", "emerald_arrow",
                 *[f"{material}_{piece}" for material in SETS for piece in [*TOOLS, *ARMOR, *ANIMAL_ARMOR]],
                 *[f"{material}_hammer" for material in [*HAMMERS, "netherite"]]]:
        save_icon(f"{MOD}:{name}")
    for material in ["diamond", "netherite"]:
        save_icon(f"{MOD}:{material}_dragon_armor")
    for name in [*HOSTS, *MINERAL_ICONS]:
        save_icon(f"minecraft:{name}")


def draw_radiation():
    """The radiation effect's icon, a heart of an irradiated player and the potion."""
    flat(SOURCES.texture(f"{MOD}:mob_effect/radiation")).save(OUT / "icons/radiation.png", optimize=True)
    heart = SOURCES.texture("minecraft:gui/sprites/hud/heart/container")
    heart.alpha_composite(SOURCES.texture(f"{MOD}:gui/sprites/hud/heart/radiation_full"))
    flat(heart).save(OUT / "icons/radiation_heart.png", optimize=True)
    # The liquid of the potion, in the colour of the effect, with the bottle over it
    liquid = SOURCES.texture("minecraft:item/potion_overlay").convert("RGBA")
    potion = ImageChops.multiply(liquid, Image.new("RGBA", liquid.size, (0x78, 0xFF, 0x00, 255)))
    potion.alpha_composite(SOURCES.texture("minecraft:item/potion").convert("RGBA"))
    flat(potion).save(OUT / "icons/radiation_potion.png", optimize=True)


def main():
    shutil.rmtree(OUT, ignore_errors=True)
    draw_icons()
    draw_radiation()
    draw_recipes()
    print(f"{len(list(OUT.rglob('*.*')))} images in {OUT.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
