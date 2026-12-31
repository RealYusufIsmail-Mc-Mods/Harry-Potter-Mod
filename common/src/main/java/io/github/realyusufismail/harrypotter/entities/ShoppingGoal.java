package io.github.realyusufismail.harrypotter.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class ShoppingGoal extends Goal {
    private static final double SPEED = 0.5;
    private static final double THERE = 0.7;
    private static final double IN_THE_DOORWAY = 0.35;
    private static final double TOO_CLOSE = 1.6;
    private static final int DOORWAY_TICKS = 40;
    private static final int PATIENCE = 400;

    private final Wizard wizard;
    private int ticks;
    private int pause;

    ShoppingGoal(Wizard wizard) {
        this.wizard = wizard;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        return !wizard.isShopkeeper() && !wizard.route().isEmpty();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        Stop stop = wizard.route().peek();
        if (stop == null) {
            return;
        }
        if (pause > 0) {
            look(stop);
            if (--pause == 0 || isInTheWay()) {
                next();
            }
            return;
        }
        ticks++;
        if (stop.kind() == Kind.OUT || stop.kind() == Kind.IN) {
            throughTheDoor(stop);
        } else if (isAt(stop.pos(), THERE)) {
            wizard.getNavigation().stop();
            if (stop.kind() == Kind.WINDOW) {
                pause = 100 + wizard.getRandom().nextInt(200);
                wizard.faceTheCustomers(stop.yaw());
            } else {
                next();
            }
        } else if (ticks > PATIENCE) {
            wizard.discard();
        } else if (wizard.getNavigation().isDone() && ticks % 10 == 1) {
            Path path = wizard.getNavigation().createPath(BlockPos.containing(stop.pos()), 0);
            wizard.getNavigation().moveTo(path, SPEED);
        }
    }

    private void throughTheDoor(Stop stop) {
        if (ticks == 1) {
            wizard.getNavigation().stop();
            wizard.openDoor(stop.door());
        }
        if (isAt(stop.pos(), IN_THE_DOORWAY) || ticks > DOORWAY_TICKS) {
            wizard.closeDoor();
            if (stop.kind() == Kind.IN) {
                wizard.discard();
            } else {
                next();
            }
        } else {
            wizard.getMoveControl().setWantedPosition(stop.pos().x, stop.pos().y, stop.pos().z, SPEED);
        }
    }

    private void look(Stop stop) {
        Vec3 ahead = wizard.getEyePosition().add(Vec3.directionFromRotation(0, stop.yaw()).scale(3));
        wizard.getLookControl().setLookAt(ahead.x, ahead.y, ahead.z);
    }

    private boolean isInTheWay() {
        return wizard.level().hasNearbyAlivePlayer(wizard.getX(), wizard.getY(), wizard.getZ(), TOO_CLOSE);
    }

    private boolean isAt(Vec3 pos, double reach) {
        return Math.abs(wizard.getX() - pos.x) < reach && Math.abs(wizard.getZ() - pos.z) < reach
                && Math.abs(wizard.getY() - pos.y) < 1;
    }

    private void next() {
        wizard.route().poll();
        ticks = 0;
        pause = 0;
    }

    public enum Kind {
        OUT, WALK, WINDOW, IN
    }

    public record Stop(Vec3 pos, Kind kind, @Nullable BlockPos door, float yaw) {
    }
}
