package io.github.realyusufismail.harrypotter.network;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public record SpellCastPacket(String spellId) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SpellCastPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "spell_cast"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SpellCastPacket> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, SpellCastPacket::spellId,
            SpellCastPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SpellCastPacket packet, Player player) {
        SpellRegistry.getSpell(packet.spellId()).ifPresent(spell -> spell.playEffects(player, player.level()));
    }
}
