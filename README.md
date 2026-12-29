<p align="center">
  <img src="src/main/resources/oresandtools.png" alt="Ores And Tools" width="700">
</p>

**Ores And Tools** is a NeoForge mod that gives you a lot more to mine and more to make out of it: over 130 new ores across the Overworld, the Nether and the End, six new tool sets and armor sets, hammers that mine 3×3, and a few special items such as a backpack and a bigger chest.

| | |
|---|---|
| Minecraft | 26.3 |
| Mod loader | NeoForge (developed against 26.3.0.119) |
| Java | 25 |
| Mod version | 2.4.0-26.3 |
| Mod id | `oresandtools` |

## Contents

- [Installation](#installation)
- [New materials](#new-materials)
- [Ores](#ores)
- [Tools](#tools)
- [Armor](#armor)
- [Special gear](#special-gear)
- [Blocks](#blocks)
- [Recipes](#recipes)
- [Configuration](#configuration)
- [Building from source](#building-from-source)

## Installation

1. Install [NeoForge](https://neoforged.net/) for Minecraft 26.3.
2. Put the mod's `.jar` file into your `mods` folder.

New ores only generate in newly generated chunks.

The mod has four creative tabs: **OAT Mod**, **OAT Tools**, **OAT Combat** and **OAT Ores**.

## New materials

| Material | How you get it | Used for |
|---|---|---|
| Steel Chunk / Steel Ingot | Craft chunks from iron and coal, then smelt them in a **blast furnace** | Steel gear, Enderite Ingots, Enderite Chest |
| Hardened Diamond | Craft from diamonds and obsidian | Hardened Diamond gear |
| Molten Ingot | [Heat a Netherite Ingot in lava](#molten-ingot) | Upgrading diamond gear to Molten |
| Obsidian Shard | Obsidian ore, or break obsidian down in the crafting grid | Obsidian, Crying Obsidian, Dragon's Apple |
| Raw Uranium / Uranium Nugget / Uranium Ingot | Uranium ore | Improvised Reactor |
| Enderite Dust / Enderite Ingot | Enderite ore; craft dust with a Steel Ingot | Enderite gear, chest, leather, bow |
| Enderite Leather | Enderite Dust and leather | Shulker Backpack |
| Enderite Upgrade Smithing Template | 50 % chance in End City chests | Upgrading netherite gear to Enderite |
| Diamond Shard / Emerald Shard | Nether diamond and emerald ores | 9 shards = 1 gem |

> **Careful with uranium:** holding a **Uranium Ingot** in your main hand damages you (1½ hearts about every 5 seconds by default).

## Ores

The mod adds ores for **new minerals** and puts **existing minerals into more kinds of stone**. Together with the vanilla ores there are 153 ores in the OAT Ores tab.

### New minerals

| Ore | Drops |
|---|---|
| Obsidian Ore | 1–5 Obsidian Shards (Fortune applies) |
| Uranium Ore | Raw Uranium |
| Enderite Ore | Enderite Dust |
| Experience Ore | 12–20 experience and the block it sits in (cobblestone for stone, and so on). It glows when you touch it. |

### Where they generate

✔ = added by this mod, V = vanilla ore

| Block | Coal, Iron, Copper, Redstone, Lapis, Diamond, Emerald | Gold | Quartz | Obsidian | Uranium | Experience | Enderite |
|---|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| **Overworld** | | | | | | | |
| Stone, Deepslate | V | V | | ✔ | ✔ | ✔ | ✔ |
| Granite, Diorite, Andesite, Tuff | ✔ | ✔ | | ✔ | ✔ | ✔ | ✔ |
| Dripstone | ✔ | ✔ | | ✔ | ✔ | ✔ | ✔ |
| Sulfur, Cinnabar | ✔ | ✔ | | ✔ | ✔ | ✔ | ✔ |
| **Nether** | | | | | | | |
| Netherrack | ✔ | V | V | ✔ | ✔ | ✔ | ✔ |
| Basalt, Blackstone | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ |
| **End** | | | | | | | |
| End Stone | Diamond, Emerald only | ✔ | | ✔ | | | ✔ |

Ancient Debris also generates in the End.

### Good to know

- **Overworld:** the ores in other kinds of stone generate like their stone counterparts. Sulfur and cinnabar get them at 75 % of the stone rate. Stone and deepslate ores no longer replace other blocks. Large iron veins use Tuff Iron Ore, large copper veins use Granite Copper Ore.
- **Obsidian, uranium and enderite** are found deep down, below Y 16, and become more common towards the bottom of the world.
- **Nether:** most of the added ores are hidden in the rock, so you will rarely see them from the open.
- **End:** Enderite is the most common ore.

### Nether drops

Like vanilla Nether Gold Ore, metals and gems drop only small pieces in the Nether (Fortune applies):

| Nether ore | Drops |
|---|---|
| Iron, Gold, Uranium | 2–6 nuggets |
| Copper | 4–8 nuggets |
| Diamond, Emerald | 2–6 shards |

Mine them with Silk Touch and smelt the block to get a whole ingot or gem. Every ore block can be smelted and blasted.

### Required pickaxe

The new ore variants need the same tool as their stone counterparts. **Obsidian and Enderite ore need diamond level or better**, Uranium ore needs iron level.

## Tools

Every set has a **shovel, pickaxe, axe, hoe, hammer and sword**.

| Set | Durability | Mining speed | Attack bonus | Enchantability | Mining level | Made from |
|---|--:|--:|--:|--:|---|---|
| Steel | 500 | 6.5 | 2.5 | 12 | Iron | Steel Ingot |
| Emerald | 991 | 9 | 3 | 12 | Diamond | Emerald |
| Molten | 1851 | 10 | 5 | 15 | Diamond | Diamond tool + Molten Ingot |
| Hardened Diamond | 2241 | 8 | 3 | 10 | Diamond | Hardened Diamond |
| Obsidian | 3121 | 6 | 2 | 8 | Iron | Obsidian |
| Enderite | 4081 | 11 | 5 | 20 | Diamond | Netherite tool + Enderite Ingot |

### Hammers

Hammers mine a **3×3 area** and can be enchanted like other tools. Besides the six sets above there are **Wooden, Stone, Copper, Iron, Golden, Diamond and Netherite** hammers.

### Molten tools

- **Auto-smelt:** mined blocks drop their furnace result, with a puff of flames. Sneak or use Silk Touch to turn it off.
- Hitting zombies and skeletons sets them on fire.
- They don't burn in lava.

## Armor

| Set | Armor points (helmet / chest / legs / boots) | Total | Toughness per piece | Knockback resistance per piece | Chestplate durability | Enchantability |
|---|:-:|--:|--:|--:|--:|--:|
| Steel | 3 / 7 / 5 / 2 | 17 | 0 | – | 320 | 9 |
| Emerald | 3 / 8 / 6 / 3 | 20 | 2 | – | 448 | 12 |
| Molten | 3 / 8 / 6 / 3 | 20 | 3 | – | 560 | 15 |
| Hardened Diamond | 3 / 8 / 6 / 3 | 20 | 2 | 10 % | 624 | 10 |
| Obsidian | 3 / 7 / 6 / 3 | 19 | 3 | 50 % | 688 | 9 |
| Enderite | 4 / 10 / 7 / 4 | 25 | 3 | 20 % | 800 | 20 |

Molten and Enderite armor don't burn in lava.

### Set bonuses

Wear all four pieces to get the bonus. Both can be turned off in the config.

| Set | Bonus |
|---|---|
| Molten | Mobs which hit you take 25 % of the damage themselves and are set on fire |
| Enderite | You take no damage from fire or from burning (lava still hurts) |

## Special gear

| Item | What it does |
|---|---|
| **Shulker Backpack** | A portable inventory with 54 slots, opened by using the item. It can't be put into shulker boxes and doesn't burn. |
| **Enderite Chest** | A chest with 54 slots; two side by side form a Large Enderite Chest with 108 slots. |
| **Enderite Chest Upgrade** | Use it on a wooden or copper chest to turn it into an Enderite Chest, keeping its contents and name. A double chest needs two upgrades. |
| **Enderite Bow** | Durability 3225, arrows fly 10 % faster and hit a bit harder than from a normal bow. |
| **Obsidian Shield** | Durability 1250. Also blocks magic damage from the front, isn't worn down by blocking explosions and recovers a bit faster after being disabled, but takes longer to raise. Can be decorated with banners. |
| **Dragon's Apple** | Always edible. Gives Fire Resistance II for 90 seconds. |
| **Improvised Reactor** | A furnace fuel which lasts for 1024 items. |

## Blocks

Besides the ores:

| Block | Notes |
|---|---|
| Block of Steel | Storage block, can be used for beacons |
| Block of Hardened Diamond | Storage block, can be used for beacons |
| Block of Enderite | Storage block, can be used for beacons |
| Enderite Chest | See [Special gear](#special-gear) |

## Recipes

Tools and armor use the vanilla shapes with the material of their set. In the patterns below, each group of letters is one row of the crafting grid and `_` is an empty slot.

### Materials

| Result | Pattern | Ingredients |
|---|---|---|
| 2 Steel Chunks | `CI` `IC` | C = coal or charcoal, I = raw iron |
| 1 Steel Chunk | `III` `ICI` `III` | I = iron nugget, C = coal or charcoal |
| Steel Ingot | blast furnace | Steel Chunk |
| Hardened Diamond | `ODO` `DOD` `ODO` | O = obsidian, D = diamond |
| Enderite Ingot | `DDD` `DSD` `DDD` | D = Enderite Dust, S = Steel Ingot |
| Enderite Leather | `DDD` `DLD` `DDD` | D = Enderite Dust, L = leather |
| Uranium Ingot | furnace or blast furnace | Raw Uranium |
| 9 Obsidian Shards | shapeless | Obsidian |
| Obsidian | `SSS` `SSS` `SSS` | S = Obsidian Shard |
| Crying Obsidian | `SSS` `SOS` `SSS` | S = Obsidian Shard, O = obsidian |
| 2 Enderite Upgrade Templates | `T` `E` `N` | T = Enderite Upgrade Template, E = end stone, N = netherite ingot |

Uranium nuggets and ingots, diamond shards and diamonds, emerald shards and emeralds, and the storage blocks convert 9 : 1 in both directions.

### Molten Ingot

The Molten Ingot isn't crafted:

1. **Throw** a Netherite Ingot into lava (drop it, don't place it in a furnace).
2. Leave it there while it heats up. This takes 15 seconds, and it can't be picked up in the meantime.
3. Once it is molten, pick it up.

If it leaves the lava before it is done, it cools down to a Netherite Ingot again.

### Smithing table

| Result | Template | Base | Addition |
|---|---|---|---|
| Molten tool or armor | Netherite Upgrade | Diamond tool or armor, including the Diamond Hammer | Molten Ingot |
| Netherite Hammer | Netherite Upgrade | Diamond Hammer | Netherite Ingot |
| Enderite tool or armor | Enderite Upgrade | Netherite tool or armor, including the Netherite Hammer | Enderite Ingot |

### Hammers

`MMM` `MMM` `_S_` with M = material and S = stick.

### Special gear

| Result | Pattern | Ingredients |
|---|---|---|
| Shulker Backpack | `LSL` `IEI` `LSL` | L = Enderite Leather, S = shulker box, I = Enderite Ingot, E = eye of ender |
| Enderite Chest | `SVS` `SCS` `SSS` | S = Steel Ingot, V = Enderite Ingot, C = chest |
| Enderite Chest Upgrade | `SVS` `S_S` `SSS` | S = Steel Ingot, V = Enderite Ingot |
| Enderite Bow | `_VS` `V_S` `_VS` | V = Enderite Ingot, S = string |
| Obsidian Shield | `ONO` `OOO` `_O_` | O = obsidian, N = netherite ingot |
| Decorated Obsidian Shield | shapeless | Obsidian Shield + banner |
| Dragon's Apple | `DSD` `SAS` `DSD` | D = Enderite Dust, S = Obsidian Shard, A = apple |
| Improvised Reactor | `C` `U` `W` | C = coal or charcoal, U = Uranium Ingot, W = water bucket |

## Configuration

The settings are in `config/oresandtools-common.toml`.

| Setting | Default | Description |
|---|--:|---|
| `impro_reactor_burn_time` | 204800 | Burn time of the Improvised Reactor in ticks |
| `uranium_damage_tickrate` | 100 | Ticks between damage from holding a Uranium Ingot |
| `uranium_damage_amount` | 3 | Damage each time (2 = one heart) |
| `disable_set_bonuses` | false | Turns off the armor set bonuses |
| `hot_dia_damage_reflect_percentage` | 0.25 | Share of damage the Molten set reflects |
| `hot_dia_fire_reflect_duration` | 50 | How long attackers burn, in ticks (Molten set) |
| `disable_hot_dia_fire_aspect` | false | Molten tools no longer set undead on fire |
| `hot_dia_fire_aspect_duration` | 50 | How long undead burn after a hit, in ticks |

## Compatibility

To place the new ores, the mod **overrides vanilla ore generation files** (18 ore features and the large iron and copper vein rules). Other mods or datapacks which change the same files may conflict with it.

## Building from source

You need a Java 25 JDK.

```bash
git clone https://github.com/TheDon57/OresAndToolsMod.git
cd OresAndToolsMod
git checkout neoforge-26.3
./gradlew build      # the jar ends up in build/libs/
./gradlew runClient  # start a test client
./gradlew runData    # regenerate recipes, loot tables, models, tags, ...
```

The ore textures are generated from existing textures with `python3 tools/generate_textures.py` (needs [Pillow](https://pypi.org/project/pillow/), and a Gradle build beforehand so the Minecraft files are downloaded).

## Credits

Made by **The Don**. License: MIT.
