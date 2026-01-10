package io.github.realyusufismail.harrypotter.network;

import io.github.realyusufismail.harrypotter.capabilities.SelectedSpellHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Packet sent from client to server when player selects a spell from the GUI.
 */
public record SelectSpellPacket(String spellId) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SelectSpellPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("harrypottermod", "select_spell"));

    public static final StreamCodec<FriendlyByteBuf, SelectSpellPacket> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            SelectSpellPacket::spellId,
            SelectSpellPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SelectSpellPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                // Set the selected spell for this player
                SelectedSpellHelper.setSelectedSpell(serverPlayer, packet.spellId);
            }
        });
    }
}

