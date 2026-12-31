package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.alley.AlleyProtection;
import io.github.realyusufismail.harrypotter.spells.SpellBroadcast;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellTargets;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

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
    private static final double RANGE = 15;

    public ReductoSpell() {
        super("reducto", 25, 80, SpellType.CURSE);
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

        boolean success = false;
        Vec3 impactPoint = null;
        Vec3 aim = null;

        // FIRST: Check for entities in cone (priority over blocks)
        LivingEntity target = SpellTargets.findLiving(player, RANGE, 0.85);
        if (target != null) {
            aim = SpellTargets.aimPoint(player, target);
            hurt(player, target, level.damageSources().explosion(player, player), DAMAGE * power);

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

        // SECOND: Check for block hit (only if no entity found)
        if (!success && hitResult.getType() == HitResult.Type.BLOCK) {
            if (AlleyProtection.stopsSpell(player)) {
                return false;
            }

            BlockHitResult blockHit = (BlockHitResult) hitResult;
            BlockPos targetPos = blockHit.getBlockPos();
            BlockState blockState = level.getBlockState(targetPos);

            impactPoint = Vec3.atCenterOf(targetPos);
            aim = blockHit.getLocation();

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

        if (success && impactPoint != null) {
            // Play explosion sound
            level.playSound(null, impactPoint.x, impactPoint.y, impactPoint.z,
                SoundEvents.GENERIC_EXPLODE.value(),
                SoundSource.PLAYERS, 0.8f, 1.2f);
            SpellBroadcast.cast(player, this, aim, target);
        }

        if (!success) {
            player.displayClientMessage(
                Component.literal("§7No target for Reducto"),
                true
            );
        }

        return success;
    }
}
