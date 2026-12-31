package io.github.realyusufismail.harrypotter.light;

import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Map;

public final class WandTip {
    private static final Tip PHOENIX = new Tip(0.36, -0.06, -1.18, 0.35, 0.97, 0.8, 0.367, 0.615);
    private static final Map<String, Tip> TIPS = Map.of(
            "basic_wand", new Tip(0.386, -0.099, -1.143, 0.352, 0.95, 0.75, 0.372, 0.559),
            "apprentice_wand", new Tip(0.378, -0.075, -1.167, 0.357, 0.958, 0.783, 0.367, 0.592),
            "unicorn_wand", new Tip(0.335, -0.049, -1.192, 0.332, 0.968, 0.832, 0.357, 0.641),
            "dragon_wand", new Tip(0.379, -0.088, -1.154, 0.352, 0.954, 0.767, 0.369, 0.576),
            "master_wand", new Tip(0.355, -0.047, -1.194, 0.352, 0.967, 0.826, 0.358, 0.635),
            "elder_wand", new Tip(0.269, 0.094, -1.33, 0.352, 1.013, 1.033, 0.32, 0.843));

    private WandTip() {
    }

    public static Vec3 firstPerson(String wand, Vec3 camera, Quaternionf rotation, boolean leftArm) {
        Tip tip = TIPS.getOrDefault(wand, PHOENIX);
        Vector3f offset = rotation.transform(new Vector3f(
                (float) (leftArm ? -tip.firstX : tip.firstX), (float) tip.firstY, (float) tip.firstZ));
        return camera.add(offset.x(), offset.y(), offset.z());
    }

    public static Vec3 firstPerson(String wand, Vec3 eyes, float yaw, float pitch, boolean leftArm) {
        Quaternionf view = new Quaternionf().rotationYXZ(
                (float) Math.PI - (float) Math.toRadians(yaw), (float) Math.toRadians(-pitch), 0);
        return firstPerson(wand, eyes, view, leftArm);
    }

    public static Vec3 thirdPerson(String wand, Vec3 feet, float bodyYaw, boolean leftArm, boolean crouching) {
        Tip tip = TIPS.getOrDefault(wand, PHOENIX);
        Vec3 offset = new Vec3(leftArm ? tip.thirdX : -tip.thirdX,
                crouching ? tip.crouchY : tip.thirdY, crouching ? tip.crouchZ : tip.thirdZ);
        return feet.add(offset.yRot((float) Math.toRadians(-bodyYaw)));
    }

    private record Tip(double firstX, double firstY, double firstZ, double thirdX, double thirdY, double thirdZ,
                       double crouchY, double crouchZ) {
    }
}
