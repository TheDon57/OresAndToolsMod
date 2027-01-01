package de.thedon.oresandtools.entity;

import de.thedon.oresandtools.OresAndToolsMod;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    private static final DeferredRegister.Entities ENTITY_TYPES = DeferredRegister.createEntities(OresAndToolsMod.MOD_ID);

    /* The arrows are named like their items, which is how an arrow knows what to drop */
    public static final DeferredHolder<EntityType<?>, EntityType<ShardArrow>> OBSIDIAN_ARROW = arrow("obsidian_arrow");
    public static final DeferredHolder<EntityType<?>, EntityType<ShardArrow>> DIAMOND_ARROW = arrow("diamond_arrow");
    public static final DeferredHolder<EntityType<?>, EntityType<ShardArrow>> EMERALD_ARROW = arrow("emerald_arrow");

    // The dimensions are those of a grown one, which fits through a gap of 2x2 blocks
    public static final DeferredHolder<EntityType<?>, EntityType<DragonPet>> DRAGON_PET =
            ENTITY_TYPES.registerEntityType("dragon_pet", DragonPet::new, MobCategory.CREATURE, builder -> builder
                    .sized(1.4F, 1.5F)
                    .eyeHeight(1.3F)
                    .fireImmune()
                    .clientTrackingRange(10));

    // The same properties as vanilla's primed TNT
    public static final DeferredHolder<EntityType<?>, EntityType<PrimedNuke>> PRIMED_NUKE =
            ENTITY_TYPES.registerEntityType("primed_nuke", PrimedNuke::new, MobCategory.MISC, builder -> builder
                    .noLootTable()
                    .fireImmune()
                    .sized(0.98F, 0.98F)
                    .eyeHeight(0.15F)
                    .clientTrackingRange(10)
                    .updateInterval(10));

    private ModEntities() {
    }

    // The same properties as vanilla's arrows
    private static DeferredHolder<EntityType<?>, EntityType<ShardArrow>> arrow(String name) {
        return ENTITY_TYPES.registerEntityType(name, ShardArrow::new, MobCategory.MISC, builder -> builder
                .noLootTable()
                .sized(0.5F, 0.5F)
                .eyeHeight(0.13F)
                .clientTrackingRange(4)
                .updateInterval(20));
    }

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
