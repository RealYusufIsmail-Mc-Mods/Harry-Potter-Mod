package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class LumosSpell extends Spell {
    public LumosSpell() {
        super("lumos", 5, 40, SpellType.CHARM);
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult) {
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHit = (BlockHitResult) hitResult;
            BlockPos pos = blockHit.getBlockPos().relative(blockHit.getDirection());
            BlockState state = level.getBlockState(pos);

            // Toggle: If there's a light block, remove it (Nox). Otherwise, place it (Lumos)
            if (state.is(Blocks.LIGHT)) {
                // Cast Nox - remove the light
                level.removeBlock(pos, false);
                playNoxEffects(player, level);
                return true;
            } else if (state.isAir()) {
                // Cast Lumos - place the light
                level.setBlock(pos, Blocks.LIGHT.defaultBlockState(), 3);
                playEffects(player, level);
                return true;
            }
        }
        return false;
    }

    @Override
    public void playEffects(Player player, Level level) {
        if (level.isClientSide) {
            for (int i = 0; i < 10; i++) {
                double offsetX = (player.getRandom().nextDouble() - 0.5) * 2;
                double offsetY = (player.getRandom().nextDouble() - 0.5) * 2;
                double offsetZ = (player.getRandom().nextDouble() - 0.5) * 2;

                level.addParticle(ParticleTypes.END_ROD,
                        player.getX() + offsetX,
                        player.getEyeY() + offsetY,
                        player.getZ() + offsetZ,
                        0, 0.05, 0);
            }
        }

        level.playSound(null, player.blockPosition(),
                SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS, 0.5f, 1.5f);
    }

    /**
     * Play effects when light is turned off (Nox)
     */
    private void playNoxEffects(Player player, Level level) {
        if (level.isClientSide) {
            for (int i = 0; i < 8; i++) {
                double offsetX = (player.getRandom().nextDouble() - 0.5) * 2;
                double offsetY = (player.getRandom().nextDouble() - 0.5) * 2;
                double offsetZ = (player.getRandom().nextDouble() - 0.5) * 2;

                level.addParticle(ParticleTypes.SMOKE,
                        player.getX() + offsetX,
                        player.getEyeY() + offsetY,
                        player.getZ() + offsetZ,
                        0, 0.02, 0);
            }
        }

        level.playSound(null, player.blockPosition(),
                SoundEvents.FIRE_EXTINGUISH,
                SoundSource.PLAYERS, 0.3f, 0.8f);
    }
}

