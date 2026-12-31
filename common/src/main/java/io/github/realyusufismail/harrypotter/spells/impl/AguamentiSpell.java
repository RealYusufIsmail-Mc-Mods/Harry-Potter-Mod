package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.alley.AlleyProtection;
import io.github.realyusufismail.harrypotter.spells.SpellBroadcast;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Aguamenti - The Water-Making Spell
 *
 * Effects:
 * - Creates water at the target location
 * - Can extinguish fires
 * - Places water source block
 * - Useful for survival gameplay
 */
public class AguamentiSpell extends Spell {

    private static final int PLACE_DISTANCE = 3;

    public AguamentiSpell() {
        super("aguamenti", 8, 40, SpellType.CHARM);
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult, float power) {
        if (level.isClientSide) {
            return true;
        }

        if (AlleyProtection.stopsSpell(player)) {
            return false;
        }

        BlockPos targetPos = null;

        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHit = (BlockHitResult) hitResult;
            targetPos = blockHit.getBlockPos().relative(blockHit.getDirection());
        } else {
            // Place water in front of player if no block hit
            Vec3 lookVec = player.getLookAngle();
            targetPos = player.blockPosition().offset(
                (int)(lookVec.x * PLACE_DISTANCE),
                (int)(lookVec.y * PLACE_DISTANCE) + 1,
                (int)(lookVec.z * PLACE_DISTANCE)
            );
        }

        // Check if we can place water there
        BlockState currentState = level.getBlockState(targetPos);

        // Extinguish fire
        if (currentState.is(Blocks.FIRE) || currentState.is(Blocks.SOUL_FIRE)) {
            level.setBlock(targetPos, Blocks.AIR.defaultBlockState(), 3);

            level.playSound(null, targetPos,
                SoundEvents.FIRE_EXTINGUISH,
                SoundSource.BLOCKS, 1.0f, 1.0f);

            player.displayClientMessage(
                Component.literal("§b✦ Aguamenti! ✦ §7Fire extinguished"),
                true
            );
            SpellBroadcast.cast(player, this, Vec3.atCenterOf(targetPos));
            return true;
        }

        // Place water if possible
        if (currentState.isAir() || currentState.canBeReplaced(Fluids.WATER)) {
            level.setBlock(targetPos, Blocks.WATER.defaultBlockState(), 3);

            level.playSound(null, targetPos,
                SoundEvents.BUCKET_EMPTY,
                SoundSource.BLOCKS, 1.0f, 1.0f);

            player.displayClientMessage(
                Component.literal("§b✦ Aguamenti! ✦ §7Water created"),
                true
            );
            SpellBroadcast.cast(player, this, Vec3.atCenterOf(targetPos));
            return true;
        }

        player.displayClientMessage(
            Component.literal("§7Cannot create water here"),
            true
        );
        return false;
    }
}
