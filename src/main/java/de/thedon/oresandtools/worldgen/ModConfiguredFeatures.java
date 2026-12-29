package de.thedon.oresandtools.worldgen;

import net.minecraft.world.level.levelgen.feature.BlockReplacement;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.feature.ScatteredOreFeature;
import de.thedon.oresandtools.OresAndToolsMod;
import de.thedon.oresandtools.block.ModBlocks;
import de.thedon.oresandtools.block.OreMineral;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.neoforged.neoforge.common.Tags;

import java.util.List;

public class ModConfiguredFeatures {
    public static final ResourceKey<Feature> ORE_OBSIDIAN_LARGE_KEY = registerKey("ore_obsidian_large");
    public static final ResourceKey<Feature> ORE_OBSIDIAN_MIDDLE_KEY = registerKey("ore_obsidian_middle");
    public static final ResourceKey<Feature> ORE_OBSIDIAN_SMALL_KEY = registerKey("ore_obsidian_small");
    public static final ResourceKey<Feature> ORE_URANIUM_LARGE_KEY = registerKey("ore_uranium_large");
    public static final ResourceKey<Feature> ORE_URANIUM_MIDDLE_KEY = registerKey("ore_uranium_middle");
    public static final ResourceKey<Feature> ORE_URANIUM_SMALL_KEY = registerKey("ore_uranium_small");
    public static final ResourceKey<Feature> ORE_ENDERITE_LARGE_KEY = registerKey("ore_enderite_large");
    public static final ResourceKey<Feature> ORE_ENDERITE_MIDDLE_KEY = registerKey("ore_enderite_middle");
    public static final ResourceKey<Feature> ORE_ENDERITE_SMALL_KEY = registerKey("ore_enderite_small");
    public static final ResourceKey<Feature> ORE_END_ENDERITE_LARGE_KEY = registerKey("ore_end_enderite_large");
    public static final ResourceKey<Feature> ORE_END_ENDERITE_MIDDLE_KEY = registerKey("ore_end_enderite_middle");
    public static final ResourceKey<Feature> ORE_END_ENDERITE_SMALL_KEY = registerKey("ore_end_enderite_small");
    public static final ResourceKey<Feature> ORE_QUARTZ_KEY = registerKey("ore_quartz");
    public static final ResourceKey<Feature> ORE_XP_LARGE_KEY = registerKey("ore_xp_large");
    public static final ResourceKey<Feature> ORE_XP_MIDDLE_KEY = registerKey("ore_xp_middle");
    public static final ResourceKey<Feature> ORE_XP_SMALL_KEY = registerKey("ore_xp_small");

    // A normal ore vein places nothing below size 3, so smaller ones are scattered like ancient debris
    public static void bootstrap(BootstrapContext<Feature> context) {
        RuleTest endstoneReplaceables = new TagMatchTest(Tags.BlockItems.END_STONES.block());

        List<BlockReplacement> obsidianOres = OreTargets.overworld(OreMineral.OBSIDIAN);
        context.register(ORE_OBSIDIAN_LARGE_KEY, new OreFeature(obsidianOres, 8));
        context.register(ORE_OBSIDIAN_MIDDLE_KEY, new OreFeature(obsidianOres, 5));
        context.register(ORE_OBSIDIAN_SMALL_KEY, new ScatteredOreFeature(obsidianOres, 2, 0f));

        List<BlockReplacement> uraniumOres = OreTargets.overworld(OreMineral.URANIUM);
        context.register(ORE_URANIUM_LARGE_KEY, new OreFeature(uraniumOres, 4));
        context.register(ORE_URANIUM_MIDDLE_KEY, new ScatteredOreFeature(uraniumOres, 2, 0f));
        context.register(ORE_URANIUM_SMALL_KEY, new ScatteredOreFeature(uraniumOres, 1, 0f));

        List<BlockReplacement> enderiteOres = OreTargets.overworld(OreMineral.ENDERITE);
        context.register(ORE_ENDERITE_LARGE_KEY, new OreFeature(enderiteOres, 4));
        context.register(ORE_ENDERITE_MIDDLE_KEY, new ScatteredOreFeature(enderiteOres, 2, 0f));
        context.register(ORE_ENDERITE_SMALL_KEY, new ScatteredOreFeature(enderiteOres, 1, 0f));

        context.register(ORE_END_ENDERITE_LARGE_KEY, new OreFeature(endstoneReplaceables, ModBlocks.ENDSTONE_ENDERITE_ORE.get().defaultBlockState(), 4));
        context.register(ORE_END_ENDERITE_MIDDLE_KEY, new ScatteredOreFeature(endstoneReplaceables, ModBlocks.ENDSTONE_ENDERITE_ORE.get().defaultBlockState(), 2, 0f));
        context.register(ORE_END_ENDERITE_SMALL_KEY, new ScatteredOreFeature(endstoneReplaceables, ModBlocks.ENDSTONE_ENDERITE_ORE.get().defaultBlockState(), 1, 0f));

        context.register(ORE_QUARTZ_KEY, new OreFeature(OreTargets.overworld(OreMineral.QUARTZ), 10));

        List<BlockReplacement> xpOres = OreTargets.overworld(OreMineral.XP);
        context.register(ORE_XP_LARGE_KEY, new OreFeature(xpOres, 9));
        context.register(ORE_XP_MIDDLE_KEY, new OreFeature(xpOres, 6));
        context.register(ORE_XP_SMALL_KEY, new OreFeature(xpOres, 3));
    }

    public static ResourceKey<Feature> registerKey(String name) {
        return ResourceKey.create(Registries.FEATURE, Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, name));
    }
}
