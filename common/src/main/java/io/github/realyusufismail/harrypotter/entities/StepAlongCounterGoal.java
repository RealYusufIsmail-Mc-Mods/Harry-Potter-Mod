package io.github.realyusufismail.harrypotter.entities;

import io.github.realyusufismail.harrypotter.alley.Shopkeepers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

class StepAlongCounterGoal extends Goal {
    private static final double SPEED = 0.3;
    private static final int RARELY = 300;
    private static final int STEP_TICKS = 40;

    private final Wizard wizard;
    private @Nullable Vec3 spot;
    private int ticks;

    StepAlongCounterGoal(Wizard wizard) {
        this.wizard = wizard;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!wizard.isShopkeeper() || wizard.isTrading() || wizard.getRandom().nextInt(reducedTickDelay(RARELY)) != 0
                || !(wizard.level() instanceof ServerLevel level)) {
            return false;
        }
        spot = Shopkeepers.stepSpot(level, wizard, wizard.getRandom().nextInt(3) - 1);
        return spot != null;
    }

    @Override
    public boolean canContinueToUse() {
        return ticks < STEP_TICKS && !wizard.isTrading() && wizard.position().distanceToSqr(spot) > 0.02;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        ticks = 0;
    }

    @Override
    public void tick() {
        ticks++;
        wizard.getMoveControl().setWantedPosition(spot.x, spot.y, spot.z, SPEED);
    }

    @Override
    public void stop() {
        if (wizard.level() instanceof ServerLevel level) {
            Shopkeepers.faceOut(level, wizard);
        }
    }
}
