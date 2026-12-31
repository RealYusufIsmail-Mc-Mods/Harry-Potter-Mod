package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.alley.AlleyLayout;
import io.github.realyusufismail.harrypotter.alley.DiagonAlley;
import net.minecraft.server.MinecraftServer;

public class ServerStartedHandler {
    public static void onServerStarted(MinecraftServer server) {
        AlleyLayout.of(server);
        DiagonAlley.replaceOldStreet(server);
    }
}
