package io.github.realyusufismail.harrypotter.network;

import io.github.realyusufismail.harrypotter.capabilities.WizardData;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public final class WizardSync {
    private final Map<CustomPacketPayload.Type<?>, CustomPacketPayload> lastSent = new HashMap<>();
    private ResourceKey<Level> dimension;

    public void resendSelectedSpell() {
        lastSent.remove(SyncSelectedSpellPacket.TYPE);
    }

    public void sendChanges(ServerPlayer player, Predicate<CustomPacketPayload> sender) {
        if (dimension != player.level().dimension()) {
            lastSent.clear();
            dimension = player.level().dimension();
        }
        WizardData data = WizardData.get(player);
        for (CustomPacketPayload payload : List.of(
                new SyncManaPacket(data.getMana().getMana(), data.getMana().getMaxMana()),
                new SyncSelectedSpellPacket(data.getSelectedSpell().getSelectedSpell()),
                new SyncSpellKnowledgePacket(data.getSpellKnowledge().getKnownSpells()))) {
            if (!payload.equals(lastSent.get(payload.type())) && sender.test(payload)) {
                lastSent.put(payload.type(), payload);
            }
        }
    }
}
