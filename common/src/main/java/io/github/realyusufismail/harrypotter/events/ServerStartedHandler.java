package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.alley.DiagonAlley;
import net.minecraft.server.MinecraftServer;

public class ServerStartedHandler {
    public static void onServerStarted(MinecraftServer server) {
        DiagonAlley.replaceOldStreet(server);
    }
}
