package io.github.realyusufismail.harrypotter.network;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.light.LitPlayers;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public record LumosPacket(List<UUID> lit) implements CustomPacketPayload {
    public static final int MAX_LIT = 1024;

    public static final CustomPacketPayload.Type<LumosPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "lumos"));

    public static final StreamCodec<RegistryFriendlyByteBuf, LumosPacket> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_LIT)), LumosPacket::lit,
            LumosPacket::new);

    public LumosPacket {
        lit = List.copyOf(lit);
    }

    public static LumosPacket of(Collection<UUID> lit) {
        return new LumosPacket(lit.stream().limit(MAX_LIT).toList());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(LumosPacket packet) {
        LitPlayers.set(packet.lit());
    }
}
