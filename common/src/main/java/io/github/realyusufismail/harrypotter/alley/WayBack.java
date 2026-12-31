package io.github.realyusufismail.harrypotter.alley;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public record WayBack(ResourceKey<Level> dimension, Vec3 pos, float yRot) {
    public static final Codec<WayBack> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(WayBack::dimension),
            Codec.DOUBLE.lenientOptionalFieldOf("x", 0.0).forGetter(way -> way.pos().x),
            Codec.DOUBLE.lenientOptionalFieldOf("y", 0.0).forGetter(way -> way.pos().y),
            Codec.DOUBLE.lenientOptionalFieldOf("z", 0.0).forGetter(way -> way.pos().z),
            Codec.FLOAT.lenientOptionalFieldOf("yaw", 0f).forGetter(WayBack::yRot)
    ).apply(instance, (dimension, x, y, z, yaw) -> new WayBack(dimension, new Vec3(x, y, z), yaw)));

    public static WayBack of(ServerPlayer player) {
        return new WayBack(player.level().dimension(), player.position(), player.getYRot());
    }
}
