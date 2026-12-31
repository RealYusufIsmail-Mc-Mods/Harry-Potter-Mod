package io.github.realyusufismail.harrypotter.light;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public final class MovingLights {
    public static final int MAX_LIGHTS = 16;

    private final Map<Object, Light> lights = new HashMap<>();

    public boolean contains(Object key) {
        return lights.containsKey(key);
    }

    public int size() {
        return lights.size();
    }

    public void put(Object key, LightStyle style, Glow glow) {
        Light replaced = lights.put(key, new Light(style, glow));
        if (replaced != null) {
            replaced.source.drop();
        }
    }

    public void clear() {
        lights.clear();
    }

    public void frame(LightEngine engine, long now, Vec3 camera, boolean blockCentres) {
        List<Light> wanted = new ArrayList<>();
        Iterator<Light> all = lights.values().iterator();
        while (all.hasNext()) {
            Light light = all.next();
            boolean shines = light.glow.shines(now);
            Spot spot = light.glow.spot(now);
            if (spot != null) {
                light.spot = blockCentres ? spot.centred() : spot;
            }
            if (shines) {
                light.stopped = false;
            } else if (!light.stopped) {
                light.stopped = true;
                light.stoppedAt = now;
            } else if (now - light.stoppedAt > 2L * light.fadeOutMillis) {
                light.source.drop();
                all.remove();
                continue;
            }
            if (light.spot != null && (shines || light.inEngine)) {
                wanted.add(light);
            }
        }
        wanted.sort(Comparator.comparingDouble(light -> light.spot.light().distanceToSqr(camera)));
        for (int i = 0; i < wanted.size(); i++) {
            Light light = wanted.get(i);
            if (i >= MAX_LIGHTS) {
                light.source.drop();
                light.inEngine = false;
                light.on = false;
                continue;
            }
            Vec3 position = light.spot.light();
            Vec3 anchor = light.spot.anchor();
            light.source.move(position.x, position.y, position.z, anchor.x, anchor.y, anchor.z);
            if (!light.stopped) {
                if (!light.on) {
                    engine.start(light.source);
                    light.on = true;
                    light.inEngine = true;
                }
            } else if (light.on) {
                light.source.stop();
                light.on = false;
            }
        }
    }

    public interface Glow {
        boolean shines(long now);

        // null leaves the light where it was
        Spot spot(long now);
    }

    public record Spot(Vec3 light, Vec3 anchor) {
        private Spot centred() {
            return new Spot(Vec3.atCenterOf(BlockPos.containing(light)), Vec3.atCenterOf(BlockPos.containing(anchor)));
        }
    }

    private static final class Light {
        private final LightSource source;
        private final Glow glow;
        private final int fadeOutMillis;
        private Spot spot;
        private boolean on;
        private boolean inEngine;
        private boolean stopped;
        private long stoppedAt;

        private Light(LightStyle style, Glow glow) {
            this.source = style.source();
            this.glow = glow;
            this.fadeOutMillis = style.fadeOutMillis();
        }
    }
}
