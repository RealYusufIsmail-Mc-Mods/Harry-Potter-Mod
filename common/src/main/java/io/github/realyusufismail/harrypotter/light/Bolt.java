package io.github.realyusufismail.harrypotter.light;

import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

public final class Bolt implements MovingLights.Glow {
    private static final double BLOCKS_PER_MILLI = 40 / 1000.0;
    private static final int SHORTEST_MILLIS = 100;

    private final Supplier<Vec3> tip;
    private final Vec3 anchor;
    private final Vec3 end;
    private final long firedAt;
    private Vec3 start;

    public Bolt(Supplier<Vec3> tip, Vec3 anchor, Vec3 end, long firedAt) {
        this.tip = tip;
        this.anchor = anchor;
        this.end = end;
        this.firedAt = firedAt;
    }

    @Override
    public boolean shines(long now) {
        return now - firedAt < Math.max(SHORTEST_MILLIS, start().distanceTo(end) / BLOCKS_PER_MILLI);
    }

    @Override
    public MovingLights.Spot spot(long now) {
        double length = start().distanceTo(end);
        double along = length == 0 ? 1 : Math.min(1, (now - firedAt) * BLOCKS_PER_MILLI / length);
        return new MovingLights.Spot(start().lerp(end, along), anchor);
    }

    private Vec3 start() {
        if (start == null) {
            start = tip.get();
        }
        return start;
    }
}
