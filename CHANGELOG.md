# Changelog

## 3.0.0-26.3

For **Minecraft 26.3** and NeoForge. The changes are since 2.3.0, which was for 26.2.

### Before you update

- **Some settings are reset.** They have new names, and values you set under the old ones are not carried over:
  - `disable_hot_dia_fire_aspect`, `hot_dia_fire_aspect_duration`, `hot_dia_fire_reflect_duration` and `hot_dia_damage_reflect_percentage` are now `molten_*`.
  - `uranium_damage_amount` and `uranium_damage_tickrate` are replaced by the `radiation_*` settings, as uranium now works differently.
- **New ores only generate in newly generated chunks.**
- The mod now **overrides vanilla ore generation files** to place its ores. Other mods or datapacks which change the same files may conflict with it.
- Several tools and armor pieces have **new stats**, see [Balance](#balance).

### New

**World and materials**
- Ores for granite, diorite, andesite, tuff, dripstone, sulfur, cinnabar, netherrack, basalt, blackstone and end stone. Metals drop nuggets and gems drop shards in the Nether.
- Quartz ores in the Overworld.
- Blocks of Uranium, Raw Uranium and Molten.
- A creative tab for all ores.

**Gear**
- Uranium tools and armor, upgraded from steel. The tools irradiate what they hit, the full set protects its wearer and irradiates monsters nearby.
- Spears for all seven sets.
- Horse, nautilus and dragon armor, and Steel Wolf Armor.
- Enderite Elytra with wings like the Ender Dragon's, made with Dragon Wings.
- Obsidian, Diamond and Emerald Arrows.
- Infinity II and III.
- Armor trims in Steel, Uranium, Molten, Hardened Diamond, Enderite and Obsidian.

**Things to use**
- Steel and Enderite Anvils. The Enderite Anvil never wears out and takes on more expensive work.
- Magnet.
- Ender Bucket, which never runs dry.
- Tome and Ender Tome, which store experience.
- Advanced Enchanting Table with Ender Bookshelves: pick the enchantment you want, once somebody in the world has discovered it, or remove one again.
- Nuke, set off by redstone. It digs a very large crater, sets off TNT and other nukes, and leaves fallout behind. Its size and damage can be configured, and its block damage turned off.

**Elsewhere**
- A **dragon pet**, hatched from a Dragon Egg on a Block of Molten. Grown up it fights for you, wears armor, gives Dragon's Breath and lays eggs.
- **Radiation**, a status effect with three levels and its own potions.
- **Advancements** in a tab of their own.
- A second layer of the armor bar for armor points above 20.
- A config screen, and Homepage and Issues links, in the mod list.

### Changes

- Holding a Uranium Ingot gives Radiation instead of dealing damage right away.
- Emerald tools, weapons and armor give more experience.
- Enderite ore is more common, and Enderite Upgrade Smithing Templates are found in half of the End City chests.
- Hammers, the Enderite Bow and the Obsidian Shield can be enchanted.
- Molten tools show flames when they smelt a drop.
- Most explanatory tooltips are gone. The advancements give hints instead.

### Balance

- **Obsidian armor:** toughness 3 → 2, knockback resistance 0.5 → 0.15 per piece.
- **Hardened Diamond:** new recipe (1 diamond, 4 obsidian, 4 diamond shards). Tools have 2500 durability, speed 8.5 and an attack bonus of 3.5; armor is more durable and has a toughness of 2.5.
- **Molten:** tools have 1422 durability, armor is as durable as diamond, and axe and hammer hit like netherite.
- **Enderite:** sword, pickaxe and shovel hit harder.
- **Steel axe:** 9 damage. Every hammer deals 2 more than the axe of its set.
- **Hoes** deal 1 damage, the Enderite Hoe 2.

### Fixes

- The Enderite Chest Upgrade no longer converts both halves of a double chest, or loses custom names.
- Fully drawn shots of the Enderite Bow can be critical hits again.
