package de.thedon.oresandtools.item;

import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import de.thedon.oresandtools.OresAndToolsMod;
import de.thedon.oresandtools.effect.ModPotions;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import de.thedon.oresandtools.block.ModBlocks;
import de.thedon.oresandtools.block.ModOres;
import de.thedon.oresandtools.block.OreHost;
import de.thedon.oresandtools.block.OreMineral;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.Supplier;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, OresAndToolsMod.MOD_ID);

    public static Supplier<CreativeModeTab> MAIN_TAB = CREATIVE_MODE_TABS.register("oat_main_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + OresAndToolsMod.MOD_ID + ".oat_main_tab"))
            .icon(() -> new ItemStack(ModItems.HARDENED_DIAMOND.get()))
            .displayItems((itemDisplayParameters, output) -> {
                output.accept(ModItems.STEEL_CHUNK);
                output.accept(ModItems.STEEL_INGOT);
                output.accept(ModItems.RAW_URANIUM);
                output.accept(ModItems.URANIUM_INGOT);
                output.accept(ModItems.URANIUM_NUGGET);
                output.accept(ModItems.DIAMOND_SHARD);
                output.accept(ModItems.EMERALD_SHARD);
                output.accept(ModItems.IMPROVISED_REACTOR);
                output.accept(ModItems.HARDENED_DIAMOND);
                output.accept(ModItems.MOLTEN_INGOT);
                output.accept(ModItems.OBSIDIAN_SHARD);
                output.accept(ModItems.ENDERITE_DUST);
                output.accept(ModItems.ENDERITE_INGOT);
                output.accept(ModItems.ENDERITE_UPGRADE_SMITHING_TEMPLATE);
                output.accept(ModItems.ENDERITE_CHEST_UPGRADE);
                output.accept(ModItems.ENDERITE_LEATHER);
                output.accept(ModItems.DRAGON_WINGS);
                output.accept(ModItems.SHULKER_BACKPACK);
                output.accept(ModItems.MAGNET);
                output.accept(ModItems.ENDER_BUCKET);
                output.accept(ModItems.ENDER_WATER_BUCKET);
                output.accept(ModItems.ENDER_LAVA_BUCKET);
                output.accept(ModItems.TOME);
                output.accept(ModItems.ENDER_TOME);
                output.accept(ModItems.DRAGONS_APPLE);
                output.accept(ModItems.DRAGON_PET_HATCHLING_SPAWN_EGG);
                output.accept(ModItems.DRAGON_PET_SPAWN_EGG);
                for (Item bottle : List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION)) {
                    ModPotions.all().forEach(potion -> output.accept(PotionContents.createItemStack(bottle, potion)));
                }

                output.accept(ModBlocks.STEEL_BLOCK);
                output.accept(ModBlocks.URANIUM_BLOCK);
                output.accept(ModBlocks.RAW_URANIUM_BLOCK);
                output.accept(ModBlocks.NUKE);
                output.accept(ModBlocks.HARDENED_DIAMOND_BLOCK);
                output.accept(ModBlocks.ENDERITE_BLOCK);
                output.accept(ModBlocks.MOLTEN_BLOCK);
                output.accept(ModBlocks.ENDERITE_CHEST);
                output.accept(ModBlocks.ADVANCED_ENCHANTING_TABLE);
                output.accept(ModBlocks.ENDER_BOOKSHELF);
                output.accept(ModBlocks.CHISELED_ENDER_BOOKSHELF);
                output.accept(ModBlocks.STEEL_ANVIL);
                output.accept(ModBlocks.CHIPPED_STEEL_ANVIL);
                output.accept(ModBlocks.DAMAGED_STEEL_ANVIL);
                output.accept(ModBlocks.ENDERITE_ANVIL);
            }).build());
    public static Supplier<CreativeModeTab> TOOLS_TAB = CREATIVE_MODE_TABS.register("oat_tools_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + OresAndToolsMod.MOD_ID + ".oat_tools_tab"))
            .withTabsBefore(Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "oat_main_tab"))
            .icon(() -> new ItemStack(ModItems.ENDERITE_PICKAXE.get()))
            .displayItems((itemDisplayParameters, output) -> {
                output.accept(ModItems.STEEL_SHOVEL);
                output.accept(ModItems.STEEL_PICKAXE);
                output.accept(ModItems.STEEL_AXE);
                output.accept(ModItems.STEEL_HOE);
                output.accept(ModItems.STEEL_HAMMER);
                output.accept(ModItems.EMERALD_SHOVEL);
                output.accept(ModItems.EMERALD_PICKAXE);
                output.accept(ModItems.EMERALD_AXE);
                output.accept(ModItems.EMERALD_HOE);
                output.accept(ModItems.EMERALD_HAMMER);
                output.accept(ModItems.URANIUM_SHOVEL);
                output.accept(ModItems.URANIUM_PICKAXE);
                output.accept(ModItems.URANIUM_AXE);
                output.accept(ModItems.URANIUM_HOE);
                output.accept(ModItems.URANIUM_HAMMER);
                output.accept(ModItems.MOLTEN_SHOVEL);
                output.accept(ModItems.MOLTEN_PICKAXE);
                output.accept(ModItems.MOLTEN_AXE);
                output.accept(ModItems.MOLTEN_HOE);
                output.accept(ModItems.MOLTEN_HAMMER);
                output.accept(ModItems.HARDENED_DIAMOND_SHOVEL);
                output.accept(ModItems.HARDENED_DIAMOND_PICKAXE);
                output.accept(ModItems.HARDENED_DIAMOND_AXE);
                output.accept(ModItems.HARDENED_DIAMOND_HOE);
                output.accept(ModItems.HARDENED_DIAMOND_HAMMER);
                output.accept(ModItems.OBSIDIAN_SHOVEL);
                output.accept(ModItems.OBSIDIAN_PICKAXE);
                output.accept(ModItems.OBSIDIAN_AXE);
                output.accept(ModItems.OBSIDIAN_HOE);
                output.accept(ModItems.OBSIDIAN_HAMMER);
                output.accept(ModItems.ENDERITE_SHOVEL);
                output.accept(ModItems.ENDERITE_PICKAXE);
                output.accept(ModItems.ENDERITE_AXE);
                output.accept(ModItems.ENDERITE_HOE);
                output.accept(ModItems.ENDERITE_HAMMER);
                output.accept(ModItems.WOODEN_HAMMER);
                output.accept(ModItems.COPPER_HAMMER);
                output.accept(ModItems.STONE_HAMMER);
                output.accept(ModItems.GOLDEN_HAMMER);
                output.accept(ModItems.IRON_HAMMER);
                output.accept(ModItems.DIAMOND_HAMMER);
                output.accept(ModItems.NETHERITE_HAMMER);
            }).build());
    public static Supplier<CreativeModeTab> COMBAT_TAB = CREATIVE_MODE_TABS.register("oat_combat_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + OresAndToolsMod.MOD_ID + ".oat_combat_tab"))
            .withTabsBefore(Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "oat_main_tab"),
                            Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "oat_tools_tab"))
            .icon(() -> new ItemStack(ModItems.MOLTEN_SWORD.get()))
            .displayItems((itemDisplayParameters, output) -> {
                output.accept(ModItems.STEEL_SWORD);
                output.accept(ModItems.EMERALD_SWORD);
                output.accept(ModItems.URANIUM_SWORD);
                output.accept(ModItems.MOLTEN_SWORD);
                output.accept(ModItems.HARDENED_DIAMOND_SWORD);
                output.accept(ModItems.OBSIDIAN_SWORD);
                output.accept(ModItems.ENDERITE_SWORD);
                output.accept(ModItems.STEEL_SPEAR);
                output.accept(ModItems.EMERALD_SPEAR);
                output.accept(ModItems.URANIUM_SPEAR);
                output.accept(ModItems.MOLTEN_SPEAR);
                output.accept(ModItems.HARDENED_DIAMOND_SPEAR);
                output.accept(ModItems.OBSIDIAN_SPEAR);
                output.accept(ModItems.ENDERITE_SPEAR);
                output.accept(ModItems.STEEL_AXE);
                output.accept(ModItems.EMERALD_AXE);
                output.accept(ModItems.URANIUM_AXE);
                output.accept(ModItems.MOLTEN_AXE);
                output.accept(ModItems.HARDENED_DIAMOND_AXE);
                output.accept(ModItems.OBSIDIAN_AXE);
                output.accept(ModItems.ENDERITE_AXE);
                output.accept(ModItems.STEEL_HAMMER);
                output.accept(ModItems.EMERALD_HAMMER);
                output.accept(ModItems.URANIUM_HAMMER);
                output.accept(ModItems.MOLTEN_HAMMER);
                output.accept(ModItems.HARDENED_DIAMOND_HAMMER);
                output.accept(ModItems.OBSIDIAN_HAMMER);
                output.accept(ModItems.ENDERITE_HAMMER);
                output.accept(ModItems.WOODEN_HAMMER);
                output.accept(ModItems.COPPER_HAMMER);
                output.accept(ModItems.STONE_HAMMER);
                output.accept(ModItems.GOLDEN_HAMMER);
                output.accept(ModItems.IRON_HAMMER);
                output.accept(ModItems.DIAMOND_HAMMER);
                output.accept(ModItems.NETHERITE_HAMMER);
                output.accept(ModItems.ENDERITE_BOW);
                output.accept(ModItems.OBSIDIAN_ARROW);
                output.accept(ModItems.DIAMOND_ARROW);
                output.accept(ModItems.EMERALD_ARROW);
                // Vanilla's tabs stop at Infinity I
                var infinity = itemDisplayParameters.holders().lookupOrThrow(Registries.ENCHANTMENT)
                        .getOrThrow(Enchantments.INFINITY);
                output.accept(EnchantmentHelper.createBook(new EnchantmentInstance(infinity, 2)));
                output.accept(EnchantmentHelper.createBook(new EnchantmentInstance(infinity, 3)));
                output.accept(ModItems.OBSIDIAN_SHIELD);
                output.accept(ModItems.STEEL_HELMET);
                output.accept(ModItems.STEEL_CHESTPLATE);
                output.accept(ModItems.STEEL_LEGGINGS);
                output.accept(ModItems.STEEL_BOOTS);
                output.accept(ModItems.EMERALD_HELMET);
                output.accept(ModItems.EMERALD_CHESTPLATE);
                output.accept(ModItems.EMERALD_LEGGINGS);
                output.accept(ModItems.EMERALD_BOOTS);
                output.accept(ModItems.URANIUM_HELMET);
                output.accept(ModItems.URANIUM_CHESTPLATE);
                output.accept(ModItems.URANIUM_LEGGINGS);
                output.accept(ModItems.URANIUM_BOOTS);
                output.accept(ModItems.MOLTEN_HELMET);
                output.accept(ModItems.MOLTEN_CHESTPLATE);
                output.accept(ModItems.MOLTEN_LEGGINGS);
                output.accept(ModItems.MOLTEN_BOOTS);
                output.accept(ModItems.HARDENED_DIAMOND_HELMET);
                output.accept(ModItems.HARDENED_DIAMOND_CHESTPLATE);
                output.accept(ModItems.HARDENED_DIAMOND_LEGGINGS);
                output.accept(ModItems.HARDENED_DIAMOND_BOOTS);
                output.accept(ModItems.OBSIDIAN_HELMET);
                output.accept(ModItems.OBSIDIAN_CHESTPLATE);
                output.accept(ModItems.OBSIDIAN_LEGGINGS);
                output.accept(ModItems.OBSIDIAN_BOOTS);
                output.accept(ModItems.ENDERITE_HELMET);
                output.accept(ModItems.ENDERITE_CHESTPLATE);
                output.accept(ModItems.ENDERITE_LEGGINGS);
                output.accept(ModItems.ENDERITE_BOOTS);
                output.accept(ModItems.ENDERITE_ELYTRA);
                output.accept(ModItems.STEEL_WOLF_ARMOR);
                output.accept(ModItems.STEEL_HORSE_ARMOR);
                output.accept(ModItems.EMERALD_HORSE_ARMOR);
                output.accept(ModItems.URANIUM_HORSE_ARMOR);
                output.accept(ModItems.MOLTEN_HORSE_ARMOR);
                output.accept(ModItems.HARDENED_DIAMOND_HORSE_ARMOR);
                output.accept(ModItems.OBSIDIAN_HORSE_ARMOR);
                output.accept(ModItems.ENDERITE_HORSE_ARMOR);
                output.accept(ModItems.STEEL_DRAGON_ARMOR);
                output.accept(ModItems.EMERALD_DRAGON_ARMOR);
                output.accept(ModItems.URANIUM_DRAGON_ARMOR);
                output.accept(ModItems.DIAMOND_DRAGON_ARMOR);
                output.accept(ModItems.MOLTEN_DRAGON_ARMOR);
                output.accept(ModItems.HARDENED_DIAMOND_DRAGON_ARMOR);
                output.accept(ModItems.OBSIDIAN_DRAGON_ARMOR);
                output.accept(ModItems.NETHERITE_DRAGON_ARMOR);
                output.accept(ModItems.ENDERITE_DRAGON_ARMOR);
                output.accept(ModItems.STEEL_NAUTILUS_ARMOR);
                output.accept(ModItems.EMERALD_NAUTILUS_ARMOR);
                output.accept(ModItems.URANIUM_NAUTILUS_ARMOR);
                output.accept(ModItems.MOLTEN_NAUTILUS_ARMOR);
                output.accept(ModItems.HARDENED_DIAMOND_NAUTILUS_ARMOR);
                output.accept(ModItems.OBSIDIAN_NAUTILUS_ARMOR);
                output.accept(ModItems.ENDERITE_NAUTILUS_ARMOR);
            }).build());

    public static Supplier<CreativeModeTab> ORES_TAB = CREATIVE_MODE_TABS.register("oat_ores_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + OresAndToolsMod.MOD_ID + ".oat_ores_tab"))
            .withTabsBefore(Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "oat_main_tab"),
                            Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "oat_tools_tab"),
                            Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "oat_combat_tab"))
            .icon(() -> new ItemStack(ModBlocks.ENDERITE_ORE.get()))
            .displayItems((itemDisplayParameters, output) -> addOres(output))
            .build());

    /* Vanilla's order of minerals, followed by the mod's own */
    private static final List<OreMineral> ORE_ORDER = List.of(OreMineral.COAL, OreMineral.IRON, OreMineral.COPPER,
            OreMineral.GOLD, OreMineral.REDSTONE, OreMineral.EMERALD, OreMineral.LAPIS, OreMineral.DIAMOND, OreMineral.QUARTZ,
            OreMineral.XP, OreMineral.URANIUM, OreMineral.OBSIDIAN, OreMineral.ENDERITE);

    /**
     * All ores including vanilla's, sorted by dimension and then by mineral.
     * A row of the creative inventory holds nine items, which the order is made to line up with.
     */
    private static void addOres(CreativeModeTab.Output output) {
        // Overworld: one row per mineral, one column per material
        for (OreMineral mineral : ORE_ORDER) {
            output.accept(ModOres.stone(mineral));
            output.accept(ModOres.deepslate(mineral));
            for (OreHost host : List.of(OreHost.GRANITE, OreHost.DIORITE, OreHost.ANDESITE, OreHost.TUFF,
                    OreHost.DRIPSTONE, OreHost.SULFUR, OreHost.CINNABAR)) {
                output.accept(ModOres.get(host, mineral));
            }
        }

        // Nether: three minerals per row
        for (OreMineral mineral : ORE_ORDER) {
            for (OreHost host : List.of(OreHost.NETHERRACK, OreHost.BASALT, OreHost.BLACKSTONE)) {
                output.accept(ModOres.get(host, mineral));
            }
        }
        output.accept(Blocks.ANCIENT_DEBRIS);

        // The End, filling up the last Nether row
        for (OreMineral mineral : List.of(OreMineral.GOLD, OreMineral.EMERALD, OreMineral.DIAMOND,
                OreMineral.OBSIDIAN, OreMineral.ENDERITE)) {
            output.accept(ModOres.get(OreHost.ENDSTONE, mineral));
        }
    }

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
