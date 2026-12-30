package de.thedon.oresandtools.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import de.thedon.oresandtools.util.FurtherInfinity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** NeoForge asks every arrow item whether it is used up, vanilla's spectral and tipped arrows included. */
@Mixin(ArrowItem.class)
public class ArrowItemMixin {
    @ModifyReturnValue(method = "isInfinite", at = @At("RETURN"))
    private boolean oresandtools$furtherInfinity(boolean original, ItemStack arrow, ItemStack bow, LivingEntity shooter) {
        return original || FurtherInfinity.keeps(arrow, bow, shooter);
    }
}
