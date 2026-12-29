package de.thedon.oresandtools.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import de.thedon.oresandtools.screen.custom.ModAnvilMenu;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Shows "Too Expensive!" at the Enderite Anvil's limit instead of vanilla's. */
@Mixin(AnvilScreen.class)
public class AnvilScreenMixin {
    @ModifyExpressionValue(method = "extractLabels", at = @At(value = "CONSTANT", args = "intValue=40"))
    private int oresandtools$levelLimit(int vanillaLimit) {
        return ((AnvilScreen) (Object) this).getMenu() instanceof ModAnvilMenu menu ? menu.levelLimit() : vanillaLimit;
    }
}
