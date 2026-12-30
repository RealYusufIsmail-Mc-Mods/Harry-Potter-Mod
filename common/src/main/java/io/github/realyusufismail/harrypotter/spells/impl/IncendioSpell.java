package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellAfterEffects;
import io.github.realyusufismail.harrypotter.spells.SpellTargets;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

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
    private static final double RANGE = 10;

    public IncendioSpell() {
        super("incendio", 12, 60, SpellType.JINX);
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

        // FIRST: Try to hit entities in the line of fire (cone attack)
        // This takes priority over block placement
        LivingEntity target = SpellTargets.findLiving(player, RANGE, 0.8);
        if (target != null) {
            target.setRemainingFireTicks(scaleTicks(FIRE_DURATION_SECONDS * 20, power));
            hurt(player, target, level.damageSources().magic(), FIRE_DAMAGE * power);
            SpellAfterEffects.start(player, target, target.getRemainingFireTicks());

            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.FIRECHARGE_USE,
                SoundSource.PLAYERS, 1.0f, 1.0f);

            player.displayClientMessage(
                Component.literal("§6✦ §cINCENDIO! §6✦ §7" + target.getName().getString() + " is burning!"),
                true
            );
            return true;
        }

        // SECOND: Place fire at block target if no entity found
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

        player.displayClientMessage(
            Component.literal("§7No valid target for Incendio"),
            true
        );
        return false;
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
