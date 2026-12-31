package de.thedon.oresandtools.item;

import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import de.thedon.oresandtools.OresAndToolsMod;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Unit;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModDataComponents {
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, OresAndToolsMod.MOD_ID);

    /* On a magnet which has been switched off */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>> MAGNET_OFF = COMPONENTS.registerComponentType(
            "magnet_off", builder -> builder.persistent(Unit.CODEC).networkSynchronized(Unit.STREAM_CODEC));

    /* The experience points in a tome, absent while it is empty */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> STORED_EXPERIENCE = COMPONENTS.registerComponentType(
            "stored_experience", builder -> builder.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));

    /* On the spawn egg of a dragon pet hatchling */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>> HATCHLING = COMPONENTS.registerComponentType(
            "hatchling", builder -> builder.persistent(Unit.CODEC).networkSynchronized(Unit.STREAM_CODEC));

    public static void register(IEventBus eventBus) {
        COMPONENTS.register(eventBus);
    }
}
