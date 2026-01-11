package io.github.realyusufismail.harrypotter.network;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Handles network packet registration and sending.
 */
public class PacketHandler {

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(HarryPotterMod.MODID);

        // Register SelectSpellPacket (client -> server)
        registrar.playToServer(
                SelectSpellPacket.TYPE,
                SelectSpellPacket.CODEC,
                SelectSpellPacket::handle
        );

        // Register SyncSpellKnowledgePacket (server -> client)
        registrar.playToClient(
                SyncSpellKnowledgePacket.TYPE,
                SyncSpellKnowledgePacket.STREAM_CODEC,
                SyncSpellKnowledgePacket::handle
        );
    }

    /**
     * Send a packet to the server
     */
    public static <T extends CustomPacketPayload> void sendToServer(T packet) {
        PacketDistributor.sendToServer(packet);
    }

    /**
     * Send a packet to a specific player
     */
    public static <T extends CustomPacketPayload> void sendToPlayer(T packet, ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, packet);
    }
}

