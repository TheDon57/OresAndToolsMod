package de.thedon.oresandtools.item.fuel;

import com.mojang.serialization.MapCodec;
import de.thedon.oresandtools.Config;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;

/** The configured burn time of the improvised reactor. */
public record ReactorBurnTime() implements ContextIntProvider {
    public static final MapCodec<ReactorBurnTime> MAP_CODEC = MapCodec.unit(ReactorBurnTime::new);

    @Override
    public MapCodec<ReactorBurnTime> codec() {
        return MAP_CODEC;
    }

    @Override
    public void validate(ValidationContext context) {
    }

    @Override
    public int getIntUnsafe(LootContext context) {
        return Config.improReactorBurnTime;
    }
}
