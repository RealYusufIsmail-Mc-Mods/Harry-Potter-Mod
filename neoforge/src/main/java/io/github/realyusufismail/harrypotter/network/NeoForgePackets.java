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
                LumosPacket.TYPE,
                LumosPacket.CODEC,
                (packet, context) -> context.enqueueWork(() -> LumosPacket.handle(packet))
        );
        registrar.playToClient(
                OpenHandbookPacket.TYPE,
                OpenHandbookPacket.CODEC,
                (packet, context) -> context.enqueueWork(() -> OpenHandbookPacket.handle(packet))
        );
        registrar.playToClient(
                SpellEffectPacket.TYPE,
                SpellEffectPacket.CODEC,
                (packet, context) -> context.enqueueWork(() -> SpellEffectPacket.handle(packet))
        );
    }
}
