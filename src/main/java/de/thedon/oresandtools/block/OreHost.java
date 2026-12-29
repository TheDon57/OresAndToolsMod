package de.thedon.oresandtools.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** The materials besides stone and deepslate that ores are embedded in. */
public enum OreHost {
    GRANITE(Blocks.GRANITE, MapColor.DIRT, SoundType.STONE),
    DIORITE(Blocks.DIORITE, MapColor.QUARTZ, SoundType.STONE),
    ANDESITE(Blocks.ANDESITE, MapColor.STONE, SoundType.STONE),
    TUFF(Blocks.TUFF, MapColor.TERRACOTTA_GRAY, SoundType.TUFF),
    DRIPSTONE(Blocks.DRIPSTONE_BLOCK, MapColor.TERRACOTTA_BROWN, SoundType.DRIPSTONE_BLOCK),
    SULFUR(Blocks.SULFUR, MapColor.COLOR_YELLOW, SoundType.SULFUR),
    CINNABAR(Blocks.CINNABAR, MapColor.COLOR_RED, SoundType.CINNABAR),
    NETHERRACK(Blocks.NETHERRACK, MapColor.NETHER, SoundType.NETHER_ORE),
    BASALT(Blocks.BASALT, MapColor.COLOR_BLACK, SoundType.BASALT),
    BLACKSTONE(Blocks.BLACKSTONE, MapColor.COLOR_BLACK, SoundType.STONE),
    ENDSTONE(Blocks.END_STONE, MapColor.SAND, SoundType.STONE);

    private final Block block;
    private final MapColor mapColor;
    private final SoundType sound;

    OreHost(Block block, MapColor mapColor, SoundType sound) {
        this.block = block;
        this.mapColor = mapColor;
        this.sound = sound;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Block block() {
        return block;
    }

    public MapColor mapColor() {
        return mapColor;
    }

    public SoundType sound() {
        return sound;
    }

    public boolean isNether() {
        return this == NETHERRACK || this == BASALT || this == BLACKSTONE;
    }

    /** Whether the block looks different from the top than from the sides. */
    public boolean isColumn() {
        return this == BASALT || this == BLACKSTONE;
    }

    /** The minerals this material gets a new ore block for. */
    public Set<OreMineral> minerals() {
        return switch (this) {
            // Vanilla already has nether gold and quartz ore
            case NETHERRACK -> EnumSet.complementOf(EnumSet.of(OreMineral.GOLD, OreMineral.QUARTZ));
            case BASALT, BLACKSTONE -> EnumSet.allOf(OreMineral.class);
            // Endstone enderite ore is registered in ModBlocks
            case ENDSTONE -> EnumSet.copyOf(List.of(OreMineral.GOLD, OreMineral.DIAMOND, OreMineral.EMERALD, OreMineral.OBSIDIAN));
            default -> EnumSet.complementOf(EnumSet.of(OreMineral.QUARTZ));
        };
    }
}
