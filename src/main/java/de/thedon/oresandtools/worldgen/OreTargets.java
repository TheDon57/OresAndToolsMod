package de.thedon.oresandtools.worldgen;

import de.thedon.oresandtools.block.ModOres;
import de.thedon.oresandtools.block.OreHost;
import de.thedon.oresandtools.block.OreMineral;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.BlockReplacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.HeightMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RandomBlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import java.util.ArrayList;
import java.util.List;

/** Which material an ore vein turns into which ore block. */
final class OreTargets {
    /** Vanilla leaves sulfur caves without ores, so they get fewer than stone. */
    private static final float SULFUR_CAVE_CHANCE = 0.75f;

    private OreTargets() {
    }

    /**
     * Every material gets its own ore block, so stone and deepslate ores only replace stone and deepslate.
     * The first matching target wins, which is why the tags come last.
     */
    static List<BlockReplacement> overworld(OreMineral mineral) {
        List<BlockReplacement> targets = new ArrayList<>();
        for (OreHost host : List.of(OreHost.GRANITE, OreHost.DIORITE, OreHost.ANDESITE, OreHost.TUFF)) {
            targets.add(replace(host, mineral));
        }
        for (OreHost host : List.of(OreHost.SULFUR, OreHost.CINNABAR)) {
            targets.add(new BlockReplacement(new RandomBlockMatchTest(host.block(), SULFUR_CAVE_CHANCE), ore(host, mineral)));
        }
        // The tags still catch blocks that other mods add to them
        targets.add(new BlockReplacement(RuleTest.either(new TagMatchTest(BlockTags.HEIGHT_SPECIFIC_ORE_REPLACEABLES),
                HeightMatchTest.min(0), new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES)),
                ModOres.stone(mineral).defaultBlockState()));
        targets.add(new BlockReplacement(RuleTest.either(new TagMatchTest(BlockTags.HEIGHT_SPECIFIC_ORE_REPLACEABLES),
                HeightMatchTest.max(8), new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES)),
                ModOres.deepslate(mineral).defaultBlockState()));
        return targets;
    }

    static List<BlockReplacement> nether(OreMineral mineral) {
        return List.of(replace(OreHost.NETHERRACK, mineral), replace(OreHost.BASALT, mineral), replace(OreHost.BLACKSTONE, mineral));
    }

    static List<BlockReplacement> single(OreHost host, OreMineral mineral) {
        return List.of(replace(host, mineral));
    }

    private static BlockReplacement replace(OreHost host, OreMineral mineral) {
        return new BlockReplacement(new BlockMatchTest(host.block()), ore(host, mineral));
    }

    private static BlockState ore(OreHost host, OreMineral mineral) {
        return ModOres.get(host, mineral).defaultBlockState();
    }
}
