package io.github.realyusufismail.harrypotter.spells;

import io.github.realyusufismail.harrypotter.advancements.WizardProgress;
import io.github.realyusufismail.harrypotter.network.PacketHandler;
import io.github.realyusufismail.harrypotter.network.SpellEffectPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.BiConsumer;

public final class SpellBroadcast {
    public static BiConsumer<ServerPlayer, SpellEffectPacket> sender =
            (player, packet) -> PacketHandler.sendToPlayer(packet, player);

    private SpellBroadcast() {
    }

    public static void cast(Player caster, Spell spell) {
        cast(caster, spell, List.of(), null, 0);
    }

    public static void cast(Player caster, Spell spell, Vec3 point) {
        cast(caster, spell, List.of(point), null, 0);
    }

    public static void cast(Player caster, Spell spell, Vec3 point, Entity target) {
        cast(caster, spell, List.of(point), target, 0);
    }

    public static void cast(Player caster, Spell spell, List<Vec3> points, Entity target, int ticks) {
        WizardProgress.spellCast(caster, spell.getName());
        send(caster, new SpellEffectPacket(SpellEffectPacket.Kind.CAST, caster.getId(), spell.getName(), points,
                id(target), ticks));
    }

    public static void impact(Entity projectile, Spell spell, Vec3 point, Entity target) {
        SpellEffectPacket packet = new SpellEffectPacket(SpellEffectPacket.Kind.IMPACT, projectile.getId(),
                spell.getName(), List.of(point), id(target), 0);
        if (projectile.level() instanceof ServerLevel level) {
            watchers(level, projectile.chunkPosition()).forEach(player -> sender.accept(player, packet));
        }
    }

    public static void learned(Player player, String spellId) {
        send(player, new SpellEffectPacket(SpellEffectPacket.Kind.LEARN, player.getId(), spellId, List.of(),
                SpellEffectPacket.NO_TARGET, 0));
    }

    public static void mana(Player player) {
        send(player, new SpellEffectPacket(SpellEffectPacket.Kind.MANA, player.getId(), "", List.of(),
                SpellEffectPacket.NO_TARGET, 0));
    }

    private static int id(Entity target) {
        return target == null ? SpellEffectPacket.NO_TARGET : target.getId();
    }

    private static void send(Player source, SpellEffectPacket packet) {
        if (!(source instanceof ServerPlayer caster)) {
            return;
        }
        sender.accept(caster, packet);
        for (ServerPlayer player : watchers(caster.serverLevel(), caster.chunkPosition())) {
            if (player != caster) {
                sender.accept(player, packet);
            }
        }
    }

    private static List<ServerPlayer> watchers(ServerLevel level, ChunkPos chunk) {
        return level.players().stream().filter(player -> player.getChunkTrackingView().contains(chunk)).toList();
    }
}
