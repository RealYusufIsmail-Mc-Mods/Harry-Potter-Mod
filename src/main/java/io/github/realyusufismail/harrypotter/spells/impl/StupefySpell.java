package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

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

    public StupefySpell() {
        super("stupefy", 15, 40, SpellType.JINX);
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult) {
        if (level.isClientSide) {
            return true;
        }

        // Try to find target - first check direct hit, then cone search
        LivingEntity target = null;

        if (hitResult.getType() == HitResult.Type.ENTITY) {
            EntityHitResult entityHit = (EntityHitResult) hitResult;
            if (entityHit.getEntity() instanceof LivingEntity living && living != player) {
                target = living;
            }
        }

        // If no direct hit, search in a cone
        if (target == null) {
            target = findTarget(player, level);
        }

        if (target == null) {
            player.displayClientMessage(
                Component.literal("§7No target found for Stupefy"),
                true
            );
            return false;
        }

        // Apply damage
        target.hurt(level.damageSources().magic(), DAMAGE);

        // Apply stun effects (Slowness IV + Weakness II)
        target.addEffect(new MobEffectInstance(
            MobEffects.MOVEMENT_SLOWDOWN,
            STUN_DURATION_TICKS,
            3, // Slowness IV
            false, true, true
        ));
        target.addEffect(new MobEffectInstance(
            MobEffects.WEAKNESS,
            STUN_DURATION_TICKS,
            1, // Weakness II
            false, true, true
        ));
        target.addEffect(new MobEffectInstance(
            MobEffects.BLINDNESS,
            STUN_DURATION_TICKS / 2, // Shorter blindness
            0,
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

        return true;
    }

    private LivingEntity findTarget(Player player, Level level) {
        Vec3 lookVec = player.getLookAngle();
        Vec3 eyePos = player.getEyePosition();

        // Check in a 12-block range
        AABB searchArea = player.getBoundingBox().inflate(12);
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, searchArea,
            e -> e != player && e.isAlive());

        LivingEntity closest = null;
        double closestDist = Double.MAX_VALUE;

        for (LivingEntity entity : entities) {
            Vec3 toEntity = entity.position().add(0, entity.getBbHeight() / 2, 0).subtract(eyePos);
            double dist = toEntity.length();

            if (dist > 12) continue; // Too far

            // Check if entity is roughly in the direction player is looking
            double dot = toEntity.normalize().dot(lookVec);
            if (dot > 0.75) { // Within ~40 degree cone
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

