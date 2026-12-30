package io.github.realyusufismail.harrypotter.network;

import io.github.realyusufismail.harrypotter.platform.Services;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class PacketHandler {
    public static <T extends CustomPacketPayload> void sendToServer(T packet) {
        Services.PLATFORM.sendToServer(packet);
    }

    public static <T extends CustomPacketPayload> void sendToPlayer(T packet, ServerPlayer player) {
        Services.PLATFORM.sendToPlayer(player, packet);
    }
}
