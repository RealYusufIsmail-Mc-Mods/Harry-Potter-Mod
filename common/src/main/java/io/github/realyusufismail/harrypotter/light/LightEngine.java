package io.github.realyusufismail.harrypotter.light;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class LightEngine {
    public static final int MAX_RADIUS = 14;
    public static final int UPDATE_MILLIS = 50;
    private static final Field[] DARK = new Field[0];

    private final LightSpace space;
    private final LightFlood flood = new LightFlood();
    private final List<LightSource> sources = new ArrayList<>();
    private final List<Field> replaced = new ArrayList<>();
    private final List<Field> replacements = new ArrayList<>();
    private int floods;
    private int distancePasses;
    // never written to after it is published, so level() needs no lock
    private volatile Field[] fields = DARK;

    public LightEngine(LightSpace space) {
        this.space = space;
    }

    public void start(LightSource source) {
        sources.add(source);
    }

    public float level(int x, int y, int z) {
        return brightest(fields, x, y, z) / 16f;
    }

    public void blockChanged(int x, int y, int z) {
        for (LightSource source : sources) {
            int atX = source.lit ? source.blockX : (int) Math.floor(source.anchorX);
            int atY = source.lit ? source.blockY : (int) Math.floor(source.anchorY);
            int atZ = source.lit ? source.blockZ : (int) Math.floor(source.anchorZ);
            if (Math.abs(x - atX) <= source.reach && Math.abs(y - atY) <= source.reach
                    && Math.abs(z - atZ) <= source.reach) {
                source.blocksChanged = true;
            }
        }
    }

    public Set<Section> update(long nowMillis) {
        replaced.clear();
        replacements.clear();
        for (int i = 0; i < sources.size(); i++) {
            LightSource source = sources.get(i);
            if (!due(source, nowMillis)) {
                continue;
            }
            Field old = source.field;
            if (source.stopping && source.fade == 0) {
                source.field = null;
                sources.remove(i--);
            } else {
                source.field = shine(source);
            }
            if (old != source.field) {
                replaced.add(old);
                replacements.add(source.field);
            }
        }
        if (replaced.isEmpty()) {
            return Set.of();
        }
        Field[] before = fields;
        Field[] after = snapshot();
        fields = after;
        return changedSections(before, after);
    }

    public void clear() {
        sources.clear();
        fields = DARK;
    }

    public int sources() {
        return sources.size();
    }

    public int floods() {
        return floods;
    }

    public int distancePasses() {
        return distancePasses;
    }

    private boolean due(LightSource source, long now) {
        if (!source.started) {
            source.started = true;
            source.fadeStart = now;
        }
        if (source.stopRequested && !source.stopping) {
            source.stopping = true;
            source.fadeStart = now;
            source.fadeFrom = source.fade;
        }
        boolean fading = source.stopping || source.fade < 1;
        if (!fading && !source.moved && !source.blocksChanged && !source.strengthChanged) {
            return false;
        }
        if (source.updated && now - source.updatedAt < UPDATE_MILLIS) {
            return false;
        }
        source.updated = true;
        source.updatedAt = now;
        long elapsed = now - source.fadeStart;
        if (source.stopping) {
            source.fade = source.fadeOutMillis == 0 ? 0
                    : Math.max(0, source.fadeFrom - elapsed / (float) source.fadeOutMillis);
        } else {
            source.fade = source.fadeInMillis == 0 ? 1 : Math.min(1, elapsed / (float) source.fadeInMillis);
        }
        return true;
    }

    private Field shine(LightSource source) {
        source.strengthChanged = false;
        if (source.moved || source.blocksChanged) {
            int oldX = source.blockX;
            int oldY = source.blockY;
            int oldZ = source.blockZ;
            boolean wasLit = source.lit;
            source.lit = LightFlood.place(space, source);
            if (source.lit && (!wasLit || source.blocksChanged
                    || source.blockX != oldX || source.blockY != oldY || source.blockZ != oldZ)) {
                flood.flood(space, source);
                floods++;
            }
            source.moved = false;
            source.blocksChanged = false;
        }
        return source.lit ? distances(source) : null;
    }

    private Field distances(LightSource source) {
        distancePasses++;
        int reach = source.reach;
        int side = 2 * reach + 1;
        byte[] levels = new byte[side * side * side];
        float scale = source.strength * source.fade * 16;
        double offsetX = source.blockX + 0.5 - source.lightX;
        double offsetY = source.blockY + 0.5 - source.lightY;
        double offsetZ = source.blockZ + 0.5 - source.lightZ;
        for (int i = 0; i < source.reached; i++) {
            int cell = source.cells[i];
            int dx = LightFlood.DX[cell];
            int dy = LightFlood.DY[cell];
            int dz = LightFlood.DZ[cell];
            double x = offsetX + dx;
            double y = offsetY + dy;
            double z = offsetZ + dz;
            float distance = (float) Math.sqrt(x * x + y * y + z * z) + source.detours[i];
            if (distance < source.radius) {
                levels[dx + reach + side * (dz + reach + side * (dy + reach))] =
                        (byte) Math.round(scale * falloff(distance / source.radius));
            }
        }
        return new Field(source.blockX - reach, source.blockY - reach, source.blockZ - reach, side, levels);
    }

    private static float falloff(float t) {
        return 1 - t * t * (3 - 2 * t);
    }

    private Field[] snapshot() {
        int count = 0;
        for (LightSource source : sources) {
            if (source.field != null) {
                count++;
            }
        }
        Field[] snapshot = new Field[count];
        int next = 0;
        for (LightSource source : sources) {
            if (source.field != null) {
                snapshot[next++] = source.field;
            }
        }
        return snapshot;
    }

    // The brightest light wins, so a block can only change where one of the replaced lights changed
    private Set<Section> changedSections(Field[] before, Field[] after) {
        Set<Section> changed = new HashSet<>();
        for (int i = 0; i < replaced.size(); i++) {
            Field old = replaced.get(i);
            Field replacement = replacements.get(i);
            compare(old, old, replacement, before, after, changed);
            compare(replacement, old, replacement, before, after, changed);
        }
        return changed;
    }

    private static void compare(Field area, Field old, Field replacement, Field[] before, Field[] after,
                                Set<Section> changed) {
        if (area == null) {
            return;
        }
        int maxX = area.minX + area.side - 1;
        int maxY = area.minY + area.side - 1;
        int maxZ = area.minZ + area.side - 1;
        for (int x = area.minX >> 4; x <= maxX >> 4; x++) {
            for (int y = area.minY >> 4; y <= maxY >> 4; y++) {
                for (int z = area.minZ >> 4; z <= maxZ >> 4; z++) {
                    Section section = new Section(x, y, z);
                    if (!changed.contains(section) && differs(section, area, old, replacement, before, after)) {
                        changed.add(section);
                    }
                }
            }
        }
    }

    private static boolean differs(Section section, Field area, Field old, Field replacement,
                                   Field[] before, Field[] after) {
        int minX = Math.max(area.minX, section.x << 4);
        int minY = Math.max(area.minY, section.y << 4);
        int minZ = Math.max(area.minZ, section.z << 4);
        int maxX = Math.min(area.minX + area.side, (section.x << 4) + 16);
        int maxY = Math.min(area.minY + area.side, (section.y << 4) + 16);
        int maxZ = Math.min(area.minZ + area.side, (section.z << 4) + 16);
        for (int y = minY; y < maxY; y++) {
            for (int z = minZ; z < maxZ; z++) {
                for (int x = minX; x < maxX; x++) {
                    int was = old == null ? 0 : old.at(x, y, z);
                    int is = replacement == null ? 0 : replacement.at(x, y, z);
                    if (rounded(was) != rounded(is)
                            && rounded(brightest(before, x, y, z)) != rounded(brightest(after, x, y, z))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static int rounded(int sixteenths) {
        return sixteenths + 8 >> 4;
    }

    private static int brightest(Field[] fields, int x, int y, int z) {
        int best = 0;
        for (Field field : fields) {
            best = Math.max(best, field.at(x, y, z));
        }
        return best;
    }

    public record Section(int x, int y, int z) {
    }

    // The light of one source, in sixteenths of a level
    record Field(int minX, int minY, int minZ, int side, byte[] levels) {
        int at(int x, int y, int z) {
            int dx = x - minX;
            int dy = y - minY;
            int dz = z - minZ;
            if (Integer.compareUnsigned(dx, side) >= 0 || Integer.compareUnsigned(dy, side) >= 0
                    || Integer.compareUnsigned(dz, side) >= 0) {
                return 0;
            }
            return levels[dx + side * (dz + side * dy)] & 0xFF;
        }
    }
}
