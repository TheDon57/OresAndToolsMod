package de.thedon.oresandtools.datagen;

import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import java.util.Set;
import de.thedon.oresandtools.OresAndToolsMod;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = OresAndToolsMod.MOD_ID)
public class DataGenerators {
    @SubscribeEvent
    public static void gatherClientData(GatherDataEvent.Client event) {
        gather(event);
    }

    @SubscribeEvent
    public static void gatherServerData(GatherDataEvent.Server event) {
        gather(event);
    }

    private static void gather(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getWorldLookupProvider();
        DatapackBuiltinEntriesProvider worldEntries = DatapackBuiltinEntriesProvider.forWorldLayer(
                packOutput, "Ores and Tools world registries", lookupProvider, ModDatapackProvider.WORLD,
                // The vanilla ore features are replaced to add the ore variants
                Set.of(OresAndToolsMod.MOD_ID, Identifier.DEFAULT_NAMESPACE));
        generator.addProvider(true, worldEntries);
        generator.addProvider(true, DatapackBuiltinEntriesProvider.forReloadableLayer(
                packOutput, "Ores and Tools reloadable registries", worldEntries.getRegistryProvider(),
                event.getReloadableLookupProvider(), ModDatapackProvider.RELOADABLE,
                // Smithing upgrades and crying obsidian are saved in the minecraft namespace
                Set.of(OresAndToolsMod.MOD_ID, Identifier.DEFAULT_NAMESPACE)));

        generator.addProvider(true, new ModBlockTagsProvider(packOutput, lookupProvider));
        generator.addProvider(true, new ModItemTagsProvider(packOutput, lookupProvider));
        generator.addProvider(true, new ModModelProvider(packOutput));
        generator.addProvider(true, new ModGlobalLootModifierProvider(packOutput, event.getReloadableLookupProvider()));
    }
}
