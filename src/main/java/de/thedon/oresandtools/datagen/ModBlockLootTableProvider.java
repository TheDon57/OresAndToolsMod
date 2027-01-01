package de.thedon.oresandtools.datagen;

import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import de.thedon.oresandtools.block.ModBlocks;
import de.thedon.oresandtools.block.ModOres;
import net.minecraft.world.item.Item;
import de.thedon.oresandtools.item.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.core.component.DataComponents;

public class ModBlockLootTableProvider extends BlockLootSubProvider {
    protected ModBlockLootTableProvider(LootTableSubProvider.Context output) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), output);
    }

    @Override
    protected void generate() {
        /* NORMAL BLOCKS */
        dropSelf(ModBlocks.HARDENED_DIAMOND_BLOCK.get());
        dropSelf(ModBlocks.STEEL_BLOCK.get());
        dropSelf(ModBlocks.STEEL_ANVIL.get());
        dropSelf(ModBlocks.CHIPPED_STEEL_ANVIL.get());
        dropSelf(ModBlocks.DAMAGED_STEEL_ANVIL.get());
        dropSelf(ModBlocks.ENDERITE_ANVIL.get());
        dropSelf(ModBlocks.URANIUM_BLOCK.get());
        dropSelf(ModBlocks.RAW_URANIUM_BLOCK.get());
        dropSelf(ModBlocks.ENDERITE_BLOCK.get());
        dropSelf(ModBlocks.MOLTEN_BLOCK.get());
        dropSelf(ModBlocks.NUKE.get());
        // Without the condition for explosions: the egg in it must not get lost
        add(ModBlocks.ADVANCED_ENCHANTING_TABLE.get(), block -> LootTable.lootTable().withPool(LootPool.lootPool()
                .add(LootItem.lootTableItem(block).apply(CopyComponentsFunction
                        .copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY)
                        .include(DataComponents.CUSTOM_NAME)))));
        // Like vanilla's bookshelves: the books come back without Silk Touch, a chiseled one only survives with it
        add(ModBlocks.ENDER_BOOKSHELF.get(), block -> createSingleItemTableWithSilkTouch(block, ModItems.TOME.get(), ContextIntProviders.exactly(3)));
        dropWhenSilkTouch(ModBlocks.CHISELED_ENDER_BOOKSHELF.get());
        add(ModBlocks.ENDERITE_CHEST.get(), this::createNameableBlockEntityTable);
        add(ModBlocks.HATCHING_DRAGON_EGG.get(), LootTable.lootTable().withPool(LootPool.lootPool()
                .add(LootItem.lootTableItem(Items.DRAGON_EGG))));
        /* ORES */
        add(ModBlocks.ENDERITE_ORE.get(), this::createEnderiteOreDrops);
        add(ModBlocks.DEEPSLATE_ENDERITE_ORE.get(), this::createEnderiteOreDrops);
        add(ModBlocks.ENDSTONE_ENDERITE_ORE.get(), this::createEnderiteOreDrops);
        add(ModBlocks.OBSIDIAN_ORE.get(), this::createObsidianOreDrops);
        add(ModBlocks.DEEPSLATE_OBSIDIAN_ORE.get(), this::createObsidianOreDrops);
        add(ModBlocks.XP_ORE.get(), (pBlock) -> createSingleItemTableWithSilkTouch(pBlock, Items.COBBLESTONE));
        add(ModBlocks.DEEPSLATE_XP_ORE.get(), (pBlock) -> createSingleItemTableWithSilkTouch(pBlock, Items.COBBLED_DEEPSLATE));
        add(ModBlocks.URANIUM_ORE.get(), (pBlock) -> createOreDrop(pBlock, ModItems.RAW_URANIUM.get()));
        add(ModBlocks.DEEPSLATE_URANIUM_ORE.get(), (pBlock) -> createOreDrop(pBlock, ModItems.RAW_URANIUM.get()));
        add(ModBlocks.QUARTZ_ORE.get(), (pBlock) -> createOreDrop(pBlock, Items.QUARTZ));
        add(ModBlocks.DEEPSLATE_QUARTZ_ORE.get(), (pBlock) -> createOreDrop(pBlock, Items.QUARTZ));
        ModOres.variants().forEach(ore -> add(ore.get(), block -> createVariantDrops(ore, block)));
    }

    protected LootTable.Builder createVariantDrops(ModOres.Variant ore, Block block) {
        // In the Nether metals and gems only come in small pieces, like vanilla nether gold ore
        boolean nether = ore.host().isNether();
        return switch (ore.mineral()) {
            case COAL -> createOreDrop(block, Items.COAL);
            case IRON -> nether ? createPieceDrops(block, Items.IRON_NUGGET, 2, 6) : createOreDrop(block, Items.RAW_IRON);
            case COPPER -> nether ? createPieceDrops(block, Items.COPPER_NUGGET, 4, 8) : createCopperOreDrops(block);
            case GOLD -> nether ? createPieceDrops(block, Items.GOLD_NUGGET, 2, 6) : createOreDrop(block, Items.RAW_GOLD);
            case REDSTONE -> createRedstoneOreDrops(block);
            case LAPIS -> createLapisOreDrops(block);
            case DIAMOND -> nether ? createPieceDrops(block, ModItems.DIAMOND_SHARD.get(), 2, 6) : createOreDrop(block, Items.DIAMOND);
            case EMERALD -> nether ? createPieceDrops(block, ModItems.EMERALD_SHARD.get(), 2, 6) : createOreDrop(block, Items.EMERALD);
            case QUARTZ -> createOreDrop(block, Items.QUARTZ);
            case OBSIDIAN -> createObsidianOreDrops(block);
            case XP -> createSingleItemTableWithSilkTouch(block, ore.host().block());
            case URANIUM -> nether ? createPieceDrops(block, ModItems.URANIUM_NUGGET.get(), 2, 6)
                    : createOreDrop(block, ModItems.RAW_URANIUM.get());
            case ENDERITE -> createEnderiteOreDrops(block);
        };
    }

    protected LootTable.Builder createPieceDrops(Block block, Item piece, int min, int max) {
        return createSilkTouchDispatchTable(block, this.applyExplosionDecay(block, LootItem.lootTableItem(piece)
                .apply(SetItemCountFunction.setCount(ContextIntProviders.between(min, max)))
                .apply(ApplyBonusCount.addOreBonusCount(this.enchantments.getOrThrow(Enchantments.FORTUNE)))));
    }

    @Override
    protected @NotNull Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream().map(Holder::value)::iterator;
    }

    protected LootTable.Builder createEnderiteOreDrops(Block block) {
        return createSilkTouchDispatchTable(block,
                this.applyExplosionDecay(block, LootItem.lootTableItem(ModItems.ENDERITE_DUST.get())
                                .apply(SetItemCountFunction.setCount(ContextIntProviders.binomial(3, 0.5F)))
                                .when(LootItemRandomChanceCondition.randomChance(0.25F)))
                        .append(LootItem.lootTableItem(ModItems.ENDERITE_DUST.get())
                                .apply(ApplyBonusCount.addOreBonusCount(this.enchantments.getOrThrow(Enchantments.FORTUNE)))));
    }

    protected LootTable.Builder createObsidianOreDrops(Block block) {
        return createSilkTouchDispatchTable(block, this.applyExplosionDecay(block, LootItem.lootTableItem(
                        ModItems.OBSIDIAN_SHARD.get())
                .apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 5)))
                .apply(ApplyBonusCount.addOreBonusCount(this.enchantments.getOrThrow(Enchantments.FORTUNE)))));
    }
}
