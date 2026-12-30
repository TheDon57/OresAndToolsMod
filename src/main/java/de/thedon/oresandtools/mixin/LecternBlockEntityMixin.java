package de.thedon.oresandtools.mixin;

import de.thedon.oresandtools.attachment.ModAttachments;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Vanilla doesn't tell the client what lies on a lectern, which it needs to know to draw a tome. */
@Mixin(LecternBlockEntity.class)
public class LecternBlockEntityMixin {
    // Everywhere the book changes
    @Inject(method = {
            "setBook(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;)V",
            "onBookItemRemove",
            "loadAdditional"
    }, at = @At("TAIL"))
    private void oresandtools$noteTome(CallbackInfo callback) {
        ModAttachments.updateLecternTome((LecternBlockEntity) (Object) this);
    }
}
