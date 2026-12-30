package io.github.realyusufismail.harrypotter.spells;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class SpellCooldowns {
    // A held right click uses the wand every 4 ticks
    private static final int HOLD_TICKS = 6;
    private static final Map<UUID, Map<String, Long>> LAST_CASTS = new HashMap<>();
    private static final Map<UUID, Long> LAST_USES = new HashMap<>();

    private SpellCooldowns() {
    }

    public static boolean isReady(UUID player, Spell spell, long gameTime) {
        Long lastCast = LAST_CASTS.getOrDefault(player, Map.of()).get(spell.getName());
        return lastCast == null || gameTime < lastCast || gameTime - lastCast >= spell.getCooldownTicks();
    }

    public static void start(UUID player, Spell spell, long gameTime) {
        LAST_CASTS.computeIfAbsent(player, id -> new HashMap<>()).put(spell.getName(), gameTime);
    }

    public static boolean isHeld(UUID player, long gameTime) {
        Long lastUse = LAST_USES.put(player, gameTime);
        return lastUse != null && gameTime >= lastUse && gameTime - lastUse < HOLD_TICKS;
    }

    public static void clear(UUID player) {
        LAST_CASTS.remove(player);
        LAST_USES.remove(player);
    }
}
