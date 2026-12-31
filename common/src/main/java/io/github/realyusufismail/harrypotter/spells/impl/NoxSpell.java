package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.spells.SpellBroadcast;
import io.github.realyusufismail.harrypotter.spells.CastLight;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellType;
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
            level.playSound(null, player.blockPosition(),
                    SoundEvents.FIRE_EXTINGUISH,
                    SoundSource.PLAYERS, 0.5f, 1.5f);
            SpellBroadcast.cast(player, this);
        }

        return true;
    }
}

