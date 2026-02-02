package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.capabilities.KarmaHelper;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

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
    private static final int KARMA_PENALTY = -5; // Dark magic, but not Unforgivable

    public SectumsempraSpell() {
        super("sectumsempra", 30, 100, SpellType.CURSE);
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult) {
        if (level.isClientSide) {
            return true;
        }

        LivingEntity target = findTarget(player, level, hitResult);

        if (target == null) {
            player.displayClientMessage(
                Component.literal("§7No target found for Sectumsempra"),
                true
            );
            return false;
        }

        // Deal initial slashing damage
        target.hurt(level.damageSources().magic(), INITIAL_DAMAGE);

        // Apply bleeding effect (using Wither as damage-over-time)
        target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
            net.minecraft.world.effect.MobEffects.WITHER,
            100, // 5 seconds
            1,   // Wither II
            false, true, true
        ));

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

    private LivingEntity findTarget(Player player, Level level, HitResult hitResult) {
        if (hitResult instanceof EntityHitResult entityHit) {
            if (entityHit.getEntity() instanceof LivingEntity living && living != player) {
                return living;
            }
        }

        Vec3 lookVec = player.getLookAngle();
        Vec3 eyePos = player.getEyePosition();

        AABB searchArea = player.getBoundingBox().inflate(12);
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, searchArea,
            e -> e != player && e.isAlive());

        LivingEntity closest = null;
        double closestDist = Double.MAX_VALUE;

        for (LivingEntity entity : entities) {
            Vec3 toEntity = entity.position().add(0, entity.getBbHeight() / 2, 0).subtract(eyePos);
            double dist = toEntity.length();

            if (dist > 12) continue;

            double dot = toEntity.normalize().dot(lookVec);
            if (dot > 0.8) {
                if (dist < closestDist) {
                    closest = entity;
                    closestDist = dist;
                }
            }
        }

        return closest;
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
