package io.github.realyusufismail.harrypotter.network;

import io.github.realyusufismail.harrypotter.capabilities.SpellKnowledgeHelper;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

import java.util.HashSet;
import java.util.Set;

/**
 * Syncs spell knowledge from server to client.
 */
public record SyncSpellKnowledgePacket(Set<String> knownSpells) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncSpellKnowledgePacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("harrypottermod", "sync_spell_knowledge"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncSpellKnowledgePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.collection(HashSet::new, ByteBufCodecs.STRING_UTF8),
            SyncSpellKnowledgePacket::knownSpells,
            SyncSpellKnowledgePacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncSpellKnowledgePacket packet, Player player) {
        var capability = SpellKnowledgeHelper.getSpellKnowledge(player);
        for (String spell : capability.getKnownSpells()) {
            capability.forgetSpell(spell);
        }
        for (String spell : packet.knownSpells()) {
            capability.learnSpell(spell);
        }
    }
}

