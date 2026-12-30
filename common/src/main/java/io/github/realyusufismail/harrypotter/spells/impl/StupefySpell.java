package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.spells.CastLight;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellLights;
import io.github.realyusufismail.harrypotter.spells.SpellTargets;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Stupefy - The Stunning Spell
 *
 * Effects:
 * - Damages the target (6 damage / 3 hearts)
 * - Applies Slowness and Weakness (stun effect)
 * - Knocks back the target
 * - Red spark visual effect
 */
public class StupefySpell extends Spell {
    private static final float DAMAGE = 6.0f;
    private static final int STUN_DURATION_TICKS = 60; // 3 seconds
    private static final double RANGE = 12;
    private static final int BLINDNESS_DURATION_TICKS = STUN_DURATION_TICKS / 2;
    private static final int SLOWNESS_AMPLIFIER = 3;
    private static final int WEAKNESS_AMPLIFIER = 1;
    private static final int BLINDNESS_AMPLIFIER = 0;

    public StupefySpell() {
        super("stupefy", 15, 40, SpellType.JINX);
    }

    @Override
    public boolean usesWandPower() {
        return true;
    }

    @Override
    public CastLight castLight() {
        return CastLight.BOLT;
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult, float power) {
        if (level.isClientSide) {
            return true;
        }

        LivingEntity target = SpellTargets.findLiving(player, RANGE, 0.75);

        if (target == null) {
            player.displayClientMessage(
                Component.literal("§7No target found for Stupefy"),
                true
            );
            return false;
        }

        // Apply damage
        hurt(player, target, level.damageSources().magic(), DAMAGE * power);

        // Apply stun effects (Slowness IV + Weakness II)
        target.addEffect(new MobEffectInstance(
            MobEffects.MOVEMENT_SLOWDOWN,
            scaleTicks(STUN_DURATION_TICKS, power),
            SLOWNESS_AMPLIFIER,
            false, true, true
        ));
        target.addEffect(new MobEffectInstance(
            MobEffects.WEAKNESS,
            scaleTicks(STUN_DURATION_TICKS, power),
            WEAKNESS_AMPLIFIER,
            false, true, true
        ));
        target.addEffect(new MobEffectInstance(
            MobEffects.BLINDNESS,
            scaleTicks(BLINDNESS_DURATION_TICKS, power),
            BLINDNESS_AMPLIFIER,
            false, true, true
        ));

        // Knockback
        Vec3 knockbackDir = target.position().subtract(player.position()).normalize();
        target.knockback(0.8, -knockbackDir.x, -knockbackDir.z);

        // Play custom sound at target
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
            io.github.realyusufismail.harrypotter.core.init.HarryPotterSounds.STUPEFY_CAST.get(),
            SoundSource.PLAYERS, 1.0f, 1.0f);

        // Feedback
        player.displayClientMessage(
            Component.literal("§c✦ §4STUPEFY! §c✦ §7Stunned " + target.getName().getString()),
            true
        );

        if (player instanceof ServerPlayer caster) {
            SpellLights.bolt(caster, this, target.getBoundingBox().getCenter());
        }

        return true;
    }

    @Override
    public void playEffects(Player player, Level level) {
        if (level.isClientSide) {
            Vec3 lookVec = player.getLookAngle();

            // Red spark trail
            for (int i = 0; i < 30; i++) {
                double t = i / 30.0 * 8; // 8 block trail
                double spread = (player.getRandom().nextDouble() - 0.5) * 0.2;

                level.addParticle(ParticleTypes.CRIT,
                    player.getX() + lookVec.x * t + spread,
                    player.getEyeY() + lookVec.y * t + spread,
                    player.getZ() + lookVec.z * t + spread,
                    lookVec.x * 0.3, lookVec.y * 0.3, lookVec.z * 0.3);
            }

            // Electric sparks
            for (int i = 0; i < 15; i++) {
                double t = i / 15.0 * 6;
                level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                    player.getX() + lookVec.x * t,
                    player.getEyeY() + lookVec.y * t,
                    player.getZ() + lookVec.z * t,
                    0, 0, 0);
            }
        }
    }
}

