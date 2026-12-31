package io.github.realyusufismail.harrypotter.client;

import io.github.realyusufismail.harrypotter.entities.AvadaKedavraEntity;
import io.github.realyusufismail.harrypotter.entities.LumosMaximaEntity;
import io.github.realyusufismail.harrypotter.items.WandItem;
import io.github.realyusufismail.harrypotter.light.Bolt;
import io.github.realyusufismail.harrypotter.light.LevelLightSpace;
import io.github.realyusufismail.harrypotter.light.LightAtlas;
import io.github.realyusufismail.harrypotter.light.LightColour;
import io.github.realyusufismail.harrypotter.light.LightEngine;
import io.github.realyusufismail.harrypotter.light.LightMode;
import io.github.realyusufismail.harrypotter.light.LightStyle;
import io.github.realyusufismail.harrypotter.light.LightTint;
import io.github.realyusufismail.harrypotter.light.LitPlayers;
import io.github.realyusufismail.harrypotter.light.MovingLights;
import io.github.realyusufismail.harrypotter.light.WandTip;
import io.github.realyusufismail.harrypotter.network.SpellEffectPacket;
import io.github.realyusufismail.harrypotter.platform.Services;
import io.github.realyusufismail.harrypotter.spells.CastLight;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class WandLight {
    private static final int FLASH_MILLIS = 100;
    private static final int BURST_MILLIS = 1000;

    private static final MovingLights LIGHTS = new MovingLights();
    private static final LightTint TINT = new LightTint();
    private static ClientLevel level;
    private static volatile LightEngine engine;
    private static LightMode mode;
    private static DeltaTracker deltaTracker;
    private static Camera camera;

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

    public static void frame(LevelRenderer renderer, DeltaTracker tracker, Camera view) {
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
            deltaTracker = tracker;
            camera = view;
            long now = Util.getMillis();
            lightPlayers(now);
            followSpells();
            LIGHTS.frame(engine, now, camera.getPosition(), mode == LightMode.FAST);
            changed = engine.update(now);
        }
        for (LightEngine.Section section : changed) {
            if (section.y() >= current.getMinSection() && section.y() < current.getMaxSection()) {
                renderer.setSectionDirty(section.x(), section.y(), section.z());
            }
        }
    }

    public static void tint(double x, double y, double z, Matrix4f frustumMatrix, Matrix4f projectionMatrix) {
        if (engine == null || engine.sources() == 0 || WandTint.failed()
                || !mode().colours(Services.PLATFORM::isModLoaded)) {
            return;
        }
        // the fog there is thick enough to hide the blocks this would colour
        FogType fluid = camera.getFluidInCamera();
        if (fluid == FogType.LAVA || fluid == FogType.POWDER_SNOW) {
            return;
        }
        List<LightEngine.View> views = engine.views();
        if (views.isEmpty()) {
            return;
        }
        float daylight = (level.getSkyDarken(1) - 0.2f) / 0.8f;
        LocalPlayer viewer = Minecraft.getInstance().player;
        float nightVision = viewer != null && viewer.hasEffect(MobEffects.NIGHT_VISION)
                ? GameRenderer.getNightVisionScale(viewer, partialTick(viewer)) : 0;
        List<LightAtlas.Upload> uploads = new ArrayList<>();
        LightTint.Frame frame = TINT.frame(views, pos -> LightColour.ambient(level.getBrightness(LightLayer.BLOCK, pos),
                        level.getBrightness(LightLayer.SKY, pos), daylight, nightVision),
                new Vec3(x, y, z), Util.getMillis(), mode == LightMode.SMOOTH, uploads::add);
        WandTint.draw(frame, uploads, frustumMatrix, projectionMatrix, Minecraft.getInstance().getMainRenderTarget());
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
        TINT.clear();
    }

    public static void cast(SpellEffectPacket packet) {
        ClientLevel current = Minecraft.getInstance().level;
        if (packet.kind() != SpellEffectPacket.Kind.CAST || current == null || current != level
                || mode() == LightMode.OFF
                || !(current.getEntity(packet.source()) instanceof Player caster)
                || !packet.isSensible(caster.position())) {
            return;
        }
        String spell = packet.id();
        CastLight light = SpellRegistry.getSpell(spell).orElseThrow().castLight();
        long now = Util.getMillis();
        if (light == CastLight.BURST) {
            LIGHTS.put(new CastKey(caster.getId(), light), LightStyle.SOLEM,
                    new TipGlow(caster.getId(), now + BURST_MILLIS));
            return;
        }
        if (light == CastLight.BOLT) {
            packet.end().ifPresent(end -> LIGHTS.put(new CastKey(caster.getId(), light), LightStyle.bolt(spell),
                    new Bolt(() -> tip(caster, camera, wandArmIsLeft(caster), partialTick(caster)), caster.getEyePosition(),
                            end, now)));
        }
        if (light.flashes(LitPlayers.get().contains(caster.getUUID()))) {
            LIGHTS.put(new CastKey(caster.getId(), CastLight.FLASH), LightStyle.flash(spell),
                    new TipGlow(caster.getId(), now + FLASH_MILLIS));
        }
    }

    private static void lightPlayers(long now) {
        for (UUID id : LitPlayers.get()) {
            if (!LIGHTS.contains(id)) {
                PlayerGlow glow = new PlayerGlow(id);
                if (glow.shines(now)) {
                    LIGHTS.put(id, LightStyle.LUMOS, glow);
                }
            }
        }
    }

    private static void followSpells() {
        for (Entity entity : level.entitiesForRendering()) {
            LightStyle style = entity instanceof AvadaKedavraEntity ? LightStyle.KILLING_CURSE
                    : entity instanceof LumosMaximaEntity ? LightStyle.MAXIMA : null;
            if (style != null && !LIGHTS.contains(entity.getId())) {
                LIGHTS.put(entity.getId(), style, new EntityGlow(entity.getId()));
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

    private static String wandIn(Player player, boolean leftArm) {
        InteractionHand hand = leftArm == (player.getMainArm() == HumanoidArm.LEFT)
                ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        return BuiltInRegistries.ITEM.getKey(player.getItemInHand(hand).getItem()).getPath();
    }

    public static boolean wandArmIsLeft(Player player) {
        HumanoidArm arm = wandHand(player) == InteractionHand.OFF_HAND
                ? player.getMainArm().getOpposite() : player.getMainArm();
        return arm == HumanoidArm.LEFT;
    }

    private static float partialTick(Entity entity) {
        return deltaTracker.getGameTimeDeltaPartialTick(!level.tickRateManager().isEntityFrozen(entity));
    }

    private static MovingLights.Spot atTip(Player player, boolean leftArm) {
        float partialTick = partialTick(player);
        return new MovingLights.Spot(tip(player, camera, leftArm, partialTick), player.getEyePosition(partialTick));
    }

    public static Vec3 tip(Player player, Camera view, boolean leftArm, float partialTick) {
        String wand = wandIn(player, leftArm);
        if (view.getEntity() == player && !view.isDetached()) {
            return WandTip.firstPerson(wand, view.getPosition(), view.rotation(), leftArm);
        }
        if (player.getPose() == Pose.STANDING || player.getPose() == Pose.CROUCHING) {
            float bodyYaw = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
            return WandTip.thirdPerson(wand, player.getPosition(partialTick), bodyYaw, leftArm, player.isCrouching());
        }
        return player.getEyePosition(partialTick).add(player.getViewVector(partialTick).scale(0.8));
    }

    private static Path settings() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("harrypottermod-client.properties");
    }

    private record CastKey(int caster, CastLight light) {
    }

    private static final class PlayerGlow implements MovingLights.Glow {
        private final UUID id;
        private boolean leftArm;

        private PlayerGlow(UUID id) {
            this.id = id;
        }

        @Override
        public boolean shines(long now) {
            Player player = level.getPlayerByUUID(id);
            return player != null && LitPlayers.get().contains(id) && wandHand(player) != null;
        }

        @Override
        public MovingLights.Spot spot(long now) {
            Player player = level.getPlayerByUUID(id);
            if (player == null || !player.isAlive()) {
                return null;
            }
            if (wandHand(player) != null) {
                leftArm = wandArmIsLeft(player);
            }
            return atTip(player, leftArm);
        }
    }

    private record TipGlow(int caster, long until) implements MovingLights.Glow {
        @Override
        public boolean shines(long now) {
            return now < until && level.getEntity(caster) instanceof Player player && player.isAlive();
        }

        @Override
        public MovingLights.Spot spot(long now) {
            return level.getEntity(caster) instanceof Player player && player.isAlive()
                    ? atTip(player, wandArmIsLeft(player)) : null;
        }
    }

    private record EntityGlow(int id) implements MovingLights.Glow {
        @Override
        public boolean shines(long now) {
            return level.getEntity(id) != null;
        }

        @Override
        public MovingLights.Spot spot(long now) {
            Entity entity = level.getEntity(id);
            if (entity == null) {
                return null;
            }
            Vec3 centre = entity.getPosition(partialTick(entity)).add(0, entity.getBbHeight() / 2, 0);
            return new MovingLights.Spot(centre, centre);
        }
    }
}
