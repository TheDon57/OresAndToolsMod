package de.thedon.oresandtools.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * What Infinity II and III add to vanilla's Infinity. Vanilla's own level keeps the maximum of 1, so that villagers,
 * loot and the enchanting table don't hand out the further levels.
 */
public final class FurtherInfinity {
    private FurtherInfinity() {
    }

    /** Whether the bow's Infinity keeps this arrow, on top of what vanilla's does with normal arrows. */
    public static boolean keeps(ItemStack arrow, ItemStack bow, LivingEntity shooter) {
        int level = EnchantmentHelper.getItemEnchantmentLevel(shooter.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.INFINITY), bow);
        // III keeps every arrow, II all but the ones which would be too strong without end
        return level >= 3 || level == 2 && arrow.is(ModTags.Items.INFINITY_2_ARROWS);
    }
}
