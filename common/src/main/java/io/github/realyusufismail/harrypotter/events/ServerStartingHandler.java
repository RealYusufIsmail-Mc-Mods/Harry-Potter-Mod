package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.worldgen.VillagePubs;
import net.minecraft.server.MinecraftServer;

public class ServerStartingHandler {
    public static void onServerStarting(MinecraftServer server) {
        VillagePubs.add(server);
    }
}
