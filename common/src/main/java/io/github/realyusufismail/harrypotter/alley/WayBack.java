package io.github.realyusufismail.harrypotter.alley;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.realyusufismail.harrypotter.capabilities.SavedFields;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public record WayBack(ResourceKey<Level> dimension, Vec3 pos, float yRot) {
    private static final String ID = "harrypottermod:alley way_back";

    public static final Codec<WayBack> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(WayBack::dimension),
            SavedFields.field(ID, "x", Codec.DOUBLE, 0.0).forGetter(way -> way.pos().x),
            SavedFields.field(ID, "y", Codec.DOUBLE, 0.0).forGetter(way -> way.pos().y),
            SavedFields.field(ID, "z", Codec.DOUBLE, 0.0).forGetter(way -> way.pos().z),
            SavedFields.field(ID, "yaw", Codec.FLOAT, 0f).forGetter(WayBack::yRot)
    ).apply(instance, (dimension, x, y, z, yaw) -> new WayBack(dimension, new Vec3(x, y, z), yaw)));

    public static WayBack of(ServerPlayer player) {
        return new WayBack(player.level().dimension(), player.position(), player.getYRot());
    }
}
