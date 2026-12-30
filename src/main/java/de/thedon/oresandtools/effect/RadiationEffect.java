package de.thedon.oresandtools.effect;

import de.thedon.oresandtools.util.ModTags;
import net.minecraft.world.entity.EquipmentSlot;
import org.jspecify.annotations.Nullable;
import java.util.stream.Stream;
import de.thedon.oresandtools.Config;
import de.thedon.oresandtools.OresAndToolsMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

/**
 * Like poison, but it hits harder and less often, can kill and affects the undead too.
 * It gets stronger the longer the contact with uranium lasted. Milk cures it, as it does every effect.
 */
public class RadiationEffect extends MobEffect {
    /* Defined in data/oresandtools/damage_type, ignores armor */
    public static final ResourceKey<DamageType> DAMAGE_TYPE = ResourceKey.create(Registries.DAMAGE_TYPE,
            Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "radiation"));

    private static final int COLOR = 0x78FF00;
    /* How much of the duration may run out before further exposure renews it */
    private static final int RENEW_AFTER_TICKS = 20;
    /* The longest break, like a hop on a uranium block, which still counts as contact */
    private static final int MAX_CONTACT_GAP = 10;
    private static final String CONTACT_KEY = OresAndToolsMod.MOD_ID + ":radiation_contact";
    private static final String LAST_CONTACT_KEY = OresAndToolsMod.MOD_ID + ":radiation_last_contact";

    RadiationEffect() {
        super(MobEffectCategory.HARMFUL, COLOR);
    }

    /** What exposure to uranium does: gives the effect, renews it or makes it stronger. Called every tick of contact. */
    public static void irradiate(LivingEntity entity) {
        if (isImmune(entity)) {
            return;
        }

        MobEffectInstance current = entity.getEffect(ModEffects.RADIATION);
        int amplifier = amplifierAfter(countContact(entity, current == null));
        if (current != null) {
            // Never gets weaker while it lasts
            amplifier = Math.max(amplifier, current.getAmplifier());
        }
        give(entity, current, amplifier);
    }

    /**
     * A single dose, from a uranium weapon or the aura of uranium armor: gives or renews the effect.
     * Unlike contact with uranium it never makes it stronger.
     */
    public static void contaminate(LivingEntity entity) {
        if (isImmune(entity)) {
            return;
        }

        MobEffectInstance current = entity.getEffect(ModEffects.RADIATION);
        if (current == null) {
            // Later contact counts from zero, not on top of an earlier exposure
            entity.getPersistentData().putInt(CONTACT_KEY, 0);
        }
        give(entity, current, current == null ? 0 : current.getAmplifier());
    }

    /** Whether the entity wears the full uranium set, whose bonus keeps radiation off and spreads it. */
    public static boolean wearsUraniumSet(LivingEntity entity) {
        return !Config.disableSetBonuses
                && Stream.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)
                .allMatch(slot -> entity.getItemBySlot(slot).is(ModTags.Items.URANIUM_ARMOR_SET));
    }

    private static boolean isImmune(LivingEntity entity) {
        if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return true;
        }
        return wearsUraniumSet(entity);
    }

    private static void give(LivingEntity entity, @Nullable MobEffectInstance current, int amplifier) {
        int interval = Config.radiationDamageInterval;
        int duration = Mth.roundToward(Config.radiationDuration[levelIndex(amplifier)], interval);
        if (current != null) {
            if (amplifier == current.getAmplifier() && current.getDuration() > duration - RENEW_AFTER_TICKS) {
                return;
            }
            // The damage follows the remaining duration. Keeping its remainder means that
            // further exposure neither delays nor hastens the next hit.
            duration += Math.floorMod(current.getDuration(), interval);
        }
        entity.addEffect(new MobEffectInstance(ModEffects.RADIATION, duration, amplifier));
    }

    /** Adds up the ticks of contact with uranium since the entity was last free of radiation. */
    private static int countContact(LivingEntity entity, boolean free) {
        CompoundTag data = entity.getPersistentData();
        int gap = entity.tickCount - data.getIntOr(LAST_CONTACT_KEY, 0);
        int contact = 1;
        if (!free) {
            // A second call in the same tick adds nothing. The tick count starts anew after reloading.
            contact = data.getIntOr(CONTACT_KEY, 0) + (gap >= 0 && gap <= MAX_CONTACT_GAP ? gap : 1);
        }
        data.putInt(CONTACT_KEY, contact);
        data.putInt(LAST_CONTACT_KEY, entity.tickCount);
        return contact;
    }

    private static int amplifierAfter(int contact) {
        if (contact > Config.radiationLevel3After) {
            return 2;
        }
        return contact > Config.radiationLevel2After ? 1 : 0;
    }

    /** The effect command can give higher levels than contact with uranium, they count as the highest. */
    private static int levelIndex(int amplifier) {
        return Math.min(amplifier, Config.radiationDamage.length - 1);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int remainingDuration, int amplifier) {
        // With a duration of whole intervals, the first hit comes one interval after the exposure
        return remainingDuration % Config.radiationDamageInterval == 1;
    }

    @Override
    public boolean applyEffectTick(@NotNull ServerLevel level, @NotNull LivingEntity entity, int amplifier) {
        entity.hurtServer(level, level.damageSources().source(DAMAGE_TYPE), Config.radiationDamage[levelIndex(amplifier)]);
        return true;
    }
}
