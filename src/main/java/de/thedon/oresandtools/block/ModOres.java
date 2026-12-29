package de.thedon.oresandtools.block;

import de.thedon.oresandtools.block.custom.XpOreBlock;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.RedStoneOreBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** The ore blocks for every material besides stone and deepslate. */
public final class ModOres {
    public record Variant(OreHost host, OreMineral mineral, DeferredBlock<Block> block) {
        public Block get() {
            return block.get();
        }
    }

    private static final Map<OreHost, Map<OreMineral, DeferredBlock<Block>>> ORES = new EnumMap<>(OreHost.class);
    private static final List<Variant> VARIANTS = new ArrayList<>();

    static {
        for (OreHost host : OreHost.values()) {
            for (OreMineral mineral : host.minerals()) {
                DeferredBlock<Block> block = register(host, mineral);
                ORES.computeIfAbsent(host, key -> new EnumMap<>(OreMineral.class)).put(mineral, block);
                VARIANTS.add(new Variant(host, mineral, block));
            }
        }
    }

    private ModOres() {
    }

    /** Loads this class, which adds the ores to the block registry. */
    static void init() {
    }

    public static List<Variant> variants() {
        return Collections.unmodifiableList(VARIANTS);
    }

    /** The ore of a mineral in the given material, including the ones vanilla or ModBlocks already had. */
    public static Block get(OreHost host, OreMineral mineral) {
        if (host == OreHost.NETHERRACK && mineral == OreMineral.GOLD) {
            return Blocks.NETHER_GOLD_ORE;
        }
        if (host == OreHost.NETHERRACK && mineral == OreMineral.QUARTZ) {
            return Blocks.NETHER_QUARTZ_ORE;
        }
        if (host == OreHost.ENDSTONE && mineral == OreMineral.ENDERITE) {
            return ModBlocks.ENDSTONE_ENDERITE_ORE.get();
        }
        return ORES.get(host).get(mineral).get();
    }

    public static Block stone(OreMineral mineral) {
        return switch (mineral) {
            case COAL -> Blocks.COAL_ORE;
            case IRON -> Blocks.IRON_ORE;
            case COPPER -> Blocks.COPPER_ORE;
            case GOLD -> Blocks.GOLD_ORE;
            case REDSTONE -> Blocks.REDSTONE_ORE;
            case LAPIS -> Blocks.LAPIS_ORE;
            case DIAMOND -> Blocks.DIAMOND_ORE;
            case EMERALD -> Blocks.EMERALD_ORE;
            case OBSIDIAN -> ModBlocks.OBSIDIAN_ORE.get();
            case XP -> ModBlocks.XP_ORE.get();
            case URANIUM -> ModBlocks.URANIUM_ORE.get();
            case ENDERITE -> ModBlocks.ENDERITE_ORE.get();
            case QUARTZ -> throw new IllegalArgumentException("Quartz has no stone ore");
        };
    }

    public static Block deepslate(OreMineral mineral) {
        return switch (mineral) {
            case COAL -> Blocks.DEEPSLATE_COAL_ORE;
            case IRON -> Blocks.DEEPSLATE_IRON_ORE;
            case COPPER -> Blocks.DEEPSLATE_COPPER_ORE;
            case GOLD -> Blocks.DEEPSLATE_GOLD_ORE;
            case REDSTONE -> Blocks.DEEPSLATE_REDSTONE_ORE;
            case LAPIS -> Blocks.DEEPSLATE_LAPIS_ORE;
            case DIAMOND -> Blocks.DEEPSLATE_DIAMOND_ORE;
            case EMERALD -> Blocks.DEEPSLATE_EMERALD_ORE;
            case OBSIDIAN -> ModBlocks.DEEPSLATE_OBSIDIAN_ORE.get();
            case XP -> ModBlocks.DEEPSLATE_XP_ORE.get();
            case URANIUM -> ModBlocks.DEEPSLATE_URANIUM_ORE.get();
            case ENDERITE -> ModBlocks.DEEPSLATE_ENDERITE_ORE.get();
            case QUARTZ -> throw new IllegalArgumentException("Quartz has no deepslate ore");
        };
    }

    private static DeferredBlock<Block> register(OreHost host, OreMineral mineral) {
        String name = host.id() + "_" + mineral.id() + "_ore";
        return switch (mineral) {
            case COAL -> experienceOre(name, host, mineral, UniformInt.of(0, 2));
            // Nether gold ore drops a little experience, the overworld one none
            case GOLD -> host.isNether() ? experienceOre(name, host, mineral, UniformInt.of(0, 1))
                    : experienceOre(name, host, mineral, ConstantInt.of(0));
            case IRON, COPPER, URANIUM -> experienceOre(name, host, mineral, ConstantInt.of(0));
            case LAPIS, QUARTZ -> experienceOre(name, host, mineral, UniformInt.of(2, 5));
            case DIAMOND, EMERALD, OBSIDIAN, ENDERITE -> experienceOre(name, host, mineral, UniformInt.of(3, 7));
            case REDSTONE -> register(name, RedStoneOreBlock::new, host, mineral, 9);
            case XP -> register(name, properties -> new XpOreBlock(UniformInt.of(12, 20), properties), host, mineral, 8);
        };
    }

    private static DeferredBlock<Block> experienceOre(String name, OreHost host, OreMineral mineral, IntProvider xp) {
        return register(name, properties -> new DropExperienceBlock(xp, properties), host, mineral, 0);
    }

    private static DeferredBlock<Block> register(String name, Function<BlockBehaviour.Properties, Block> factory,
                                                 OreHost host, OreMineral mineral, int litLightLevel) {
        return ModBlocks.registerBlock(name, factory, () -> {
            float hardness = mineral == OreMineral.OBSIDIAN ? 5f : host == OreHost.ENDSTONE ? 3.5f : 3f;
            BlockBehaviour.Properties properties = BlockBehaviour.Properties.of()
                    .strength(hardness, 3f)
                    .requiresCorrectToolForDrops()
                    .mapColor(host.mapColor())
                    .sound(host.sound());
            if (litLightLevel > 0) {
                properties.lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? litLightLevel : 0);
            }
            return properties;
        });
    }
}
