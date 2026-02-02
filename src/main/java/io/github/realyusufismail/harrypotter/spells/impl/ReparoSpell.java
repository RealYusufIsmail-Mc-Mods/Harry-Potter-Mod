package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Reparo - The Mending Charm
 *
 * Effects:
 * - Repairs held items (restores durability)
 * - Can repair broken blocks (cracked -> normal)
 * - Restores damaged anvils
 * - Utility spell for item maintenance
 */
public class ReparoSpell extends Spell {
    private static final int REPAIR_AMOUNT = 100; // Durability restored

    public ReparoSpell() {
        super("reparo", 15, 80, SpellType.CHARM);
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult) {
        if (level.isClientSide) {
            return true;
        }

        boolean success = false;

        // First, try to repair held item
        ItemStack heldItem = player.getMainHandItem();
        if (heldItem.isDamaged()) {
            int currentDamage = heldItem.getDamageValue();
            int newDamage = Math.max(0, currentDamage - REPAIR_AMOUNT);
            heldItem.setDamageValue(newDamage);

            int repaired = currentDamage - newDamage;

            level.playSound(null, player.blockPosition(),
                SoundEvents.ANVIL_USE,
                SoundSource.PLAYERS, 0.5f, 1.5f);

            player.displayClientMessage(
                Component.literal("§a✦ Reparo! ✦ §7Restored " + repaired + " durability to " + heldItem.getHoverName().getString()),
                true
            );
            success = true;
        }

        // Also try to repair targeted block
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHit = (BlockHitResult) hitResult;
            BlockPos targetPos = blockHit.getBlockPos();
            BlockState currentState = level.getBlockState(targetPos);

            // Repair cracked stone bricks
            if (currentState.is(Blocks.CRACKED_STONE_BRICKS)) {
                level.setBlock(targetPos, Blocks.STONE_BRICKS.defaultBlockState(), 3);
                playRepairEffects(level, targetPos);
                player.displayClientMessage(
                    Component.literal("§a✦ Reparo! ✦ §7Repaired stone bricks"),
                    true
                );
                success = true;
            }
            // Repair cracked deepslate bricks
            else if (currentState.is(Blocks.CRACKED_DEEPSLATE_BRICKS)) {
                level.setBlock(targetPos, Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 3);
                playRepairEffects(level, targetPos);
                player.displayClientMessage(
                    Component.literal("§a✦ Reparo! ✦ §7Repaired deepslate bricks"),
                    true
                );
                success = true;
            }
            // Repair cracked deepslate tiles
            else if (currentState.is(Blocks.CRACKED_DEEPSLATE_TILES)) {
                level.setBlock(targetPos, Blocks.DEEPSLATE_TILES.defaultBlockState(), 3);
                playRepairEffects(level, targetPos);
                player.displayClientMessage(
                    Component.literal("§a✦ Reparo! ✦ §7Repaired deepslate tiles"),
                    true
                );
                success = true;
            }
            // Repair cracked nether bricks
            else if (currentState.is(Blocks.CRACKED_NETHER_BRICKS)) {
                level.setBlock(targetPos, Blocks.NETHER_BRICKS.defaultBlockState(), 3);
                playRepairEffects(level, targetPos);
                player.displayClientMessage(
                    Component.literal("§a✦ Reparo! ✦ §7Repaired nether bricks"),
                    true
                );
                success = true;
            }
            // Repair cracked polished blackstone bricks
            else if (currentState.is(Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS)) {
                level.setBlock(targetPos, Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), 3);
                playRepairEffects(level, targetPos);
                player.displayClientMessage(
                    Component.literal("§a✦ Reparo! ✦ §7Repaired polished blackstone bricks"),
                    true
                );
                success = true;
            }
            // Repair damaged anvils
            else if (currentState.getBlock() instanceof AnvilBlock) {
                if (currentState.is(Blocks.CHIPPED_ANVIL)) {
                    BlockState newState = Blocks.ANVIL.defaultBlockState()
                        .setValue(AnvilBlock.FACING, currentState.getValue(AnvilBlock.FACING));
                    level.setBlock(targetPos, newState, 3);
                    playRepairEffects(level, targetPos);
                    player.displayClientMessage(
                        Component.literal("§a✦ Reparo! ✦ §7Repaired chipped anvil"),
                        true
                    );
                    success = true;
                } else if (currentState.is(Blocks.DAMAGED_ANVIL)) {
                    BlockState newState = Blocks.CHIPPED_ANVIL.defaultBlockState()
                        .setValue(AnvilBlock.FACING, currentState.getValue(AnvilBlock.FACING));
                    level.setBlock(targetPos, newState, 3);
                    playRepairEffects(level, targetPos);
                    player.displayClientMessage(
                        Component.literal("§a✦ Reparo! ✦ §7Partially repaired damaged anvil"),
                        true
                    );
                    success = true;
                }
            }
        }

        if (!success) {
            player.displayClientMessage(
                Component.literal("§7Nothing to repair"),
                true
            );
            return false;
        }

        return true;
    }

    private void playRepairEffects(Level level, BlockPos pos) {
        level.playSound(null, pos,
            SoundEvents.ANVIL_USE,
            SoundSource.BLOCKS, 0.5f, 1.5f);
    }

    @Override
    public void playEffects(Player player, Level level) {
        if (level.isClientSide) {
            // Green sparkle repair particles around the player's hands
            for (int i = 0; i < 15; i++) {
                double offsetX = (player.getRandom().nextDouble() - 0.5) * 0.5;
                double offsetY = player.getRandom().nextDouble() * 0.5;
                double offsetZ = (player.getRandom().nextDouble() - 0.5) * 0.5;

                level.addParticle(ParticleTypes.HAPPY_VILLAGER,
                    player.getX() + offsetX,
                    player.getY() + 1 + offsetY,
                    player.getZ() + offsetZ,
                    0, 0.05, 0);
            }
        }
    }
}
