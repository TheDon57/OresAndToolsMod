#!/usr/bin/env python3
"""Lets the icons of vanilla armor show the trims of the mod's materials.

Vanilla's item definitions only list vanilla's trim materials and show no trim for any other one. They are
copied unchanged, except that this fallback now draws the trim of whatever material the armor has.

Run from anywhere after Gradle has downloaded Minecraft:  python3 tools/generate_trim_item_models.py
The generated files are committed, so this is only needed after updating Minecraft.
"""
import json

from generate_textures import ROOT, Jar

ITEMS = ROOT / "src/main/resources/assets/minecraft/items"


def main():
    jar = Jar()

    def read(path):
        return json.loads(jar.zip.read(f"{path}.json"))

    def tagged(name):
        for entry in read(f"data/minecraft/tags/item/{name}")["values"]:
            if entry.startswith("#"):
                yield from tagged(entry.removeprefix("#minecraft:"))
            else:
                yield entry.removeprefix("minecraft:")

    ITEMS.mkdir(parents=True, exist_ok=True)
    count = 0
    for item in tagged("trimmable_armor"):
        definition = read(f"assets/minecraft/items/{item}")
        slot = item.rsplit("_", 1)[1]
        definition["model"]["fallback"] = {
            "type": "neoforge:trimmed_armor",
            "base_model": definition["model"]["fallback"],
            "base_trim_texture": f"minecraft:trims/items/{slot}_trim",
        }
        (ITEMS / f"{item}.json").write_text(json.dumps(definition, indent=2) + "\n")
        count += 1

    print(f"Wrote {count} item definitions")


if __name__ == "__main__":
    main()
