package io.github.realyusufismail.harrypotter.network;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class NeoForgePackets {
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(HarryPotterMod.MODID);
        registrar.playToServer(
                SelectSpellPacket.TYPE,
                SelectSpellPacket.CODEC,
                (packet, context) -> context.enqueueWork(() -> SelectSpellPacket.handle(packet, context.player()))
        );
        registrar.playToClient(
                SyncSpellKnowledgePacket.TYPE,
                SyncSpellKnowledgePacket.STREAM_CODEC,
                (packet, context) -> context.enqueueWork(() -> SyncSpellKnowledgePacket.handle(packet, context.player()))
        );
    }
}
