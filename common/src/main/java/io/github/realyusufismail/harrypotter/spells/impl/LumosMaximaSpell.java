package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.spells.SpellBroadcast;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterSounds;
import io.github.realyusufismail.harrypotter.entities.LumosMaximaEntity;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class LumosMaximaSpell extends Spell {
    private static final float PROJECTILE_SPEED = 1.5f;

    public LumosMaximaSpell() {
        super("lumos_maxima", 20, 200, SpellType.CHARM);
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult, float power) {
        if (level.isClientSide) {
            return true;
        }

        LumosMaximaEntity ball = new LumosMaximaEntity(level, player);
        ball.send(player.getLookAngle(), PROJECTILE_SPEED);
        level.addFreshEntity(ball);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                HarryPotterSounds.LUMOS_MAXIMA_CAST.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
        SpellBroadcast.cast(player, this);
        return true;
    }
}
