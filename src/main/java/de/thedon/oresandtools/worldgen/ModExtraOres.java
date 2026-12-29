package de.thedon.oresandtools.worldgen;

import de.thedon.oresandtools.OresAndToolsMod;
import de.thedon.oresandtools.block.OreHost;
import de.thedon.oresandtools.block.OreMineral;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.BlockReplacement;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.feature.ScatteredOreFeature;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Ore generation that neither vanilla nor the mod's overworld ores cover: the Nether, the End and dripstone. */
public class ModExtraOres {
    private record Entry(String name, Supplier<Feature> feature, List<PlacementModifier> placement) {
    }

    private static final HeightRangePlacement NETHER_HEIGHT =
            HeightRangePlacement.uniform(VerticalAnchor.aboveBottom(10), VerticalAnchor.belowTop(10));
    private static final HeightRangePlacement LAVA_SEA_HEIGHT =
            HeightRangePlacement.uniform(VerticalAnchor.absolute(10), VerticalAnchor.absolute(45));
    private static final HeightRangePlacement END_HEIGHT =
            HeightRangePlacement.uniform(VerticalAnchor.absolute(48), VerticalAnchor.absolute(80));

    /* The chance that an ore block is left out where it would touch air. Much of the Nether is open space. */
    private static final float HIDDEN = 0.8f;
    private static final float RARE_HIDDEN = 0.9f;

    /* NETHER, gold and quartz come from the replaced vanilla features */
    private static List<Entry> netherOres() {
        return List.of(
                nether("coal", OreMineral.COAL, 10, 12, HIDDEN, NETHER_HEIGHT),
                nether("iron", OreMineral.IRON, 8, 8, HIDDEN, NETHER_HEIGHT),
                nether("copper", OreMineral.COPPER, 8, 8, HIDDEN, NETHER_HEIGHT),
                nether("redstone", OreMineral.REDSTONE, 6, 6, HIDDEN, NETHER_HEIGHT),
                nether("lapis", OreMineral.LAPIS, 4, 5, HIDDEN, NETHER_HEIGHT),
                nether("diamond", OreMineral.DIAMOND, 4, 5, RARE_HIDDEN, NETHER_HEIGHT),
                nether("emerald", OreMineral.EMERALD, 3, 3, RARE_HIDDEN, NETHER_HEIGHT),
                nether("obsidian", OreMineral.OBSIDIAN, 4, 5, HIDDEN, LAVA_SEA_HEIGHT),
                nether("xp", OreMineral.XP, 6, 5, HIDDEN, NETHER_HEIGHT),
                nether("uranium", OreMineral.URANIUM, 2, 3, HIDDEN, NETHER_HEIGHT),
                entry("nether_ore_enderite", () -> new ScatteredOreFeature(OreTargets.nether(OreMineral.ENDERITE), 2, RARE_HIDDEN),
                        CountPlacement.of(2), NETHER_HEIGHT));
    }

    /* THE END, enderite has its own features and stays the most common ore */
    private static List<Entry> endOres() {
        return List.of(
                end("gold", OreMineral.GOLD, 2, 4),
                end("obsidian", OreMineral.OBSIDIAN, 7, 3),
                end("diamond", OreMineral.DIAMOND, 4, 3),
                end("emerald", OreMineral.EMERALD, 3, 3),
                entry("end_ore_ancient_debris", () -> new ScatteredOreFeature(
                                new TagMatchTest(Tags.BlockItems.END_STONES.block()), Blocks.ANCIENT_DEBRIS.defaultBlockState(), 2, 1.0f),
                        CountPlacement.of(1), END_HEIGHT));
    }

    /*
     * Dripstone clusters are placed after the ores, so they need their own pass.
     * Sizes, counts and heights mirror the stone ores of dripstone caves.
     */
    private static List<Entry> dripstoneOres() {
        VerticalAnchor bottom = VerticalAnchor.aboveBottom(0);
        PlacementModifier deep = HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.aboveBottom(80));
        List<Entry> entries = new ArrayList<>();
        entries.add(dripstone("coal_upper", OreMineral.COAL, 17, 0, CountPlacement.of(30),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(136), VerticalAnchor.belowTop(0))));
        entries.add(dripstone("coal_lower", OreMineral.COAL, 17, 0.5f, CountPlacement.of(20), triangle(0, 192)));
        entries.add(dripstone("iron_upper", OreMineral.IRON, 9, 0, CountPlacement.of(90), triangle(80, 384)));
        entries.add(dripstone("iron_middle", OreMineral.IRON, 9, 0, CountPlacement.of(10), triangle(-24, 56)));
        entries.add(dripstone("iron_small", OreMineral.IRON, 4, 0, CountPlacement.of(10),
                HeightRangePlacement.uniform(bottom, VerticalAnchor.absolute(72))));
        entries.add(dripstone("copper", OreMineral.COPPER, 20, 0, CountPlacement.of(16), triangle(-16, 112)));
        entries.add(dripstone("gold", OreMineral.GOLD, 9, 0.5f, CountPlacement.of(4), triangle(-64, 32)));
        entries.add(dripstone("gold_lower", OreMineral.GOLD, 9, 0.5f, CountPlacement.of(UniformInt.of(0, 1)),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(-48))));
        entries.add(dripstone("redstone", OreMineral.REDSTONE, 8, 0, CountPlacement.of(4),
                HeightRangePlacement.uniform(bottom, VerticalAnchor.absolute(15))));
        entries.add(dripstone("redstone_lower", OreMineral.REDSTONE, 8, 0, CountPlacement.of(8),
                HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-32), VerticalAnchor.aboveBottom(32))));
        entries.add(dripstone("diamond", OreMineral.DIAMOND, 4, 0.5f, CountPlacement.of(7), deep));
        entries.add(dripstone("diamond_medium", OreMineral.DIAMOND, 8, 0.5f, CountPlacement.of(2),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(-4))));
        entries.add(dripstone("diamond_large", OreMineral.DIAMOND, 12, 0.7f, RarityFilter.onAverageOnceEvery(9), deep));
        entries.add(dripstone("diamond_buried", OreMineral.DIAMOND, 8, 1, CountPlacement.of(4), deep));
        entries.add(dripstone("lapis", OreMineral.LAPIS, 7, 0, CountPlacement.of(2), triangle(-32, 32)));
        entries.add(dripstone("lapis_buried", OreMineral.LAPIS, 7, 1, CountPlacement.of(4),
                HeightRangePlacement.uniform(bottom, VerticalAnchor.absolute(64))));
        entries.add(dripstone("emerald", OreMineral.EMERALD, 3, 0, CountPlacement.of(100), triangle(-16, 480)));
        // The mod's own ores, as in ModPlacedFeatures
        entries.add(dripstone("quartz", OreMineral.QUARTZ, 10, 0, CountPlacement.of(3),
                HeightRangePlacement.uniform(bottom, VerticalAnchor.absolute(64))));
        entries.add(dripstone("obsidian_large", OreMineral.OBSIDIAN, 8, 0, CountPlacement.of(4), deep));
        entries.add(dripstone("obsidian_middle", OreMineral.OBSIDIAN, 5, 0, CountPlacement.of(6), deep));
        entries.add(dripstoneScattered("obsidian_small", OreMineral.OBSIDIAN, 2, CountPlacement.of(8), deep));
        entries.add(dripstone("uranium_large", OreMineral.URANIUM, 4, 0, CountPlacement.of(2), deep));
        entries.add(dripstoneScattered("uranium_middle", OreMineral.URANIUM, 2, CountPlacement.of(3), deep));
        entries.add(dripstoneScattered("uranium_small", OreMineral.URANIUM, 1, CountPlacement.of(3), deep));
        entries.add(dripstone("enderite_large", OreMineral.ENDERITE, 4, 0, RarityFilter.onAverageOnceEvery(4), deep));
        entries.add(dripstoneScattered("enderite_middle", OreMineral.ENDERITE, 2, RarityFilter.onAverageOnceEvery(2), deep));
        entries.add(dripstoneScattered("enderite_small", OreMineral.ENDERITE, 1, CountPlacement.of(1), deep));
        entries.add(dripstone("xp_large", OreMineral.XP, 9, 0, CountPlacement.of(6),
                HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.absolute(72))));
        entries.add(dripstone("xp_middle", OreMineral.XP, 6, 0, CountPlacement.of(12),
                HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-24), VerticalAnchor.absolute(92))));
        entries.add(dripstone("xp_small", OreMineral.XP, 3, 0, CountPlacement.of(24), triangle(80, 292)));
        return entries;
    }

    public static void bootstrapFeatures(BootstrapContext<Feature> context) {
        for (Entry entry : all()) {
            context.register(featureKey(entry), entry.feature().get());
        }
    }

    public static void bootstrapPlacedFeatures(BootstrapContext<PlacedFeature> context) {
        var features = context.lookup(Registries.FEATURE);
        for (Entry entry : all()) {
            context.register(placedKey(entry), new PlacedFeature(features.getOrThrow(featureKey(entry)), entry.placement()));
        }
    }

    public static void bootstrapBiomeModifiers(BootstrapContext<BiomeModifier> context) {
        var biomes = context.lookup(Registries.BIOME);
        // Vanilla places its Nether ores in the decoration step, after the blackstone and basalt these ores replace
        add(context, "add_nether_ores", biomes.getOrThrow(BiomeTags.IS_NETHER), netherOres(),
                GenerationStep.Decoration.UNDERGROUND_DECORATION);
        add(context, "add_end_ores", biomes.getOrThrow(BiomeTags.IS_END), endOres(),
                GenerationStep.Decoration.UNDERGROUND_ORES);
        add(context, "add_dripstone_ores", HolderSet.direct(biomes.getOrThrow(Biomes.DRIPSTONE_CAVES)), dripstoneOres(),
                GenerationStep.Decoration.UNDERGROUND_DECORATION);
    }

    private static void add(BootstrapContext<BiomeModifier> context, String name,
                            HolderSet<Biome> biomes, List<Entry> entries,
                            GenerationStep.Decoration step) {
        var placedFeatures = context.lookup(Registries.PLACED_FEATURE);
        context.register(ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, id(name)),
                new BiomeModifiers.AddFeaturesBiomeModifier(biomes,
                        HolderSet.direct(entry -> placedFeatures.getOrThrow(placedKey(entry)), entries), step));
    }

    private static List<Entry> all() {
        List<Entry> entries = new ArrayList<>(netherOres());
        entries.addAll(endOres());
        entries.addAll(dripstoneOres());
        return entries;
    }

    private static Entry entry(String name, Supplier<Feature> feature, PlacementModifier count, PlacementModifier height) {
        return new Entry(name, feature, ModOrePlacements.orePlacement(count, height));
    }

    private static Entry nether(String name, OreMineral mineral, int count, int size, float discard, PlacementModifier height) {
        return entry("nether_ore_" + name, () -> new OreFeature(OreTargets.nether(mineral), size, discard),
                CountPlacement.of(count), height);
    }

    private static Entry end(String name, OreMineral mineral, int count, int size) {
        return entry("end_ore_" + name, () -> new OreFeature(OreTargets.single(OreHost.ENDSTONE, mineral), size, 0),
                CountPlacement.of(count), END_HEIGHT);
    }

    private static Entry dripstone(String name, OreMineral mineral, int size, float discard,
                                   PlacementModifier count, PlacementModifier height) {
        return entry("dripstone_ore_" + name, () -> new OreFeature(OreTargets.single(OreHost.DRIPSTONE, mineral), size, discard),
                count, height);
    }

    private static Entry dripstoneScattered(String name, OreMineral mineral, int size,
                                            PlacementModifier count, PlacementModifier height) {
        return entry("dripstone_ore_" + name, () -> {
            List<BlockReplacement> targets = OreTargets.single(OreHost.DRIPSTONE, mineral);
            return new ScatteredOreFeature(targets, size, 0);
        }, count, height);
    }

    private static HeightRangePlacement triangle(int min, int max) {
        return HeightRangePlacement.triangle(VerticalAnchor.absolute(min), VerticalAnchor.absolute(max));
    }

    private static ResourceKey<Feature> featureKey(Entry entry) {
        return ResourceKey.create(Registries.FEATURE, id(entry.name()));
    }

    private static ResourceKey<PlacedFeature> placedKey(Entry entry) {
        return ResourceKey.create(Registries.PLACED_FEATURE, id(entry.name()));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, path);
    }

    private ModExtraOres() {
    }
}
