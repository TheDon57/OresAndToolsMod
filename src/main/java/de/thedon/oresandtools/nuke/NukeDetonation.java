package de.thedon.oresandtools.nuke;

import de.thedon.oresandtools.Config;
import de.thedon.oresandtools.entity.PrimedNuke;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

/**
 * The moment a nuke goes off: the blast hits everything around it at once. The crater and the fallout which follow are
 * the work of {@link NukeAftermath}. A vanilla explosion of this size would freeze the game.
 */
public final class NukeDetonation {
    // The blast reaches at least this many times as far as the crater, and as far as it scorches
    private static final double REACH = 1.5;
    // At the very center
    private static final float DAMAGE = 150;
    private static final double KNOCKBACK = 3;

    private NukeDetonation() {
    }

    public static void detonate(ServerLevel level, Entity nuke) {
        int radius = Config.nukeRadius;
        Vec3 center = nuke.position().add(0, 0.5, 0);
        // Mods which protect land can call it off, as they can any explosion
        if (EventHooks.onExplosionStart(level, new ServerExplosion(level, nuke, null, null, center, radius, false,
                Explosion.BlockInteraction.DESTROY))) {
            return;
        }

        hit(level, nuke, center, radius);
        // Unlike with TNT, water does not hold it back
        int scorchRadius = (int) Math.round(radius * Config.nukeScorchMultiplier);
        NukeAftermath.get(level).add(nuke.blockPosition(), radius, scorchRadius, Config.nukeBlockDamage,
                Config.nukeFalloutDuration);

        level.playSound(null, center.x, center.y, center.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS,
                16.0F, 0.5F);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.BLOCKS,
                16.0F, 0.6F);
        double spread = radius * 0.3;
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, true, true, center.x, center.y + 2, center.z, 16,
                spread, spread * 0.5, spread, 0, 0, 0, ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
    }

    private static void hit(ServerLevel level, Entity nuke, Vec3 center, int radius) {
        double reach = radius * Math.max(REACH, Config.nukeScorchMultiplier);
        DamageSource source = level.damageSources().explosion(nuke, null);
        for (Entity entity : level.getEntities(nuke, new AABB(center, center).inflate(reach))) {
            double distance = entity.position().distanceTo(center);
            if (distance > reach) {
                continue;
            }
            double strength = 1 - distance / reach;
            // Inside the crater nothing gives cover, as it is about to be gone
            if (distance > radius) {
                strength *= ServerExplosion.getSeenPercent(center, entity);
            }
            if (strength <= 0) {
                continue;
            }
            entity.hurtServer(level, source, (float) (DAMAGE * strength));
            // Other nukes are not thrown, or a chain reaction would scatter them over the land
            if (!(entity instanceof PrimedNuke
                    || entity instanceof Player player && (player.isSpectator() || player.getAbilities().flying))) {
                entity.push(entity.position().subtract(center).add(0, 1, 0).normalize().scale(KNOCKBACK * strength));
                entity.syncVelocity = true;
            }
        }
    }
}
