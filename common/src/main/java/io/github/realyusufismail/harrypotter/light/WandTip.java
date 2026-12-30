package io.github.realyusufismail.harrypotter.light;

import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class WandTip {
    private WandTip() {
    }

    public static Vec3 firstPerson(Vec3 camera, Quaternionf rotation, boolean leftArm) {
        Vector3f offset = rotation.transform(new Vector3f(leftArm ? -0.36f : 0.36f, -0.06f, -1.18f));
        return camera.add(offset.x(), offset.y(), offset.z());
    }

    public static Vec3 firstPerson(Vec3 eyes, float yaw, float pitch, boolean leftArm) {
        Quaternionf view = new Quaternionf().rotationYXZ(
                (float) Math.PI - (float) Math.toRadians(yaw), (float) Math.toRadians(-pitch), 0);
        return firstPerson(eyes, view, leftArm);
    }

    public static Vec3 thirdPerson(Vec3 feet, float bodyYaw, boolean leftArm, boolean crouching) {
        Vec3 offset = new Vec3(leftArm ? 0.35 : -0.35, crouching ? 0.75 : 0.97, 0.8);
        return feet.add(offset.yRot((float) Math.toRadians(-bodyYaw)));
    }
}
