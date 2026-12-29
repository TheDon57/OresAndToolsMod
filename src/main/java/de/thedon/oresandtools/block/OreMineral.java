package de.thedon.oresandtools.block;

import java.util.Locale;

/** What an ore contains, independent of the material it is embedded in. */
public enum OreMineral {
    COAL, IRON, COPPER, GOLD, REDSTONE, LAPIS, DIAMOND, EMERALD, QUARTZ, OBSIDIAN, XP, URANIUM, ENDERITE;

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }
}
