package de.thedon.oresandtools.enchanting;

import com.mojang.serialization.Codec;
import de.thedon.oresandtools.OresAndToolsMod;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The enchantments which somebody has put into an Advanced Enchanting Table. They are kept with the world, so players
 * collect them together.
 */
public class DiscoveredEnchantments extends SavedData {
    private static final Codec<DiscoveredEnchantments> CODEC = Identifier.CODEC.listOf().fieldOf("discovered").codec()
            .xmap(DiscoveredEnchantments::new, data -> List.copyOf(data.discovered));
    private static final SavedDataType<DiscoveredEnchantments> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "discovered_enchantments"),
            DiscoveredEnchantments::new, CODEC);

    private final Set<Identifier> discovered = new LinkedHashSet<>();

    private DiscoveredEnchantments() {
    }

    private DiscoveredEnchantments(List<Identifier> discovered) {
        this.discovered.addAll(discovered);
    }

    public static DiscoveredEnchantments get(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    public boolean contains(Holder<Enchantment> enchantment) {
        return enchantment.unwrapKey().map(key -> discovered.contains(key.identifier())).orElse(false);
    }

    /** Takes note of everything on the item or stored in the book. Returns whether any of it was new. */
    public boolean discover(ItemStack stack) {
        boolean found = false;
        for (Holder<Enchantment> enchantment : EnchantmentHelper.getEnchantmentsForCrafting(stack).keySet()) {
            if (enchantment.unwrapKey().map(key -> discovered.add(key.identifier())).orElse(false)) {
                found = true;
                setDirty();
            }
        }
        return found;
    }
}
