package de.thedon.oresandtools.enchanting;

import de.thedon.oresandtools.item.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.List;
import java.util.Optional;

/**
 * What the Advanced Enchanting Table offers and what it costs. The server and the screen both ask here, so that the
 * screen shows exactly what the server will accept.
 */
public final class AdvancedEnchanting {
    /** More Ender Bookshelves than this add nothing, like vanilla's bookshelves. */
    public static final int MAX_SHELVES = 15;
    private static final int INFINITY_MAX = 3;

    /** How hard an enchantment is to get: the shelves it needs and what its levels cost. */
    public enum Tier {
        COMMON(0, 3),
        UNCOMMON(4, 6),
        RARE(8, 10),
        VERY_RARE(12, 16),
        CURSE(15, 3),
        TREASURE(15, 28),
        RAREST_TREASURE(15, 34);

        private final int shelves;
        private final int baseLevels;

        Tier(int shelves, int baseLevels) {
            this.shelves = shelves;
            this.baseLevels = baseLevels;
        }

        public int shelves() {
            return shelves;
        }

        /** Treasure is paid with Enderite Dust, everything else with lapis. */
        public boolean isTreasure() {
            return this == TREASURE || this == RAREST_TREASURE;
        }
    }

    /** What one level of an enchantment costs: experience levels and a material. */
    public record Price(int levels, Item material, int amount) {
    }

    private AdvancedEnchanting() {
    }

    public static Tier tier(Holder<Enchantment> enchantment, int level) {
        if (enchantment.is(EnchantmentTags.CURSE)) {
            return Tier.CURSE;
        }
        // Vanilla's Infinity is very rare. III, which keeps every arrow, is as precious as the rarest treasure
        if (enchantment.is(Enchantments.INFINITY) && level >= 2) {
            return level == 2 ? Tier.VERY_RARE : Tier.RAREST_TREASURE;
        }
        // The rarer vanilla finds it, the lower the weight
        int weight = enchantment.value().getWeight();
        if (enchantment.is(EnchantmentTags.TREASURE)) {
            return weight <= 1 ? Tier.RAREST_TREASURE : Tier.TREASURE;
        }
        return weight >= 10 ? Tier.COMMON : weight >= 5 ? Tier.UNCOMMON : weight >= 2 ? Tier.RARE : Tier.VERY_RARE;
    }

    public static Price price(Holder<Enchantment> enchantment, int level) {
        Tier tier = tier(enchantment, level);
        int levels = tier.baseLevels + 2 * level;
        return tier.isTreasure() ? new Price(levels, ModItems.ENDERITE_DUST.get(), 4 * level)
                : new Price(levels, Items.LAPIS_LAZULI, level);
    }

    /** The table goes up to III for Infinity, whatever the anvil is allowed to do. */
    public static int maxLevel(Holder<Enchantment> enchantment) {
        return enchantment.is(Enchantments.INFINITY) ? INFINITY_MAX : enchantment.value().getMaxLevel();
    }

    public static boolean isBook(ItemStack stack) {
        return stack.is(Items.BOOK) || stack.is(Items.ENCHANTED_BOOK);
    }

    /** Every enchantment the item can carry at all, the easiest to get first. A book can carry any. */
    public static List<Holder<Enchantment>> enchantmentsFor(ItemStack stack, RegistryAccess registries) {
        if (stack.isEmpty()) {
            return List.of();
        }
        return registries.lookupOrThrow(Registries.ENCHANTMENT).listElements()
                .<Holder<Enchantment>>map(holder -> holder)
                .filter(holder -> isBook(stack) || stack.supportsEnchantment(holder))
                .toList();
    }

    public static int levelOn(ItemStack stack, Holder<Enchantment> enchantment) {
        return EnchantmentHelper.getEnchantmentsForCrafting(stack).getLevel(enchantment);
    }

    /** An enchantment on the item which rules this one out, as on the anvil. */
    public static Optional<Holder<Enchantment>> conflict(ItemStack stack, Holder<Enchantment> enchantment) {
        return EnchantmentHelper.getEnchantmentsForCrafting(stack).keySet().stream()
                .filter(other -> !other.equals(enchantment) && !Enchantment.areCompatible(enchantment, other))
                .findFirst();
    }

    /** Whether the table can put this level on the item. Whether the player can pay for it is another matter. */
    public static boolean isOffered(ItemStack stack, Holder<Enchantment> enchantment, int level, int shelves) {
        return !stack.isEmpty() && (isBook(stack) || stack.supportsEnchantment(enchantment))
                && level > levelOn(stack, enchantment) && level <= maxLevel(enchantment)
                && shelves >= tier(enchantment, level).shelves()
                && conflict(stack, enchantment).isEmpty();
    }
}
