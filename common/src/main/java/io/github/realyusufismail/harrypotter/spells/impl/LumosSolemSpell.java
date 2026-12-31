package io.github.realyusufismail.harrypotter.spells.impl;

import io.github.realyusufismail.harrypotter.advancements.WizardProgress;
import io.github.realyusufismail.harrypotter.spells.SpellBroadcast;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterSounds;
import io.github.realyusufismail.harrypotter.spells.CastLight;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellAfterEffects;
import io.github.realyusufismail.harrypotter.spells.SpellTargets;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import java.util.List;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class LumosSolemSpell extends Spell {
    private static final int FIRE_DURATION_SECONDS = 8;
    private static final double RANGE = 8;

    public LumosSolemSpell() {
        super("lumos_solem", 25, 200, SpellType.CHARM);
    }

    @Override
    public boolean usesWandPower() {
        return true;
    }

    @Override
    public CastLight castLight() {
        return CastLight.BURST;
    }

    @Override
    public boolean cast(Player player, Level level, HitResult hitResult, float power) {
        if (level.isClientSide) {
            return true;
        }

        List<LivingEntity> reached = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(RANGE),
                target -> isReached(player, target));
        for (LivingEntity target : reached) {
            int alreadyBurning = target.getRemainingFireTicks();
            target.igniteForTicks(scaleTicks(FIRE_DURATION_SECONDS * 20, power));
            if (target.getRemainingFireTicks() > alreadyBurning) {
                SpellAfterEffects.start(player, target, target.getRemainingFireTicks());
            }
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                HarryPotterSounds.LUMOS_SOLEM_CAST.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
        SpellBroadcast.cast(player, this);
        if (reached.stream().anyMatch(target -> !target.fireImmune())) {
            WizardProgress.moment(player, WizardProgress.BURNED_UNDEAD);
        }
        return true;
    }

    private static boolean isReached(Player caster, LivingEntity target) {
        return target.isAlive() && !(target instanceof Player) && target.getType().is(EntityTypeTags.UNDEAD)
                && !(target instanceof AbstractHorse horse && horse.isTamed()) && caster.distanceTo(target) <= RANGE && SpellTargets.canReach(caster, target);
    }
}
