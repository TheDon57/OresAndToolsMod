package de.thedon.oresandtools.mixin;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import de.thedon.oresandtools.item.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Vanilla's wolf only lets its own armor take the damage, this makes Steel Wolf Armor work the same way. */
@Mixin(Wolf.class)
public abstract class WolfMixin {

    @Inject(method = "canArmorAbsorb", at = @At("RETURN"), cancellable = true)
    private void oresandtools$absorbWithSteel(DamageSource source, CallbackInfoReturnable<Boolean> callback) {
        if (((Wolf) (Object) this).getBodyArmorItem().is(ModItems.STEEL_WOLF_ARMOR.get())
                && !source.is(DamageTypeTags.BYPASSES_WOLF_ARMOR)) {
            callback.setReturnValue(true);
        }
    }

    // Remembered before the hit, which may break the armor
    @Inject(method = "actuallyHurt", at = @At("HEAD"))
    private void oresandtools$rememberSteel(ServerLevel level, DamageSource source, float damage, CallbackInfo callback,
                                            @Share("steel") LocalBooleanRef steel) {
        steel.set(((Wolf) (Object) this).getBodyArmorItem().is(ModItems.STEEL_WOLF_ARMOR.get()));
    }

    // Cracking armor throws off crumbs of armadillo scute
    @ModifyArg(method = "actuallyHurt", index = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/core/particles/ItemParticleOption;<init>(Lnet/minecraft/core/particles/ParticleType;Lnet/minecraft/world/item/Item;)V"))
    private Item oresandtools$steelCrumbs(Item scute, @Share("steel") LocalBooleanRef steel) {
        return steel.get() ? ModItems.STEEL_INGOT.get() : scute;
    }
}
