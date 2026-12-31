package io.github.realyusufismail.harrypotter.light;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

public final class LitPlayers {
    private static volatile Set<UUID> lit = Set.of();

    private LitPlayers() {
    }

    public static Set<UUID> get() {
        return lit;
    }

    public static void set(Collection<UUID> players) {
        lit = Set.copyOf(players);
    }

    public static void clear() {
        lit = Set.of();
    }
}
