package io.github.realyusufismail.harrypotter.network;

import io.github.realyusufismail.yusufcore.network.Packets;

public final class ModPackets {
    private ModPackets() {
    }

    public static void register() {
        Packets.toServer(SelectSpellPacket.TYPE, SelectSpellPacket.CODEC, SelectSpellPacket::handle);
        Packets.toClient(LumosPacket.TYPE, LumosPacket.CODEC);
        Packets.toClient(SpellEffectPacket.TYPE, SpellEffectPacket.CODEC);
        Packets.toClient(OpenHandbookPacket.TYPE, OpenHandbookPacket.CODEC);
    }
}
