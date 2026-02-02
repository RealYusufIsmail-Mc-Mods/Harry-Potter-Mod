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
 * Petrificus Totalus - The Full Body-Bind Curse
 *
 * Effects:
 * - Completely immobilizes the target
 * - Target cannot move or attack for 8 seconds
 * - Applies maximum slowness and mining fatigue
 * - Does not deal damage
 */
public class PetrificusTotalusSpell extends Spell {
    private static final int BIND_DURATION_TICKS = 160; // 8 seconds

    public PetrificusTotalusSpell() {
        super("petrificus_totalus", 18, 100, SpellType.JINX);
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult) {
        if (level.isClientSide) {
            return true;
        }

        LivingEntity target = findTarget(player, level, hitResult);

        if (target == null) {
            player.displayClientMessage(
                Component.literal("§7No target found for Petrificus Totalus"),
                true
            );
            return false;
        }

        // Apply complete immobilization effects
        // Maximum slowness - essentially frozen
        target.addEffect(new MobEffectInstance(
            MobEffects.MOVEMENT_SLOWDOWN,
            BIND_DURATION_TICKS,
            255, // Maximum slowness
            false, true, true
        ));

        // Prevent jumping
        target.addEffect(new MobEffectInstance(
            MobEffects.JUMP,
            BIND_DURATION_TICKS,
            128, // Negative jump boost = can't jump
            false, true, true
        ));

        // Mining fatigue - can't break blocks
        target.addEffect(new MobEffectInstance(
            MobEffects.DIG_SLOWDOWN,
            BIND_DURATION_TICKS,
            4, // Mining Fatigue V
            false, true, true
        ));

        // Weakness - can't deal damage
        target.addEffect(new MobEffectInstance(
            MobEffects.WEAKNESS,
            BIND_DURATION_TICKS,
            4, // Weakness V
            false, true, true
        ));

        // Blindness for extra effect
        target.addEffect(new MobEffectInstance(
            MobEffects.BLINDNESS,
            BIND_DURATION_TICKS / 2,
            0,
            false, true, true
        ));

        // Play sound
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
            SoundEvents.GLASS_PLACE,
            SoundSource.PLAYERS, 1.0f, 0.5f);

        player.displayClientMessage(
            Component.literal("§d✦ §5PETRIFICUS TOTALUS! §d✦ §7" + target.getName().getString() + " is petrified!"),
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

        // Cone search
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

            // Stone/gray particles
            for (int i = 0; i < 25; i++) {
                double t = i / 25.0 * 8;
                double spread = (player.getRandom().nextDouble() - 0.5) * 0.3;

                level.addParticle(ParticleTypes.ASH,
                    player.getX() + lookVec.x * t + spread,
                    player.getEyeY() + lookVec.y * t + spread,
                    player.getZ() + lookVec.z * t + spread,
                    0, 0, 0);
            }
        }
    }
}
