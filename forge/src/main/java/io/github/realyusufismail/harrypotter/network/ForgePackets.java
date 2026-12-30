package io.github.realyusufismail.harrypotter.network;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.util.ClientAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.SimpleChannel;

public class ForgePackets {
    public static final SimpleChannel CHANNEL = ChannelBuilder
            .named(ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "main"))
            .networkProtocolVersion(1)
            .simpleChannel();

    public static void register() {
        CHANNEL.messageBuilder(SelectSpellPacket.class, NetworkDirection.PLAY_TO_SERVER)
                .codec(SelectSpellPacket.CODEC)
                .consumerMainThread((packet, context) -> SelectSpellPacket.handle(packet, context.getSender()))
                .add();
        CHANNEL.messageBuilder(SyncSpellKnowledgePacket.class, NetworkDirection.PLAY_TO_CLIENT)
                .codec(SyncSpellKnowledgePacket.STREAM_CODEC)
                .consumerMainThread((packet, context) ->
                        SyncSpellKnowledgePacket.handle(packet, ClientAccess.localPlayer.get()))
                .add();
        CHANNEL.messageBuilder(SyncManaPacket.class, NetworkDirection.PLAY_TO_CLIENT)
                .codec(SyncManaPacket.CODEC)
                .consumerMainThread((packet, context) -> SyncManaPacket.handle(packet, ClientAccess.localPlayer.get()))
                .add();
        CHANNEL.messageBuilder(SyncSelectedSpellPacket.class, NetworkDirection.PLAY_TO_CLIENT)
                .codec(SyncSelectedSpellPacket.CODEC)
                .consumerMainThread((packet, context) -> SyncSelectedSpellPacket.handle(packet, ClientAccess.localPlayer.get()))
                .add();
        CHANNEL.messageBuilder(SpellCastPacket.class, NetworkDirection.PLAY_TO_CLIENT)
                .codec(SpellCastPacket.CODEC)
                .consumerMainThread((packet, context) -> SpellCastPacket.handle(packet, ClientAccess.localPlayer.get()))
                .add();
        CHANNEL.messageBuilder(LumosPacket.class, NetworkDirection.PLAY_TO_CLIENT)
                .codec(LumosPacket.CODEC)
                .consumerMainThread((packet, context) -> LumosPacket.handle(packet))
                .add();
        CHANNEL.messageBuilder(OpenHandbookPacket.class, NetworkDirection.PLAY_TO_CLIENT)
                .codec(OpenHandbookPacket.CODEC)
                .consumerMainThread((packet, context) -> OpenHandbookPacket.handle(packet))
                .add();
        CHANNEL.messageBuilder(SpellLightPacket.class, NetworkDirection.PLAY_TO_CLIENT)
                .codec(SpellLightPacket.CODEC)
                .consumerMainThread((packet, context) -> SpellLightPacket.handle(packet))
                .add();
    }
}
