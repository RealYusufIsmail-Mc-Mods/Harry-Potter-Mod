package io.github.realyusufismail.harrypotter.network;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.util.ClientAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record OpenHandbookPacket(int page) implements CustomPacketPayload {
    public static final int LAST_PLACE = -1;

    public static final CustomPacketPayload.Type<OpenHandbookPacket> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "open_handbook"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenHandbookPacket> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, OpenHandbookPacket::page,
            OpenHandbookPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(OpenHandbookPacket packet) {
        ClientAccess.openHandbook.accept(packet.page());
    }
}
