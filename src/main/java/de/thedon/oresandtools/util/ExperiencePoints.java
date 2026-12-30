package de.thedon.oresandtools.util;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Converts between experience points and levels. Levels cost more the higher they are, so only points can be
 * moved around without creating or losing experience.
 */
public final class ExperiencePoints {
    /* Far above anything reachable, and the points for it still fit into a long */
    private static final int MAX_LEVEL = 1_000_000_000;

    private ExperiencePoints() {
    }

    /** The points it takes to get from nothing to the given level, like vanilla counts them. */
    public static long forLevel(int level) {
        long l = level;
        if (l <= 16) {
            return l * l + 6 * l;
        }
        if (l <= 31) {
            return (5 * l * l - 81 * l) / 2 + 360;
        }
        return (9 * l * l - 325 * l) / 2 + 2220;
    }

    /** The level somebody has who owns exactly these points. */
    public static int levelOf(long points) {
        int low = 0;
        int high = MAX_LEVEL;
        while (low < high) {
            int middle = (int) (((long) low + high + 1) / 2);
            if (forLevel(middle) <= points) {
                low = middle;
            } else {
                high = middle - 1;
            }
        }
        return low;
    }

    /** How much of the bar towards the next level these points fill, from 0 to 1. */
    public static float progressOf(long points) {
        int level = levelOf(points);
        return (float) (points - forLevel(level)) / (forLevel(level + 1) - forLevel(level));
    }

    /** What the player has, read from level and bar. Vanilla's running total is wrong after spending levels. */
    public static long of(Player player) {
        return forLevel(player.experienceLevel)
                + Math.round((double) player.experienceProgress * player.getXpNeededForNextLevel());
    }

    /* Sets level and bar directly: stored experience isn't newly gained, so Mending and bonuses leave it alone */
    public static void set(ServerPlayer player, long points) {
        int level = levelOf(points);
        player.setExperienceLevels(level);
        player.setExperiencePoints((int) (points - forLevel(level)));
    }
}
