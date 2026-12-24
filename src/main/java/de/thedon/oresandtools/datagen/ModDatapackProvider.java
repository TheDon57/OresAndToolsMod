package de.thedon.oresandtools.datagen;

import de.thedon.oresandtools.item.fuel.ModFuels;
import de.thedon.oresandtools.worldgen.ModBiomeModifiers;
import de.thedon.oresandtools.worldgen.ModConfiguredFeatures;
import de.thedon.oresandtools.worldgen.ModPlacedFeatures;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;
import java.util.Set;

/** The datapack registry entries, split into the two layers the game loads them in. */
public class ModDatapackProvider {
    public static final RegistrySetBuilder WORLD = new RegistrySetBuilder()
            .add(Registries.FEATURE, ModConfiguredFeatures::bootstrap)
            .add(Registries.PLACED_FEATURE, ModPlacedFeatures::bootstrap)
            .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ModBiomeModifiers::bootstrap);

    public static final RegistrySetBuilder RELOADABLE = new RegistrySetBuilder()
            .add(Registries.CONTEXT_INT_PROVIDER, ModFuels::bootstrap)
            .add(Registries.LOOT_TABLE, new LootTableProvider(Set.of(),
                    List.of(new LootTableProvider.SubProviderEntry(ModBlockLootTableProvider::new, LootContextParamSets.BLOCK))))
            .add(ModRecipeProvider.create());
}
