package de.thedon.oresandtools.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.thedon.oresandtools.Config;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import de.thedon.oresandtools.screen.custom.ModAnvilMenu;
import net.minecraft.world.inventory.AnvilMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** What the anvil has fixed: the level limit of 40, raised for the Enderite Anvil, and Infinity's maximum of 1. */
@Mixin(AnvilMenu.class)
public class AnvilMenuMixin {
    @ModifyExpressionValue(method = "createResultInternal", at = @At(value = "CONSTANT", args = "intValue=40"))
    private int oresandtools$levelLimit(int vanillaLimit) {
        return (Object) this instanceof ModAnvilMenu menu ? menu.levelLimit() : vanillaLimit;
    }

    // Two equal levels of Infinity make the next one, up to III
    @WrapOperation(method = "createResultInternal", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/enchantment/Enchantment;getMaxLevel()I"))
    private int oresandtools$furtherInfinity(Enchantment enchantment, Operation<Integer> original) {
        AnvilMenu menu = (AnvilMenu) (Object) this;
        boolean infinity = false;
        int present = 0;
        for (int slot = AnvilMenu.INPUT_SLOT; slot <= AnvilMenu.ADDITIONAL_SLOT; slot++) {
            for (var entry : EnchantmentHelper.getEnchantmentsForCrafting(menu.getSlot(slot).getItem()).entrySet()) {
                if (entry.getKey().value() == enchantment && entry.getKey().is(Enchantments.INFINITY)) {
                    infinity = true;
                    present = Math.max(present, entry.getIntValue());
                }
            }
        }
        int max = original.call(enchantment);
        if (!infinity) {
            return max;
        }
        // Never below what an item already has, or repairing it would weaken it
        return Math.max(Math.max(max, present), Config.disableAnvilInfinity3 ? 2 : 3);
    }
}
