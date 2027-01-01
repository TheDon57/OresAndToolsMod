package de.thedon.oresandtools.effect;

import de.thedon.oresandtools.OresAndToolsMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

/** The potions of Radiation, which vanilla turns into splash and lingering potions and tipped arrows as well. */
public class ModPotions {
    public static final DeferredRegister<Potion> POTIONS =
            DeferredRegister.create(Registries.POTION, OresAndToolsMod.MOD_ID);

    public static final DeferredHolder<Potion, Potion> RADIATION = register("radiation", 600, 0);
    public static final DeferredHolder<Potion, Potion> LONG_RADIATION = register("long_radiation", 1200, 0);
    /* Like vanilla's strong Poison: about as much damage in less time */
    public static final DeferredHolder<Potion, Potion> STRONG_RADIATION = register("strong_radiation", 300, 1);

    public static List<DeferredHolder<Potion, Potion>> all() {
        return List.of(RADIATION, LONG_RADIATION, STRONG_RADIATION);
    }

    private static DeferredHolder<Potion, Potion> register(String id, int duration, int amplifier) {
        // The name is the end of the translation keys, which all three variants share
        return POTIONS.register(id, () -> new Potion(OresAndToolsMod.MOD_ID + ".radiation",
                new MobEffectInstance(ModEffects.RADIATION, duration, amplifier)));
    }

    public static void register(IEventBus eventBus) {
        POTIONS.register(eventBus);
    }
}
