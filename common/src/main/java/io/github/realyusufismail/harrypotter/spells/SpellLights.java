package io.github.realyusufismail.harrypotter.spells;

import io.github.realyusufismail.harrypotter.network.PacketHandler;
import io.github.realyusufismail.harrypotter.network.SpellLightPacket;
import io.github.realyusufismail.harrypotter.spells.impl.LumosSpell;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.function.BiConsumer;

public final class SpellLights {
    public static BiConsumer<ServerPlayer, SpellLightPacket> sender =
            (player, packet) -> PacketHandler.sendToPlayer(packet, player);

    private SpellLights() {
    }

    // A bolt is not sent from here, because only the spell knows where it went
    public static void cast(ServerPlayer caster, Spell spell) {
        CastLight light = spell.castLight();
        if (light == CastLight.BURST || light == CastLight.FLASH && !LumosSpell.hasActiveLumos(caster)) {
            send(caster, new SpellLightPacket(caster.getId(), spell.getName(), Optional.empty()));
        }
    }

    public static void bolt(ServerPlayer caster, Spell spell, Vec3 end) {
        send(caster, new SpellLightPacket(caster.getId(), spell.getName(), Optional.of(end)));
    }

    private static void send(ServerPlayer caster, SpellLightPacket packet) {
        ChunkPos chunk = caster.chunkPosition();
        sender.accept(caster, packet);
        for (ServerPlayer player : caster.serverLevel().players()) {
            if (player != caster && player.getChunkTrackingView().contains(chunk)) {
                sender.accept(player, packet);
            }
        }
    }
}
