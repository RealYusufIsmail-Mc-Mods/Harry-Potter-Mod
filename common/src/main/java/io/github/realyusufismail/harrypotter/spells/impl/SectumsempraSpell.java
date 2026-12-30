package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.capabilities.KarmaHelper;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellAfterEffects;
import io.github.realyusufismail.harrypotter.spells.SpellTargets;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Sectumsempra - The Slashing Curse
 *
 * A dark curse invented by Severus Snape. Causes severe slashing wounds.
 *
 * Effects:
 * - Deals heavy damage over time (bleeding effect simulated with Wither)
 * - Very powerful but considered dark magic
 * - Penalizes karma slightly (it's dark but not Unforgivable)
 */
public class SectumsempraSpell extends Spell {
    private static final float INITIAL_DAMAGE = 10.0f;
    private static final int BLEED_DURATION_TICKS = 100; // 5 seconds
    public static final int KARMA_PENALTY = -5; // Dark magic, but not Unforgivable

    private static final double RANGE = 12;
    private static final int WITHER_AMPLIFIER = 1;

    public SectumsempraSpell() {
        super("sectumsempra", 30, 100, SpellType.CURSE);
    }

    @Override
    public boolean usesWandPower() {
        return true;
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult, float power) {
        if (level.isClientSide) {
            return true;
        }

        LivingEntity target = SpellTargets.findLiving(player, RANGE, 0.8);

        if (target == null) {
            player.displayClientMessage(
                Component.literal("§7No target found for Sectumsempra"),
                true
            );
            return false;
        }

        // Deal initial slashing damage
        hurt(player, target, level.damageSources().magic(), INITIAL_DAMAGE * power);

        // Apply bleeding effect (using Wither as damage-over-time)
        target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
            net.minecraft.world.effect.MobEffects.WITHER,
            scaleTicks(BLEED_DURATION_TICKS, power),
            WITHER_AMPLIFIER,
            false, true, true
        ));
        SpellAfterEffects.start(player, target, scaleTicks(BLEED_DURATION_TICKS, power));

        // Additional visual blood effect - knockback
        Vec3 knockbackDir = target.position().subtract(player.position()).normalize();
        target.knockback(0.5, -knockbackDir.x, -knockbackDir.z);

        // Karma penalty for using dark magic
        KarmaHelper.addKarma(player, KARMA_PENALTY);

        // Play sound
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
            SoundEvents.PLAYER_ATTACK_SWEEP,
            SoundSource.PLAYERS, 1.0f, 0.8f);

        player.displayClientMessage(
            Component.literal("§4✦ §cSECTUMSEMPRA! §4✦ §7Slashed " + target.getName().getString()),
            true
        );

        // Warn about karma
        if (KarmaHelper.getKarma(player) < 0) {
            player.displayClientMessage(
                Component.literal("§8[Dark magic used - Karma: " + KarmaHelper.getKarma(player) + "]"),
                false
            );
        }

        return true;
    }

    @Override
    public void playEffects(Player player, Level level) {
        if (level.isClientSide) {
            Vec3 lookVec = player.getLookAngle();

            // Slashing red particles
            for (int i = 0; i < 35; i++) {
                double t = i / 35.0 * 8;
                double spread = (player.getRandom().nextDouble() - 0.5) * 0.3;

                // Red damage particles
                level.addParticle(ParticleTypes.DAMAGE_INDICATOR,
                    player.getX() + lookVec.x * t + spread,
                    player.getEyeY() + lookVec.y * t + spread,
                    player.getZ() + lookVec.z * t + spread,
                    lookVec.x * 0.1, 0, lookVec.z * 0.1);

                // Critical hit effect for slashing visual
                if (i % 2 == 0) {
                    level.addParticle(ParticleTypes.CRIT,
                        player.getX() + lookVec.x * t + spread,
                        player.getEyeY() + lookVec.y * t,
                        player.getZ() + lookVec.z * t + spread,
                        (player.getRandom().nextDouble() - 0.5) * 0.5,
                        0,
                        (player.getRandom().nextDouble() - 0.5) * 0.5);
                }
            }
        }
    }
}
