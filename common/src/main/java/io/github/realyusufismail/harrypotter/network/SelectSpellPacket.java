package io.github.realyusufismail.harrypotter.network;

import io.github.realyusufismail.harrypotter.capabilities.SelectedSpellHelper;
import io.github.realyusufismail.harrypotter.capabilities.SpellKnowledgeHelper;
import io.github.realyusufismail.harrypotter.capabilities.WizardData;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Packet sent from client to server when player selects a spell from the GUI.
 */
public record SelectSpellPacket(String spellId) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SelectSpellPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("harrypottermod", "select_spell"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SelectSpellPacket> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            SelectSpellPacket::spellId,
            SelectSpellPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SelectSpellPacket packet, Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        if (SpellRegistry.getSpell(packet.spellId).isPresent()
                && SpellKnowledgeHelper.knowsSpell(serverPlayer, packet.spellId)) {
            SelectedSpellHelper.setSelectedSpell(serverPlayer, packet.spellId);
        }
        WizardData.get(serverPlayer).getSync().resendSelectedSpell();
    }
}

