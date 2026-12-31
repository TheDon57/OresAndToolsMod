package de.thedon.oresandtools.datagen;

import net.minecraft.tags.BlockItemTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import de.thedon.oresandtools.block.ModBlocks;
import de.thedon.oresandtools.block.ModOres;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.Tags;
import de.thedon.oresandtools.OresAndToolsMod;
import de.thedon.oresandtools.item.ModItems;
import de.thedon.oresandtools.util.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class ModItemTagsProvider extends ItemTagsProvider {
    public ModItemTagsProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider, OresAndToolsMod.MOD_ID);
    }

    @Override
    protected void addTags(@NotNull HolderLookup.Provider provider) {
        // Vanilla keeps its ore tags for blocks and items in sync
        for (ModOres.Variant ore : ModOres.variants()) {
            TagKey<Item> oreTag = switch (ore.mineral()) {
                case COAL -> BlockItemTags.COAL_ORES.item();
                case IRON -> BlockItemTags.IRON_ORES.item();
                case COPPER -> BlockItemTags.COPPER_ORES.item();
                case GOLD -> BlockItemTags.GOLD_ORES.item();
                case REDSTONE -> BlockItemTags.REDSTONE_ORES.item();
                case LAPIS -> BlockItemTags.LAPIS_ORES.item();
                case DIAMOND -> BlockItemTags.DIAMOND_ORES.item();
                case EMERALD -> BlockItemTags.EMERALD_ORES.item();
                case QUARTZ -> Tags.BlockItems.ORES_QUARTZ.item();
                case OBSIDIAN, XP, URANIUM, ENDERITE -> Tags.BlockItems.ORES.item();
            };
            tag(oreTag).add(key(ore.get().asItem()));
        }

        tag(Tags.BlockItems.ORES_QUARTZ.item())
                .add(key(ModBlocks.QUARTZ_ORE.get().asItem()))
                .add(key(ModBlocks.DEEPSLATE_QUARTZ_ORE.get().asItem()));

        tag(ModTags.Items.DRAGON_APPLE_MATERIALS)
                .add(key(ModItems.ENDERITE_DUST.get()))
                .add(key(ModItems.OBSIDIAN_SHARD.get()))
                .add(key(Items.APPLE));

        // So that the tomes fit into chiseled bookshelves
        tag(ItemTags.BOOKSHELF_BOOKS)
                .add(key(ModItems.TOME.get()))
                .add(key(ModItems.ENDER_TOME.get()));

        tag(ModTags.Items.HARDENED_DIAMOND_MATERIALS)
                .add(key(Items.OBSIDIAN))
                .add(key(Items.DIAMOND));

        tag(ModTags.Items.IMPROVISED_REACTOR_MATERIALS)
                .add(key(Items.COAL))
                .add(key(Items.CHARCOAL))
                .add(key(Items.WATER_BUCKET))
                .add(key(ModItems.URANIUM_INGOT.get()));

        tag(ModTags.Items.OBSIDIAN_SHIELD_MATERIALS)
                .add(key(Items.OBSIDIAN))
                .add(key(Items.NETHERITE_INGOT));

        tag(ModTags.Items.STEEL_CHUNK_MATERIALS)
                .add(key(Items.COAL))
                .add(key(Items.CHARCOAL))
                .add(key(Items.RAW_IRON))
                .add(key(Items.IRON_NUGGET));

        tag(ModTags.Items.ENDERITE_INGOT_MATERIALS)
                .add(key(ModItems.ENDERITE_DUST.get()))
                .add(key(ModItems.STEEL_INGOT.get()));

        tag(ModTags.Items.ENDERITE_LEATHER_MATERIALS)
                .add(key(ModItems.ENDERITE_DUST.get()))
                .add(key(Items.LEATHER));

        tag(ModTags.Items.SHULKER_BACKPACK_MATERIALS)
                .add(key(ModItems.ENDERITE_LEATHER.get()))
                .add(key(ModItems.ENDERITE_INGOT.get()))
                .add(key(Items.SHULKER_BOX))
                .add(key(Items.ENDER_EYE));

        tag(ModTags.Items.ENDERITE_CHEST_MATERIALS)
                .add(key(ModItems.STEEL_INGOT.get()))
                .add(key(ModItems.ENDERITE_INGOT.get()))
                .add(key(Items.CHEST));

        tag(ModTags.Items.ENDERITE_CHEST_UPGRADE_MATERIALS)
                .addTag(ModTags.Items.ENDERITE_CHEST_MATERIALS)
                .remove(key(Items.CHEST));

        tag(ModTags.Items.SMELTING_TOOLS)
                .add(key(ModItems.MOLTEN_AXE.get()))
                .add(key(ModItems.MOLTEN_HOE.get()))
                .add(key(ModItems.MOLTEN_PICKAXE.get()))
                .add(key(ModItems.MOLTEN_SHOVEL.get()))
                .add(key(ModItems.MOLTEN_SWORD.get()))
                .add(key(ModItems.MOLTEN_HAMMER.get()));

        tag(ModTags.Items.IGNITION_ITEMS)
                .add(key(ModItems.MOLTEN_SPEAR.get()))
                .add(key(ModItems.MOLTEN_INGOT.get()))
                .addTag(ModTags.Items.SMELTING_TOOLS);

        tag(ModTags.Items.MOLTEN_ARMOR_SET)
                .add(key(ModItems.MOLTEN_HELMET.get()))
                .add(key(ModItems.MOLTEN_CHESTPLATE.get()))
                .add(key(ModItems.MOLTEN_LEGGINGS.get()))
                .add(key(ModItems.MOLTEN_BOOTS.get()));

        tag(ModTags.Items.ENDERITE_ARMOR_SET)
                .add(key(ModItems.ENDERITE_HELMET.get()))
                .add(key(ModItems.ENDERITE_CHESTPLATE.get()))
                // In the chestplate's place
                .add(key(ModItems.ENDERITE_ELYTRA.get()))
                .add(key(ModItems.ENDERITE_LEGGINGS.get()))
                .add(key(ModItems.ENDERITE_BOOTS.get()));

        tag(ModTags.Items.STEEL_TOOL_MATERIALS)
                .add(key(ModItems.STEEL_INGOT.get()));

        tag(ModTags.Items.URANIUM_TOOL_MATERIALS)
                .add(key(ModItems.URANIUM_INGOT.get()));

        tag(ModTags.Items.EMERALD_ARMOR_SET)
                .add(key(ModItems.EMERALD_HELMET.get()))
                .add(key(ModItems.EMERALD_CHESTPLATE.get()))
                .add(key(ModItems.EMERALD_LEGGINGS.get()))
                .add(key(ModItems.EMERALD_BOOTS.get()));

        tag(ModTags.Items.EMERALD_XP_TOOLS)
                .add(key(ModItems.EMERALD_SHOVEL.get()))
                .add(key(ModItems.EMERALD_PICKAXE.get()))
                .add(key(ModItems.EMERALD_AXE.get()))
                .add(key(ModItems.EMERALD_HOE.get()))
                .add(key(ModItems.EMERALD_HAMMER.get()))
                .add(key(ModItems.EMERALD_SWORD.get()))
                .add(key(ModItems.EMERALD_SPEAR.get()));

        tag(ModTags.Items.URANIUM_ARMOR_SET)
                .add(key(ModItems.URANIUM_HELMET.get()))
                .add(key(ModItems.URANIUM_CHESTPLATE.get()))
                .add(key(ModItems.URANIUM_LEGGINGS.get()))
                .add(key(ModItems.URANIUM_BOOTS.get()));

        tag(ModTags.Items.IRRADIATING_WEAPONS)
                .add(key(ModItems.URANIUM_SPEAR.get()))
                .add(key(ModItems.URANIUM_SHOVEL.get()))
                .add(key(ModItems.URANIUM_PICKAXE.get()))
                .add(key(ModItems.URANIUM_AXE.get()))
                .add(key(ModItems.URANIUM_HOE.get()))
                .add(key(ModItems.URANIUM_HAMMER.get()))
                .add(key(ModItems.URANIUM_SWORD.get()));

        tag(ModTags.Items.EMERALD_TOOL_MATERIALS)
                .add(key(Items.EMERALD));

        tag(ModTags.Items.MOLTEN_TOOL_MATERIALS)
                .add(key(ModItems.MOLTEN_INGOT.get()));

        tag(ModTags.Items.H_DIAMOND_TOOL_MATERIALS)
                .add(key(ModItems.HARDENED_DIAMOND.get()));

        tag(ModTags.Items.OBSIDIAN_TOOL_MATERIALS)
                .add(key(Items.OBSIDIAN));

        tag(ModTags.Items.ENDERITE_TOOL_MATERIALS)
                .add(key(ModItems.ENDERITE_INGOT.get()));

        tag(ItemTags.TRIM_MATERIALS)
                .add(key(ModItems.STEEL_INGOT.get()))
                .add(key(ModItems.URANIUM_INGOT.get()))
                .add(key(ModItems.MOLTEN_INGOT.get()))
                .add(key(ModItems.HARDENED_DIAMOND.get()))
                .add(key(ModItems.ENDERITE_INGOT.get()))
                .add(key(ModItems.OBSIDIAN_SHARD.get()));

        tag(ItemTags.TRIMMABLE_ARMOR)
                .add(key(ModItems.URANIUM_HELMET.get()))
                .add(key(ModItems.URANIUM_CHESTPLATE.get()))
                .add(key(ModItems.URANIUM_LEGGINGS.get()))
                .add(key(ModItems.URANIUM_BOOTS.get()))
                .add(key(ModItems.STEEL_HELMET.get()))
                .add(key(ModItems.STEEL_CHESTPLATE.get()))
                .add(key(ModItems.STEEL_LEGGINGS.get()))
                .add(key(ModItems.STEEL_BOOTS.get()))
                .add(key(ModItems.EMERALD_HELMET.get()))
                .add(key(ModItems.EMERALD_CHESTPLATE.get()))
                .add(key(ModItems.EMERALD_LEGGINGS.get()))
                .add(key(ModItems.EMERALD_BOOTS.get()))
                .add(key(ModItems.MOLTEN_HELMET.get()))
                .add(key(ModItems.MOLTEN_CHESTPLATE.get()))
                .add(key(ModItems.MOLTEN_LEGGINGS.get()))
                .add(key(ModItems.MOLTEN_BOOTS.get()))
                .add(key(ModItems.HARDENED_DIAMOND_HELMET.get()))
                .add(key(ModItems.HARDENED_DIAMOND_CHESTPLATE.get()))
                .add(key(ModItems.HARDENED_DIAMOND_LEGGINGS.get()))
                .add(key(ModItems.HARDENED_DIAMOND_BOOTS.get()))
                .add(key(ModItems.OBSIDIAN_HELMET.get()))
                .add(key(ModItems.OBSIDIAN_CHESTPLATE.get()))
                .add(key(ModItems.OBSIDIAN_LEGGINGS.get()))
                .add(key(ModItems.OBSIDIAN_BOOTS.get()))
                .add(key(ModItems.ENDERITE_HELMET.get()))
                .add(key(ModItems.ENDERITE_CHESTPLATE.get()))
                .add(key(ModItems.ENDERITE_LEGGINGS.get()))
                .add(key(ModItems.ENDERITE_BOOTS.get()));

        tag(ItemTags.SHOVELS)
                .add(key(ModItems.URANIUM_SHOVEL.get()))
                .add(key(ModItems.STEEL_SHOVEL.get()))
                .add(key(ModItems.EMERALD_SHOVEL.get()))
                .add(key(ModItems.MOLTEN_SHOVEL.get()))
                .add(key(ModItems.HARDENED_DIAMOND_SHOVEL.get()))
                .add(key(ModItems.OBSIDIAN_SHOVEL.get()))
                .add(key(ModItems.ENDERITE_SHOVEL.get()));

        tag(ItemTags.PICKAXES)
                .add(key(ModItems.URANIUM_PICKAXE.get()))
                .add(key(ModItems.URANIUM_HAMMER.get()))
                .add(key(ModItems.STEEL_PICKAXE.get()))
                .add(key(ModItems.EMERALD_PICKAXE.get()))
                .add(key(ModItems.MOLTEN_PICKAXE.get()))
                .add(key(ModItems.HARDENED_DIAMOND_PICKAXE.get()))
                .add(key(ModItems.OBSIDIAN_PICKAXE.get()))
                .add(key(ModItems.ENDERITE_PICKAXE.get()))
                // Hammers get the same enchantments as pickaxes
                .add(key(ModItems.WOODEN_HAMMER.get()))
                .add(key(ModItems.COPPER_HAMMER.get()))
                .add(key(ModItems.STONE_HAMMER.get()))
                .add(key(ModItems.GOLDEN_HAMMER.get()))
                .add(key(ModItems.IRON_HAMMER.get()))
                .add(key(ModItems.DIAMOND_HAMMER.get()))
                .add(key(ModItems.NETHERITE_HAMMER.get()))
                .add(key(ModItems.STEEL_HAMMER.get()))
                .add(key(ModItems.EMERALD_HAMMER.get()))
                .add(key(ModItems.MOLTEN_HAMMER.get()))
                .add(key(ModItems.HARDENED_DIAMOND_HAMMER.get()))
                .add(key(ModItems.OBSIDIAN_HAMMER.get()))
                .add(key(ModItems.ENDERITE_HAMMER.get()));

        tag(ItemTags.AXES)
                .add(key(ModItems.URANIUM_AXE.get()))
                .add(key(ModItems.STEEL_AXE.get()))
                .add(key(ModItems.EMERALD_AXE.get()))
                .add(key(ModItems.MOLTEN_AXE.get()))
                .add(key(ModItems.HARDENED_DIAMOND_AXE.get()))
                .add(key(ModItems.OBSIDIAN_AXE.get()))
                .add(key(ModItems.ENDERITE_AXE.get()));

        tag(ItemTags.HOES)
                .add(key(ModItems.URANIUM_HOE.get()))
                .add(key(ModItems.STEEL_HOE.get()))
                .add(key(ModItems.EMERALD_HOE.get()))
                .add(key(ModItems.MOLTEN_HOE.get()))
                .add(key(ModItems.HARDENED_DIAMOND_HOE.get()))
                .add(key(ModItems.OBSIDIAN_HOE.get()))
                .add(key(ModItems.ENDERITE_HOE.get()));

        tag(ItemTags.CAULDRON_CAN_REMOVE_DYE)
                .add(key(ModItems.STEEL_WOLF_ARMOR.get()));

        tag(ItemTags.SPEARS)
                .add(key(ModItems.STEEL_SPEAR.get()))
                .add(key(ModItems.EMERALD_SPEAR.get()))
                .add(key(ModItems.URANIUM_SPEAR.get()))
                .add(key(ModItems.MOLTEN_SPEAR.get()))
                .add(key(ModItems.HARDENED_DIAMOND_SPEAR.get()))
                .add(key(ModItems.OBSIDIAN_SPEAR.get()))
                .add(key(ModItems.ENDERITE_SPEAR.get()));

        tag(ItemTags.SWORDS)
                .add(key(ModItems.URANIUM_SWORD.get()))
                .add(key(ModItems.STEEL_SWORD.get()))
                .add(key(ModItems.EMERALD_SWORD.get()))
                .add(key(ModItems.MOLTEN_SWORD.get()))
                .add(key(ModItems.HARDENED_DIAMOND_SWORD.get()))
                .add(key(ModItems.OBSIDIAN_SWORD.get()))
                .add(key(ModItems.ENDERITE_SWORD.get()));

        tag(ItemTags.HEAD_ARMOR)
                .add(key(ModItems.URANIUM_HELMET.get()))
                .add(key(ModItems.STEEL_HELMET.get()))
                .add(key(ModItems.EMERALD_HELMET.get()))
                .add(key(ModItems.MOLTEN_HELMET.get()))
                .add(key(ModItems.HARDENED_DIAMOND_HELMET.get()))
                .add(key(ModItems.OBSIDIAN_HELMET.get()))
                .add(key(ModItems.ENDERITE_HELMET.get()));

        tag(ItemTags.CHEST_ARMOR)
                .add(key(ModItems.URANIUM_CHESTPLATE.get()))
                .add(key(ModItems.STEEL_CHESTPLATE.get()))
                .add(key(ModItems.EMERALD_CHESTPLATE.get()))
                .add(key(ModItems.MOLTEN_CHESTPLATE.get()))
                .add(key(ModItems.HARDENED_DIAMOND_CHESTPLATE.get()))
                .add(key(ModItems.OBSIDIAN_CHESTPLATE.get()))
                .add(key(ModItems.ENDERITE_CHESTPLATE.get()));

        tag(ItemTags.LEG_ARMOR)
                .add(key(ModItems.URANIUM_LEGGINGS.get()))
                .add(key(ModItems.STEEL_LEGGINGS.get()))
                .add(key(ModItems.EMERALD_LEGGINGS.get()))
                .add(key(ModItems.MOLTEN_LEGGINGS.get()))
                .add(key(ModItems.HARDENED_DIAMOND_LEGGINGS.get()))
                .add(key(ModItems.OBSIDIAN_LEGGINGS.get()))
                .add(key(ModItems.ENDERITE_LEGGINGS.get()));

        tag(ItemTags.FOOT_ARMOR)
                .add(key(ModItems.URANIUM_BOOTS.get()))
                .add(key(ModItems.STEEL_BOOTS.get()))
                .add(key(ModItems.EMERALD_BOOTS.get()))
                .add(key(ModItems.MOLTEN_BOOTS.get()))
                .add(key(ModItems.HARDENED_DIAMOND_BOOTS.get()))
                .add(key(ModItems.OBSIDIAN_BOOTS.get()))
                .add(key(ModItems.ENDERITE_BOOTS.get()));

        // Lets them be put on a lectern
        tag(ItemTags.LECTERN_BOOKS)
                .add(key(ModItems.TOME.get()))
                .add(key(ModItems.ENDER_TOME.get()));

        tag(ModTags.Items.INFINITY_2_ARROWS)
                .add(key(ModItems.OBSIDIAN_ARROW.get()))
                .add(key(ModItems.DIAMOND_ARROW.get()))
                .add(key(Items.SPECTRAL_ARROW));

        // What bows and crossbows accept
        tag(ItemTags.ARROWS)
                .add(key(ModItems.OBSIDIAN_ARROW.get()))
                .add(key(ModItems.DIAMOND_ARROW.get()))
                .add(key(ModItems.EMERALD_ARROW.get()));

        tag(ItemTags.BOW_ENCHANTABLE)
                .add(key(ModItems.ENDERITE_BOW.get()));

        // Like vanilla's Elytra it takes Unbreaking and Mending, but no armor enchantments
        tag(ItemTags.EQUIPPABLE_ENCHANTABLE)
                .add(key(ModItems.ENDERITE_ELYTRA.get()));

        tag(ItemTags.DURABILITY_ENCHANTABLE)
                .add(key(ModItems.ENDERITE_ELYTRA.get()))
                .add(key(ModItems.ENDERITE_BOW.get()))
                .add(key(ModItems.OBSIDIAN_SHIELD.get()));

        tag(ItemTags.BEACON_PAYMENT_ITEMS)
                .add(key(ModItems.STEEL_INGOT.get()))
                .add(key(ModItems.HARDENED_DIAMOND.get()))
                .add(key(ModItems.ENDERITE_INGOT.get()));
    }

    private static ResourceKey<Item> key(Item item) {
        return BuiltInRegistries.ITEM.getResourceKey(item).orElseThrow();
    }
}
