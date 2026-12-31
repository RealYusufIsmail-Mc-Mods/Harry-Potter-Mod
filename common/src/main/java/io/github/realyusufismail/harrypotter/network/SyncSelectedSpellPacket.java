package io.github.realyusufismail.harrypotter.network;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.capabilities.SelectedSpellHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public record SyncSelectedSpellPacket(String spellId) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SyncSelectedSpellPacket> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "sync_selected_spell"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncSelectedSpellPacket> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, SyncSelectedSpellPacket::spellId,
            SyncSelectedSpellPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncSelectedSpellPacket packet, Player player) {
        SelectedSpellHelper.setSelectedSpell(player, packet.spellId());
    }
}
