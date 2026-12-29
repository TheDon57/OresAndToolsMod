package de.thedon.oresandtools.worldgen;

import net.minecraft.world.level.levelgen.feature.Feature;
import de.thedon.oresandtools.OresAndToolsMod;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;

import java.util.List;

public class ModPlacedFeatures {
    public static final ResourceKey<PlacedFeature> ORE_QUARTZ_PLACED_KEY = registerKey("ore_quartz");
    public static final ResourceKey<PlacedFeature> ORE_OBSIDIAN_LARGE_PLACED_KEY = registerKey("ore_obsidian_large");
    public static final ResourceKey<PlacedFeature> ORE_OBSIDIAN_MIDDLE_PLACED_KEY = registerKey("ore_obsidian_middle");
    public static final ResourceKey<PlacedFeature> ORE_OBSIDIAN_SMALL_PLACED_KEY = registerKey("ore_obsidian_small");
    public static final ResourceKey<PlacedFeature> ORE_URANIUM_LARGE_PLACED_KEY = registerKey("ore_uranium_large");
    public static final ResourceKey<PlacedFeature> ORE_URANIUM_MIDDLE_PLACED_KEY = registerKey("ore_uranium_middle");
    public static final ResourceKey<PlacedFeature> ORE_URANIUM_SMALL_PLACED_KEY = registerKey("ore_uranium_small");
    public static final ResourceKey<PlacedFeature> ORE_ENDERITE_LARGE_PLACED_KEY = registerKey("ore_enderite_large");
    public static final ResourceKey<PlacedFeature> ORE_ENDERITE_MIDDLE_PLACED_KEY = registerKey("ore_enderite_middle");
    public static final ResourceKey<PlacedFeature> ORE_ENDERITE_SMALL_PLACED_KEY = registerKey("ore_enderite_small");
    public static final ResourceKey<PlacedFeature> ORE_END_ENDERITE_LARGE_PLACED_KEY = registerKey("ore_end_enderite_large");
    public static final ResourceKey<PlacedFeature> ORE_END_ENDERITE_MIDDLE_PLACED_KEY = registerKey("ore_end_enderite_middle");
    public static final ResourceKey<PlacedFeature> ORE_END_ENDERITE_SMALL_PLACED_KEY = registerKey("ore_end_enderite_small");
    public static final ResourceKey<PlacedFeature> ORE_XP_LARGE_PLACED_KEY = registerKey("ore_xp_large");
    public static final ResourceKey<PlacedFeature> ORE_XP_MIDDLE_PLACED_KEY = registerKey("ore_xp_middle");
    public static final ResourceKey<PlacedFeature> ORE_XP_SMALL_PLACED_KEY = registerKey("ore_xp_small");

    public static void bootstrap(BootstrapContext<PlacedFeature> context) {
        var features = context.lookup(Registries.FEATURE);

        register(context, ORE_OBSIDIAN_LARGE_PLACED_KEY, features.getOrThrow(ModConfiguredFeatures.ORE_OBSIDIAN_LARGE_KEY),
                ModOrePlacements.commonOrePlacement(4,
                        HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.aboveBottom(80))));
        register(context, ORE_OBSIDIAN_MIDDLE_PLACED_KEY, features.getOrThrow(ModConfiguredFeatures.ORE_OBSIDIAN_MIDDLE_KEY),
                ModOrePlacements.commonOrePlacement(6,
                        HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.aboveBottom(80))));
        register(context, ORE_OBSIDIAN_SMALL_PLACED_KEY, features.getOrThrow(ModConfiguredFeatures.ORE_OBSIDIAN_SMALL_KEY),
                ModOrePlacements.commonOrePlacement(8,
                        HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.aboveBottom(80))));

        register(context, ORE_URANIUM_LARGE_PLACED_KEY, features.getOrThrow(ModConfiguredFeatures.ORE_URANIUM_LARGE_KEY),
                ModOrePlacements.commonOrePlacement(2,
                        HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.aboveBottom(80))));
        register(context, ORE_URANIUM_MIDDLE_PLACED_KEY, features.getOrThrow(ModConfiguredFeatures.ORE_URANIUM_MIDDLE_KEY),
                ModOrePlacements.commonOrePlacement(3,
                        HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.aboveBottom(80))));
        register(context, ORE_URANIUM_SMALL_PLACED_KEY, features.getOrThrow(ModConfiguredFeatures.ORE_URANIUM_SMALL_KEY),
                ModOrePlacements.commonOrePlacement(3,
                        HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.aboveBottom(80))));

        register(context, ORE_ENDERITE_LARGE_PLACED_KEY, features.getOrThrow(ModConfiguredFeatures.ORE_ENDERITE_LARGE_KEY),
                ModOrePlacements.rareOrePlacement(4,
                        HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.aboveBottom(80))));
        register(context, ORE_ENDERITE_MIDDLE_PLACED_KEY, features.getOrThrow(ModConfiguredFeatures.ORE_ENDERITE_MIDDLE_KEY),
                ModOrePlacements.rareOrePlacement(2,
                        HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.aboveBottom(80))));
        register(context, ORE_ENDERITE_SMALL_PLACED_KEY, features.getOrThrow(ModConfiguredFeatures.ORE_ENDERITE_SMALL_KEY),
                ModOrePlacements.commonOrePlacement(1,
                        HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.aboveBottom(80))));

        register(context, ORE_END_ENDERITE_LARGE_PLACED_KEY, features.getOrThrow(ModConfiguredFeatures.ORE_END_ENDERITE_LARGE_KEY),
                ModOrePlacements.commonOrePlacement(2,
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(48), VerticalAnchor.absolute(80))));
        register(context, ORE_END_ENDERITE_MIDDLE_PLACED_KEY, features.getOrThrow(ModConfiguredFeatures.ORE_END_ENDERITE_MIDDLE_KEY),
                ModOrePlacements.commonOrePlacement(3,
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(48), VerticalAnchor.absolute(80))));
        register(context, ORE_END_ENDERITE_SMALL_PLACED_KEY, features.getOrThrow(ModConfiguredFeatures.ORE_END_ENDERITE_SMALL_KEY),
                ModOrePlacements.commonOrePlacement(3,
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(48), VerticalAnchor.absolute(80))));

        register(context, ORE_XP_LARGE_PLACED_KEY, features.getOrThrow(ModConfiguredFeatures.ORE_XP_LARGE_KEY),
                ModOrePlacements.commonOrePlacement(6,
                        HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.absolute(72))));
        register(context, ORE_XP_MIDDLE_PLACED_KEY, features.getOrThrow(ModConfiguredFeatures.ORE_XP_MIDDLE_KEY),
                ModOrePlacements.commonOrePlacement(12,
                        HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-24), VerticalAnchor.absolute(92))));
        register(context, ORE_XP_SMALL_PLACED_KEY, features.getOrThrow(ModConfiguredFeatures.ORE_XP_SMALL_KEY),
                ModOrePlacements.commonOrePlacement(24,
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(80), VerticalAnchor.absolute(292))));

        // Much rarer than in the Nether, spread evenly from the bottom of the world up to sea level
        register(context, ORE_QUARTZ_PLACED_KEY, features.getOrThrow(ModConfiguredFeatures.ORE_QUARTZ_KEY),
                ModOrePlacements.commonOrePlacement(3,
                        HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(64))));

    }

    private static ResourceKey<PlacedFeature> registerKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, name));
    }

    private static void register(BootstrapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key,
                                 Holder<Feature> configuration, List<PlacementModifier> modifiers) {
        context.register(key, new PlacedFeature(configuration, List.copyOf(modifiers)));
    }

    private static void register(BootstrapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key,
                                 Holder<Feature> configuration, PlacementModifier... modifiers) {
        register(context, key, configuration, List.of(modifiers));
    }


}
