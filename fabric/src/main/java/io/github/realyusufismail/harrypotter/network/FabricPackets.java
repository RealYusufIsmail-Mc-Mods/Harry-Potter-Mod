package io.github.realyusufismail.harrypotter.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class FabricPackets {
    public static void register() {
        PayloadTypeRegistry.playC2S().register(SelectSpellPacket.TYPE, SelectSpellPacket.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncSpellKnowledgePacket.TYPE, SyncSpellKnowledgePacket.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(SelectSpellPacket.TYPE,
                (packet, context) -> SelectSpellPacket.handle(packet, context.player()));
    }
}
