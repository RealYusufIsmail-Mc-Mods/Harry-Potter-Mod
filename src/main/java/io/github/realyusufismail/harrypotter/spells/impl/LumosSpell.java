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
import net.minecraft.world.phys.HitResult;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class LumosSpell extends Spell {
    // Track light blocks per player - stores the position of their light
    private static final Map<UUID, BlockPos> PLAYER_LIGHTS = new HashMap<>();
    private static final int LIGHT_RANGE = 3; // Light appears 3 blocks in front

    public LumosSpell() {
        super("lumos", 5, 40, SpellType.CHARM);
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult) {
        if (level.isClientSide) {
            return true;
        }

        UUID playerUUID = player.getUUID();

        // Calculate position for light (3 blocks in front of player at head level)
        BlockPos lightPos = player.blockPosition()
                .offset((int) (player.getLookAngle().x * LIGHT_RANGE),
                        1, // At head level
                        (int) (player.getLookAngle().z * LIGHT_RANGE));

        // Check if player already has a light
        BlockPos existingLight = PLAYER_LIGHTS.get(playerUUID);

        if (existingLight != null) {
            // Remove old light if it exists
            if (level.getBlockState(existingLight).is(Blocks.LIGHT)) {
                level.setBlockAndUpdate(existingLight, Blocks.AIR.defaultBlockState());
            }
        }

        // Place new light block if the position is valid
        BlockState targetBlock = level.getBlockState(lightPos);
        if (targetBlock.isAir() || targetBlock.is(Blocks.LIGHT)) {
            level.setBlockAndUpdate(lightPos, Blocks.LIGHT.defaultBlockState());
            PLAYER_LIGHTS.put(playerUUID, lightPos);
        } else {
            // If blocked, try one block higher
            BlockPos altPos = lightPos.above();
            if (level.getBlockState(altPos).isAir()) {
                level.setBlockAndUpdate(altPos, Blocks.LIGHT.defaultBlockState());
                PLAYER_LIGHTS.put(playerUUID, altPos);
            }
        }

        playEffects(player, level);
        return true;
    }

    /**
     * Remove a player's light when Nox is cast
     */
    public static void removeLumos(Player player, Level level) {
        if (level.isClientSide) {
            return;
        }

        UUID playerUUID = player.getUUID();
        BlockPos lightPos = PLAYER_LIGHTS.remove(playerUUID);

        if (lightPos != null && level.getBlockState(lightPos).is(Blocks.LIGHT)) {
            level.setBlockAndUpdate(lightPos, Blocks.AIR.defaultBlockState());
        }
    }

    /**
     * Check if player has an active Lumos light
     */
    public static boolean hasActiveLumos(Player player) {
        return PLAYER_LIGHTS.containsKey(player.getUUID());
    }

    @Override
    public void playEffects(Player player, Level level) {
        if (level.isClientSide) {
            // Bright golden particles
            for (int i = 0; i < 20; i++) {
                double offsetX = (player.getRandom().nextDouble() - 0.5) * 2;
                double offsetY = (player.getRandom().nextDouble() - 0.5) * 2;
                double offsetZ = (player.getRandom().nextDouble() - 0.5) * 2;

                level.addParticle(ParticleTypes.END_ROD,
                        player.getX() + offsetX,
                        player.getEyeY() + offsetY,
                        player.getZ() + offsetZ,
                        0, 0.05, 0);
            }

            // Add some yellow sparkles
            for (int i = 0; i < 10; i++) {
                double offsetX = (player.getRandom().nextDouble() - 0.5) * 1.5;
                double offsetY = (player.getRandom().nextDouble() - 0.5) * 1.5;
                double offsetZ = (player.getRandom().nextDouble() - 0.5) * 1.5;

                level.addParticle(ParticleTypes.WAX_ON,
                        player.getX() + offsetX,
                        player.getEyeY() + offsetY,
                        player.getZ() + offsetZ,
                        0, 0.02, 0);
            }
        }

        level.playSound(null, player.blockPosition(),
                SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS, 0.7f, 1.8f);
    }
}

