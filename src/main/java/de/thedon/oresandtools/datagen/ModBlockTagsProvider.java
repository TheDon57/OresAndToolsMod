package de.thedon.oresandtools.datagen;

import net.minecraft.tags.BlockItemTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import de.thedon.oresandtools.block.ModOres;
import de.thedon.oresandtools.block.OreHost;
import de.thedon.oresandtools.block.OreMineral;
import net.minecraft.tags.TagKey;
import de.thedon.oresandtools.OresAndToolsMod;
import de.thedon.oresandtools.block.ModBlocks;
import de.thedon.oresandtools.util.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;
import net.neoforged.neoforge.common.Tags;

public class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, OresAndToolsMod.MOD_ID);
    }

    @Override
    protected void addTags(@NotNull HolderLookup.Provider provider) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(key(ModBlocks.HARDENED_DIAMOND_BLOCK.get()))
                .add(key(ModBlocks.STEEL_BLOCK.get()))
                .add(key(ModBlocks.URANIUM_BLOCK.get()))
                .add(key(ModBlocks.RAW_URANIUM_BLOCK.get()))
                .add(key(ModBlocks.ENDERITE_BLOCK.get()))
                .add(key(ModBlocks.MOLTEN_BLOCK.get()))
                .add(key(ModBlocks.ENDERITE_CHEST.get()))
                .add(key(ModBlocks.STEEL_ANVIL.get()))
                .add(key(ModBlocks.CHIPPED_STEEL_ANVIL.get()))
                .add(key(ModBlocks.DAMAGED_STEEL_ANVIL.get()))
                .add(key(ModBlocks.ENDERITE_ANVIL.get()))
                .add(key(ModBlocks.ENDERITE_ORE.get()))
                .add(key(ModBlocks.DEEPSLATE_ENDERITE_ORE.get()))
                .add(key(ModBlocks.ENDSTONE_ENDERITE_ORE.get()))
                .add(key(ModBlocks.OBSIDIAN_ORE.get()))
                .add(key(ModBlocks.DEEPSLATE_OBSIDIAN_ORE.get()))
                .add(key(ModBlocks.XP_ORE.get()))
                .add(key(ModBlocks.DEEPSLATE_XP_ORE.get()))
                .add(key(ModBlocks.URANIUM_ORE.get()))
                .add(key(ModBlocks.DEEPSLATE_URANIUM_ORE.get()))
                .add(key(ModBlocks.QUARTZ_ORE.get()))
                .add(key(ModBlocks.DEEPSLATE_QUARTZ_ORE.get()));

        tag(BlockTags.MINEABLE_WITH_SHOVEL);

        tag(Tags.BlockItems.ORES_QUARTZ.block())
                .add(key(ModBlocks.QUARTZ_ORE.get()))
                .add(key(ModBlocks.DEEPSLATE_QUARTZ_ORE.get()));

        // Lets other mods recognise the mod's own minerals as ores
        tag(Tags.BlockItems.ORES.block())
                .addTag(ModTags.Blocks.ENDERITE_ORES)
                .addTag(ModTags.Blocks.OBSIDIAN_ORES)
                .addTag(ModTags.Blocks.XP_ORES)
                .addTag(ModTags.Blocks.URANIUM_ORES);

        tag(ModTags.Blocks.ENDERITE_ORES)
                .add(key(ModBlocks.ENDSTONE_ENDERITE_ORE.get()))
                .add(key(ModBlocks.ENDERITE_ORE.get()))
                .add(key(ModBlocks.DEEPSLATE_ENDERITE_ORE.get()));

        tag(ModTags.Blocks.OBSIDIAN_ORES)
                .add(key(ModBlocks.OBSIDIAN_ORE.get()))
                .add(key(ModBlocks.DEEPSLATE_OBSIDIAN_ORE.get()));

        tag(ModTags.Blocks.XP_ORES)
                .add(key(ModBlocks.XP_ORE.get()))
                .add(key(ModBlocks.DEEPSLATE_XP_ORE.get()));

        tag(ModTags.Blocks.URANIUM_ORES)
                .add(key(ModBlocks.URANIUM_ORE.get()))
                .add(key(ModBlocks.DEEPSLATE_URANIUM_ORE.get()));

        tag(BlockTags.NEEDS_DIAMOND_TOOL)
                .add(key(ModBlocks.MOLTEN_BLOCK.get()))
                .add(key(ModBlocks.HARDENED_DIAMOND_BLOCK.get()))
                .add(key(ModBlocks.ENDERITE_BLOCK.get()))
                .add(key(ModBlocks.ENDERITE_CHEST.get()))
                .add(key(ModBlocks.ENDERITE_ORE.get()))
                .add(key(ModBlocks.DEEPSLATE_ENDERITE_ORE.get()))
                .add(key(ModBlocks.ENDSTONE_ENDERITE_ORE.get()))
                .add(key(ModBlocks.OBSIDIAN_ORE.get()))
                .add(key(ModBlocks.DEEPSLATE_OBSIDIAN_ORE.get()));

        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(key(ModBlocks.ADVANCED_ENCHANTING_TABLE.get()))
                .add(key(ModBlocks.ENDER_BOOKSHELF.get()))
                .add(key(ModBlocks.CHISELED_ENDER_BOOKSHELF.get()));
        tag(BlockTags.DRAGON_IMMUNE)
                .add(key(ModBlocks.ADVANCED_ENCHANTING_TABLE.get()));
        tag(BlockTags.WITHER_IMMUNE)
                .add(key(ModBlocks.ADVANCED_ENCHANTING_TABLE.get()));
        tag(BlockTags.ENCHANTMENT_POWER_PROVIDER)
                .add(key(ModBlocks.ENDER_BOOKSHELF.get()));

        tag(BlockTags.NEEDS_IRON_TOOL)
                .add(key(ModBlocks.STEEL_BLOCK.get()))
                .add(key(ModBlocks.URANIUM_BLOCK.get()))
                .add(key(ModBlocks.RAW_URANIUM_BLOCK.get()))
                .add(key(ModBlocks.URANIUM_ORE.get()))
                .add(key(ModBlocks.DEEPSLATE_URANIUM_ORE.get()))
                .add(key(ModBlocks.DEEPSLATE_XP_ORE.get()));

        tag(BlockTags.NEEDS_STONE_TOOL)
                .add(key(ModBlocks.XP_ORE.get()));

        tag(ModTags.Blocks.NEEDS_STEEL_TOOL)
                .addTag(BlockTags.NEEDS_IRON_TOOL);
        tag(ModTags.Blocks.INCORRECT_FOR_STEEL_TOOL)
                .addTag(BlockTags.INCORRECT_FOR_IRON_TOOL)
                .remove(ModTags.Blocks.NEEDS_STEEL_TOOL);

        // Mines what steel does, the material it is made from
        tag(ModTags.Blocks.INCORRECT_FOR_URANIUM_TOOL)
                .addTag(BlockTags.INCORRECT_FOR_IRON_TOOL);

        tag(ModTags.Blocks.NEEDS_EMERALD_TOOL)
                .addTag(BlockTags.NEEDS_DIAMOND_TOOL);
        tag(ModTags.Blocks.INCORRECT_FOR_EMERALD_TOOL)
                .addTag(BlockTags.INCORRECT_FOR_DIAMOND_TOOL)
                .remove(ModTags.Blocks.NEEDS_EMERALD_TOOL);

        tag(ModTags.Blocks.NEEDS_MOLTEN_TOOL)
                .addTag(BlockTags.NEEDS_DIAMOND_TOOL);
        tag(ModTags.Blocks.INCORRECT_FOR_MOLTEN_TOOL)
                .addTag(BlockTags.INCORRECT_FOR_DIAMOND_TOOL)
                .remove(ModTags.Blocks.NEEDS_MOLTEN_TOOL);

        tag(ModTags.Blocks.NEEDS_HARDENED_DIAMOND_TOOL)
                .addTag(BlockTags.NEEDS_DIAMOND_TOOL);
        tag(ModTags.Blocks.INCORRECT_FOR_H_DIAMOND_TOOL)
                .addTag(BlockTags.INCORRECT_FOR_DIAMOND_TOOL)
                .remove(ModTags.Blocks.NEEDS_HARDENED_DIAMOND_TOOL);

        tag(ModTags.Blocks.NEEDS_OBSIDIAN_TOOL)
                .addTag(BlockTags.NEEDS_IRON_TOOL);
        tag(ModTags.Blocks.INCORRECT_FOR_OBSIDIAN_TOOL)
                .addTag(BlockTags.INCORRECT_FOR_IRON_TOOL)
                .remove(ModTags.Blocks.NEEDS_OBSIDIAN_TOOL);

        tag(ModTags.Blocks.NEEDS_ENDERITE_TOOL)
                .addTag(BlockTags.NEEDS_DIAMOND_TOOL);
        tag(ModTags.Blocks.INCORRECT_FOR_ENDERITE_TOOL)
                .addTag(BlockTags.INCORRECT_FOR_DIAMOND_TOOL)
                .remove(ModTags.Blocks.NEEDS_ENDERITE_TOOL);

        ModOres.variants().forEach(this::addOreTags);

        tag(BlockTags.BEACON_BASE_BLOCKS)
                .add(key(ModBlocks.STEEL_BLOCK.get()))
                .add(key(ModBlocks.URANIUM_BLOCK.get()))
                .add(key(ModBlocks.HARDENED_DIAMOND_BLOCK.get()))
                .add(key(ModBlocks.ENDERITE_BLOCK.get()))
                .add(key(ModBlocks.MOLTEN_BLOCK.get()));
    }

    private void addOreTags(ModOres.Variant ore) {
        ResourceKey<Block> key = key(ore.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(key);

        // The same tools as for the stone ore. Nether gold ore needs no particular one.
        boolean netherGold = ore.host().isNether() && ore.mineral() == OreMineral.GOLD;
        switch (ore.mineral()) {
            case IRON, COPPER, LAPIS, XP -> tag(BlockTags.NEEDS_STONE_TOOL).add(key);
            case REDSTONE, DIAMOND, EMERALD, URANIUM -> tag(BlockTags.NEEDS_IRON_TOOL).add(key);
            case GOLD -> {
                if (!netherGold) {
                    tag(BlockTags.NEEDS_IRON_TOOL).add(key);
                }
            }
            case OBSIDIAN, ENDERITE -> tag(BlockTags.NEEDS_DIAMOND_TOOL).add(key);
            case COAL, QUARTZ -> {
            }
        }

        tag(oreTag(ore.mineral())).add(key);
        if (ore.host() == OreHost.NETHERRACK) {
            tag(Tags.BlockItems.ORES_IN_GROUND_NETHERRACK.block()).add(key);
        }
    }

    private static TagKey<Block> oreTag(OreMineral mineral) {
        return switch (mineral) {
            case COAL -> BlockItemTags.COAL_ORES.block();
            case IRON -> BlockItemTags.IRON_ORES.block();
            case COPPER -> BlockItemTags.COPPER_ORES.block();
            case GOLD -> BlockItemTags.GOLD_ORES.block();
            case REDSTONE -> BlockItemTags.REDSTONE_ORES.block();
            case LAPIS -> BlockItemTags.LAPIS_ORES.block();
            case DIAMOND -> BlockItemTags.DIAMOND_ORES.block();
            case EMERALD -> BlockItemTags.EMERALD_ORES.block();
            case QUARTZ -> Tags.BlockItems.ORES_QUARTZ.block();
            case OBSIDIAN -> ModTags.Blocks.OBSIDIAN_ORES;
            case XP -> ModTags.Blocks.XP_ORES;
            case URANIUM -> ModTags.Blocks.URANIUM_ORES;
            case ENDERITE -> ModTags.Blocks.ENDERITE_ORES;
        };
    }

    private static ResourceKey<Block> key(Block block) {
        return BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow();
    }
}
