package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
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
 * Obliviate - The Memory Charm
 *
 * Effects:
 * - Causes confusion and disorientation to target
 * - Target loses aggression (for mobs)
 * - Applies Nausea and Blindness
 * - Makes mobs forget about attacking the player
 */
public class ObliviateSpell extends Spell {
    private static final int EFFECT_DURATION_TICKS = 200; // 10 seconds

    public ObliviateSpell() {
        super("obliviate", 20, 120, SpellType.CHARM);
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult) {
        if (level.isClientSide) {
            return true;
        }

        LivingEntity target = findTarget(player, level, hitResult);

        if (target == null) {
            player.displayClientMessage(
                Component.literal("§7No target found for Obliviate"),
                true
            );
            return false;
        }

        // Apply confusion effects
        // Nausea - disorientation
        target.addEffect(new MobEffectInstance(
            MobEffects.CONFUSION,
            EFFECT_DURATION_TICKS,
            0,
            false, true, true
        ));

        // Blindness - can't see
        target.addEffect(new MobEffectInstance(
            MobEffects.BLINDNESS,
            EFFECT_DURATION_TICKS / 2,
            0,
            false, true, true
        ));

        // Slowness - stumbling
        target.addEffect(new MobEffectInstance(
            MobEffects.MOVEMENT_SLOWDOWN,
            EFFECT_DURATION_TICKS,
            2,
            false, true, true
        ));

        // Weakness - forget how to fight
        target.addEffect(new MobEffectInstance(
            MobEffects.WEAKNESS,
            EFFECT_DURATION_TICKS,
            2,
            false, true, true
        ));

        // For mobs, try to make them forget their target
        if (!(target instanceof Player)) {
            // Reset the target's last hurt by player time
            target.setLastHurtByPlayer(null);
            // Set a long invulnerability from player attacks to make them "forget"
            target.invulnerableTime = 40;
        }

        level.playSound(null, target.getX(), target.getY(), target.getZ(),
            SoundEvents.ENCHANTMENT_TABLE_USE,
            SoundSource.PLAYERS, 1.0f, 0.8f);

        player.displayClientMessage(
            Component.literal("§d✦ §5OBLIVIATE! §d✦ §7" + target.getName().getString() + "'s memories fade..."),
            true
        );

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

        AABB searchArea = player.getBoundingBox().inflate(10);
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, searchArea,
            e -> e != player && e.isAlive());

        LivingEntity closest = null;
        double closestDist = Double.MAX_VALUE;

        for (LivingEntity entity : entities) {
            Vec3 toEntity = entity.position().add(0, entity.getBbHeight() / 2, 0).subtract(eyePos);
            double dist = toEntity.length();

            if (dist > 10) continue;

            double dot = toEntity.normalize().dot(lookVec);
            if (dot > 0.7) {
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

            // Purple/magical wisps
            for (int i = 0; i < 25; i++) {
                double t = i / 25.0 * 6;
                double spread = (player.getRandom().nextDouble() - 0.5) * 0.5;

                // Enchanting particles for magical forgetfulness
                level.addParticle(ParticleTypes.ENCHANT,
                    player.getX() + lookVec.x * t + spread,
                    player.getEyeY() + lookVec.y * t + spread,
                    player.getZ() + lookVec.z * t + spread,
                    (player.getRandom().nextDouble() - 0.5) * 0.2,
                    0.1,
                    (player.getRandom().nextDouble() - 0.5) * 0.2);

                if (i % 5 == 0) {
                    level.addParticle(ParticleTypes.WITCH,
                        player.getX() + lookVec.x * t,
                        player.getEyeY() + lookVec.y * t,
                        player.getZ() + lookVec.z * t,
                        0, 0.05, 0);
                }
            }
        }
    }
}
