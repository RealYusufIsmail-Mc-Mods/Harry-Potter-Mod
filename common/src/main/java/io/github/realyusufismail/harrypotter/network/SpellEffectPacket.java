package io.github.realyusufismail.harrypotter.network;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.entities.AvadaKedavraEntity;
import io.github.realyusufismail.harrypotter.spells.SpellLook;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;
import io.github.realyusufismail.harrypotter.util.ClientAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ByIdMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;
import java.util.function.IntFunction;

public record SpellEffectPacket(Kind kind, int source, String id, List<Vec3> points, int target, int ticks)
        implements CustomPacketPayload {
    public static final double MAX_BOLT_LENGTH = 32;
    public static final int MAX_POINTS = 8;
    public static final int MAX_TICKS = 1200;
    public static final int NO_TARGET = 0;
    private static final int MAX_ID_LENGTH = 64;

    public static final CustomPacketPayload.Type<SpellEffectPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "spell_effect"));

    private static final StreamCodec<FriendlyByteBuf, Vec3> POINT =
            StreamCodec.of((buffer, point) -> buffer.writeVec3(point), buffer -> buffer.readVec3());

    private static final IntFunction<Kind> KINDS =
            ByIdMap.continuous(Kind::ordinal, Kind.values(), ByIdMap.OutOfBoundsStrategy.ZERO);

    public static final StreamCodec<RegistryFriendlyByteBuf, SpellEffectPacket> CODEC = StreamCodec.composite(
            ByteBufCodecs.idMapper(KINDS, Kind::ordinal), SpellEffectPacket::kind,
            ByteBufCodecs.VAR_INT, SpellEffectPacket::source,
            ByteBufCodecs.stringUtf8(MAX_ID_LENGTH), SpellEffectPacket::id,
            POINT.apply(ByteBufCodecs.list(MAX_POINTS)), SpellEffectPacket::points,
            ByteBufCodecs.VAR_INT, SpellEffectPacket::target,
            ByteBufCodecs.VAR_INT, SpellEffectPacket::ticks,
            SpellEffectPacket::new);

    public enum Kind {
        CAST, IMPACT, LEARN, MANA
    }

    public Optional<Vec3> end() {
        return points.stream().findFirst();
    }

    // A point that is not a number is never within the distance, so this turns it away too
    public boolean isSensible(Vec3 sourcePosition) {
        boolean known = kind == Kind.MANA ? id.isEmpty() : SpellRegistry.getSpell(id).isPresent();
        return known && ticks >= 0 && ticks <= MAX_TICKS && points.size() <= MAX_POINTS && points.stream()
                .allMatch(point -> point.distanceToSqr(sourcePosition) <= MAX_BOLT_LENGTH * MAX_BOLT_LENGTH);
    }

    public boolean canBeDrawnFrom(Entity sender) {
        if (sender == null || !isSensible(sender.position())) {
            return false;
        }
        return switch (kind) {
            case CAST -> sender instanceof Player && SpellLook.of(id).isPresent();
            case IMPACT -> sender instanceof AvadaKedavraEntity && end().isPresent();
            case LEARN, MANA -> sender instanceof Player;
        };
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SpellEffectPacket packet) {
        ClientAccess.showSpellEffect.accept(packet);
    }
}
