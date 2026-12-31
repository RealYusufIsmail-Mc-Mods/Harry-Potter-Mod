package io.github.realyusufismail.harrypotter.alley;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public record WayBack(ResourceKey<Level> dimension, Vec3 pos, float yRot) {
    public static WayBack of(ServerPlayer player) {
        return new WayBack(player.level().dimension(), player.position(), player.getYRot());
    }

    public static WayBack load(CompoundTag tag) {
        ResourceLocation dimension = ResourceLocation.tryParse(tag.getString("dimension"));
        if (dimension == null) {
            return null;
        }
        return new WayBack(ResourceKey.create(Registries.DIMENSION, dimension),
                new Vec3(tag.getDouble("x"), tag.getDouble("y"), tag.getDouble("z")), tag.getFloat("yaw"));
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("dimension", dimension.location().toString());
        tag.putDouble("x", pos.x);
        tag.putDouble("y", pos.y);
        tag.putDouble("z", pos.z);
        tag.putFloat("yaw", yRot);
        return tag;
    }
}
