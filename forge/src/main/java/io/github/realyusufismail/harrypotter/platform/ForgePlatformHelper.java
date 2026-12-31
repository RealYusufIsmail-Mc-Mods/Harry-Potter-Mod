package io.github.realyusufismail.harrypotter.platform;

import io.github.realyusufismail.harrypotter.network.ForgePackets;
import io.github.realyusufismail.harrypotter.platform.services.IPlatformHelper;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.network.PacketDistributor;

public class ForgePlatformHelper implements IPlatformHelper {
    @Override
    public CreativeModeTab.Builder creativeTabBuilder() {
        return CreativeModeTab.builder();
    }

    @Override
    public boolean isModLoaded(String id) {
        return ModList.get().isLoaded(id);
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        ForgePackets.CHANNEL.send(payload, PacketDistributor.SERVER.noArg());
    }

    @Override
    public boolean sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        if (!ForgePackets.CHANNEL.isRemotePresent(player.connection.getConnection())) {
            return false;
        }
        ForgePackets.CHANNEL.send(payload, PacketDistributor.PLAYER.with(player));
        return true;
    }
}
