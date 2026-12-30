package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Alohomora - The Unlocking Charm
 *
 * Used to unlock doors and containers.
 *
 * Effects:
 * - Opens iron doors temporarily (by powering them)
 * - Opens fence gates
 * - Opens trapdoors
 * - Useful for exploration
 */
public class AlohomoraSpell extends Spell {

    public AlohomoraSpell() {
        super("alohomora", 5, 20, SpellType.CHARM);
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult, float power) {
        if (level.isClientSide) {
            return true;
        }

        if (hitResult.getType() != HitResult.Type.BLOCK) {
            player.displayClientMessage(
                Component.literal("§7Point at a door or gate to unlock"),
                true
            );
            return false;
        }

        BlockHitResult blockHit = (BlockHitResult) hitResult;
        BlockPos targetPos = blockHit.getBlockPos();
        BlockState blockState = level.getBlockState(targetPos);

        // Check if it's an openable block
        boolean opened = false;
        String blockName = "";

        // Iron doors - these need special handling
        if (blockState.is(Blocks.IRON_DOOR)) {
            // Toggle the door by changing its open state
            net.minecraft.world.level.block.DoorBlock doorBlock = (net.minecraft.world.level.block.DoorBlock) blockState.getBlock();
            doorBlock.setOpen(null, level, blockState, targetPos, true);
            opened = true;
            blockName = "iron door";
        }
        // Iron trapdoors
        else if (blockState.is(Blocks.IRON_TRAPDOOR)) {
            net.minecraft.world.level.block.TrapDoorBlock trapDoorBlock = (net.minecraft.world.level.block.TrapDoorBlock) blockState.getBlock();
            BlockState newState = blockState.cycle(net.minecraft.world.level.block.TrapDoorBlock.OPEN);
            level.setBlock(targetPos, newState, 3);
            level.levelEvent(null, newState.getValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN) ? 1037 : 1036, targetPos, 0);
            opened = true;
            blockName = "iron trapdoor";
        }
        // Wooden doors (for convenience)
        else if (blockState.getBlock() instanceof net.minecraft.world.level.block.DoorBlock doorBlock) {
            doorBlock.setOpen(null, level, blockState, targetPos, !blockState.getValue(net.minecraft.world.level.block.DoorBlock.OPEN));
            opened = true;
            blockName = "door";
        }
        // Fence gates
        else if (blockState.getBlock() instanceof net.minecraft.world.level.block.FenceGateBlock) {
            BlockState newState = blockState.cycle(net.minecraft.world.level.block.FenceGateBlock.OPEN);
            level.setBlock(targetPos, newState, 3);
            level.levelEvent(null, newState.getValue(net.minecraft.world.level.block.FenceGateBlock.OPEN) ? 1008 : 1014, targetPos, 0);
            opened = true;
            blockName = "gate";
        }
        // Trapdoors
        else if (blockState.getBlock() instanceof net.minecraft.world.level.block.TrapDoorBlock) {
            BlockState newState = blockState.cycle(net.minecraft.world.level.block.TrapDoorBlock.OPEN);
            level.setBlock(targetPos, newState, 3);
            opened = true;
            blockName = "trapdoor";
        }

        if (opened) {
            level.playSound(null, targetPos,
                SoundEvents.CHEST_LOCKED,
                SoundSource.BLOCKS, 1.0f, 1.5f);

            player.displayClientMessage(
                Component.literal("§6✦ Alohomora! ✦ §7Unlocked " + blockName),
                true
            );
            return true;
        }

        player.displayClientMessage(
            Component.literal("§7This cannot be unlocked with Alohomora"),
            true
        );
        return false;
    }

    @Override
    public void playEffects(Player player, Level level) {
        if (level.isClientSide) {
            Vec3 lookVec = player.getLookAngle();

            // Golden key-like sparkles
            for (int i = 0; i < 20; i++) {
                double t = i / 20.0 * 4;
                double spread = (player.getRandom().nextDouble() - 0.5) * 0.2;

                level.addParticle(ParticleTypes.ENCHANTED_HIT,
                    player.getX() + lookVec.x * t + spread,
                    player.getEyeY() + lookVec.y * t + spread,
                    player.getZ() + lookVec.z * t + spread,
                    0, 0.05, 0);
            }
        }
    }
}
