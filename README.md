<p align="center">
  <img src="src/main/resources/oresandtools.png" alt="Ores And Tools" width="700">
</p>

**Ores And Tools** is a NeoForge mod that gives you a lot more to mine and more to make out of it: over 140 new ores across the Overworld, the Nether and the End, six new tool sets and armor sets, hammers that mine 3×3, and a few special items such as a backpack and a bigger chest.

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
- [Radiation](#radiation)
- [Ores](#ores)
- [Tools](#tools)
- [Armor](#armor)
- [Special gear](#special-gear)
- [Dragon Pet](#dragon-pet)
- [Blocks](#blocks)
- [Advancements](#advancements)
- [Recipes](#recipes)
- [Configuration](#configuration)
- [Building from source](#building-from-source)

## Installation

1. Install [NeoForge](https://neoforged.net/) for Minecraft 26.3.
2. Put the mod's `.jar` file into your `mods` folder.

New ores only generate in newly generated chunks.

The mod has four creative tabs: **OAT Mod**, **OAT Tools**, **OAT Combat** and **OAT Ores**.

## New materials

| &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | Material | How you get it | Used for |
|:-:|---|---|---|
| <img src="docs/images/icons/steel_chunk.png" width="32" alt="Steel Chunk" title="Steel Chunk"> <img src="docs/images/icons/steel_ingot.png" width="32" alt="Steel Ingot" title="Steel Ingot"> | Steel Chunk / Steel Ingot | Craft chunks from iron and coal, then smelt them in a **blast furnace** | Steel gear and anvil, Enderite Ingots, Enderite Chest |
| <img src="docs/images/icons/hardened_diamond.png" width="32" alt="Hardened Diamond" title="Hardened Diamond"> | Hardened Diamond | Craft from diamonds and obsidian | Hardened Diamond gear |
| <img src="docs/images/icons/molten_ingot.png" width="32" alt="Molten Ingot" title="Molten Ingot"> | Molten Ingot | [Heat a Netherite Ingot in lava](#molten-ingot) | Upgrading diamond gear to Molten |
| <img src="docs/images/icons/obsidian_shard.png" width="32" alt="Obsidian Shard" title="Obsidian Shard"> | Obsidian Shard | Obsidian ore, or break obsidian down in the crafting grid | Obsidian, Crying Obsidian, Dragon's Apple |
| <img src="docs/images/icons/raw_uranium.png" width="32" alt="Raw Uranium" title="Raw Uranium"> <img src="docs/images/icons/uranium_nugget.png" width="32" alt="Uranium Nugget" title="Uranium Nugget"> <img src="docs/images/icons/uranium_ingot.png" width="32" alt="Uranium Ingot" title="Uranium Ingot"> | Raw Uranium / Uranium Nugget / Uranium Ingot | Uranium ore | Uranium gear, Improvised Reactor |
| <img src="docs/images/icons/enderite_dust.png" width="32" alt="Enderite Dust" title="Enderite Dust"> <img src="docs/images/icons/enderite_ingot.png" width="32" alt="Enderite Ingot" title="Enderite Ingot"> | Enderite Dust / Enderite Ingot | Enderite ore; craft dust with a Steel Ingot | Enderite gear, anvil, chest, leather, bow, Ender Bucket |
| <img src="docs/images/icons/enderite_leather.png" width="32" alt="Enderite Leather" title="Enderite Leather"> | Enderite Leather | Enderite Dust and leather | Shulker Backpack |
| <img src="docs/images/icons/enderite_upgrade_smithing_template.png" width="32" alt="Enderite Upgrade" title="Enderite Upgrade"> | Enderite Upgrade Smithing Template | 50 % chance in End City chests | Upgrading netherite gear to Enderite |
| <img src="docs/images/icons/diamond_shard.png" width="32" alt="Diamond Shard" title="Diamond Shard"> <img src="docs/images/icons/emerald_shard.png" width="32" alt="Emerald Shard" title="Emerald Shard"> | Diamond Shard / Emerald Shard | Nether diamond and emerald ores | 9 shards = 1 gem |

> **Careful with uranium:** refined uranium gives you [Radiation](#radiation).

## Radiation

<img src="docs/images/icons/radiation.png" width="48" alt="Radiation effect icon" align="left">

**Radiation** is a status effect which works like Poison, but hits harder and less often, and it **can kill**. Your hearts turn neon green <img src="docs/images/icons/radiation_heart.png" width="24" alt="Irradiated heart"> while you have it.

| | |
|---|---|
| You get it from | Holding a **Uranium Ingot** in your main hand, standing on a **Block of Uranium** (sneaking protects), being hit with [uranium tools](#uranium-tools), [potions](#potions-of-radiation), and as a monster from being near [uranium armor](#set-bonuses) |
| Damage | Every 5 seconds, armor doesn't reduce it |
| Strength | Grows with the contact time, see below. Uranium tools and armor only ever give Radiation I, potions have their own level |
| Cure | Milk |
| Affects | All creatures, the undead included |

| Level | Contact with uranium | Damage every 5 seconds | Lasts after the last contact |
|---|---|--:|--:|
| Radiation I | up to 5 seconds | 1½ hearts | 1 minute |
| Radiation II | more than 5 seconds | 3 hearts | 2 minutes |
| Radiation III | more than 20 seconds | 6 hearts | 4 minutes |

The contact time **adds up** while you are irradiated, so several short touches count together. It starts over once the effect has worn off or you drink milk.

Raw Uranium, Uranium Nuggets and the Block of Raw Uranium are harmless. All these numbers can be changed in the [config](#configuration).

### Potions of Radiation

<img src="docs/images/icons/radiation_potion.png" width="48" alt="Potion of Radiation" align="left">

An **Awkward Potion** and a **Uranium Ingot** brew a Potion of Radiation. As with any potion, Gunpowder turns it into a splash potion, Dragon's Breath then into a lingering one, and a lingering one makes tipped **Arrows of Radiation**. The full uranium set keeps potions off, too.

| Potion | Brewed from | Lasts | Damage in total |
|---|---|--:|--:|
| Radiation | Awkward Potion + Uranium Ingot | 30 seconds | 9 hearts |
| Radiation, long | Potion of Radiation + Redstone Dust | 1 minute | 18 hearts |
| Radiation II | Potion of Radiation + Glowstone Dust | 15 seconds | 9 hearts |

## Ores

The mod adds ores for **new minerals** and puts **existing minerals into more kinds of stone**. Together with the vanilla ores there are 162 ores in the OAT Ores tab.

### New minerals

| &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | Ore | Drops |
|:-:|---|---|
| <img src="docs/images/icons/obsidian_ore.png" width="32" alt="Obsidian Ore" title="Obsidian Ore"> <img src="docs/images/icons/deepslate_obsidian_ore.png" width="32" alt="Deepslate Obsidian Ore" title="Deepslate Obsidian Ore"> | Obsidian Ore | 1–5 Obsidian Shards (Fortune applies) |
| <img src="docs/images/icons/uranium_ore.png" width="32" alt="Uranium Ore" title="Uranium Ore"> <img src="docs/images/icons/deepslate_uranium_ore.png" width="32" alt="Deepslate Uranium Ore" title="Deepslate Uranium Ore"> | Uranium Ore | Raw Uranium |
| <img src="docs/images/icons/enderite_ore.png" width="32" alt="Enderite Ore" title="Enderite Ore"> <img src="docs/images/icons/deepslate_enderite_ore.png" width="32" alt="Deepslate Enderite Ore" title="Deepslate Enderite Ore"> | Enderite Ore | Enderite Dust |
| <img src="docs/images/icons/xp_ore.png" width="32" alt="Experience Ore" title="Experience Ore"> <img src="docs/images/icons/deepslate_xp_ore.png" width="32" alt="Deepslate Experience Ore" title="Deepslate Experience Ore"> | Experience Ore | 12–20 experience and the block it sits in (cobblestone for stone, and so on). It glows when you touch it. |

### Where they generate

Each picture is an ore added by this mod, **V** marks a vanilla ore. Hover over a picture to see its name.

| Block | <img src="docs/images/icons/coal.png" width="24" alt="Coal" title="Coal"><br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | <img src="docs/images/icons/iron_ingot.png" width="24" alt="Iron" title="Iron"><br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | <img src="docs/images/icons/copper_ingot.png" width="24" alt="Copper" title="Copper"><br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | <img src="docs/images/icons/gold_ingot.png" width="24" alt="Gold" title="Gold"><br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | <img src="docs/images/icons/redstone.png" width="24" alt="Redstone" title="Redstone"><br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | <img src="docs/images/icons/lapis_lazuli.png" width="24" alt="Lapis" title="Lapis"><br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | <img src="docs/images/icons/diamond.png" width="24" alt="Diamond" title="Diamond"><br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | <img src="docs/images/icons/emerald.png" width="24" alt="Emerald" title="Emerald"><br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | <img src="docs/images/icons/quartz.png" width="24" alt="Quartz" title="Quartz"><br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | <img src="docs/images/icons/obsidian_shard.png" width="24" alt="Obsidian" title="Obsidian"><br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | <img src="docs/images/icons/uranium_ingot.png" width="24" alt="Uranium" title="Uranium"><br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | <img src="docs/images/icons/experience_bottle.png" width="24" alt="Experience" title="Experience"><br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | <img src="docs/images/icons/enderite_dust.png" width="24" alt="Enderite" title="Enderite"><br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; |
|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| **Overworld** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| <img src="docs/images/icons/stone.png" width="20" alt="Stone" title="Stone"><br>Stone | V | V | V | V | V | V | V | V | <img src="docs/images/icons/quartz_ore.png" width="24" alt="Quartz Ore" title="Quartz Ore"> | <img src="docs/images/icons/obsidian_ore.png" width="24" alt="Obsidian Ore" title="Obsidian Ore"> | <img src="docs/images/icons/uranium_ore.png" width="24" alt="Uranium Ore" title="Uranium Ore"> | <img src="docs/images/icons/xp_ore.png" width="24" alt="Experience Ore" title="Experience Ore"> | <img src="docs/images/icons/enderite_ore.png" width="24" alt="Enderite Ore" title="Enderite Ore"> |
| <img src="docs/images/icons/deepslate.png" width="20" alt="Deepslate" title="Deepslate"><br>Deepslate | V | V | V | V | V | V | V | V | <img src="docs/images/icons/deepslate_quartz_ore.png" width="24" alt="Deepslate Quartz Ore" title="Deepslate Quartz Ore"> | <img src="docs/images/icons/deepslate_obsidian_ore.png" width="24" alt="Deepslate Obsidian Ore" title="Deepslate Obsidian Ore"> | <img src="docs/images/icons/deepslate_uranium_ore.png" width="24" alt="Deepslate Uranium Ore" title="Deepslate Uranium Ore"> | <img src="docs/images/icons/deepslate_xp_ore.png" width="24" alt="Deepslate Experience Ore" title="Deepslate Experience Ore"> | <img src="docs/images/icons/deepslate_enderite_ore.png" width="24" alt="Deepslate Enderite Ore" title="Deepslate Enderite Ore"> |
| <img src="docs/images/icons/granite.png" width="20" alt="Granite" title="Granite"><br>Granite | <img src="docs/images/icons/granite_coal_ore.png" width="24" alt="Granite Coal Ore" title="Granite Coal Ore"> | <img src="docs/images/icons/granite_iron_ore.png" width="24" alt="Granite Iron Ore" title="Granite Iron Ore"> | <img src="docs/images/icons/granite_copper_ore.png" width="24" alt="Granite Copper Ore" title="Granite Copper Ore"> | <img src="docs/images/icons/granite_gold_ore.png" width="24" alt="Granite Gold Ore" title="Granite Gold Ore"> | <img src="docs/images/icons/granite_redstone_ore.png" width="24" alt="Granite Redstone Ore" title="Granite Redstone Ore"> | <img src="docs/images/icons/granite_lapis_ore.png" width="24" alt="Granite Lapis Ore" title="Granite Lapis Ore"> | <img src="docs/images/icons/granite_diamond_ore.png" width="24" alt="Granite Diamond Ore" title="Granite Diamond Ore"> | <img src="docs/images/icons/granite_emerald_ore.png" width="24" alt="Granite Emerald Ore" title="Granite Emerald Ore"> | <img src="docs/images/icons/granite_quartz_ore.png" width="24" alt="Granite Quartz Ore" title="Granite Quartz Ore"> | <img src="docs/images/icons/granite_obsidian_ore.png" width="24" alt="Granite Obsidian Ore" title="Granite Obsidian Ore"> | <img src="docs/images/icons/granite_uranium_ore.png" width="24" alt="Granite Uranium Ore" title="Granite Uranium Ore"> | <img src="docs/images/icons/granite_xp_ore.png" width="24" alt="Granite Experience Ore" title="Granite Experience Ore"> | <img src="docs/images/icons/granite_enderite_ore.png" width="24" alt="Granite Enderite Ore" title="Granite Enderite Ore"> |
| <img src="docs/images/icons/diorite.png" width="20" alt="Diorite" title="Diorite"><br>Diorite | <img src="docs/images/icons/diorite_coal_ore.png" width="24" alt="Diorite Coal Ore" title="Diorite Coal Ore"> | <img src="docs/images/icons/diorite_iron_ore.png" width="24" alt="Diorite Iron Ore" title="Diorite Iron Ore"> | <img src="docs/images/icons/diorite_copper_ore.png" width="24" alt="Diorite Copper Ore" title="Diorite Copper Ore"> | <img src="docs/images/icons/diorite_gold_ore.png" width="24" alt="Diorite Gold Ore" title="Diorite Gold Ore"> | <img src="docs/images/icons/diorite_redstone_ore.png" width="24" alt="Diorite Redstone Ore" title="Diorite Redstone Ore"> | <img src="docs/images/icons/diorite_lapis_ore.png" width="24" alt="Diorite Lapis Ore" title="Diorite Lapis Ore"> | <img src="docs/images/icons/diorite_diamond_ore.png" width="24" alt="Diorite Diamond Ore" title="Diorite Diamond Ore"> | <img src="docs/images/icons/diorite_emerald_ore.png" width="24" alt="Diorite Emerald Ore" title="Diorite Emerald Ore"> | <img src="docs/images/icons/diorite_quartz_ore.png" width="24" alt="Diorite Quartz Ore" title="Diorite Quartz Ore"> | <img src="docs/images/icons/diorite_obsidian_ore.png" width="24" alt="Diorite Obsidian Ore" title="Diorite Obsidian Ore"> | <img src="docs/images/icons/diorite_uranium_ore.png" width="24" alt="Diorite Uranium Ore" title="Diorite Uranium Ore"> | <img src="docs/images/icons/diorite_xp_ore.png" width="24" alt="Diorite Experience Ore" title="Diorite Experience Ore"> | <img src="docs/images/icons/diorite_enderite_ore.png" width="24" alt="Diorite Enderite Ore" title="Diorite Enderite Ore"> |
| <img src="docs/images/icons/andesite.png" width="20" alt="Andesite" title="Andesite"><br>Andesite | <img src="docs/images/icons/andesite_coal_ore.png" width="24" alt="Andesite Coal Ore" title="Andesite Coal Ore"> | <img src="docs/images/icons/andesite_iron_ore.png" width="24" alt="Andesite Iron Ore" title="Andesite Iron Ore"> | <img src="docs/images/icons/andesite_copper_ore.png" width="24" alt="Andesite Copper Ore" title="Andesite Copper Ore"> | <img src="docs/images/icons/andesite_gold_ore.png" width="24" alt="Andesite Gold Ore" title="Andesite Gold Ore"> | <img src="docs/images/icons/andesite_redstone_ore.png" width="24" alt="Andesite Redstone Ore" title="Andesite Redstone Ore"> | <img src="docs/images/icons/andesite_lapis_ore.png" width="24" alt="Andesite Lapis Ore" title="Andesite Lapis Ore"> | <img src="docs/images/icons/andesite_diamond_ore.png" width="24" alt="Andesite Diamond Ore" title="Andesite Diamond Ore"> | <img src="docs/images/icons/andesite_emerald_ore.png" width="24" alt="Andesite Emerald Ore" title="Andesite Emerald Ore"> | <img src="docs/images/icons/andesite_quartz_ore.png" width="24" alt="Andesite Quartz Ore" title="Andesite Quartz Ore"> | <img src="docs/images/icons/andesite_obsidian_ore.png" width="24" alt="Andesite Obsidian Ore" title="Andesite Obsidian Ore"> | <img src="docs/images/icons/andesite_uranium_ore.png" width="24" alt="Andesite Uranium Ore" title="Andesite Uranium Ore"> | <img src="docs/images/icons/andesite_xp_ore.png" width="24" alt="Andesite Experience Ore" title="Andesite Experience Ore"> | <img src="docs/images/icons/andesite_enderite_ore.png" width="24" alt="Andesite Enderite Ore" title="Andesite Enderite Ore"> |
| <img src="docs/images/icons/tuff.png" width="20" alt="Tuff" title="Tuff"><br>Tuff | <img src="docs/images/icons/tuff_coal_ore.png" width="24" alt="Tuff Coal Ore" title="Tuff Coal Ore"> | <img src="docs/images/icons/tuff_iron_ore.png" width="24" alt="Tuff Iron Ore" title="Tuff Iron Ore"> | <img src="docs/images/icons/tuff_copper_ore.png" width="24" alt="Tuff Copper Ore" title="Tuff Copper Ore"> | <img src="docs/images/icons/tuff_gold_ore.png" width="24" alt="Tuff Gold Ore" title="Tuff Gold Ore"> | <img src="docs/images/icons/tuff_redstone_ore.png" width="24" alt="Tuff Redstone Ore" title="Tuff Redstone Ore"> | <img src="docs/images/icons/tuff_lapis_ore.png" width="24" alt="Tuff Lapis Ore" title="Tuff Lapis Ore"> | <img src="docs/images/icons/tuff_diamond_ore.png" width="24" alt="Tuff Diamond Ore" title="Tuff Diamond Ore"> | <img src="docs/images/icons/tuff_emerald_ore.png" width="24" alt="Tuff Emerald Ore" title="Tuff Emerald Ore"> | <img src="docs/images/icons/tuff_quartz_ore.png" width="24" alt="Tuff Quartz Ore" title="Tuff Quartz Ore"> | <img src="docs/images/icons/tuff_obsidian_ore.png" width="24" alt="Tuff Obsidian Ore" title="Tuff Obsidian Ore"> | <img src="docs/images/icons/tuff_uranium_ore.png" width="24" alt="Tuff Uranium Ore" title="Tuff Uranium Ore"> | <img src="docs/images/icons/tuff_xp_ore.png" width="24" alt="Tuff Experience Ore" title="Tuff Experience Ore"> | <img src="docs/images/icons/tuff_enderite_ore.png" width="24" alt="Tuff Enderite Ore" title="Tuff Enderite Ore"> |
| <img src="docs/images/icons/dripstone_block.png" width="20" alt="Dripstone" title="Dripstone"><br>Dripstone | <img src="docs/images/icons/dripstone_coal_ore.png" width="24" alt="Dripstone Coal Ore" title="Dripstone Coal Ore"> | <img src="docs/images/icons/dripstone_iron_ore.png" width="24" alt="Dripstone Iron Ore" title="Dripstone Iron Ore"> | <img src="docs/images/icons/dripstone_copper_ore.png" width="24" alt="Dripstone Copper Ore" title="Dripstone Copper Ore"> | <img src="docs/images/icons/dripstone_gold_ore.png" width="24" alt="Dripstone Gold Ore" title="Dripstone Gold Ore"> | <img src="docs/images/icons/dripstone_redstone_ore.png" width="24" alt="Dripstone Redstone Ore" title="Dripstone Redstone Ore"> | <img src="docs/images/icons/dripstone_lapis_ore.png" width="24" alt="Dripstone Lapis Ore" title="Dripstone Lapis Ore"> | <img src="docs/images/icons/dripstone_diamond_ore.png" width="24" alt="Dripstone Diamond Ore" title="Dripstone Diamond Ore"> | <img src="docs/images/icons/dripstone_emerald_ore.png" width="24" alt="Dripstone Emerald Ore" title="Dripstone Emerald Ore"> | <img src="docs/images/icons/dripstone_quartz_ore.png" width="24" alt="Dripstone Quartz Ore" title="Dripstone Quartz Ore"> | <img src="docs/images/icons/dripstone_obsidian_ore.png" width="24" alt="Dripstone Obsidian Ore" title="Dripstone Obsidian Ore"> | <img src="docs/images/icons/dripstone_uranium_ore.png" width="24" alt="Dripstone Uranium Ore" title="Dripstone Uranium Ore"> | <img src="docs/images/icons/dripstone_xp_ore.png" width="24" alt="Dripstone Experience Ore" title="Dripstone Experience Ore"> | <img src="docs/images/icons/dripstone_enderite_ore.png" width="24" alt="Dripstone Enderite Ore" title="Dripstone Enderite Ore"> |
| <img src="docs/images/icons/sulfur.png" width="20" alt="Sulfur" title="Sulfur"><br>Sulfur | <img src="docs/images/icons/sulfur_coal_ore.png" width="24" alt="Sulfur Coal Ore" title="Sulfur Coal Ore"> | <img src="docs/images/icons/sulfur_iron_ore.png" width="24" alt="Sulfur Iron Ore" title="Sulfur Iron Ore"> | <img src="docs/images/icons/sulfur_copper_ore.png" width="24" alt="Sulfur Copper Ore" title="Sulfur Copper Ore"> | <img src="docs/images/icons/sulfur_gold_ore.png" width="24" alt="Sulfur Gold Ore" title="Sulfur Gold Ore"> | <img src="docs/images/icons/sulfur_redstone_ore.png" width="24" alt="Sulfur Redstone Ore" title="Sulfur Redstone Ore"> | <img src="docs/images/icons/sulfur_lapis_ore.png" width="24" alt="Sulfur Lapis Ore" title="Sulfur Lapis Ore"> | <img src="docs/images/icons/sulfur_diamond_ore.png" width="24" alt="Sulfur Diamond Ore" title="Sulfur Diamond Ore"> | <img src="docs/images/icons/sulfur_emerald_ore.png" width="24" alt="Sulfur Emerald Ore" title="Sulfur Emerald Ore"> | <img src="docs/images/icons/sulfur_quartz_ore.png" width="24" alt="Sulfur Quartz Ore" title="Sulfur Quartz Ore"> | <img src="docs/images/icons/sulfur_obsidian_ore.png" width="24" alt="Sulfur Obsidian Ore" title="Sulfur Obsidian Ore"> | <img src="docs/images/icons/sulfur_uranium_ore.png" width="24" alt="Sulfur Uranium Ore" title="Sulfur Uranium Ore"> | <img src="docs/images/icons/sulfur_xp_ore.png" width="24" alt="Sulfur Experience Ore" title="Sulfur Experience Ore"> | <img src="docs/images/icons/sulfur_enderite_ore.png" width="24" alt="Sulfur Enderite Ore" title="Sulfur Enderite Ore"> |
| <img src="docs/images/icons/cinnabar.png" width="20" alt="Cinnabar" title="Cinnabar"><br>Cinnabar | <img src="docs/images/icons/cinnabar_coal_ore.png" width="24" alt="Cinnabar Coal Ore" title="Cinnabar Coal Ore"> | <img src="docs/images/icons/cinnabar_iron_ore.png" width="24" alt="Cinnabar Iron Ore" title="Cinnabar Iron Ore"> | <img src="docs/images/icons/cinnabar_copper_ore.png" width="24" alt="Cinnabar Copper Ore" title="Cinnabar Copper Ore"> | <img src="docs/images/icons/cinnabar_gold_ore.png" width="24" alt="Cinnabar Gold Ore" title="Cinnabar Gold Ore"> | <img src="docs/images/icons/cinnabar_redstone_ore.png" width="24" alt="Cinnabar Redstone Ore" title="Cinnabar Redstone Ore"> | <img src="docs/images/icons/cinnabar_lapis_ore.png" width="24" alt="Cinnabar Lapis Ore" title="Cinnabar Lapis Ore"> | <img src="docs/images/icons/cinnabar_diamond_ore.png" width="24" alt="Cinnabar Diamond Ore" title="Cinnabar Diamond Ore"> | <img src="docs/images/icons/cinnabar_emerald_ore.png" width="24" alt="Cinnabar Emerald Ore" title="Cinnabar Emerald Ore"> | <img src="docs/images/icons/cinnabar_quartz_ore.png" width="24" alt="Cinnabar Quartz Ore" title="Cinnabar Quartz Ore"> | <img src="docs/images/icons/cinnabar_obsidian_ore.png" width="24" alt="Cinnabar Obsidian Ore" title="Cinnabar Obsidian Ore"> | <img src="docs/images/icons/cinnabar_uranium_ore.png" width="24" alt="Cinnabar Uranium Ore" title="Cinnabar Uranium Ore"> | <img src="docs/images/icons/cinnabar_xp_ore.png" width="24" alt="Cinnabar Experience Ore" title="Cinnabar Experience Ore"> | <img src="docs/images/icons/cinnabar_enderite_ore.png" width="24" alt="Cinnabar Enderite Ore" title="Cinnabar Enderite Ore"> |
| **Nether** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| <img src="docs/images/icons/netherrack.png" width="20" alt="Netherrack" title="Netherrack"><br>Netherrack | <img src="docs/images/icons/netherrack_coal_ore.png" width="24" alt="Netherrack Coal Ore" title="Netherrack Coal Ore"> | <img src="docs/images/icons/netherrack_iron_ore.png" width="24" alt="Netherrack Iron Ore" title="Netherrack Iron Ore"> | <img src="docs/images/icons/netherrack_copper_ore.png" width="24" alt="Netherrack Copper Ore" title="Netherrack Copper Ore"> | V | <img src="docs/images/icons/netherrack_redstone_ore.png" width="24" alt="Netherrack Redstone Ore" title="Netherrack Redstone Ore"> | <img src="docs/images/icons/netherrack_lapis_ore.png" width="24" alt="Netherrack Lapis Ore" title="Netherrack Lapis Ore"> | <img src="docs/images/icons/netherrack_diamond_ore.png" width="24" alt="Netherrack Diamond Ore" title="Netherrack Diamond Ore"> | <img src="docs/images/icons/netherrack_emerald_ore.png" width="24" alt="Netherrack Emerald Ore" title="Netherrack Emerald Ore"> | V | <img src="docs/images/icons/netherrack_obsidian_ore.png" width="24" alt="Netherrack Obsidian Ore" title="Netherrack Obsidian Ore"> | <img src="docs/images/icons/netherrack_uranium_ore.png" width="24" alt="Netherrack Uranium Ore" title="Netherrack Uranium Ore"> | <img src="docs/images/icons/netherrack_xp_ore.png" width="24" alt="Netherrack Experience Ore" title="Netherrack Experience Ore"> | <img src="docs/images/icons/netherrack_enderite_ore.png" width="24" alt="Netherrack Enderite Ore" title="Netherrack Enderite Ore"> |
| <img src="docs/images/icons/basalt.png" width="20" alt="Basalt" title="Basalt"><br>Basalt | <img src="docs/images/icons/basalt_coal_ore.png" width="24" alt="Basalt Coal Ore" title="Basalt Coal Ore"> | <img src="docs/images/icons/basalt_iron_ore.png" width="24" alt="Basalt Iron Ore" title="Basalt Iron Ore"> | <img src="docs/images/icons/basalt_copper_ore.png" width="24" alt="Basalt Copper Ore" title="Basalt Copper Ore"> | <img src="docs/images/icons/basalt_gold_ore.png" width="24" alt="Basalt Gold Ore" title="Basalt Gold Ore"> | <img src="docs/images/icons/basalt_redstone_ore.png" width="24" alt="Basalt Redstone Ore" title="Basalt Redstone Ore"> | <img src="docs/images/icons/basalt_lapis_ore.png" width="24" alt="Basalt Lapis Ore" title="Basalt Lapis Ore"> | <img src="docs/images/icons/basalt_diamond_ore.png" width="24" alt="Basalt Diamond Ore" title="Basalt Diamond Ore"> | <img src="docs/images/icons/basalt_emerald_ore.png" width="24" alt="Basalt Emerald Ore" title="Basalt Emerald Ore"> | <img src="docs/images/icons/basalt_quartz_ore.png" width="24" alt="Basalt Quartz Ore" title="Basalt Quartz Ore"> | <img src="docs/images/icons/basalt_obsidian_ore.png" width="24" alt="Basalt Obsidian Ore" title="Basalt Obsidian Ore"> | <img src="docs/images/icons/basalt_uranium_ore.png" width="24" alt="Basalt Uranium Ore" title="Basalt Uranium Ore"> | <img src="docs/images/icons/basalt_xp_ore.png" width="24" alt="Basalt Experience Ore" title="Basalt Experience Ore"> | <img src="docs/images/icons/basalt_enderite_ore.png" width="24" alt="Basalt Enderite Ore" title="Basalt Enderite Ore"> |
| <img src="docs/images/icons/blackstone.png" width="20" alt="Blackstone" title="Blackstone"><br>Blackstone | <img src="docs/images/icons/blackstone_coal_ore.png" width="24" alt="Blackstone Coal Ore" title="Blackstone Coal Ore"> | <img src="docs/images/icons/blackstone_iron_ore.png" width="24" alt="Blackstone Iron Ore" title="Blackstone Iron Ore"> | <img src="docs/images/icons/blackstone_copper_ore.png" width="24" alt="Blackstone Copper Ore" title="Blackstone Copper Ore"> | <img src="docs/images/icons/blackstone_gold_ore.png" width="24" alt="Blackstone Gold Ore" title="Blackstone Gold Ore"> | <img src="docs/images/icons/blackstone_redstone_ore.png" width="24" alt="Blackstone Redstone Ore" title="Blackstone Redstone Ore"> | <img src="docs/images/icons/blackstone_lapis_ore.png" width="24" alt="Blackstone Lapis Ore" title="Blackstone Lapis Ore"> | <img src="docs/images/icons/blackstone_diamond_ore.png" width="24" alt="Blackstone Diamond Ore" title="Blackstone Diamond Ore"> | <img src="docs/images/icons/blackstone_emerald_ore.png" width="24" alt="Blackstone Emerald Ore" title="Blackstone Emerald Ore"> | <img src="docs/images/icons/blackstone_quartz_ore.png" width="24" alt="Blackstone Quartz Ore" title="Blackstone Quartz Ore"> | <img src="docs/images/icons/blackstone_obsidian_ore.png" width="24" alt="Blackstone Obsidian Ore" title="Blackstone Obsidian Ore"> | <img src="docs/images/icons/blackstone_uranium_ore.png" width="24" alt="Blackstone Uranium Ore" title="Blackstone Uranium Ore"> | <img src="docs/images/icons/blackstone_xp_ore.png" width="24" alt="Blackstone Experience Ore" title="Blackstone Experience Ore"> | <img src="docs/images/icons/blackstone_enderite_ore.png" width="24" alt="Blackstone Enderite Ore" title="Blackstone Enderite Ore"> |
| **End** |  |  |  |  |  |  |  |  |  |  |  |  |  |
| <img src="docs/images/icons/end_stone.png" width="20" alt="End Stone" title="End Stone"><br>End Stone |  |  |  | <img src="docs/images/icons/endstone_gold_ore.png" width="24" alt="Endstone Gold Ore" title="Endstone Gold Ore"> |  |  | <img src="docs/images/icons/endstone_diamond_ore.png" width="24" alt="Endstone Diamond Ore" title="Endstone Diamond Ore"> | <img src="docs/images/icons/endstone_emerald_ore.png" width="24" alt="Endstone Emerald Ore" title="Endstone Emerald Ore"> |  | <img src="docs/images/icons/endstone_obsidian_ore.png" width="24" alt="Endstone Obsidian Ore" title="Endstone Obsidian Ore"> |  |  | <img src="docs/images/icons/endstone_enderite_ore.png" width="24" alt="Endstone Enderite Ore" title="Endstone Enderite Ore"> |

Ancient Debris also generates in the End.

### Good to know

- **Overworld:** the ores in other kinds of stone generate like their stone counterparts. Sulfur and cinnabar get them at 75 % of the stone rate. Stone and deepslate ores no longer replace other blocks. Large iron veins use Tuff Iron Ore, large copper veins use Granite Copper Ore.
- **Quartz** is found below Y 64 in the Overworld, about an eighth as much as in the Nether.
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

Every set has a **shovel, pickaxe, axe, hoe, hammer, sword and spear**. Spears work like vanilla's: jab with them or hold them to charge. Their speed, charge and reach follow the vanilla spear closest to the set.

| Set | Shovel<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | Pickaxe<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | Axe<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | Hoe<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | Hammer<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | Sword<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | Spear<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; |
|---|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| Steel | <img src="docs/images/icons/steel_shovel.png" width="32" alt="Steel Shovel" title="Steel Shovel"> | <img src="docs/images/icons/steel_pickaxe.png" width="32" alt="Steel Pickaxe" title="Steel Pickaxe"> | <img src="docs/images/icons/steel_axe.png" width="32" alt="Steel Axe" title="Steel Axe"> | <img src="docs/images/icons/steel_hoe.png" width="32" alt="Steel Hoe" title="Steel Hoe"> | <img src="docs/images/icons/steel_hammer.png" width="32" alt="Steel Hammer" title="Steel Hammer"> | <img src="docs/images/icons/steel_sword.png" width="32" alt="Steel Sword" title="Steel Sword"> | <img src="docs/images/icons/steel_spear.png" width="32" alt="Steel Spear" title="Steel Spear"> |
| Emerald | <img src="docs/images/icons/emerald_shovel.png" width="32" alt="Emerald Shovel" title="Emerald Shovel"> | <img src="docs/images/icons/emerald_pickaxe.png" width="32" alt="Emerald Pickaxe" title="Emerald Pickaxe"> | <img src="docs/images/icons/emerald_axe.png" width="32" alt="Emerald Axe" title="Emerald Axe"> | <img src="docs/images/icons/emerald_hoe.png" width="32" alt="Emerald Hoe" title="Emerald Hoe"> | <img src="docs/images/icons/emerald_hammer.png" width="32" alt="Emerald Hammer" title="Emerald Hammer"> | <img src="docs/images/icons/emerald_sword.png" width="32" alt="Emerald Sword" title="Emerald Sword"> | <img src="docs/images/icons/emerald_spear.png" width="32" alt="Emerald Spear" title="Emerald Spear"> |
| Uranium | <img src="docs/images/icons/uranium_shovel.png" width="32" alt="Uranium Shovel" title="Uranium Shovel"> | <img src="docs/images/icons/uranium_pickaxe.png" width="32" alt="Uranium Pickaxe" title="Uranium Pickaxe"> | <img src="docs/images/icons/uranium_axe.png" width="32" alt="Uranium Axe" title="Uranium Axe"> | <img src="docs/images/icons/uranium_hoe.png" width="32" alt="Uranium Hoe" title="Uranium Hoe"> | <img src="docs/images/icons/uranium_hammer.png" width="32" alt="Uranium Hammer" title="Uranium Hammer"> | <img src="docs/images/icons/uranium_sword.png" width="32" alt="Uranium Sword" title="Uranium Sword"> | <img src="docs/images/icons/uranium_spear.png" width="32" alt="Uranium Spear" title="Uranium Spear"> |
| Molten | <img src="docs/images/icons/molten_shovel.png" width="32" alt="Molten Shovel" title="Molten Shovel"> | <img src="docs/images/icons/molten_pickaxe.png" width="32" alt="Molten Pickaxe" title="Molten Pickaxe"> | <img src="docs/images/icons/molten_axe.png" width="32" alt="Molten Axe" title="Molten Axe"> | <img src="docs/images/icons/molten_hoe.png" width="32" alt="Molten Hoe" title="Molten Hoe"> | <img src="docs/images/icons/molten_hammer.png" width="32" alt="Molten Hammer" title="Molten Hammer"> | <img src="docs/images/icons/molten_sword.png" width="32" alt="Molten Sword" title="Molten Sword"> | <img src="docs/images/icons/molten_spear.png" width="32" alt="Molten Spear" title="Molten Spear"> |
| Hardened Diamond | <img src="docs/images/icons/hardened_diamond_shovel.png" width="32" alt="Hardened Diamond Shovel" title="Hardened Diamond Shovel"> | <img src="docs/images/icons/hardened_diamond_pickaxe.png" width="32" alt="Hardened Diamond Pickaxe" title="Hardened Diamond Pickaxe"> | <img src="docs/images/icons/hardened_diamond_axe.png" width="32" alt="Hardened Diamond Axe" title="Hardened Diamond Axe"> | <img src="docs/images/icons/hardened_diamond_hoe.png" width="32" alt="Hardened Diamond Hoe" title="Hardened Diamond Hoe"> | <img src="docs/images/icons/hardened_diamond_hammer.png" width="32" alt="Hardened Diamond Hammer" title="Hardened Diamond Hammer"> | <img src="docs/images/icons/hardened_diamond_sword.png" width="32" alt="Hardened Diamond Sword" title="Hardened Diamond Sword"> | <img src="docs/images/icons/hardened_diamond_spear.png" width="32" alt="Hardened Diamond Spear" title="Hardened Diamond Spear"> |
| Obsidian | <img src="docs/images/icons/obsidian_shovel.png" width="32" alt="Obsidian Shovel" title="Obsidian Shovel"> | <img src="docs/images/icons/obsidian_pickaxe.png" width="32" alt="Obsidian Pickaxe" title="Obsidian Pickaxe"> | <img src="docs/images/icons/obsidian_axe.png" width="32" alt="Obsidian Axe" title="Obsidian Axe"> | <img src="docs/images/icons/obsidian_hoe.png" width="32" alt="Obsidian Hoe" title="Obsidian Hoe"> | <img src="docs/images/icons/obsidian_hammer.png" width="32" alt="Obsidian Hammer" title="Obsidian Hammer"> | <img src="docs/images/icons/obsidian_sword.png" width="32" alt="Obsidian Sword" title="Obsidian Sword"> | <img src="docs/images/icons/obsidian_spear.png" width="32" alt="Obsidian Spear" title="Obsidian Spear"> |
| Enderite | <img src="docs/images/icons/enderite_shovel.png" width="32" alt="Enderite Shovel" title="Enderite Shovel"> | <img src="docs/images/icons/enderite_pickaxe.png" width="32" alt="Enderite Pickaxe" title="Enderite Pickaxe"> | <img src="docs/images/icons/enderite_axe.png" width="32" alt="Enderite Axe" title="Enderite Axe"> | <img src="docs/images/icons/enderite_hoe.png" width="32" alt="Enderite Hoe" title="Enderite Hoe"> | <img src="docs/images/icons/enderite_hammer.png" width="32" alt="Enderite Hammer" title="Enderite Hammer"> | <img src="docs/images/icons/enderite_sword.png" width="32" alt="Enderite Sword" title="Enderite Sword"> | <img src="docs/images/icons/enderite_spear.png" width="32" alt="Enderite Spear" title="Enderite Spear"> |

| Set | Durability | Mining speed | Attack bonus | Enchantability | Mining level | Made from |
|---|--:|--:|--:|--:|---|---|
| Steel | 500 | 6.5 | 2.5 | 12 | Iron | Steel Ingot |
| Emerald | 991 | 9 | 3 | 12 | Diamond | Emerald |
| Uranium | 1200 | 8 | 3 | 10 | Iron | Steel tool + Uranium Ingot |
| Molten | 1422 | 10 | 5 | 15 | Diamond | Diamond tool + Molten Ingot |
| Hardened Diamond | 2500 | 8.5 | 3.5 | 10 | Diamond | Hardened Diamond |
| Obsidian | 3121 | 6 | 2 | 8 | Iron | Obsidian |
| Enderite | 4081 | 11 | 6 | 20 | Diamond | Netherite tool + Enderite Ingot |

### Hammers

Hammers mine a **3×3 area** and can be enchanted like other tools. Besides the seven sets above there are **Wooden, Stone, Copper, Iron, Golden, Diamond and Netherite** hammers.

<img src="docs/images/icons/wooden_hammer.png" width="32" alt="Wooden Hammer" title="Wooden Hammer"> <img src="docs/images/icons/stone_hammer.png" width="32" alt="Stone Hammer" title="Stone Hammer"> <img src="docs/images/icons/copper_hammer.png" width="32" alt="Copper Hammer" title="Copper Hammer"> <img src="docs/images/icons/iron_hammer.png" width="32" alt="Iron Hammer" title="Iron Hammer"> <img src="docs/images/icons/golden_hammer.png" width="32" alt="Golden Hammer" title="Golden Hammer"> <img src="docs/images/icons/diamond_hammer.png" width="32" alt="Diamond Hammer" title="Diamond Hammer"> <img src="docs/images/icons/netherite_hammer.png" width="32" alt="Netherite Hammer" title="Netherite Hammer">

### Emerald tools

Mobs killed with an emerald tool or weapon and ores mined with one give **25 % more experience**. The fraction is a chance for one more point, so it also counts for small amounts. The [full Emerald armor](#set-bonuses) adds another 25 %.

### Molten tools

- **Auto-smelt:** mined blocks drop their furnace result, with a puff of flames. Sneak or use Silk Touch to turn it off.
- Hitting zombies and skeletons sets them on fire.
- They don't burn in lava.

### Uranium tools

Steel tools upgraded with uranium. Every hit gives the target **Radiation I**, and further hits renew it without making it stronger. The steel shields the uranium, so they are safe to hold. They mine what steel does.

## Armor

| Set | Helmet<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | Chestplate<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | Leggings<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | Boots<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; |
|---|:-:|:-:|:-:|:-:|
| Steel | <img src="docs/images/icons/steel_helmet.png" width="32" alt="Steel Helmet" title="Steel Helmet"> | <img src="docs/images/icons/steel_chestplate.png" width="32" alt="Steel Chestplate" title="Steel Chestplate"> | <img src="docs/images/icons/steel_leggings.png" width="32" alt="Steel Leggings" title="Steel Leggings"> | <img src="docs/images/icons/steel_boots.png" width="32" alt="Steel Boots" title="Steel Boots"> |
| Emerald | <img src="docs/images/icons/emerald_helmet.png" width="32" alt="Emerald Helmet" title="Emerald Helmet"> | <img src="docs/images/icons/emerald_chestplate.png" width="32" alt="Emerald Chestplate" title="Emerald Chestplate"> | <img src="docs/images/icons/emerald_leggings.png" width="32" alt="Emerald Leggings" title="Emerald Leggings"> | <img src="docs/images/icons/emerald_boots.png" width="32" alt="Emerald Boots" title="Emerald Boots"> |
| Uranium | <img src="docs/images/icons/uranium_helmet.png" width="32" alt="Uranium Helmet" title="Uranium Helmet"> | <img src="docs/images/icons/uranium_chestplate.png" width="32" alt="Uranium Chestplate" title="Uranium Chestplate"> | <img src="docs/images/icons/uranium_leggings.png" width="32" alt="Uranium Leggings" title="Uranium Leggings"> | <img src="docs/images/icons/uranium_boots.png" width="32" alt="Uranium Boots" title="Uranium Boots"> |
| Molten | <img src="docs/images/icons/molten_helmet.png" width="32" alt="Molten Helmet" title="Molten Helmet"> | <img src="docs/images/icons/molten_chestplate.png" width="32" alt="Molten Chestplate" title="Molten Chestplate"> | <img src="docs/images/icons/molten_leggings.png" width="32" alt="Molten Leggings" title="Molten Leggings"> | <img src="docs/images/icons/molten_boots.png" width="32" alt="Molten Boots" title="Molten Boots"> |
| Hardened Diamond | <img src="docs/images/icons/hardened_diamond_helmet.png" width="32" alt="Hardened Diamond Helmet" title="Hardened Diamond Helmet"> | <img src="docs/images/icons/hardened_diamond_chestplate.png" width="32" alt="Hardened Diamond Chestplate" title="Hardened Diamond Chestplate"> | <img src="docs/images/icons/hardened_diamond_leggings.png" width="32" alt="Hardened Diamond Leggings" title="Hardened Diamond Leggings"> | <img src="docs/images/icons/hardened_diamond_boots.png" width="32" alt="Hardened Diamond Boots" title="Hardened Diamond Boots"> |
| Obsidian | <img src="docs/images/icons/obsidian_helmet.png" width="32" alt="Obsidian Helmet" title="Obsidian Helmet"> | <img src="docs/images/icons/obsidian_chestplate.png" width="32" alt="Obsidian Chestplate" title="Obsidian Chestplate"> | <img src="docs/images/icons/obsidian_leggings.png" width="32" alt="Obsidian Leggings" title="Obsidian Leggings"> | <img src="docs/images/icons/obsidian_boots.png" width="32" alt="Obsidian Boots" title="Obsidian Boots"> |
| Enderite | <img src="docs/images/icons/enderite_helmet.png" width="32" alt="Enderite Helmet" title="Enderite Helmet"> | <img src="docs/images/icons/enderite_chestplate.png" width="32" alt="Enderite Chestplate" title="Enderite Chestplate"> | <img src="docs/images/icons/enderite_leggings.png" width="32" alt="Enderite Leggings" title="Enderite Leggings"> | <img src="docs/images/icons/enderite_boots.png" width="32" alt="Enderite Boots" title="Enderite Boots"> |

| Set | Armor points (helmet / chest / legs / boots) | Total | Toughness per piece | Knockback resistance per piece | Chestplate durability | Enchantability |
|---|:-:|--:|--:|--:|--:|--:|
| Steel | 3 / 7 / 5 / 2 | 17 | 0 | – | 320 | 9 |
| Emerald | 3 / 8 / 6 / 3 | 20 | 2 | – | 448 | 12 |
| Uranium | 3 / 7 / 5 / 3 | 18 | 1 | 10 % | 400 | 10 |
| Molten | 3 / 8 / 6 / 3 | 20 | 3 | – | 528 | 15 |
| Hardened Diamond | 3 / 8 / 6 / 3 | 20 | 2.5 | 10 % | 672 | 10 |
| Obsidian | 3 / 7 / 6 / 3 | 19 | 2 | 15 % | 688 | 9 |
| Enderite | 4 / 10 / 7 / 4 | 25 | 3 | 20 % | 800 | 20 |

Molten and Enderite armor don't burn in lava.

The vanilla armor bar ends at 20 points. Every point above that turns the bar diamond-colored from the left, so with a full Enderite set the first two and a half icons are diamond.

### Horse, nautilus and dragon armor

Every set also has armor for horses, nautiluses and the grown [Dragon Pet](#dragon-pet), for which there is Diamond and Netherite armor too. It works like vanilla's animal armor: it never wears out, can't be trimmed and is taken off with shears. The set bonuses don't apply to animals.

| Set | Horse<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | Nautilus<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | Dragon<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | Armor points | Toughness | Knockback resistance |
|---|:-:|:-:|:-:|--:|--:|--:|
| Steel | <img src="docs/images/icons/steel_horse_armor.png" width="32" alt="Steel Horse Armor" title="Steel Horse Armor"> | <img src="docs/images/icons/steel_nautilus_armor.png" width="32" alt="Steel Nautilus Armor" title="Steel Nautilus Armor"> | <img src="docs/images/icons/steel_dragon_armor.png" width="32" alt="Steel Dragon Armor" title="Steel Dragon Armor"> | 7 | 0 | – |
| Emerald | <img src="docs/images/icons/emerald_horse_armor.png" width="32" alt="Emerald Horse Armor" title="Emerald Horse Armor"> | <img src="docs/images/icons/emerald_nautilus_armor.png" width="32" alt="Emerald Nautilus Armor" title="Emerald Nautilus Armor"> | <img src="docs/images/icons/emerald_dragon_armor.png" width="32" alt="Emerald Dragon Armor" title="Emerald Dragon Armor"> | 11 | 2 | – |
| Uranium | <img src="docs/images/icons/uranium_horse_armor.png" width="32" alt="Uranium Horse Armor" title="Uranium Horse Armor"> | <img src="docs/images/icons/uranium_nautilus_armor.png" width="32" alt="Uranium Nautilus Armor" title="Uranium Nautilus Armor"> | <img src="docs/images/icons/uranium_dragon_armor.png" width="32" alt="Uranium Dragon Armor" title="Uranium Dragon Armor"> | 9 | 1 | 10 % |
| Molten | <img src="docs/images/icons/molten_horse_armor.png" width="32" alt="Molten Horse Armor" title="Molten Horse Armor"> | <img src="docs/images/icons/molten_nautilus_armor.png" width="32" alt="Molten Nautilus Armor" title="Molten Nautilus Armor"> | <img src="docs/images/icons/molten_dragon_armor.png" width="32" alt="Molten Dragon Armor" title="Molten Dragon Armor"> | 19 | 3 | – |
| Hardened Diamond | <img src="docs/images/icons/hardened_diamond_horse_armor.png" width="32" alt="Hardened Diamond Horse Armor" title="Hardened Diamond Horse Armor"> | <img src="docs/images/icons/hardened_diamond_nautilus_armor.png" width="32" alt="Hardened Diamond Nautilus Armor" title="Hardened Diamond Nautilus Armor"> | <img src="docs/images/icons/hardened_diamond_dragon_armor.png" width="32" alt="Hardened Diamond Dragon Armor" title="Hardened Diamond Dragon Armor"> | 15 | 2.5 | 10 % |
| Obsidian | <img src="docs/images/icons/obsidian_horse_armor.png" width="32" alt="Obsidian Horse Armor" title="Obsidian Horse Armor"> | <img src="docs/images/icons/obsidian_nautilus_armor.png" width="32" alt="Obsidian Nautilus Armor" title="Obsidian Nautilus Armor"> | <img src="docs/images/icons/obsidian_dragon_armor.png" width="32" alt="Obsidian Dragon Armor" title="Obsidian Dragon Armor"> | 10 | 2 | 15 % |
| Enderite | <img src="docs/images/icons/enderite_horse_armor.png" width="32" alt="Enderite Horse Armor" title="Enderite Horse Armor"> | <img src="docs/images/icons/enderite_nautilus_armor.png" width="32" alt="Enderite Nautilus Armor" title="Enderite Nautilus Armor"> | <img src="docs/images/icons/enderite_dragon_armor.png" width="32" alt="Enderite Dragon Armor" title="Enderite Dragon Armor"> | 24 | 3 | 20 % |
| Diamond | vanilla's | vanilla's | <img src="docs/images/icons/diamond_dragon_armor.png" width="32" alt="Diamond Dragon Armor" title="Diamond Dragon Armor"> | 11 | 2 | – |
| Netherite | vanilla's | vanilla's | <img src="docs/images/icons/netherite_dragon_armor.png" width="32" alt="Netherite Dragon Armor" title="Netherite Dragon Armor"> | 19 | 3 | 10 % |

For comparison, vanilla's iron armor has 5 points, diamond 11 and netherite 19. Molten, Netherite and Enderite armor don't burn in lava.

### Steel Wolf Armor

<img src="docs/images/icons/steel_wolf_armor.png" width="32" alt="Steel Wolf Armor" title="Steel Wolf Armor"> Vanilla's Wolf Armor, upgraded with a Steel Ingot. It takes the damage in the wolf's place just like the original, but lasts **five times as long** (320 instead of 64). Everything else works as in vanilla: it can be dyed, cracks as it wears, is repaired on a sitting wolf (with Steel Ingots) and is taken off with shears. As with vanilla's, magic and a few other kinds of damage get through.

### Set bonuses

Wear all four pieces to get the bonus. They can all be turned off in the config.

| Set | Bonus |
|---|---|
| Emerald | Mobs and mined ores give 25 % more experience, on top of the [emerald tools](#emerald-tools) (together 50 %) and of an Emerald Arrow |
| Uranium | You are immune to Radiation, and monsters within 3 blocks get Radiation I. Villagers, animals and players are left alone |
| Molten | Mobs which hit you take 25 % of the damage themselves and are set on fire |
| Enderite | You take no damage from fire or from burning (lava still hurts). The [Enderite Elytra](#enderite-elytra) can take the chestplate's place |

### Armor trims

Six of the new materials work as armor trim materials in the smithing table, together with any of vanilla's trim templates. They fit vanilla armor as well as the armor of this mod. As in vanilla, a trim made of the armor's own material comes out darker so that it stays visible.

| | Material | Trim color |
|---|---|---|
| <img src="docs/images/icons/steel_ingot.png" width="32" alt="Steel Ingot" title="Steel Ingot"> | Steel Ingot | Steel gray |
| <img src="docs/images/icons/uranium_ingot.png" width="32" alt="Uranium Ingot" title="Uranium Ingot"> | Uranium Ingot | Yellowish green (no radiation) |
| <img src="docs/images/icons/molten_ingot.png" width="32" alt="Molten Ingot" title="Molten Ingot"> | Molten Ingot | Glowing orange |
| <img src="docs/images/icons/hardened_diamond.png" width="32" alt="Hardened Diamond" title="Hardened Diamond"> | Hardened Diamond | Sky blue to indigo |
| <img src="docs/images/icons/enderite_ingot.png" width="32" alt="Enderite Ingot" title="Enderite Ingot"> | Enderite Ingot | Plum purple |
| <img src="docs/images/icons/obsidian_shard.png" width="32" alt="Obsidian Shard" title="Obsidian Shard"> | Obsidian Shard | Near-black violet |

## Special gear

| &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | Item | What it does |
|:-:|---|---|
| <img src="docs/images/icons/magnet.png" width="32" alt="Magnet" title="Magnet"> | **Magnet** | While you hold it, in either hand, items within 5 blocks fly to you, so keep it in your off hand while mining. Sneak and use it to switch it off and on. It leaves alone what you throw away yourself, and it never wears out. |
| <img src="docs/images/icons/ender_bucket.png" width="32" alt="Ender Bucket" title="Ender Bucket"> <img src="docs/images/icons/ender_water_bucket.png" width="32" alt="Ender Water Bucket" title="Ender Water Bucket"> <img src="docs/images/icons/ender_lava_bucket.png" width="32" alt="Ender Lava Bucket" title="Ender Lava Bucket"> | **Ender Bucket** | Fill it once with water or lava, in the world or from a cauldron, and it keeps that fluid: it pours as many sources as you like, lava also on top of lava. **Sneaking**, it takes sources of water and lava away without changing what it holds, and empties full cauldrons. Sneak and use it on a block to pour once more and empty it, or craft it on its own to empty it without pouring. It works in dispensers too, and lava in it is no furnace fuel. |
| <img src="docs/images/icons/tome.png" width="32" alt="Tome" title="Tome"> | **Tome** | Keeps experience, without a limit. See [Tomes](#tomes). |
| <img src="docs/images/icons/ender_tome.png" width="32" alt="Ender Tome" title="Ender Tome"> | **Ender Tome** | Keeps your experience like an Ender Chest keeps your items. See [Tomes](#tomes). |
| <img src="docs/images/icons/shulker_backpack.png" width="32" alt="Shulker Backpack" title="Shulker Backpack"> | **Shulker Backpack** | A portable inventory with 54 slots, opened by using the item. It can't be put into shulker boxes and doesn't burn. |
| <img src="docs/images/icons/enderite_chest.png" width="32" alt="Enderite Chest" title="Enderite Chest"> | **Enderite Chest** | A chest with 54 slots; two side by side form a Large Enderite Chest with 108 slots. |
| <img src="docs/images/icons/enderite_chest_upgrade.png" width="32" alt="Enderite Chest Upgrade" title="Enderite Chest Upgrade"> | **Enderite Chest Upgrade** | Use it on a wooden or copper chest to turn it into an Enderite Chest, keeping its contents and name. A double chest needs two upgrades. |
| <img src="docs/images/icons/enderite_bow.png" width="32" alt="Enderite Bow" title="Enderite Bow"> | **Enderite Bow** | Durability 3225, arrows fly 10 % faster and hit a bit harder than from a normal bow. |
| <img src="docs/images/icons/dragon_wings.png" width="32" alt="Dragon Wings" title="Dragon Wings"> | **Dragon Wings** | The expensive part of the Enderite Elytra. |
| <img src="docs/images/icons/enderite_elytra.png" width="32" alt="Enderite Elytra" title="Enderite Elytra"> | **Enderite Elytra** | An Elytra which protects. See [Enderite Elytra](#enderite-elytra). |
| <img src="docs/images/icons/obsidian_arrow.png" width="32" alt="Obsidian Arrow" title="Obsidian Arrow"> | **Obsidian Arrow** | Knocks the target far back, as much as Punch II does, and adds to Punch. |
| <img src="docs/images/icons/diamond_arrow.png" width="32" alt="Diamond Arrow" title="Diamond Arrow"> | **Diamond Arrow** | Hits harder: 9 damage from a fully drawn bow instead of 6, as much as Power I does, and adds to Power. |
| <img src="docs/images/icons/emerald_arrow.png" width="32" alt="Emerald Arrow" title="Emerald Arrow"> | **Emerald Arrow** | A mob killed by it drops double experience. Only the killing shot counts, and players are excluded. |
| <img src="docs/images/icons/obsidian_shield.png" width="32" alt="Obsidian Shield" title="Obsidian Shield"> | **Obsidian Shield** | Durability 1250. Also blocks magic damage from the front, isn't worn down by blocking explosions and recovers a bit faster after being disabled, but takes longer to raise. Can be decorated with banners. |
| <img src="docs/images/icons/dragons_apple.png" width="32" alt="Dragon's Apple" title="Dragon's Apple"> | **Dragon's Apple** | Always edible. Gives Fire Resistance II for 90 seconds. Also what a [Dragon Pet](#dragon-pet) needs to lay an egg. |
| <img src="docs/images/icons/improvised_reactor.png" width="32" alt="Improvised Reactor" title="Improvised Reactor"> | **Improvised Reactor** | A furnace fuel which lasts for 1024 items. |

The three arrows work with bows, crossbows, the Enderite Bow and dispensers, and can be picked up again like normal arrows. Only [Infinity II and III](#infinity-ii-and-iii) keep them from being used up.

### Infinity II and III

Vanilla's Infinity only keeps normal arrows. The mod adds two further levels for bows, the Enderite Bow included:

| Level | Arrows which are not used up | From the anvil |
|---|---|---|
| Infinity (vanilla) | Normal arrows | |
| Infinity II | also Spectral, Obsidian and Diamond Arrows | two times Infinity I |
| Infinity III | all of them, Emerald and tipped arrows too | two times Infinity II |

Books and bows both work in the anvil, and the [Advanced Enchanting Table](#advanced-enchanting-table) offers both levels. They can't be had from vanilla's enchanting table, villagers or loot, and like vanilla's Infinity they still need one arrow in the inventory and exclude Mending. Making Infinity III in the anvil can be [turned off](#configuration).

### Enderite Elytra

Upgrade an Elytra with Dragon Wings at the smithing table. It glides like vanilla's and takes rockets the same way, but has wings like the Ender Dragon's on a harness of Enderite, which fold on your back and beat slowly while you glide.

- **5 armor points**, which makes exactly 20 with an Enderite helmet, leggings and boots. It has no toughness or knockback resistance, so a chestplate still protects better.
- **Counts as Enderite armor** for the [set bonus](#set-bonuses).
- **1728 durability**, four times the Elytra's. Hits wear it down like any armor, so it can break in a fight. Gliding never breaks it: worn out, it only stops working until repaired.
- Repaired with **Phantom Membranes**, doesn't burn, and takes the same enchantments as an Elytra (Unbreaking, Mending, curses). Upgrading keeps them.

### Tomes

Put a tome on a **lectern** and use the lectern to open it: your experience is on the left page, the tome's on the right one. **Store** takes your bar down to the start of your level (or one whole level if it is empty), **Take** fills it up to your next level, and **Store All** and **Take All** move everything. With **Shift**, Store and Take move **5 levels** at once, with **Ctrl** **10**: your level changes by exactly that much and the bar is left empty, or everything there is if it is less. Both pages show it like the experience bar, and the tome's tooltip names the level. It is kept as experience points, so nothing is gained or lost: a book holding "level 1" lifts a level 30 player only a little, not to level 31.

- A **Tome** holds the experience itself. Anyone who has the book gets it, and if the book is destroyed it is gone.
- An **Ender Tome** holds nothing itself. Everybody finds their own experience in any Ender Tome, and it survives your death and the loss of the book. To craft one, the Tome has to be empty.

Empty Tomes stack to 64 like books; one holding experience takes a slot of its own.

A tome with experience in it (for an Ender Tome: yours) shimmers like an enchanted item and has a cyan name. On a lectern, both tomes look different from other books and from each other.

## Dragon Pet

A small Ender Dragon of your own. **Set the Dragon Egg by hand on a Block of Molten**: it cracks and, after 10 minutes, a hatchling comes out which belongs to you. Breaking the egg or removing the block under it gives you the Dragon Egg back.

| | Hatchling | Grown dragon |
|---|:-:|:-:|
| Health | 10 hearts | 20 hearts |
| Follows you, sits, can be leashed | yes | yes |
| Fights | no | yes |
| Gives Dragon's Breath | no | yes |
| Lays eggs | no | yes |
| Wears [armor](#horse-nautilus-and-dragon-armor) | no | yes |

- It flies after you and only teleports when you get more than 24 blocks away. Both sizes fit through a gap of 2x2 blocks. Use it to make it sit or follow; like a wolf it gets up when it is hurt.
- **Growing up** takes an hour. **Chorus fruit** heals it and takes off a tenth of the remaining time.
- **Fighting:** like a wolf, it bites what you attack and what attacks you, for 3 hearts of damage. It stays out of it while sitting and leaves creepers, ghasts and other pets alone.
- **Armor:** use it on your dragon, or let a dispenser put it on. Shears take it off again. A dying dragon gives it back along with the egg.
- **Dragon's Breath:** use a Glass Bottle on it, once every 20 minutes.
- **Eggs:** feed it a **Dragon's Apple**. Purple particles show that it carries an egg, and after an hour there are many more of them. It then **lays the egg as soon as it sits**, so you choose where.
- **Death:** a dragon turns back into its Dragon Egg, which can't be destroyed and doesn't despawn. Hatch it again to get a new hatchling. There is no limit on the number of dragons.

The times can be changed in the [config](#configuration). In creative mode there are spawn eggs for both sizes; a dragon from one is wild until you give it chorus fruit.

## Blocks

Besides the ores:

| &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | Block | Notes |
|:-:|---|---|
| <img src="docs/images/icons/steel_block.png" width="32" alt="Block of Steel" title="Block of Steel"> | Block of Steel | Storage block, can be used for beacons |
| <img src="docs/images/icons/hardened_diamond_block.png" width="32" alt="Block of Hardened Diamond" title="Block of Hardened Diamond"> | Block of Hardened Diamond | Storage block, can be used for beacons |
| <img src="docs/images/icons/enderite_block.png" width="32" alt="Block of Enderite" title="Block of Enderite"> | Block of Enderite | Storage block, can be used for beacons |
| <img src="docs/images/icons/uranium_block.png" width="32" alt="Block of Uranium" title="Block of Uranium"> | Block of Uranium | Storage block, can be used for beacons. [Irradiates whatever stands on it](#block-of-uranium) |
| <img src="docs/images/icons/raw_uranium_block.png" width="32" alt="Block of Raw Uranium" title="Block of Raw Uranium"> | Block of Raw Uranium | Storage block for Raw Uranium, harmless |
| <img src="docs/images/icons/nuke.png" width="32" alt="Nuke" title="Nuke"> | Nuke | Set off by redstone, see [Nuke](#nuke) |
| <img src="docs/images/icons/molten_block.png" width="32" alt="Block of Molten" title="Block of Molten"> | Block of Molten | Storage block, can be used for beacons. It glows, doesn't burn and is as tough as a Block of Netherite. It burns whatever stands on it like a Magma Block, **sneaking protects** |
| <img src="docs/images/icons/advanced_enchanting_table.png" width="32" alt="Advanced Enchanting Table" title="Advanced Enchanting Table"> | Advanced Enchanting Table | Pick the enchantment you want, see [Advanced Enchanting Table](#advanced-enchanting-table) |
| <img src="docs/images/icons/ender_bookshelf.png" width="32" alt="Ender Bookshelf" title="Ender Bookshelf"> | Ender Bookshelf | Widens the choice at the Advanced Enchanting Table. Also counts as a bookshelf for vanilla's table. Drops its 3 Tomes without Silk Touch |
| <img src="docs/images/icons/chiseled_ender_bookshelf.png" width="32" alt="Chiseled Ender Bookshelf" title="Chiseled Ender Bookshelf"> | Chiseled Ender Bookshelf | Vanilla's chiseled bookshelf in purpur: holds books and Tomes, and doesn't count for an enchanting table |
| <img src="docs/images/icons/enderite_chest.png" width="32" alt="Enderite Chest" title="Enderite Chest"> | Enderite Chest | See [Special gear](#special-gear) |
| <img src="docs/images/icons/steel_anvil.png" width="32" alt="Steel Anvil" title="Steel Anvil"> | Steel Anvil | Lasts longer than an iron anvil, see [Anvils](#anvils) |
| <img src="docs/images/icons/enderite_anvil.png" width="32" alt="Enderite Anvil" title="Enderite Anvil"> | Enderite Anvil | Never wears out and takes on more expensive work, see [Anvils](#anvils) |

Everything made of Enderite, the Block of Molten and the Advanced Enchanting Table are as **blast resistant** as obsidian. Creepers and TNT can't harm an Enderite Chest or what is in it, and neither can a [Nuke](#nuke).

### Anvils

| Anvil | Chance to wear on each use | Average uses | Most expensive work |
|---|--:|--:|--:|
| Iron (vanilla) | 12 % | 25 | 39 levels |
| Steel | 8 % | about 38 | 39 levels |
| Enderite | none | unlimited | **59 levels** |

A Steel Anvil has a chipped and a damaged stage like vanilla's, and takes less damage from falling. The Enderite Anvil is never damaged, not even by falling. Anything which costs more than the limit is "Too Expensive!", at vanilla anvils that is from 40 levels and at the Enderite Anvil from 60.

### Block of Uranium

Anything alive or undead standing on the block, players included, gets [Radiation](#radiation). **Sneaking protects**, like on a Magma Block. Carrying the block is harmless. It can be used for mob farms: a zombie staying on it dies in about 20 seconds, and the effect stays on mobs which have left the block. As with a Magma Block, mobs killed this way only drop experience if a player hit them shortly before.

### Nuke

<img src="docs/images/icons/nuke.png" width="48" alt="Nuke" align="left">

Eight TNT around a Block of Uranium. It is set off by **redstone**, or by the blast of another Nuke: fire, flint and steel, burning arrows and other explosions do nothing, and a dispenser just drops it. Once ignited it beeps for **10 seconds**, faster towards the end.

| | |
|---|---|
| Crater | 24 blocks around and about 14 deep, dug out within seconds. The size can be [configured](#configuration) from 8 to 48 |
| Survives | Bedrock, obsidian and everything as tough: Ender Chests, anvils, enchanting tables, everything made of Enderite |
| Lost | Everything else, **without drops**, and what is in chests and other containers goes with it |
| Scorched land | Up to **twice as far** as the crater everything that grows dies: grass turns to coarse dirt, plants to dry grass and dead bushes, corals die, leaves, crops and snow are gone. Trunks are left standing, and built blocks aren't touched. Walls don't protect plants |
| Damage | Reaches as far as the scorching and is deadly close by. Beyond the crater walls give cover |
| Fallout | For 3 minutes everything within the crater's range gets [Radiation](#radiation). The full uranium set protects |
| Chain reaction | TNT and other Nukes in the crater are set off and follow within about a second |
| Water and lava | Unlike TNT it isn't held back by water. It **boils water away** and takes lava with it. The sea or a river then floods back into the crater within seconds. Lakes and lava only spill in from their cut sides, as usual |

With the game rule `tntExplodes` turned off it can't be ignited, and the config can keep it from damaging blocks at all.

### Advanced Enchanting Table

The last thing to build: it takes the Dragon Egg, which now floats above it. Instead of three random offers it lists every enchantment the item can carry. Pick one you have [discovered](#discovering-enchantments), then the level.

- **One at a time**, also on items which are already enchanted. Enchantments which exclude each other still do. Books work too and become enchanted books.
- **Every level** up to the usual maximum, and [Infinity II and III](#infinity-ii-and-iii), even if Infinity III is turned off for the anvil.
- **Ender Bookshelves** stand where vanilla's bookshelves would, with the same free space in between. The more there are, the more can be picked:

| Ender Bookshelves | Adds | Price in levels | Paid with |
|--:|---|---|---|
| 0 | Common: Sharpness, Protection, Efficiency, ... | 3 + 2 per enchantment level | Lapis Lazuli |
| 4 | Uncommon: Unbreaking, Feather Falling, ... | 6 + 2 per level | Lapis Lazuli |
| 8 | Rare: Fortune, Looting, ... | 10 + 2 per level | Lapis Lazuli |
| 12 | Very rare: Silk Touch, Infinity, Infinity II, ... | 16 + 2 per level | Lapis Lazuli |
| 15 | Curses | 5 | Lapis Lazuli |
| 15 | Treasure: Mending, Frost Walker, Wind Burst | 20 | Enderite Dust |
| 15 | Rarest treasure: Soul Speed, Swift Sneak, Infinity III | 30 | Enderite Dust |

The levels are spent, so Sharpness V costs 13, Mending 20 and Soul Speed III 30. Treasure costs the same for each of its levels, and both treasure prices can be [configured](#configuration). Besides them it takes **1 Lapis Lazuli** per enchantment level, or for treasure **4 Enderite Dust** per level.

#### Discovering enchantments

At first the list is written in the runes of vanilla's enchanting table. Putting an item or book with an enchantment into the table discovers it, and the item isn't used up.

- A discovery unlocks the whole enchantment with **all its levels**.
- Discoveries belong to the **world**, so players collect them together. The table shows how many there are so far.
- Creative players can pick everything, and it can be [turned off](#configuration) altogether.

#### Removing enchantments

The table also takes a single enchantment off an item or an enchanted book: pick it in the list (those on the item are highlighted) and click **Remove** on the level it has. Unlike the [grindstone](https://minecraft.wiki/w/Grindstone) it leaves all the others, and it gives nothing back. It costs **Amethyst Shards** and doesn't need any shelves:

| Removed | Amethyst Shards per level | Levels |
|---|--:|--:|
| Common / uncommon / rare / very rare | 1 / 2 / 3 / 4 | none |
| Treasure / rarest treasure | 6 / 8 | none |
| Curses, which vanilla can't remove at all (needs all 15 shelves) | 32 | 15 |

The table drops whatever breaks it, explosions, the Wither and the Ender Dragon don't destroy it, and the item survives lava and explosions. Craft it on its own to **get the Dragon Egg back**; everything else in it is lost. A [Dragon Pet](#dragon-pet) can lay new eggs.

## Advancements

The mod has a tab of its own on the advancement screen, which leads through what there is to do. As in vanilla, it only shows what is up to two steps ahead. An indented one follows the one above it. ★ marks the harder goals, ★★ the challenges, which also reward 100 experience.

| Advancement | How to get it |
|---|---|
| **Stronger Than Iron** | Get a Steel Ingot |
| &nbsp;&nbsp;&nbsp;&nbsp;└ **Opposites Attract** | Hold a Magnet and let the drops come to you |
| &nbsp;&nbsp;&nbsp;&nbsp;└ **Stop! Hammer Time** | Get a hammer and mine nine blocks at once |
| **Yellowcake** | Find Raw Uranium. Careful what you make of it |
| &nbsp;&nbsp;&nbsp;&nbsp;└ **Hot to the Touch** | Catch Radiation. Milk helps |
| &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;└ **Half-Life in a Bottle** | Brew a Uranium Ingot into an Awkward Potion |
| &nbsp;&nbsp;&nbsp;&nbsp;└ **Weapons Grade** | Get a uranium tool and share the Radiation |
| &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;└ **Walking Reactor** ★ | Wear full uranium armor. You are immune, monsters nearby aren't |
| &nbsp;&nbsp;&nbsp;&nbsp;└ **The Nuclear Option** ★ | Give a Nuke a redstone signal. Don't stay to watch |
| **Quick Learner** | Get an emerald tool or armor piece and gain more experience |
| **Sharp Edges** | Get Obsidian Shards |
| &nbsp;&nbsp;&nbsp;&nbsp;└ **Something Extra in the Quiver** | Hit with an Obsidian, Diamond or Emerald Arrow |
| &nbsp;&nbsp;&nbsp;&nbsp;└ **Behind a Black Wall** | Get an Obsidian Shield. It even stops magic |
| **Pressure Makes Diamonds** | Get a Hardened Diamond |
| &nbsp;&nbsp;&nbsp;&nbsp;└ **Harder Than Hard** ★ | Wear full Hardened Diamond armor |
| **The Floor Is Lava** | Netherite likes it hot. Really hot. |
| &nbsp;&nbsp;&nbsp;&nbsp;└ **Forged in Fire** ★ | Wear full Molten armor. Whoever hits you burns |
| &nbsp;&nbsp;&nbsp;&nbsp;└ **Incubation Period** | A Dragon Egg just needs a warm place to lie on |
| &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;└ **They Grow Up So Fast** | Your dragon grows up. Chorus Fruit speeds it up |
| &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;└ **Bad Breath** | Hold a bottle up to your dragon |
| &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;└ **Dressed to Kill** | Give your dragon armor |
| &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;└ **Circle of Life** ★ | Serve your dragon an apple, then give it a seat |
| **Out of This World** | Get an Enderite Ingot |
| &nbsp;&nbsp;&nbsp;&nbsp;└ **The End of the Line** ★★ | Wear full Enderite armor. Fire can't touch you then |
| &nbsp;&nbsp;&nbsp;&nbsp;└ **Bottomless** | Get a bucket which never runs dry |
| &nbsp;&nbsp;&nbsp;&nbsp;└ **Wingspan** | Get Dragon Wings |
| &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;└ **Frequent Flyer** ★ | Give an Elytra the wings, then take off |
| &nbsp;&nbsp;&nbsp;&nbsp;└ **Forbidden Knowledge** ★ | Give a Dragon Egg a table to float over |
| &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;└ **Shelf Awareness** | Use the table with 15 Ender Bookshelves around it |
| &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;└ **Lost in Translation** | Put something enchanted into the table to learn from it |
| &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;└ **Walking Encyclopedia** ★★ | Discover every enchantment there is |
| &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;└ **Second Thoughts** | Pay with Amethyst Shards to take an enchantment off |
| &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;└ **Curse Breaker** ★ | Remove a curse, which takes all the bookshelves |
| **Saving for Later** | Put a Tome on a lectern and store experience in it |
| &nbsp;&nbsp;&nbsp;&nbsp;└ **Cloud Storage** | Store experience in an Ender Tome, out of death's reach |

## Recipes

Animated pictures cycle through the materials or items which use the same recipe.

### Materials

| Result | Ingredients | Recipe<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; |
|---|---|:-:|
| **2 Steel Chunks** | Raw iron, coal or charcoal | <img src="docs/images/recipes/steel_chunk_from_raw_iron.gif" width="268" alt="Recipe: 2 Steel Chunks"> |
| **Steel Chunk** | Iron nuggets, coal or charcoal | <img src="docs/images/recipes/steel_chunk_from_nuggets.gif" width="268" alt="Recipe: Steel Chunk"> |
| **Steel Ingot** | Steel Chunk<br>**Blast furnace only** | <img src="docs/images/recipes/steel_ingot.png" width="196" alt="Recipe: Steel Ingot"> |
| **Hardened Diamond** | 1 diamond, 4 obsidian, 4 diamond shards | <img src="docs/images/recipes/hardened_diamond.png" width="268" alt="Recipe: Hardened Diamond"> |
| **Enderite Ingot** | Enderite Dust, Steel Ingot | <img src="docs/images/recipes/enderite_ingot.png" width="268" alt="Recipe: Enderite Ingot"> |
| **Enderite Leather** | Enderite Dust, leather | <img src="docs/images/recipes/enderite_leather.png" width="268" alt="Recipe: Enderite Leather"> |
| **Uranium Ingot** | Raw Uranium<br>Furnace or blast furnace | <img src="docs/images/recipes/uranium_ingot.png" width="196" alt="Recipe: Uranium Ingot"> |
| **9 Obsidian Shards** | Obsidian (shapeless) | <img src="docs/images/recipes/obsidian_shards.png" width="268" alt="Recipe: 9 Obsidian Shards"> |
| **Crying Obsidian** | Obsidian Shards, obsidian | <img src="docs/images/recipes/crying_obsidian.png" width="268" alt="Recipe: Crying Obsidian"> |
| **2 Enderite Upgrade Templates** | Enderite Upgrade Template, end stone, netherite ingot | <img src="docs/images/recipes/template_copy.png" width="268" alt="Recipe: 2 Enderite Upgrade Templates"> |
| **Storage blocks, ingots and gems** | 9 of the smaller item: blocks of Steel, Hardened Diamond, Enderite, Uranium and Raw Uranium, Uranium Ingot, diamond, emerald, obsidian | <img src="docs/images/recipes/compact.gif" width="268" alt="Recipe: Storage blocks, ingots and gems"> |
| **And back again** | 1 of the bigger item gives 9 of the smaller one (shapeless) | <img src="docs/images/recipes/split.gif" width="268" alt="Recipe: And back again"> |

### Molten Ingot

The Molten Ingot isn't crafted, you heat a Netherite Ingot in lava:

<img src="docs/images/recipes/lava_process.png" width="332" alt="A Netherite Ingot heats up in lava in three stages until it is a Molten Ingot">

1. **Throw** a Netherite Ingot into lava (drop it, don't place it in a furnace).
2. Leave it there while it heats up. This takes 15 seconds, and it can't be picked up in the meantime.
3. Once it is molten, pick it up.

If it leaves the lava before it is done, it cools down to a Netherite Ingot again.

### Smithing table

| Result | Template, base, addition | Recipe<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; |
|---|---|:-:|
| **Molten tools and armor** | Netherite Upgrade, diamond tool or armor (including the Diamond Hammer and animal armor), Molten Ingot | <img src="docs/images/recipes/smithing_molten.gif" width="268" alt="Smithing recipes for Molten gear"> |
| **Uranium tools and armor** | No template, Steel tool or armor (including the Steel Hammer and animal armor), Uranium Ingot | <img src="docs/images/recipes/smithing_uranium.gif" width="268" alt="Smithing recipes for Uranium gear"> |
| **Steel Wolf Armor** | No template, Wolf Armor, Steel Ingot | <img src="docs/images/recipes/smithing_steel_wolf_armor.png" width="268" alt="Smithing recipe for the Steel Wolf Armor"> |
| **Netherite Hammer and Dragon Armor** | Netherite Upgrade, Diamond Hammer or Diamond Dragon Armor, netherite ingot | <img src="docs/images/recipes/smithing_netherite.gif" width="268" alt="Smithing recipes for Netherite gear"> |
| **Enderite tools and armor** | Enderite Upgrade, netherite tool or armor (including the Netherite Hammer and animal armor), Enderite Ingot | <img src="docs/images/recipes/smithing_enderite.gif" width="268" alt="Smithing recipes for Enderite gear"> |
| **Enderite Elytra** | Enderite Upgrade, Elytra, Dragon Wings | <img src="docs/images/recipes/smithing_enderite_elytra.png" width="268" alt="Smithing recipe for the Enderite Elytra"> |

### Tools and armor

Steel, Emerald, Hardened Diamond and Obsidian gear is crafted in the vanilla shapes.

| Pickaxe<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | Axe<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | Shovel<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; |
|:-:|:-:|:-:|
| <img src="docs/images/recipes/shape_pickaxe.gif" width="228" alt="Recipe: pickaxe"> | <img src="docs/images/recipes/shape_axe.gif" width="228" alt="Recipe: axe"> | <img src="docs/images/recipes/shape_shovel.gif" width="228" alt="Recipe: shovel"> |

| Hoe<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | Sword<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | Spear<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; |
|:-:|:-:|:-:|
| <img src="docs/images/recipes/shape_hoe.gif" width="228" alt="Recipe: hoe"> | <img src="docs/images/recipes/shape_sword.gif" width="228" alt="Recipe: sword"> | <img src="docs/images/recipes/shape_spear.gif" width="228" alt="Recipe: spear"> |

| Helmet<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | Chestplate<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; |
|:-:|:-:|
| <img src="docs/images/recipes/shape_helmet.gif" width="228" alt="Recipe: helmet"> | <img src="docs/images/recipes/shape_chestplate.gif" width="228" alt="Recipe: chestplate"> |

| Leggings<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | Boots<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; |
|:-:|:-:|
| <img src="docs/images/recipes/shape_leggings.gif" width="228" alt="Recipe: leggings"> | <img src="docs/images/recipes/shape_boots.gif" width="228" alt="Recipe: boots"> |

| Horse armor<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | Nautilus armor<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; | Dragon armor<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; |
|:-:|:-:|:-:|
| <img src="docs/images/recipes/shape_horse_armor.gif" width="228" alt="Recipe: horse armor"> | <img src="docs/images/recipes/shape_nautilus_armor.gif" width="228" alt="Recipe: nautilus armor"> | <img src="docs/images/recipes/shape_dragon_armor.gif" width="228" alt="Recipe: dragon armor"> |

Horse armor uses the shape of vanilla's leather horse armor, nautilus armor is crafted around a Nautilus Shell and dragon armor around a bottle of Dragon's Breath. Vanilla's diamond and netherite animal armor, which some upgrades start from, is found as loot.

### Hammers

The same shape for planks, cobblestone, copper, iron, gold, diamonds, Steel, Emerald, Hardened Diamond and Obsidian.

<img src="docs/images/recipes/hammer.gif" width="268" alt="Recipe: hammers">

### Special gear

| Result | Ingredients | Recipe<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; |
|---|---|:-:|
| **Nuke** | TNT, Block of Uranium | <img src="docs/images/recipes/nuke.png" width="268" alt="Recipe: Nuke"> |
| **Magnet** | Redstone, Steel Ingots | <img src="docs/images/recipes/magnet.png" width="268" alt="Recipe: Magnet"> |
| **Dragon Wings** | Enderite Ingots, Enderite Leather, dragon's breath, phantom membranes | <img src="docs/images/recipes/dragon_wings.png" width="268" alt="Recipe: Dragon Wings"> |
| **Ender Bucket** | Enderite Ingots, ender pearl<br>A filled one on its own empties it (shapeless) | <img src="docs/images/recipes/ender_bucket.png" width="268" alt="Recipe: Ender Bucket"> |
| **Tome** | Book, emeralds, lapis lazuli | <img src="docs/images/recipes/tome.png" width="268" alt="Recipe: Tome"> |
| **Ender Tome** | Empty Tome, Enderite Leather, eyes of ender, Obsidian Shards | <img src="docs/images/recipes/ender_tome.png" width="268" alt="Recipe: Ender Tome"> |
| **Advanced Enchanting Table** | Dragon Egg, Molten Ingots, enchanting table, Blocks of Enderite | <img src="docs/images/recipes/advanced_enchanting_table.png" width="268" alt="Recipe: Advanced Enchanting Table"> |
| **Dragon Egg** | The Advanced Enchanting Table on its own (shapeless) | <img src="docs/images/recipes/dragon_egg_back.png" width="268" alt="Recipe: Dragon Egg"> |
| **Ender Bookshelf** | Purpur Blocks, empty Tomes | <img src="docs/images/recipes/ender_bookshelf.png" width="268" alt="Recipe: Ender Bookshelf"> |
| **Chiseled Ender Bookshelf** | Purpur Blocks, Purpur Slabs | <img src="docs/images/recipes/chiseled_ender_bookshelf.png" width="268" alt="Recipe: Chiseled Ender Bookshelf"> |
| **Shulker Backpack** | Enderite Leather, shulker boxes, Enderite Ingots, eye of ender | <img src="docs/images/recipes/shulker_backpack.png" width="268" alt="Recipe: Shulker Backpack"> |
| **Enderite Chest** | Steel Ingots, Enderite Ingot, chest | <img src="docs/images/recipes/enderite_chest.png" width="268" alt="Recipe: Enderite Chest"> |
| **Enderite Chest Upgrade** | Steel Ingots, Enderite Ingot | <img src="docs/images/recipes/enderite_chest_upgrade.png" width="268" alt="Recipe: Enderite Chest Upgrade"> |
| **Steel Anvil** | Blocks of Steel, Steel Ingots | <img src="docs/images/recipes/steel_anvil.png" width="268" alt="Recipe: Steel Anvil"> |
| **Enderite Anvil** | Steel Anvil, Enderite Ingots | <img src="docs/images/recipes/enderite_anvil.png" width="268" alt="Recipe: Enderite Anvil"> |
| **Enderite Bow** | Enderite Ingots, string | <img src="docs/images/recipes/enderite_bow.png" width="268" alt="Recipe: Enderite Bow"> |
| **Obsidian, Diamond and Emerald Arrows** | The matching shard, stick, feather (makes 4) | <img src="docs/images/recipes/arrows.gif" width="268" alt="Recipe: Arrows"> |
| **Obsidian Shield** | Obsidian, netherite ingot | <img src="docs/images/recipes/obsidian_shield.png" width="268" alt="Recipe: Obsidian Shield"> |
| **Decorated Obsidian Shield** | Obsidian Shield, any banner (shapeless) | <img src="docs/images/recipes/decorated_shield.png" width="268" alt="Recipe: Decorated Obsidian Shield"> |
| **Dragon's Apple** | Enderite Dust, Obsidian Shards, apple | <img src="docs/images/recipes/dragons_apple.png" width="268" alt="Recipe: Dragon's Apple"> |
| **Improvised Reactor** | Coal or charcoal, Uranium Ingot, water bucket | <img src="docs/images/recipes/improvised_reactor.gif" width="268" alt="Recipe: Improvised Reactor"> |

## Configuration

The settings can be changed in game with the **Config** button in the mod list, or in `config/oresandtools-common.toml`. On a server, the gameplay follows the server's file.

| Setting | Default | Description |
|---|--:|---|
| `impro_reactor_burn_time` | 204800 | Burn time of the Improvised Reactor in ticks |
| `nuke_radius` | 24 | Size of the crater of a [Nuke](#nuke) in blocks, from 8 to 48 |
| `nuke_scorch_multiplier` | 2.0 | How many times as far as the crater a Nuke kills what grows, from 1 to 3 |
| `nuke_block_damage` | true | Whether a Nuke destroys and scorches blocks |
| `nuke_fallout_duration` | 3600 | How long the place of a Nuke stays radioactive, in ticks, 0 turns it off |
| `radiation_damage_interval` | 100 | Ticks between the damage of Radiation, on every level |
| `radiation_level_1_damage` | 3 | Damage of Radiation I each time (2 = one heart) |
| `radiation_level_1_duration` | 1200 | How long Radiation I lasts after the last contact, in ticks |
| `radiation_level_2_after` | 100 | Contact in ticks after which you get Radiation II |
| `radiation_level_2_damage` | 6 | Damage of Radiation II each time |
| `radiation_level_2_duration` | 2400 | How long Radiation II lasts, in ticks |
| `radiation_level_3_after` | 400 | Contact in ticks after which you get Radiation III |
| `radiation_level_3_damage` | 12 | Damage of Radiation III each time |
| `radiation_level_3_duration` | 4800 | How long Radiation III lasts, in ticks |
| `radiation_aura_range` | 3 | How far in blocks full uranium armor irradiates monsters, 0 turns it off |
| `dragon_pet_hatch_time` | 12000 | How long a Dragon Egg takes to hatch, in ticks |
| `dragon_pet_growth_time` | 72000 | How long a hatchling takes to grow up, in ticks |
| `dragon_pet_egg_time` | 72000 | How long after a Dragon's Apple the egg is ready, in ticks |
| `dragon_pet_breath_cooldown` | 24000 | Ticks between two bottles of Dragon's Breath |
| `magnet_range` | 5 | How far in blocks a held Magnet pulls items to you, 0 turns it off |
| `emerald_arrow_xp_multiplier` | 2.0 | How much more experience a mob drops when an Emerald Arrow kills it, 1 turns it off |
| `emerald_tool_xp_bonus` | 0.25 | Share of extra experience from kills and mining with emerald tools and weapons |
| `emerald_set_xp_bonus` | 0.25 | Share of extra experience from kills and mining in full Emerald armor |
| `advanced_enchanting_discovery` | true | The Advanced Enchanting Table only offers [discovered](#discovering-enchantments) enchantments |
| `advanced_enchanting_treasure_levels` | 20 | Levels the Advanced Enchanting Table takes for each level of a treasure enchantment |
| `advanced_enchanting_rarest_treasure_levels` | 30 | The same for Soul Speed, Swift Sneak and Infinity III |
| `advanced_enchanting_curse_removal_levels` | 15 | Levels it takes to remove a curse |
| `disable_anvil_infinity_3` | false | Stops the anvil from making Infinity III, see [Infinity II and III](#infinity-ii-and-iii) |
| `disable_set_bonuses` | false | Turns off the armor set bonuses |
| `molten_damage_reflect_percentage` | 0.25 | Share of damage the Molten set reflects |
| `molten_fire_reflect_duration` | 50 | How long attackers burn, in ticks (Molten set) |
| `disable_molten_fire_aspect` | false | Molten tools no longer set undead on fire |
| `molten_fire_aspect_duration` | 50 | How long undead burn after a hit, in ticks |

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

The ore textures are generated from existing textures with `python3 tools/generate_textures.py`. The pictures in this README are drawn from the textures and recipe files with `python3 tools/generate_readme_images.py`, so run it again after changing recipes. Both scripts need [Pillow](https://pypi.org/project/pillow/) and a Gradle build beforehand, so that the Minecraft files are downloaded.

## Credits

Made by **The Don**. License: MIT.

The pictures contain textures from Minecraft, which belong to Mojang.
