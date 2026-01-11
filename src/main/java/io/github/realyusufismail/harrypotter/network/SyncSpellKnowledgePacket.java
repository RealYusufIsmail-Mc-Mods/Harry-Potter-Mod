package io.github.realyusufismail.harrypotter.network;

import io.github.realyusufismail.harrypotter.capabilities.SpellKnowledgeHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.HashSet;
import java.util.Set;

/**
 * Syncs spell knowledge from server to client.
 */
public record SyncSpellKnowledgePacket(Set<String> knownSpells) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncSpellKnowledgePacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("harrypottermod", "sync_spell_knowledge"));

    public static final StreamCodec<ByteBuf, SyncSpellKnowledgePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.collection(HashSet::new, ByteBufCodecs.STRING_UTF8),
            SyncSpellKnowledgePacket::knownSpells,
            SyncSpellKnowledgePacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncSpellKnowledgePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            // Client-side: Update local spell knowledge
            if (context.player() != null) {
                var capability = context.player().getData(
                        io.github.realyusufismail.harrypotter.core.init.HarryPotterAttachments.SPELL_KNOWLEDGE);

                // Clear and repopulate
                for (String spell : capability.getKnownSpells()) {
                    capability.forgetSpell(spell);
                }

                for (String spell : packet.knownSpells()) {
                    capability.learnSpell(spell);
                }
            }
        });
    }
}

