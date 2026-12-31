package io.github.realyusufismail.harrypotter.platform;

import io.github.realyusufismail.harrypotter.platform.services.IPlatformHelper;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;

import java.util.function.Consumer;

public class FabricPlatformHelper implements IPlatformHelper {
    private static Consumer<CustomPacketPayload> serverSender = payload -> {
    };

    public static void setServerSender(Consumer<CustomPacketPayload> sender) {
        serverSender = sender;
    }

    @Override
    public CreativeModeTab.Builder creativeTabBuilder() {
        return FabricItemGroup.builder();
    }

    @Override
    public boolean isModLoaded(String id) {
        return FabricLoader.getInstance().isModLoaded(id);
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        serverSender.accept(payload);
    }

    @Override
    public boolean sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        if (!ServerPlayNetworking.canSend(player, payload.type())) {
            return false;
        }
        ServerPlayNetworking.send(player, payload);
        return true;
    }
}
