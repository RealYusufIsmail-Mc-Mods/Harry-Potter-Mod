package io.github.realyusufismail.harrypotter.platform.services;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;

public interface IPlatformHelper {
    CreativeModeTab.Builder creativeTabBuilder();

    boolean isModLoaded(String id);

    void sendToServer(CustomPacketPayload payload);

    boolean sendToPlayer(ServerPlayer player, CustomPacketPayload payload);
}
