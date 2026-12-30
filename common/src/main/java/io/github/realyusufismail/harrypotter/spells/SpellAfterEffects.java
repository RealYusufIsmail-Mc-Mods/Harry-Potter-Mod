package io.github.realyusufismail.harrypotter.spells;

import io.github.realyusufismail.harrypotter.capabilities.WizardStatsHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class SpellAfterEffects {
    private static final Map<LivingEntity, AfterEffect> ACTIVE = new HashMap<>();

    private SpellAfterEffects() {
    }

    public static void start(Player caster, LivingEntity target, int ticks) {
        if (target.isAlive()) {
            ACTIVE.put(target, new AfterEffect(caster.getUUID(), target.level().getGameTime() + ticks));
        }
    }

    public static void countKills(ServerPlayer caster) {
        long gameTime = caster.level().getGameTime();
        ACTIVE.entrySet().removeIf(entry -> {
            LivingEntity target = entry.getKey();
            if (!entry.getValue().caster().equals(caster.getUUID())) {
                return false;
            }
            if (target.isDeadOrDying()) {
                if (diedOfAfterEffect(target.getLastDamageSource())) {
                    WizardStatsHelper.recordMagicKill(caster);
                }
                return true;
            }
            return target.isRemoved() || gameTime > entry.getValue().end();
        });
    }

    public static void clear(UUID caster) {
        ACTIVE.values().removeIf(effect -> effect.caster().equals(caster));
    }

    private static boolean diedOfAfterEffect(DamageSource source) {
        return source != null && (source.is(DamageTypes.ON_FIRE) || source.is(DamageTypes.WITHER));
    }

    private record AfterEffect(UUID caster, long end) {
    }
}
