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

    /**
     * How hard an enchantment is to get: the shelves it needs, what its levels cost and how many Amethyst Shards it
     * takes per level to remove it.
     */
    public enum Tier {
        COMMON(0, 3, 1),
        UNCOMMON(4, 6, 2),
        RARE(8, 10, 3),
        VERY_RARE(12, 16, 4),
        CURSE(15, 3, 32),
        // The config says what treasure costs
        TREASURE(15, 0, 6),
        RAREST_TREASURE(15, 0, 8);

        private final int shelves;
        private final int baseLevels;
        private final int shards;

        Tier(int shelves, int baseLevels, int shards) {
            this.shelves = shelves;
            this.baseLevels = baseLevels;
            this.shards = shards;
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

    public static Price price(Holder<Enchantment> enchantment, int level, int treasureLevels,
                              int rarestTreasureLevels) {
        Tier tier = tier(enchantment, level);
        return tier.isTreasure() ? new Price(tier == Tier.TREASURE ? treasureLevels : rarestTreasureLevels,
                ModItems.ENDERITE_DUST.get(), 4 * level)
                : new Price(tier.baseLevels + 2 * level, Items.LAPIS_LAZULI, level);
    }

    /** What removing an enchantment costs. Only a curse needs experience as well. */
    public static Price removalPrice(Holder<Enchantment> enchantment, int level, int curseLevels) {
        Tier tier = tier(enchantment, level);
        // No more than fit into the slot
        int shards = Math.min(tier.shards * level, new ItemStack(Items.AMETHYST_SHARD).getMaxStackSize());
        return new Price(tier == Tier.CURSE ? curseLevels : 0, Items.AMETHYST_SHARD, shards);
    }

    /** Only the level which is on the item can be removed. A curse gives in to nothing less than all the shelves. */
    public static boolean isRemovable(ItemStack stack, Holder<Enchantment> enchantment, int level, int shelves) {
        return level > 0 && level == levelOn(stack, enchantment)
                && (!enchantment.is(EnchantmentTags.CURSE) || shelves >= Tier.CURSE.shelves());
    }

    /** The table goes up to III for Infinity, whatever the anvil is allowed to do. */
    public static int maxLevel(Holder<Enchantment> enchantment) {
        return enchantment.is(Enchantments.INFINITY) ? INFINITY_MAX : enchantment.value().getMaxLevel();
    }

    public static boolean isBook(ItemStack stack) {
        return stack.is(Items.BOOK) || stack.is(Items.ENCHANTED_BOOK);
    }

    /** Every enchantment the item can carry at all or has already got. A book can carry any. */
    public static List<Holder<Enchantment>> enchantmentsFor(ItemStack stack, RegistryAccess registries) {
        if (stack.isEmpty()) {
            return List.of();
        }
        return registries.lookupOrThrow(Registries.ENCHANTMENT).listElements()
                .<Holder<Enchantment>>map(holder -> holder)
                .filter(holder -> isBook(stack) || stack.supportsEnchantment(holder) || levelOn(stack, holder) > 0)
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
