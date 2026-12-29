package de.thedon.oresandtools.worldgen;

import de.thedon.oresandtools.block.OreHost;
import de.thedon.oresandtools.block.OreMineral;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.OreFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.BlockReplacement;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.OreFeature;

import java.util.List;

/**
 * Replaces vanilla's ore features, so that its ores also match the material around them.
 * Vein sizes and air exposure are vanilla's, only the targets differ.
 */
public class VanillaOreOverrides {
    public static void bootstrap(BootstrapContext<Feature> context) {
        overworld(context, OreFeatures.ORE_COAL, OreMineral.COAL, 17, 0);
        overworld(context, OreFeatures.ORE_COAL_BURIED, OreMineral.COAL, 17, 0.5f);
        overworld(context, OreFeatures.ORE_IRON, OreMineral.IRON, 9, 0);
        overworld(context, OreFeatures.ORE_IRON_SMALL, OreMineral.IRON, 4, 0);
        overworld(context, OreFeatures.ORE_COPPPER_SMALL, OreMineral.COPPER, 10, 0);
        overworld(context, OreFeatures.ORE_COPPER_LARGE, OreMineral.COPPER, 20, 0);
        overworld(context, OreFeatures.ORE_GOLD, OreMineral.GOLD, 9, 0);
        overworld(context, OreFeatures.ORE_GOLD_BURIED, OreMineral.GOLD, 9, 0.5f);
        overworld(context, OreFeatures.ORE_REDSTONE, OreMineral.REDSTONE, 8, 0);
        overworld(context, OreFeatures.ORE_LAPIS, OreMineral.LAPIS, 7, 0);
        overworld(context, OreFeatures.ORE_LAPIS_BURIED, OreMineral.LAPIS, 7, 1);
        overworld(context, OreFeatures.ORE_DIAMOND_SMALL, OreMineral.DIAMOND, 4, 0.5f);
        overworld(context, OreFeatures.ORE_DIAMOND_MEDIUM, OreMineral.DIAMOND, 8, 0.5f);
        overworld(context, OreFeatures.ORE_DIAMOND_LARGE, OreMineral.DIAMOND, 12, 0.7f);
        overworld(context, OreFeatures.ORE_DIAMOND_BURIED, OreMineral.DIAMOND, 8, 1);
        overworld(context, OreFeatures.ORE_EMERALD, OreMineral.EMERALD, 3, 0);

        nether(context, OreFeatures.ORE_NETHER_GOLD, OreMineral.GOLD, 10);
        nether(context, OreFeatures.ORE_QUARTZ, OreMineral.QUARTZ, 14);
    }

    private static void overworld(BootstrapContext<Feature> context, ResourceKey<Feature> key, OreMineral mineral,
                                  int size, float discardChanceOnAirExposure) {
        context.register(key, new OreFeature(OreTargets.overworld(mineral), size, discardChanceOnAirExposure));
    }

    private static void nether(BootstrapContext<Feature> context, ResourceKey<Feature> key, OreMineral mineral, int size) {
        List<BlockReplacement> targets = OreTargets.nether(mineral);
        context.register(key, new OreFeature(targets, size));
    }

    private VanillaOreOverrides() {
    }
}
