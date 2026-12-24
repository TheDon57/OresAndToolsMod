package de.thedon.oresandtools.item.fuel;

import com.mojang.serialization.MapCodec;
import de.thedon.oresandtools.OresAndToolsMod;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.predicates.LootPredicates;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConditionalValue;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModFuels {
    private static final DeferredRegister<MapCodec<? extends ContextIntProvider>> PROVIDER_TYPES =
            DeferredRegister.create(Registries.CONTEXT_INT_PROVIDER_TYPE, OresAndToolsMod.MOD_ID);

    public static final ResourceKey<ContextIntProvider> IMPROVISED_REACTOR_TIME = ResourceKey.create(
            Registries.CONTEXT_INT_PROVIDER, Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "cooking/time_improvised_reactor"));

    static {
        PROVIDER_TYPES.register("reactor_burn_time", () -> ReactorBurnTime.MAP_CODEC);
    }

    public static void register(IEventBus eventBus) {
        PROVIDER_TYPES.register(eventBus);
    }

    public static void bootstrap(BootstrapContext<ContextIntProvider> context) {
        var predicates = context.lookup(Registries.PREDICATE);
        var numbers = context.lookup(Registries.CONTEXT_INT_PROVIDER);
        // Like vanilla fuels: smokers and blast furnaces burn it twice as fast
        var divisor = new ConditionalValue(predicates.getOrThrow(LootPredicates.FAST_FURNACE),
                numbers.getOrThrow(ContextIntProviders.COOKING_FAST_BURN_TIME_REDUCTION_FACTOR),
                numbers.getOrThrow(ContextIntProviders.COOKING_NORMAL_BURN_TIME_REDUCTION_FACTOR));
        context.register(IMPROVISED_REACTOR_TIME,
                ContextIntProviders.div(Holder.direct(new ReactorBurnTime()), Holder.direct(divisor)).value());
    }
}
