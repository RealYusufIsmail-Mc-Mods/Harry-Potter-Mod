package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.spells.CastLight;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class NoxSpell extends Spell {

    public NoxSpell() {
        super("nox", 2, 20, SpellType.CHARM); // Lower cost than Lumos
    }

    @Override
    public CastLight castLight() {
        return CastLight.NONE;
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult, float power) {
        if (!level.isClientSide) {
            // Remove the player's Lumos light
            LumosSpell.removeLumos(player, level);
        }

        playEffects(player, level);
        return true;
    }

    @Override
    public void playEffects(Player player, Level level) {
        if (level.isClientSide) {
            // Dark smoke particles for light extinguishing
            for (int i = 0; i < 15; i++) {
                double offsetX = (player.getRandom().nextDouble() - 0.5) * 1.5;
                double offsetY = (player.getRandom().nextDouble() - 0.5) * 1.5;
                double offsetZ = (player.getRandom().nextDouble() - 0.5) * 1.5;

                level.addParticle(ParticleTypes.SMOKE,
                        player.getX() + offsetX,
                        player.getEyeY() + offsetY,
                        player.getZ() + offsetZ,
                        0, -0.02, 0);
            }
        }

        level.playSound(null, player.blockPosition(),
                SoundEvents.FIRE_EXTINGUISH,
                SoundSource.PLAYERS, 0.5f, 1.5f);
    }
}

