package de.thedon.oresandtools.item;

import net.minecraft.util.Unit;
import net.minecraft.world.item.SpawnEggItem;
import de.thedon.oresandtools.entity.ModEntities;
import de.thedon.oresandtools.item.equipment.ModTrimMaterials;
import de.thedon.oresandtools.item.fuel.ModFuels;
import de.thedon.oresandtools.OresAndToolsMod;
import de.thedon.oresandtools.item.custom.*;
import de.thedon.oresandtools.item.equipment.ModArmorMaterials;
import de.thedon.oresandtools.util.ModTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(OresAndToolsMod.MOD_ID);

    public static final DeferredItem<Item> STEEL_CHUNK = ITEMS.registerItem("steel_chunk", Item::new);
    public static final DeferredItem<Item> STEEL_INGOT = ITEMS.registerItem("steel_ingot", properties -> new Item(properties.trimMaterial(ModTrimMaterials.STEEL)));
    public static final DeferredItem<Item> HARDENED_DIAMOND = ITEMS.registerItem("hardened_diamond", properties -> new ModItem(properties.trimMaterial(ModTrimMaterials.H_DIAMOND), false));
    public static final DeferredItem<Item> HEATING_INGOT_1 = ITEMS.registerItem("heating_ingot_1",properties -> new Item(properties.fireResistant()));
    public static final DeferredItem<Item> HEATING_INGOT_2 = ITEMS.registerItem("heating_ingot_2",properties -> new Item(properties.fireResistant()));
    public static final DeferredItem<Item> HEATING_INGOT_3 = ITEMS.registerItem("heating_ingot_3",properties -> new Item(properties.fireResistant()));
    public static final DeferredItem<Item> MOLTEN_INGOT = ITEMS.registerItem("molten_ingot", properties -> new Item(properties.fireResistant().trimMaterial(ModTrimMaterials.MOLTEN)));
    public static final DeferredItem<Item> OBSIDIAN_SHARD = ITEMS.registerItem("obsidian_shard", properties -> new Item(properties.trimMaterial(ModTrimMaterials.OBSIDIAN)));
    public static final DeferredItem<Item> DRAGONS_APPLE = ITEMS.registerItem("dragons_apple", properties -> new ModItem(properties.food(ModFoodProperties.DRAGONS_APPLE, ModFoodProperties.DRAGONS_APPLE_EFFECT), true));
    public static final DeferredItem<Item> DRAGON_PET_SPAWN_EGG = ITEMS.registerItem("dragon_pet_spawn_egg", properties -> new SpawnEggItem(properties.spawnEgg(ModEntities.DRAGON_PET.get())));
    public static final DeferredItem<Item> DRAGON_PET_HATCHLING_SPAWN_EGG = ITEMS.registerItem("dragon_pet_hatchling_spawn_egg", properties -> new SpawnEggItem(properties.spawnEgg(ModEntities.DRAGON_PET.get()).component(ModDataComponents.HATCHLING.get(), Unit.INSTANCE)));
    public static final DeferredItem<Item> ENDERITE_DUST = ITEMS.registerItem("enderite_dust",properties -> new Item(properties.fireResistant()));
    public static final DeferredItem<Item> ENDERITE_INGOT = ITEMS.registerItem("enderite_ingot",properties -> new Item(properties.fireResistant().trimMaterial(ModTrimMaterials.ENDERITE)));
    public static final DeferredItem<Item> ENDERITE_UPGRADE_SMITHING_TEMPLATE = ITEMS.registerItem("enderite_upgrade_smithing_template", properties -> ModSmithingTemplateItem.createEnderiteUpgradeTemplate(properties.rarity(Rarity.RARE)));
    public static final DeferredItem<Item> ENDERITE_CHEST_UPGRADE = ITEMS.registerItem("enderite_chest_upgrade", ChestUpgradeItem::new);
    public static final DeferredItem<Item> RAW_URANIUM = ITEMS.registerItem("raw_uranium", properties -> new ModItem(properties, true));
    public static final DeferredItem<Item> URANIUM_INGOT = ITEMS.registerItem("uranium_ingot", properties -> new ModItem(properties.trimMaterial(ModTrimMaterials.URANIUM), true));
    public static final DeferredItem<Item> URANIUM_NUGGET = ITEMS.registerItem("uranium_nugget", properties -> new ModItem(properties, true));
    public static final DeferredItem<Item> DIAMOND_SHARD = ITEMS.registerItem("diamond_shard", Item::new);
    public static final DeferredItem<Item> EMERALD_SHARD = ITEMS.registerItem("emerald_shard", Item::new);
    public static final DeferredItem<Item> IMPROVISED_REACTOR = ITEMS.registerItem("improvised_reactor", properties -> new Item(properties.cookingFuel(ModFuels.IMPROVISED_REACTOR_TIME)));
    public static final DeferredItem<Item> ENDERITE_LEATHER = ITEMS.registerItem("enderite_leather", Item::new);
    public static final DeferredItem<Item> DRAGON_WINGS = ITEMS.registerItem("dragon_wings", properties -> new ModItem(properties.fireResistant().rarity(Rarity.RARE), true));
    public static final DeferredItem<Item> SHULKER_BACKPACK = ITEMS.registerItem("shulker_backpack", properties -> new BackpackItem(properties.fireResistant(), false));

    public static final DeferredItem<Item> MAGNET = ITEMS.registerItem("magnet", MagnetItem::new);

    /* ENDER BUCKETS */
    public static final DeferredItem<Item> ENDER_BUCKET = ITEMS.registerItem("ender_bucket", properties -> new EnderBucketItem(Fluids.EMPTY, properties.stacksTo(1).fireResistant()));
    public static final DeferredItem<Item> ENDER_WATER_BUCKET = ITEMS.registerItem("ender_water_bucket", properties -> new EnderBucketItem(Fluids.WATER, properties.stacksTo(1).fireResistant()));
    public static final DeferredItem<Item> ENDER_LAVA_BUCKET = ITEMS.registerItem("ender_lava_bucket", properties -> new EnderBucketItem(Fluids.LAVA, properties.stacksTo(1).fireResistant()));

    /* DRAGON ARMOR, also in diamond and netherite as vanilla has none for the upgrades to start from */
    public static final DeferredItem<Item> STEEL_DRAGON_ARMOR = ITEMS.registerItem("steel_dragon_armor", properties -> new ModDragonArmorItem(ModArmorMaterials.STEEL, "steel", properties));
    public static final DeferredItem<Item> EMERALD_DRAGON_ARMOR = ITEMS.registerItem("emerald_dragon_armor", properties -> new ModDragonArmorItem(ModArmorMaterials.EMERALD, "emerald", properties));
    public static final DeferredItem<Item> URANIUM_DRAGON_ARMOR = ITEMS.registerItem("uranium_dragon_armor", properties -> new ModDragonArmorItem(ModArmorMaterials.URANIUM, "uranium", properties));
    public static final DeferredItem<Item> DIAMOND_DRAGON_ARMOR = ITEMS.registerItem("diamond_dragon_armor", properties -> new ModDragonArmorItem(ArmorMaterials.DIAMOND, "diamond", properties));
    public static final DeferredItem<Item> MOLTEN_DRAGON_ARMOR = ITEMS.registerItem("molten_dragon_armor", properties -> new ModDragonArmorItem(ModArmorMaterials.MOLTEN, "molten", properties.fireResistant()));
    public static final DeferredItem<Item> HARDENED_DIAMOND_DRAGON_ARMOR = ITEMS.registerItem("hardened_diamond_dragon_armor", properties -> new ModDragonArmorItem(ModArmorMaterials.H_DIAMOND, "hardened_diamond", properties));
    public static final DeferredItem<Item> OBSIDIAN_DRAGON_ARMOR = ITEMS.registerItem("obsidian_dragon_armor", properties -> new ModDragonArmorItem(ModArmorMaterials.OBSIDIAN, "obsidian", properties));
    public static final DeferredItem<Item> NETHERITE_DRAGON_ARMOR = ITEMS.registerItem("netherite_dragon_armor", properties -> new ModDragonArmorItem(ArmorMaterials.NETHERITE, "netherite", properties.fireResistant()));
    public static final DeferredItem<Item> ENDERITE_DRAGON_ARMOR = ITEMS.registerItem("enderite_dragon_armor", properties -> new ModDragonArmorItem(ModArmorMaterials.ENDERITE, "enderite", properties.fireResistant()));

    /* TOMES */
    public static final DeferredItem<Item> TOME = ITEMS.registerItem("tome", TomeItem::new);
    public static final DeferredItem<Item> ENDER_TOME = ITEMS.registerItem("ender_tome", EnderTomeItem::new);

    /* TOOLS */
    public static final DeferredItem<Item> WOODEN_HAMMER = ITEMS.registerItem("wooden_hammer", properties -> new HammerItem(ToolMaterial.WOOD, 8f, -3.7f, properties));
    public static final DeferredItem<Item> COPPER_HAMMER = ITEMS.registerItem("copper_hammer", properties -> new HammerItem(ToolMaterial.COPPER, 9f, -3.7f, properties));
    public static final DeferredItem<Item> STONE_HAMMER = ITEMS.registerItem("stone_hammer", properties -> new HammerItem(ToolMaterial.STONE, 9f, -3.7f, properties));
    public static final DeferredItem<Item> GOLDEN_HAMMER = ITEMS.registerItem("golden_hammer", properties -> new HammerItem(ToolMaterial.GOLD, 8f, -3.7f, properties));
    public static final DeferredItem<Item> IRON_HAMMER = ITEMS.registerItem("iron_hammer", properties -> new HammerItem(ToolMaterial.IRON, 8f, -3.6f, properties));
    public static final DeferredItem<Item> DIAMOND_HAMMER = ITEMS.registerItem("diamond_hammer", properties -> new HammerItem(ToolMaterial.DIAMOND, 7f, -3.5f, properties));
    public static final DeferredItem<Item> NETHERITE_HAMMER = ITEMS.registerItem("netherite_hammer", properties -> new HammerItem(ToolMaterial.NETHERITE, 7f, -3.5f, properties.fireResistant()));
    public static final DeferredItem<Item> STEEL_SHOVEL = ITEMS.registerItem("steel_shovel", properties -> new ModShovelItem(ModToolMaterials.STEEL, properties));
    public static final DeferredItem<Item> STEEL_PICKAXE = ITEMS.registerItem("steel_pickaxe", properties -> new ModPickaxeItem(ModToolMaterials.STEEL, properties));
    public static final DeferredItem<Item> STEEL_AXE = ITEMS.registerItem("steel_axe", properties -> new ModAxeItem(ModToolMaterials.STEEL, 5.5f, -3.1f, properties));
    public static final DeferredItem<Item> STEEL_HOE = ITEMS.registerItem("steel_hoe", properties -> new ModHoeItem(ModToolMaterials.STEEL, -2.5f, -1f, properties));
    public static final DeferredItem<Item> STEEL_HAMMER = ITEMS.registerItem("steel_hammer", properties -> new HammerItem(ModToolMaterials.STEEL, 7.5f, -3.6f, properties));
    public static final DeferredItem<Item> STEEL_SWORD = ITEMS.registerItem("steel_sword", properties -> new ModSwordItem(ModToolMaterials.STEEL, properties));
    public static final DeferredItem<Item> EMERALD_SHOVEL = ITEMS.registerItem("emerald_shovel", properties -> new ModShovelItem(ModToolMaterials.EMERALD, properties, true));
    public static final DeferredItem<Item> EMERALD_PICKAXE = ITEMS.registerItem("emerald_pickaxe", properties -> new ModPickaxeItem(ModToolMaterials.EMERALD, properties, true));
    public static final DeferredItem<Item> EMERALD_AXE = ITEMS.registerItem("emerald_axe", properties -> new ModAxeItem(ModToolMaterials.EMERALD, 5f, -3f, properties, true));
    public static final DeferredItem<Item> EMERALD_HOE = ITEMS.registerItem("emerald_hoe", properties -> new ModHoeItem(ModToolMaterials.EMERALD, -3f, 0f, properties, true));
    public static final DeferredItem<Item> EMERALD_HAMMER = ITEMS.registerItem("emerald_hammer", properties -> new HammerItem(ModToolMaterials.EMERALD, 7f, -3.5f, properties, true));
    public static final DeferredItem<Item> EMERALD_SWORD = ITEMS.registerItem("emerald_sword", properties -> new ModSwordItem(ModToolMaterials.EMERALD, properties, true));
    public static final DeferredItem<Item> MOLTEN_SHOVEL = ITEMS.registerItem("molten_shovel", properties -> new ModShovelItem(ModToolMaterials.MOLTEN, properties.fireResistant(), true));
    public static final DeferredItem<Item> MOLTEN_PICKAXE = ITEMS.registerItem("molten_pickaxe", properties -> new ModPickaxeItem(ModToolMaterials.MOLTEN, properties.fireResistant(), true));
    public static final DeferredItem<Item> MOLTEN_AXE = ITEMS.registerItem("molten_axe", properties -> new ModAxeItem(ModToolMaterials.MOLTEN, 4f, -3f, properties.fireResistant(), true));
    public static final DeferredItem<Item> MOLTEN_HOE = ITEMS.registerItem("molten_hoe", properties -> new ModHoeItem(ModToolMaterials.MOLTEN, -5f, -1f, properties.fireResistant(), true));
    public static final DeferredItem<Item> MOLTEN_HAMMER = ITEMS.registerItem("molten_hammer", properties -> new HammerItem(ModToolMaterials.MOLTEN, 6f, -3.5f, properties.fireResistant(), true));
    public static final DeferredItem<Item> MOLTEN_SWORD = ITEMS.registerItem("molten_sword", properties -> new ModSwordItem(ModToolMaterials.MOLTEN, properties.fireResistant(), true));
    public static final DeferredItem<Item> HARDENED_DIAMOND_SHOVEL = ITEMS.registerItem("hardened_diamond_shovel", properties -> new ModShovelItem(ModToolMaterials.H_DIAMOND, properties));
    public static final DeferredItem<Item> HARDENED_DIAMOND_PICKAXE = ITEMS.registerItem("hardened_diamond_pickaxe", properties -> new ModPickaxeItem(ModToolMaterials.H_DIAMOND, properties));
    public static final DeferredItem<Item> HARDENED_DIAMOND_AXE = ITEMS.registerItem("hardened_diamond_axe", properties -> new ModAxeItem(ModToolMaterials.H_DIAMOND, 5f, -3f, properties));
    public static final DeferredItem<Item> HARDENED_DIAMOND_HOE = ITEMS.registerItem("hardened_diamond_hoe", properties -> new ModHoeItem(ModToolMaterials.H_DIAMOND, -3.5f, 0f, properties));
    public static final DeferredItem<Item> HARDENED_DIAMOND_HAMMER = ITEMS.registerItem("hardened_diamond_hammer", properties -> new HammerItem(ModToolMaterials.H_DIAMOND, 7f, -3.5f, properties));
    public static final DeferredItem<Item> HARDENED_DIAMOND_SWORD = ITEMS.registerItem("hardened_diamond_sword", properties -> new ModSwordItem(ModToolMaterials.H_DIAMOND, properties));
    public static final DeferredItem<Item> OBSIDIAN_SHOVEL = ITEMS.registerItem("obsidian_shovel", properties -> new ModShovelItem(ModToolMaterials.OBSIDIAN, properties));
    public static final DeferredItem<Item> OBSIDIAN_PICKAXE = ITEMS.registerItem("obsidian_pickaxe", properties -> new ModPickaxeItem(ModToolMaterials.OBSIDIAN, properties));
    public static final DeferredItem<Item> OBSIDIAN_AXE = ITEMS.registerItem("obsidian_axe", properties -> new ModAxeItem(ModToolMaterials.OBSIDIAN, 6f, -3.2f, properties));
    public static final DeferredItem<Item> OBSIDIAN_HOE = ITEMS.registerItem("obsidian_hoe", properties -> new ModHoeItem(ModToolMaterials.OBSIDIAN, -2f, -2f, properties));
    public static final DeferredItem<Item> OBSIDIAN_HAMMER = ITEMS.registerItem("obsidian_hammer", properties -> new HammerItem(ModToolMaterials.OBSIDIAN, 8f, -3.7f, properties));
    public static final DeferredItem<Item> OBSIDIAN_SWORD = ITEMS.registerItem("obsidian_sword", properties -> new ModSwordItem(ModToolMaterials.OBSIDIAN, properties));
    public static final DeferredItem<Item> ENDERITE_SHOVEL = ITEMS.registerItem("enderite_shovel", properties -> new ModShovelItem(ModToolMaterials.ENDERITE, properties.fireResistant()));
    public static final DeferredItem<Item> ENDERITE_PICKAXE = ITEMS.registerItem("enderite_pickaxe", properties -> new ModPickaxeItem(ModToolMaterials.ENDERITE, properties.fireResistant()));
    public static final DeferredItem<Item> ENDERITE_AXE = ITEMS.registerItem("enderite_axe", properties -> new ModAxeItem(ModToolMaterials.ENDERITE, 4f, -3f, properties.fireResistant()));
    public static final DeferredItem<Item> ENDERITE_HOE = ITEMS.registerItem("enderite_hoe", properties -> new ModHoeItem(ModToolMaterials.ENDERITE, -5f, 0f, properties.fireResistant()));
    public static final DeferredItem<Item> ENDERITE_HAMMER = ITEMS.registerItem("enderite_hammer", properties -> new HammerItem(ModToolMaterials.ENDERITE, 6f, -3.5f, properties.fireResistant()));
    public static final DeferredItem<Item> ENDERITE_SWORD = ITEMS.registerItem("enderite_sword", properties -> new ModSwordItem(ModToolMaterials.ENDERITE, properties.fireResistant()));
    public static final DeferredItem<Item> URANIUM_SHOVEL = ITEMS.registerItem("uranium_shovel", properties -> new ModShovelItem(ModToolMaterials.URANIUM, properties, true));
    public static final DeferredItem<Item> URANIUM_PICKAXE = ITEMS.registerItem("uranium_pickaxe", properties -> new ModPickaxeItem(ModToolMaterials.URANIUM, properties, true));
    public static final DeferredItem<Item> URANIUM_AXE = ITEMS.registerItem("uranium_axe", properties -> new ModAxeItem(ModToolMaterials.URANIUM, 5f, -3.1f, properties, true));
    public static final DeferredItem<Item> URANIUM_HOE = ITEMS.registerItem("uranium_hoe", properties -> new ModHoeItem(ModToolMaterials.URANIUM, -3f, -1f, properties, true));
    public static final DeferredItem<Item> URANIUM_HAMMER = ITEMS.registerItem("uranium_hammer", properties -> new HammerItem(ModToolMaterials.URANIUM, 7f, -3.6f, properties, true));
    public static final DeferredItem<Item> URANIUM_SWORD = ITEMS.registerItem("uranium_sword", properties -> new ModSwordItem(ModToolMaterials.URANIUM, properties, true));

    /* SPEARS */
    public static final DeferredItem<Item> STEEL_SPEAR = ITEMS.registerItem("steel_spear", properties -> new ModSpearItem(ModToolMaterials.STEEL, ModSpearItem.Timing.IRON, properties));
    public static final DeferredItem<Item> EMERALD_SPEAR = ITEMS.registerItem("emerald_spear", properties -> new ModSpearItem(ModToolMaterials.EMERALD, ModSpearItem.Timing.DIAMOND, properties, true));
    public static final DeferredItem<Item> URANIUM_SPEAR = ITEMS.registerItem("uranium_spear", properties -> new ModSpearItem(ModToolMaterials.URANIUM, ModSpearItem.Timing.DIAMOND, properties, true));
    public static final DeferredItem<Item> MOLTEN_SPEAR = ITEMS.registerItem("molten_spear", properties -> new ModSpearItem(ModToolMaterials.MOLTEN, ModSpearItem.Timing.NETHERITE, properties.fireResistant(), true));
    public static final DeferredItem<Item> HARDENED_DIAMOND_SPEAR = ITEMS.registerItem("hardened_diamond_spear", properties -> new ModSpearItem(ModToolMaterials.H_DIAMOND, ModSpearItem.Timing.DIAMOND, properties));
    public static final DeferredItem<Item> OBSIDIAN_SPEAR = ITEMS.registerItem("obsidian_spear", properties -> new ModSpearItem(ModToolMaterials.OBSIDIAN, ModSpearItem.Timing.IRON, properties));
    public static final DeferredItem<Item> ENDERITE_SPEAR = ITEMS.registerItem("enderite_spear", properties -> new ModSpearItem(ModToolMaterials.ENDERITE, ModSpearItem.Timing.NETHERITE, properties.fireResistant()));

    /* ARMOR */
    public static final DeferredItem<Item> STEEL_HELMET = ITEMS.registerItem("steel_helmet", properties -> new ModArmorItem(ModArmorMaterials.STEEL, ArmorType.HELMET, properties));
    public static final DeferredItem<Item> STEEL_CHESTPLATE = ITEMS.registerItem("steel_chestplate", properties -> new ModArmorItem(ModArmorMaterials.STEEL, ArmorType.CHESTPLATE, properties));
    public static final DeferredItem<Item> STEEL_LEGGINGS = ITEMS.registerItem("steel_leggings", properties -> new ModArmorItem(ModArmorMaterials.STEEL, ArmorType.LEGGINGS, properties));
    public static final DeferredItem<Item> STEEL_BOOTS = ITEMS.registerItem("steel_boots", properties -> new ModArmorItem(ModArmorMaterials.STEEL, ArmorType.BOOTS, properties));
    public static final DeferredItem<Item> EMERALD_HELMET = ITEMS.registerItem("emerald_helmet", properties -> new ModArmorItem(ModArmorMaterials.EMERALD, ArmorType.HELMET, properties, true));
    public static final DeferredItem<Item> EMERALD_CHESTPLATE = ITEMS.registerItem("emerald_chestplate", properties -> new ModArmorItem(ModArmorMaterials.EMERALD, ArmorType.CHESTPLATE, properties, true));
    public static final DeferredItem<Item> EMERALD_LEGGINGS = ITEMS.registerItem("emerald_leggings", properties -> new ModArmorItem(ModArmorMaterials.EMERALD, ArmorType.LEGGINGS, properties, true));
    public static final DeferredItem<Item> EMERALD_BOOTS = ITEMS.registerItem("emerald_boots", properties -> new ModArmorItem(ModArmorMaterials.EMERALD, ArmorType.BOOTS, properties, true));
    public static final DeferredItem<Item> MOLTEN_HELMET = ITEMS.registerItem("molten_helmet", properties -> new ModArmorItem(ModArmorMaterials.MOLTEN, ArmorType.HELMET, properties.fireResistant(), true));
    public static final DeferredItem<Item> MOLTEN_CHESTPLATE = ITEMS.registerItem("molten_chestplate", properties -> new ModArmorItem(ModArmorMaterials.MOLTEN, ArmorType.CHESTPLATE, properties.fireResistant(), true));
    public static final DeferredItem<Item> MOLTEN_LEGGINGS = ITEMS.registerItem("molten_leggings", properties -> new ModArmorItem(ModArmorMaterials.MOLTEN, ArmorType.LEGGINGS, properties.fireResistant(), true));
    public static final DeferredItem<Item> MOLTEN_BOOTS = ITEMS.registerItem("molten_boots", properties -> new ModArmorItem(ModArmorMaterials.MOLTEN, ArmorType.BOOTS, properties.fireResistant(), true));
    public static final DeferredItem<Item> HARDENED_DIAMOND_HELMET = ITEMS.registerItem("hardened_diamond_helmet", properties -> new ModArmorItem(ModArmorMaterials.H_DIAMOND, ArmorType.HELMET, properties));
    public static final DeferredItem<Item> HARDENED_DIAMOND_CHESTPLATE = ITEMS.registerItem("hardened_diamond_chestplate", properties -> new ModArmorItem(ModArmorMaterials.H_DIAMOND, ArmorType.CHESTPLATE, properties));
    public static final DeferredItem<Item> HARDENED_DIAMOND_LEGGINGS = ITEMS.registerItem("hardened_diamond_leggings", properties -> new ModArmorItem(ModArmorMaterials.H_DIAMOND, ArmorType.LEGGINGS, properties));
    public static final DeferredItem<Item> HARDENED_DIAMOND_BOOTS = ITEMS.registerItem("hardened_diamond_boots", properties -> new ModArmorItem(ModArmorMaterials.H_DIAMOND, ArmorType.BOOTS, properties));
    public static final DeferredItem<Item> OBSIDIAN_HELMET = ITEMS.registerItem("obsidian_helmet", properties -> new ModArmorItem(ModArmorMaterials.OBSIDIAN, ArmorType.HELMET, properties));
    public static final DeferredItem<Item> OBSIDIAN_CHESTPLATE = ITEMS.registerItem("obsidian_chestplate", properties -> new ModArmorItem(ModArmorMaterials.OBSIDIAN, ArmorType.CHESTPLATE, properties));
    public static final DeferredItem<Item> OBSIDIAN_LEGGINGS = ITEMS.registerItem("obsidian_leggings", properties -> new ModArmorItem(ModArmorMaterials.OBSIDIAN, ArmorType.LEGGINGS, properties));
    public static final DeferredItem<Item> OBSIDIAN_BOOTS = ITEMS.registerItem("obsidian_boots", properties -> new ModArmorItem(ModArmorMaterials.OBSIDIAN, ArmorType.BOOTS, properties));
    public static final DeferredItem<Item> ENDERITE_HELMET = ITEMS.registerItem("enderite_helmet", properties -> new ModArmorItem(ModArmorMaterials.ENDERITE, ArmorType.HELMET, properties.fireResistant(), true));
    public static final DeferredItem<Item> ENDERITE_CHESTPLATE = ITEMS.registerItem("enderite_chestplate", properties -> new ModArmorItem(ModArmorMaterials.ENDERITE, ArmorType.CHESTPLATE, properties.fireResistant(), true));
    public static final DeferredItem<Item> ENDERITE_LEGGINGS = ITEMS.registerItem("enderite_leggings", properties -> new ModArmorItem(ModArmorMaterials.ENDERITE, ArmorType.LEGGINGS, properties.fireResistant(), true));
    public static final DeferredItem<Item> ENDERITE_BOOTS = ITEMS.registerItem("enderite_boots", properties -> new ModArmorItem(ModArmorMaterials.ENDERITE, ArmorType.BOOTS, properties.fireResistant(), true));
    public static final DeferredItem<Item> ENDERITE_ELYTRA = ITEMS.registerItem("enderite_elytra", properties -> new ModElytraItem(properties.fireResistant()));
    public static final DeferredItem<Item> URANIUM_HELMET = ITEMS.registerItem("uranium_helmet", properties -> new ModArmorItem(ModArmorMaterials.URANIUM, ArmorType.HELMET, properties, true));
    public static final DeferredItem<Item> URANIUM_CHESTPLATE = ITEMS.registerItem("uranium_chestplate", properties -> new ModArmorItem(ModArmorMaterials.URANIUM, ArmorType.CHESTPLATE, properties, true));
    public static final DeferredItem<Item> URANIUM_LEGGINGS = ITEMS.registerItem("uranium_leggings", properties -> new ModArmorItem(ModArmorMaterials.URANIUM, ArmorType.LEGGINGS, properties, true));
    public static final DeferredItem<Item> URANIUM_BOOTS = ITEMS.registerItem("uranium_boots", properties -> new ModArmorItem(ModArmorMaterials.URANIUM, ArmorType.BOOTS, properties, true));

    /* WOLF ARMOR */
    public static final DeferredItem<Item> STEEL_WOLF_ARMOR = ITEMS.registerItem("steel_wolf_armor", properties -> new ModWolfArmorItem(ModArmorMaterials.STEEL_WOLF, properties));

    /* HORSE ARMOR */
    public static final DeferredItem<Item> STEEL_HORSE_ARMOR = ITEMS.registerItem("steel_horse_armor", properties -> new ModHorseArmorItem(ModArmorMaterials.STEEL, properties));
    public static final DeferredItem<Item> EMERALD_HORSE_ARMOR = ITEMS.registerItem("emerald_horse_armor", properties -> new ModHorseArmorItem(ModArmorMaterials.EMERALD, properties));
    public static final DeferredItem<Item> URANIUM_HORSE_ARMOR = ITEMS.registerItem("uranium_horse_armor", properties -> new ModHorseArmorItem(ModArmorMaterials.URANIUM, properties));
    public static final DeferredItem<Item> MOLTEN_HORSE_ARMOR = ITEMS.registerItem("molten_horse_armor", properties -> new ModHorseArmorItem(ModArmorMaterials.MOLTEN, properties.fireResistant()));
    public static final DeferredItem<Item> HARDENED_DIAMOND_HORSE_ARMOR = ITEMS.registerItem("hardened_diamond_horse_armor", properties -> new ModHorseArmorItem(ModArmorMaterials.H_DIAMOND, properties));
    public static final DeferredItem<Item> OBSIDIAN_HORSE_ARMOR = ITEMS.registerItem("obsidian_horse_armor", properties -> new ModHorseArmorItem(ModArmorMaterials.OBSIDIAN, properties));
    public static final DeferredItem<Item> ENDERITE_HORSE_ARMOR = ITEMS.registerItem("enderite_horse_armor", properties -> new ModHorseArmorItem(ModArmorMaterials.ENDERITE, properties.fireResistant()));

    /* NAUTILUS ARMOR */
    public static final DeferredItem<Item> STEEL_NAUTILUS_ARMOR = ITEMS.registerItem("steel_nautilus_armor", properties -> new ModNautilusArmorItem(ModArmorMaterials.STEEL, properties));
    public static final DeferredItem<Item> EMERALD_NAUTILUS_ARMOR = ITEMS.registerItem("emerald_nautilus_armor", properties -> new ModNautilusArmorItem(ModArmorMaterials.EMERALD, properties));
    public static final DeferredItem<Item> URANIUM_NAUTILUS_ARMOR = ITEMS.registerItem("uranium_nautilus_armor", properties -> new ModNautilusArmorItem(ModArmorMaterials.URANIUM, properties));
    public static final DeferredItem<Item> MOLTEN_NAUTILUS_ARMOR = ITEMS.registerItem("molten_nautilus_armor", properties -> new ModNautilusArmorItem(ModArmorMaterials.MOLTEN, properties.fireResistant()));
    public static final DeferredItem<Item> HARDENED_DIAMOND_NAUTILUS_ARMOR = ITEMS.registerItem("hardened_diamond_nautilus_armor", properties -> new ModNautilusArmorItem(ModArmorMaterials.H_DIAMOND, properties));
    public static final DeferredItem<Item> OBSIDIAN_NAUTILUS_ARMOR = ITEMS.registerItem("obsidian_nautilus_armor", properties -> new ModNautilusArmorItem(ModArmorMaterials.OBSIDIAN, properties));
    public static final DeferredItem<Item> ENDERITE_NAUTILUS_ARMOR = ITEMS.registerItem("enderite_nautilus_armor", properties -> new ModNautilusArmorItem(ModArmorMaterials.ENDERITE, properties.fireResistant()));

    /* BOWS */
    public static final DeferredItem<Item> ENDERITE_BOW = ITEMS.registerItem("enderite_bow", properties -> new ModBowItem(ENDERITE_INGOT.get(), 1.1f, 60000, 20, properties.durability(3225).enchantable(ModToolMaterials.ENDERITE.enchantmentValue())));

    /* ARROWS */
    public static final DeferredItem<Item> OBSIDIAN_ARROW = ITEMS.registerItem("obsidian_arrow", properties -> new ModArrowItem(ModEntities.OBSIDIAN_ARROW, properties));
    public static final DeferredItem<Item> DIAMOND_ARROW = ITEMS.registerItem("diamond_arrow", properties -> new ModArrowItem(ModEntities.DIAMOND_ARROW, properties));
    public static final DeferredItem<Item> EMERALD_ARROW = ITEMS.registerItem("emerald_arrow", properties -> new ModArrowItem(ModEntities.EMERALD_ARROW, properties));

    /* SHIELDS */
    public static final DeferredItem<Item> OBSIDIAN_SHIELD = ITEMS.registerItem("obsidian_shield", properties -> new ModShieldItem(1250, ModTags.Items.OBSIDIAN_TOOL_MATERIALS, properties.fireResistant()));


    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
