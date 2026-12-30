package io.github.realyusufismail.harrypotter.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class FabricPackets {
    public static void register() {
        PayloadTypeRegistry.playC2S().register(SelectSpellPacket.TYPE, SelectSpellPacket.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncSpellKnowledgePacket.TYPE, SyncSpellKnowledgePacket.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(SyncManaPacket.TYPE, SyncManaPacket.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncSelectedSpellPacket.TYPE, SyncSelectedSpellPacket.CODEC);
        PayloadTypeRegistry.playS2C().register(SpellCastPacket.TYPE, SpellCastPacket.CODEC);
        PayloadTypeRegistry.playS2C().register(LumosPacket.TYPE, LumosPacket.CODEC);
        PayloadTypeRegistry.playS2C().register(SpellLightPacket.TYPE, SpellLightPacket.CODEC);
        PayloadTypeRegistry.playS2C().register(OpenHandbookPacket.TYPE, OpenHandbookPacket.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(SelectSpellPacket.TYPE,
                (packet, context) -> SelectSpellPacket.handle(packet, context.player()));
    }
}
