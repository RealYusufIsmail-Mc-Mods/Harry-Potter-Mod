package io.github.realyusufismail.harrypotter.network;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.capabilities.ManaCapability;
import io.github.realyusufismail.harrypotter.capabilities.WizardData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public record SyncManaPacket(int mana, int maxMana) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SyncManaPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "sync_mana"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncManaPacket> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SyncManaPacket::mana,
            ByteBufCodecs.VAR_INT, SyncManaPacket::maxMana,
            SyncManaPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncManaPacket packet, Player player) {
        ManaCapability mana = WizardData.get(player).getMana();
        mana.setMaxMana(packet.maxMana());
        mana.setMana(packet.mana());
    }
}
