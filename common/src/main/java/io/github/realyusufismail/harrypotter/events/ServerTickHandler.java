package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.entities.TomReturns;
import net.minecraft.server.MinecraftServer;

public class ServerTickHandler {
    public static void onServerTick(MinecraftServer server) {
        TomReturns.tick(server);
    }
}
