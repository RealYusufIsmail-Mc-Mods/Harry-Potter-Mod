package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Incendio - The Fire-Making Spell
 *
 * Effects:
 * - Creates fire at the target location
 * - Sets entities on fire when hit directly
 * - Can be used for combat or utility
 */
public class IncendioSpell extends Spell {
    private static final int FIRE_DURATION_SECONDS = 5;
    private static final float FIRE_DAMAGE = 4.0f;

    public IncendioSpell() {
        super("incendio", 12, 60, SpellType.JINX);
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult) {
        if (level.isClientSide) {
            return true;
        }

        // Check for entity hit first
        if (hitResult.getType() == HitResult.Type.ENTITY) {
            EntityHitResult entityHit = (EntityHitResult) hitResult;
            if (entityHit.getEntity() instanceof LivingEntity target && target != player) {
                // Set entity on fire
                target.setRemainingFireTicks(FIRE_DURATION_SECONDS * 20);
                target.hurt(level.damageSources().magic(), FIRE_DAMAGE);

                level.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.FIRECHARGE_USE,
                    SoundSource.PLAYERS, 1.0f, 1.0f);

                player.displayClientMessage(
                    Component.literal("§6✦ §cINCENDIO! §6✦ §7" + target.getName().getString() + " is burning!"),
                    true
                );
                return true;
            }
        }

        // Place fire at block target
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHit = (BlockHitResult) hitResult;
            BlockPos targetPos = blockHit.getBlockPos().relative(blockHit.getDirection());

            BlockState currentState = level.getBlockState(targetPos);
            if (currentState.isAir() && BaseFireBlock.canBePlacedAt(level, targetPos, blockHit.getDirection())) {
                level.setBlock(targetPos, BaseFireBlock.getState(level, targetPos), 3);

                level.playSound(null, targetPos,
                    SoundEvents.FIRECHARGE_USE,
                    SoundSource.BLOCKS, 1.0f, 1.0f);

                player.displayClientMessage(
                    Component.literal("§6✦ §cIncendio! §6✦ §7Fire created"),
                    true
                );
                return true;
            }
        }

        // Try to hit nearby entities with cone attack
        LivingEntity target = findTarget(player, level);
        if (target != null) {
            target.setRemainingFireTicks(FIRE_DURATION_SECONDS * 20);
            target.hurt(level.damageSources().magic(), FIRE_DAMAGE);

            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.FIRECHARGE_USE,
                SoundSource.PLAYERS, 1.0f, 1.0f);

            player.displayClientMessage(
                Component.literal("§6✦ §cINCENDIO! §6✦ §7" + target.getName().getString() + " is burning!"),
                true
            );
            return true;
        }

        player.displayClientMessage(
            Component.literal("§7No valid target for Incendio"),
            true
        );
        return false;
    }

    private LivingEntity findTarget(Player player, Level level) {
        Vec3 lookVec = player.getLookAngle();
        Vec3 eyePos = player.getEyePosition();

        AABB searchArea = player.getBoundingBox().inflate(10);
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, searchArea,
            e -> e != player && e.isAlive());

        for (LivingEntity entity : entities) {
            Vec3 toEntity = entity.position().add(0, entity.getBbHeight() / 2, 0).subtract(eyePos);
            double dist = toEntity.length();

            if (dist > 10) continue;

            double dot = toEntity.normalize().dot(lookVec);
            if (dot > 0.8) {
                return entity;
            }
        }
        return null;
    }

    @Override
    public void playEffects(Player player, Level level) {
        if (level.isClientSide) {
            Vec3 lookVec = player.getLookAngle();

            // Fire particles
            for (int i = 0; i < 30; i++) {
                double t = i / 30.0 * 6;
                double spread = (player.getRandom().nextDouble() - 0.5) * 0.4;

                level.addParticle(ParticleTypes.FLAME,
                    player.getX() + lookVec.x * t + spread,
                    player.getEyeY() + lookVec.y * t + spread,
                    player.getZ() + lookVec.z * t + spread,
                    lookVec.x * 0.1, lookVec.y * 0.1, lookVec.z * 0.1);

                if (i % 3 == 0) {
                    level.addParticle(ParticleTypes.LAVA,
                        player.getX() + lookVec.x * t,
                        player.getEyeY() + lookVec.y * t,
                        player.getZ() + lookVec.z * t,
                        0, 0, 0);
                }
            }
        }
    }
}
