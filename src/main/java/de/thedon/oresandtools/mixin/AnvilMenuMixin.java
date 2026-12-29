package de.thedon.oresandtools.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import de.thedon.oresandtools.screen.custom.ModAnvilMenu;
import net.minecraft.world.inventory.AnvilMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Vanilla's level limit of 40 is a fixed number, so there is no other way to raise it for the Enderite Anvil. */
@Mixin(AnvilMenu.class)
public class AnvilMenuMixin {
    @ModifyExpressionValue(method = "createResultInternal", at = @At(value = "CONSTANT", args = "intValue=40"))
    private int oresandtools$levelLimit(int vanillaLimit) {
        return (Object) this instanceof ModAnvilMenu menu ? menu.levelLimit() : vanillaLimit;
    }
}
