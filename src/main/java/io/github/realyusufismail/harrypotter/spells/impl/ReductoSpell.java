package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Reducto - The Reductor Curse
 *
 * Effects:
 * - Blasts solid objects to pieces
 * - Can break blocks (non-bedrock)
 * - Deals explosion damage to entities
 * - Powerful offensive spell
 */
public class ReductoSpell extends Spell {
    private static final float DAMAGE = 8.0f;

    public ReductoSpell() {
        super("reducto", 25, 80, SpellType.CURSE);
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult) {
        if (level.isClientSide) {
            return true;
        }

        boolean success = false;
        Vec3 impactPoint = null;

        // Check for entity hit
        if (hitResult.getType() == HitResult.Type.ENTITY) {
            EntityHitResult entityHit = (EntityHitResult) hitResult;
            if (entityHit.getEntity() instanceof LivingEntity target && target != player) {
                target.hurt(level.damageSources().explosion(player, player), DAMAGE);

                // Strong knockback
                Vec3 knockbackDir = target.position().subtract(player.position()).normalize();
                target.knockback(1.5, -knockbackDir.x, -knockbackDir.z);

                impactPoint = target.position().add(0, target.getBbHeight() / 2, 0);

                player.displayClientMessage(
                    Component.literal("§4✦ §cREDUCTO! §4✦ §7Blasted " + target.getName().getString()),
                    true
                );
                success = true;
            }
        }

        // Check for block hit
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHit = (BlockHitResult) hitResult;
            BlockPos targetPos = blockHit.getBlockPos();
            BlockState blockState = level.getBlockState(targetPos);

            impactPoint = Vec3.atCenterOf(targetPos);

            // Can't break certain blocks
            if (!blockState.is(Blocks.BEDROCK) &&
                !blockState.is(Blocks.END_PORTAL_FRAME) &&
                !blockState.is(Blocks.END_PORTAL) &&
                !blockState.is(Blocks.NETHER_PORTAL) &&
                !blockState.is(Blocks.COMMAND_BLOCK) &&
                !blockState.is(Blocks.CHAIN_COMMAND_BLOCK) &&
                !blockState.is(Blocks.REPEATING_COMMAND_BLOCK) &&
                !blockState.is(Blocks.STRUCTURE_BLOCK) &&
                !blockState.is(Blocks.BARRIER) &&
                blockState.getDestroySpeed(level, targetPos) >= 0) { // Prevent breaking unbreakable blocks

                // Check if player can break blocks (mob griefing rules)
                if (level.mayInteract(player, targetPos)) {
                    level.destroyBlock(targetPos, true, player);

                    player.displayClientMessage(
                        Component.literal("§4✦ §cReducto! §4✦ §7Block destroyed"),
                        true
                    );
                    success = true;
                }
            }
        }

        // Cone attack for nearby entities
        if (!success) {
            LivingEntity target = findTarget(player, level);
            if (target != null) {
                target.hurt(level.damageSources().explosion(player, player), DAMAGE);
                Vec3 knockbackDir = target.position().subtract(player.position()).normalize();
                target.knockback(1.5, -knockbackDir.x, -knockbackDir.z);

                impactPoint = target.position().add(0, target.getBbHeight() / 2, 0);

                player.displayClientMessage(
                    Component.literal("§4✦ §cREDUCTO! §4✦ §7Blasted " + target.getName().getString()),
                    true
                );
                success = true;
            }
        }

        if (success && impactPoint != null) {
            // Play explosion sound
            level.playSound(null, impactPoint.x, impactPoint.y, impactPoint.z,
                SoundEvents.GENERIC_EXPLODE.value(),
                SoundSource.PLAYERS, 0.8f, 1.2f);
        }

        if (!success) {
            player.displayClientMessage(
                Component.literal("§7No target for Reducto"),
                true
            );
        }

        return success;
    }

    private LivingEntity findTarget(Player player, Level level) {
        Vec3 lookVec = player.getLookAngle();
        Vec3 eyePos = player.getEyePosition();

        AABB searchArea = player.getBoundingBox().inflate(15);
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, searchArea,
            e -> e != player && e.isAlive());

        LivingEntity closest = null;
        double closestDist = Double.MAX_VALUE;

        for (LivingEntity entity : entities) {
            Vec3 toEntity = entity.position().add(0, entity.getBbHeight() / 2, 0).subtract(eyePos);
            double dist = toEntity.length();

            if (dist > 15) continue;

            double dot = toEntity.normalize().dot(lookVec);
            if (dot > 0.85) {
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

            // Explosive red particles
            for (int i = 0; i < 40; i++) {
                double t = i / 40.0 * 10;
                double spread = (player.getRandom().nextDouble() - 0.5) * 0.5;

                level.addParticle(ParticleTypes.CRIT,
                    player.getX() + lookVec.x * t + spread,
                    player.getEyeY() + lookVec.y * t + spread,
                    player.getZ() + lookVec.z * t + spread,
                    lookVec.x * 0.3 + spread * 0.2,
                    lookVec.y * 0.3,
                    lookVec.z * 0.3 + spread * 0.2);

                if (i % 4 == 0) {
                    level.addParticle(ParticleTypes.EXPLOSION,
                        player.getX() + lookVec.x * t,
                        player.getEyeY() + lookVec.y * t,
                        player.getZ() + lookVec.z * t,
                        0, 0, 0);
                }
            }
        }
    }
}
