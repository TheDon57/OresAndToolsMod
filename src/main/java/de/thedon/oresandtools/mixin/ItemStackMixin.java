package de.thedon.oresandtools.mixin;

import de.thedon.oresandtools.item.custom.TomeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A tome with experience in it has a cyan name, like an enchanted item. It shimmers in the same cases. */
@Mixin(ItemStack.class)
public class ItemStackMixin {
    @Inject(method = "getRarity", at = @At("HEAD"), cancellable = true)
    private void oresandtools$filledTome(CallbackInfoReturnable<Rarity> callback) {
        ItemStack stack = (ItemStack) (Object) this;
        if (stack.getItem() instanceof TomeItem tome && tome.isFoil(stack)) {
            callback.setReturnValue(Rarity.RARE);
        }
    }
}
