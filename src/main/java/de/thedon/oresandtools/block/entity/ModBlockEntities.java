package de.thedon.oresandtools.block.entity;

import de.thedon.oresandtools.OresAndToolsMod;
import de.thedon.oresandtools.block.ModBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, OresAndToolsMod.MOD_ID);

    public static final Supplier<BlockEntityType<EnderiteChestBlockEntity>> ENDERITE_CHEST =
            BLOCK_ENTITIES.register("enderite_chest", () -> new BlockEntityType<>(
                    EnderiteChestBlockEntity::new, ModBlocks.ENDERITE_CHEST.get()));

    public static final Supplier<BlockEntityType<AdvancedEnchantingTableBlockEntity>> ADVANCED_ENCHANTING_TABLE =
            BLOCK_ENTITIES.register("advanced_enchanting_table", () -> new BlockEntityType<>(
                    AdvancedEnchantingTableBlockEntity::new, ModBlocks.ADVANCED_ENCHANTING_TABLE.get()));

    public static final Supplier<BlockEntityType<HatchingDragonEggBlockEntity>> HATCHING_DRAGON_EGG =
            BLOCK_ENTITIES.register("hatching_dragon_egg", () -> new BlockEntityType<>(
                    HatchingDragonEggBlockEntity::new, ModBlocks.HATCHING_DRAGON_EGG.get()));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
