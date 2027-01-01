package de.thedon.oresandtools.datagen;

import de.thedon.oresandtools.item.equipment.ModTrimMaterials;
import de.thedon.oresandtools.item.fuel.ModFuels;
import de.thedon.oresandtools.worldgen.ModBiomeModifiers;
import de.thedon.oresandtools.worldgen.ModConfiguredFeatures;
import de.thedon.oresandtools.worldgen.ModExtraOres;
import de.thedon.oresandtools.worldgen.VanillaOreOverrides;
import de.thedon.oresandtools.worldgen.ModPlacedFeatures;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.advancements.AdvancementProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;
import java.util.Set;

/** The datapack registry entries, split into the two layers the game loads them in. */
public class ModDatapackProvider {
    public static final RegistrySetBuilder WORLD = new RegistrySetBuilder()
            .add(Registries.TRIM_MATERIAL, ModTrimMaterials::bootstrap)
            .add(Registries.FEATURE, context -> {
                ModConfiguredFeatures.bootstrap(context);
                VanillaOreOverrides.bootstrap(context);
                ModExtraOres.bootstrapFeatures(context);
            })
            .add(Registries.PLACED_FEATURE, context -> {
                ModPlacedFeatures.bootstrap(context);
                ModExtraOres.bootstrapPlacedFeatures(context);
            })
            .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, context -> {
                ModBiomeModifiers.bootstrap(context);
                ModExtraOres.bootstrapBiomeModifiers(context);
            });

    public static final RegistrySetBuilder RELOADABLE = new RegistrySetBuilder()
            .add(Registries.CONTEXT_INT_PROVIDER, ModFuels::bootstrap)
            .add(Registries.LOOT_TABLE, new LootTableProvider(Set.of(),
                    List.of(new LootTableProvider.SubProviderEntry(ModBlockLootTableProvider::new, LootContextParamSets.BLOCK))))
            .add(ModRecipeProvider.create())
            .add(Registries.ADVANCEMENT, new AdvancementProvider(List.of(ModAdvancements::new)));
}
