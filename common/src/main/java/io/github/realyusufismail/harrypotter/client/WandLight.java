package io.github.realyusufismail.harrypotter.client;

import io.github.realyusufismail.harrypotter.items.WandItem;
import io.github.realyusufismail.harrypotter.light.LevelLightSpace;
import io.github.realyusufismail.harrypotter.light.LightEngine;
import io.github.realyusufismail.harrypotter.light.LightMode;
import io.github.realyusufismail.harrypotter.light.LightSource;
import io.github.realyusufismail.harrypotter.light.LitPlayers;
import io.github.realyusufismail.harrypotter.light.WandTip;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class WandLight {
    private static final int STRENGTH = 14;
    private static final int RADIUS = 14;
    private static final int COLOUR = 0xFFC888;
    private static final int FADE_IN_MILLIS = 300;
    private static final int FADE_OUT_MILLIS = 400;
    private static final int MAX_LIGHTS = 16;
    private static final int FORGET_MILLIS = 2 * FADE_OUT_MILLIS;

    private static final Map<UUID, Light> LIGHTS = new HashMap<>();
    private static ClientLevel level;
    private static volatile LightEngine engine;
    private static LightMode mode;

    private WandLight() {
    }

    public static LightMode mode() {
        if (mode == null) {
            mode = LightMode.load(settings());
        }
        return mode;
    }

    public static void cycleMode() {
        mode = mode().next();
        LightMode.save(settings(), mode);
    }

    public static void frame(LevelRenderer renderer, DeltaTracker deltaTracker, Camera camera) {
        ClientLevel current = Minecraft.getInstance().level;
        if (current == null) {
            return;
        }
        if (current != level) {
            reset();
            level = current;
            engine = new LightEngine(new LevelLightSpace(current));
        }
        Set<LightEngine.Section> changed;
        if (mode() == LightMode.OFF) {
            LIGHTS.clear();
            changed = engine.clear();
        } else {
            aim(deltaTracker, camera);
            changed = engine.update(Util.getMillis());
        }
        for (LightEngine.Section section : changed) {
            if (section.y() >= current.getMinSection() && section.y() < current.getMaxSection()) {
                renderer.setSectionDirty(section.x(), section.y(), section.z());
            }
        }
    }

    public static int blockLight(int vanilla, BlockPos pos) {
        LightEngine current = engine;
        return current == null ? vanilla
                : Math.max(vanilla, current.blockLevel(pos.getX(), pos.getY(), pos.getZ()));
    }

    public static int entityLight(Entity entity, float partialTick) {
        if (engine == null || entity.level() != level || engine.sources() == 0) {
            return 0;
        }
        return blockLight(0, BlockPos.containing(entity.getLightProbePosition(partialTick)));
    }

    public static void blockChanged(BlockGetter changed, BlockPos pos) {
        if (changed == level && engine != null) {
            engine.blockChanged(pos.getX(), pos.getY(), pos.getZ());
        }
    }

    public static void chunkChanged(ClientLevel changed, ChunkPos pos) {
        if (changed == level && engine != null) {
            engine.chunkChanged(pos.x, pos.z);
        }
    }

    public static void reset() {
        engine = null;
        level = null;
        LIGHTS.clear();
    }

    private static void aim(DeltaTracker deltaTracker, Camera camera) {
        Set<UUID> lit = LitPlayers.get();
        if (lit.isEmpty() && LIGHTS.isEmpty()) {
            return;
        }
        long now = Util.getMillis();
        List<Player> shining = new ArrayList<>();
        for (UUID id : lit) {
            Player player = level.getPlayerByUUID(id);
            if (player != null && wandHand(player) != null) {
                shining.add(player);
            }
        }
        if (shining.size() > MAX_LIGHTS) {
            shining.sort(Comparator.comparingDouble(player -> player.distanceToSqr(camera.getPosition())));
            shining.subList(MAX_LIGHTS, shining.size()).clear();
        }
        for (Player player : shining) {
            LIGHTS.computeIfAbsent(player.getUUID(), key -> new Light());
        }

        Iterator<Map.Entry<UUID, Light>> lights = LIGHTS.entrySet().iterator();
        while (lights.hasNext()) {
            Map.Entry<UUID, Light> entry = lights.next();
            Light light = entry.getValue();
            Player player = level.getPlayerByUUID(entry.getKey());
            InteractionHand hand = shining.contains(player) ? wandHand(player) : null;
            if (hand != null) {
                HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
                light.leftArm = arm == HumanoidArm.LEFT;
            }
            if (player != null && player.isAlive()) {
                move(light, player, deltaTracker, camera);
            }
            if (hand != null) {
                if (!light.on) {
                    engine.start(light.source);
                    light.on = true;
                }
            } else if (light.on) {
                light.source.stop();
                light.on = false;
                light.stoppedAt = now;
            } else if (now - light.stoppedAt > FORGET_MILLIS) {
                lights.remove();
            }
        }
    }

    private static InteractionHand wandHand(Player player) {
        if (!player.isAlive() || player.isSpectator()) {
            return null;
        }
        for (InteractionHand hand : InteractionHand.values()) {
            if (player.getItemInHand(hand).getItem() instanceof WandItem) {
                return hand;
            }
        }
        return null;
    }

    private static void move(Light light, Player player, DeltaTracker deltaTracker, Camera camera) {
        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(!level.tickRateManager().isEntityFrozen(player));
        Vec3 eyes = player.getEyePosition(partialTick);
        Vec3 tip = tip(player, light.leftArm, partialTick, camera);
        if (mode == LightMode.FAST) {
            eyes = Vec3.atCenterOf(BlockPos.containing(eyes));
            tip = Vec3.atCenterOf(BlockPos.containing(tip));
        }
        light.source.move(tip.x, tip.y, tip.z, eyes.x, eyes.y, eyes.z);
    }

    private static Vec3 tip(Player player, boolean leftArm, float partialTick, Camera camera) {
        if (camera.getEntity() == player && !camera.isDetached()) {
            return WandTip.firstPerson(camera.getPosition(), camera.rotation(), leftArm);
        }
        if (player.getPose() == Pose.STANDING || player.getPose() == Pose.CROUCHING) {
            float bodyYaw = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
            return WandTip.thirdPerson(player.getPosition(partialTick), bodyYaw, leftArm, player.isCrouching());
        }
        return player.getEyePosition(partialTick).add(player.getViewVector(partialTick).scale(0.8));
    }

    private static Path settings() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("harrypottermod-client.properties");
    }

    private static final class Light {
        private final LightSource source =
                new LightSource(RADIUS, STRENGTH, COLOUR, FADE_IN_MILLIS, FADE_OUT_MILLIS);
        private boolean on;
        private boolean leftArm;
        private long stoppedAt;
    }
}
