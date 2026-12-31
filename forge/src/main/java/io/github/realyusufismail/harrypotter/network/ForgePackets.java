package io.github.realyusufismail.harrypotter.network;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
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
        CHANNEL.messageBuilder(LumosPacket.class, NetworkDirection.PLAY_TO_CLIENT)
                .codec(LumosPacket.CODEC)
                .consumerMainThread((packet, context) -> LumosPacket.handle(packet))
                .add();
        CHANNEL.messageBuilder(OpenHandbookPacket.class, NetworkDirection.PLAY_TO_CLIENT)
                .codec(OpenHandbookPacket.CODEC)
                .consumerMainThread((packet, context) -> OpenHandbookPacket.handle(packet))
                .add();
        CHANNEL.messageBuilder(SpellEffectPacket.class, NetworkDirection.PLAY_TO_CLIENT)
                .codec(SpellEffectPacket.CODEC)
                .consumerMainThread((packet, context) -> SpellEffectPacket.handle(packet))
                .add();
    }
}
