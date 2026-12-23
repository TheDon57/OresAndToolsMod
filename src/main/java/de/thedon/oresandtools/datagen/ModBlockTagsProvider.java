package de.thedon.oresandtools.datagen;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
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

public class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, OresAndToolsMod.MOD_ID);
    }

    @Override
    protected void addTags(@NotNull HolderLookup.Provider provider) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(key(ModBlocks.HARDENED_DIAMOND_BLOCK.get()))
                .add(key(ModBlocks.STEEL_BLOCK.get()))
                .add(key(ModBlocks.ENDERITE_BLOCK.get()))
                .add(key(ModBlocks.ENDERITE_CHEST.get()))
                .add(key(ModBlocks.ENDERITE_ORE.get()))
                .add(key(ModBlocks.DEEPSLATE_ENDERITE_ORE.get()))
                .add(key(ModBlocks.ENDSTONE_ENDERITE_ORE.get()))
                .add(key(ModBlocks.OBSIDIAN_ORE.get()))
                .add(key(ModBlocks.DEEPSLATE_OBSIDIAN_ORE.get()))
                .add(key(ModBlocks.XP_ORE.get()))
                .add(key(ModBlocks.DEEPSLATE_XP_ORE.get()))
                .add(key(ModBlocks.URANIUM_ORE.get()))
                .add(key(ModBlocks.DEEPSLATE_URANIUM_ORE.get()));

        tag(BlockTags.MINEABLE_WITH_SHOVEL);

        tag(ModTags.Blocks.ENDERITE_ORES)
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
                .add(key(ModBlocks.HARDENED_DIAMOND_BLOCK.get()))
                .add(key(ModBlocks.ENDERITE_BLOCK.get()))
                .add(key(ModBlocks.ENDERITE_CHEST.get()))
                .add(key(ModBlocks.ENDERITE_ORE.get()))
                .add(key(ModBlocks.DEEPSLATE_ENDERITE_ORE.get()))
                .add(key(ModBlocks.ENDSTONE_ENDERITE_ORE.get()))
                .add(key(ModBlocks.OBSIDIAN_ORE.get()))
                .add(key(ModBlocks.DEEPSLATE_OBSIDIAN_ORE.get()));

        tag(BlockTags.NEEDS_IRON_TOOL)
                .add(key(ModBlocks.STEEL_BLOCK.get()))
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

        tag(BlockTags.BEACON_BASE_BLOCKS)
                .add(key(ModBlocks.STEEL_BLOCK.get()))
                .add(key(ModBlocks.HARDENED_DIAMOND_BLOCK.get()))
                .add(key(ModBlocks.ENDERITE_BLOCK.get()));
    }

    private static ResourceKey<Block> key(Block block) {
        return BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow();
    }
}
