package io.github.realyusufismail.harrypotter.network;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;
import io.github.realyusufismail.harrypotter.util.ClientAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public record SpellLightPacket(int caster, String spellId, Optional<Vec3> end) implements CustomPacketPayload {
    public static final double MAX_BOLT_LENGTH = 32;
    private static final int MAX_ID_LENGTH = 64;

    public static final CustomPacketPayload.Type<SpellLightPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "spell_light"));

    private static final StreamCodec<FriendlyByteBuf, Vec3> POINT =
            StreamCodec.of((buffer, point) -> buffer.writeVec3(point), buffer -> buffer.readVec3());

    public static final StreamCodec<RegistryFriendlyByteBuf, SpellLightPacket> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SpellLightPacket::caster,
            ByteBufCodecs.stringUtf8(MAX_ID_LENGTH), SpellLightPacket::spellId,
            ByteBufCodecs.optional(POINT), SpellLightPacket::end,
            SpellLightPacket::new);

    // A point that is not a number is never within the distance, so this turns it away too
    public boolean isSensible(Vec3 casterPosition) {
        return SpellRegistry.getSpell(spellId).isPresent() && end
                .map(point -> point.distanceToSqr(casterPosition) <= MAX_BOLT_LENGTH * MAX_BOLT_LENGTH)
                .orElse(true);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SpellLightPacket packet) {
        ClientAccess.showSpellLight.accept(packet);
    }
}
