package io.github.realyusufismail.harrypotter.client;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterEntities;
import io.github.realyusufismail.harrypotter.items.WandItem;
import io.github.realyusufismail.harrypotter.light.LitPlayers;
import io.github.realyusufismail.harrypotter.light.SpellLights;
import io.github.realyusufismail.harrypotter.light.WandTip;
import io.github.realyusufismail.harrypotter.network.SpellEffectPacket;
import io.github.realyusufismail.harrypotter.spells.CastLight;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;
import io.github.realyusufismail.harrypotter.util.WandSettings;
import io.github.realyusufismail.yusufcore.client.light.ClientLights;
import io.github.realyusufismail.yusufcore.client.light.LightFrame;
import io.github.realyusufismail.yusufcore.light.LightGlow;
import io.github.realyusufismail.yusufcore.light.LightMode;
import io.github.realyusufismail.yusufcore.light.LightSpot;
import io.github.realyusufismail.yusufcore.light.TimedGlow;
import io.github.realyusufismail.yusufcore.light.TravellingGlow;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.nio.file.Path;
import java.util.UUID;

public final class WandLight {
    private static final int FLASH_MILLIS = 100;
    private static final int BURST_MILLIS = 1000;
    private static final int BOLT_BLOCKS_PER_SECOND = 40;

    private static final ResourceLocation LUMOS = id("lumos");
    private static final ResourceLocation CAST = id("cast");

    private WandLight() {
    }

    public static void init() {
        WandSettings.oldLightMode(settings()).ifPresent(ClientLights::importMode);
        ClientLights.forEntities(id("killing_curse"), () -> HarryPotterEntities.AVADA_KEDAVRA.get(),
                SpellLights.KILLING_CURSE);
        ClientLights.forEntities(id("lumos_maxima"), () -> HarryPotterEntities.LUMOS_MAXIMA.get(), SpellLights.MAXIMA);
        ClientLights.eachFrame(LUMOS, WandLight::lightPlayers);
    }

    public static void cast(SpellEffectPacket packet) {
        ClientLevel level = Minecraft.getInstance().level;
        if (packet.kind() != SpellEffectPacket.Kind.CAST || level == null || ClientLights.mode() == LightMode.OFF
                || !(level.getEntity(packet.source()) instanceof Player caster)
                || !packet.isSensible(caster.position())) {
            return;
        }
        String spell = packet.id();
        CastLight light = SpellRegistry.getSpell(spell).orElseThrow().castLight();
        long now = Util.getMillis();
        if (light == CastLight.BURST) {
            ClientLights.put(CAST, new CastKey(caster.getId(), light), SpellLights.SOLEM,
                    fromTip(caster.getId(), now + BURST_MILLIS));
            return;
        }
        if (light == CastLight.BOLT) {
            packet.end().ifPresent(end -> ClientLights.put(CAST, new CastKey(caster.getId(), light),
                    SpellLights.bolt(spell), new TravellingGlow(
                            () -> tip(caster, camera(), wandArmIsLeft(caster), ClientLights.partialTick(caster)),
                            caster.getEyePosition(), end, now, BOLT_BLOCKS_PER_SECOND)));
        }
        if (light.flashes(LitPlayers.get().contains(caster.getUUID()))) {
            ClientLights.put(CAST, new CastKey(caster.getId(), CastLight.FLASH), SpellLights.flash(spell),
                    fromTip(caster.getId(), now + FLASH_MILLIS));
        }
    }

    private static void lightPlayers(LightFrame frame) {
        for (UUID id : LitPlayers.get()) {
            if (!frame.contains(id)) {
                PlayerGlow glow = new PlayerGlow(id);
                if (glow.shines(frame.now())) {
                    frame.put(id, SpellLights.LUMOS, glow);
                }
            }
        }
    }

    private static TimedGlow fromTip(int caster, long until) {
        return new TimedGlow(() -> {
            ClientLevel level = Minecraft.getInstance().level;
            return level != null && level.getEntity(caster) instanceof Player player && player.isAlive()
                    ? atTip(player, wandArmIsLeft(player)) : null;
        }, until);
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

    private static LightSpot atTip(Player player, boolean leftArm) {
        float partialTick = ClientLights.partialTick(player);
        return new LightSpot(tip(player, camera(), leftArm, partialTick), player.getEyePosition(partialTick));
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

    private static Camera camera() {
        return Minecraft.getInstance().gameRenderer.getMainCamera();
    }

    private static Path settings() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("harrypottermod-client.properties");
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, path);
    }

    private record CastKey(int caster, CastLight light) {
    }

    private static final class PlayerGlow implements LightGlow {
        private final UUID id;
        private boolean leftArm;

        private PlayerGlow(UUID id) {
            this.id = id;
        }

        @Override
        public boolean shines(long now) {
            Player player = player();
            return player != null && LitPlayers.get().contains(id) && wandHand(player) != null;
        }

        @Override
        public LightSpot spot(long now) {
            Player player = player();
            if (player == null || !player.isAlive()) {
                return null;
            }
            if (wandHand(player) != null) {
                leftArm = wandArmIsLeft(player);
            }
            return atTip(player, leftArm);
        }

        private Player player() {
            ClientLevel level = Minecraft.getInstance().level;
            return level == null ? null : level.getPlayerByUUID(id);
        }
    }
}
