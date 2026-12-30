package io.github.realyusufismail.harrypotter.alley;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.capabilities.WizardData;
import io.github.realyusufismail.harrypotter.worldgen.structures.DiagonAlleyStructure.DiagonAlleyPiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public final class DiagonAlley {
    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "diagon_alley");
    public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, ID);
    public static final int BUILD_VERSION = 1;
    public static final BlockPos CENTRE = new BlockPos(0, 64, 0);
    public static final BlockPos ARCH = CENTRE.offset(0, 1, -DiagonAlleyPiece.STREET_LENGTH / 2);
    public static final int ARCH_WIDTH = 3;
    public static final int ARCH_HEIGHT = 3;
    public static final Direction ARCH_FACING = Direction.SOUTH;
    public static final Vec3 ARRIVAL = Vec3.atBottomCenterOf(ARCH.relative(ARCH_FACING, 2));
    public static final UUID OLLIVANDER =
            UUID.nameUUIDFromBytes((ID + "/ollivander").getBytes(StandardCharsets.UTF_8));
    private static final int FALL_DEPTH = 8;

    private DiagonAlley() {
    }

    public static boolean isInside(Entity entity) {
        return entity.level().dimension() == LEVEL;
    }

    public static boolean enter(ServerPlayer player, WayBack comeBackTo) {
        ServerLevel alley = player.server.getLevel(LEVEL);
        if (alley == null || !player.isAlive()) {
            return false;
        }
        build(alley);
        if (!isInside(player)) {
            WizardData.get(player).setWayBack(comeBackTo);
        }
        return travel(player, new DimensionTransition(alley, ARRIVAL, Vec3.ZERO, ARCH_FACING.toYRot(), 0,
                DimensionTransition.DO_NOTHING));
    }

    public static boolean leave(ServerPlayer player) {
        return isInside(player) && player.isAlive() && travel(player, wayOut(player));
    }

    public static void build(ServerLevel alley) {
        DiagonAlleySite site = DiagonAlleySite.of(alley);
        if (site.builtVersion() == 0 || alley.getBlockState(BlockPos.containing(ARRIVAL).below()).isAir()) {
            DiagonAlleyStreet.build(alley);
            site.setBuiltVersion(BUILD_VERSION);
        }
    }

    public static void catchFall(ServerPlayer player) {
        if (!isInside(player) || player.isSpectator() || player.getAbilities().flying
                || player.getY() >= CENTRE.getY() - FALL_DEPTH) {
            return;
        }
        build(player.serverLevel());
        player.teleportTo(player.serverLevel(), ARRIVAL.x, ARRIVAL.y, ARRIVAL.z, ARCH_FACING.toYRot(), 0);
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();
    }

    private static boolean travel(ServerPlayer player, DimensionTransition transition) {
        if (player.isSleeping()) {
            player.stopSleepInBed(true, true);
        }
        player.stopRiding();
        boolean moved = player.changeDimension(transition) != null;
        player.resetFallDistance();
        return moved;
    }

    private static DimensionTransition wayOut(ServerPlayer player) {
        WayBack back = WizardData.get(player).getWayBack();
        if (back != null && back.dimension() != LEVEL) {
            ServerLevel level = player.server.getLevel(back.dimension());
            DimensionTransition there = level == null ? null : safely(level, back.pos(), back.yRot());
            if (there != null) {
                return there;
            }
        }
        if (player.getRespawnPosition() != null) {
            DimensionTransition bed =
                    player.findRespawnPositionAndUseSpawnBlock(true, DimensionTransition.DO_NOTHING);
            if (!bed.missingRespawnBlock() && bed.newLevel().dimension() != LEVEL) {
                DimensionTransition there = safely(bed.newLevel(), bed.pos(), bed.yRot());
                if (there != null) {
                    return there;
                }
            }
        }
        return worldSpawn(player);
    }

    private static DimensionTransition worldSpawn(ServerPlayer player) {
        ServerLevel overworld = player.server.overworld();
        BlockPos spawn = overworld.getSharedSpawnPos();
        float angle = overworld.getSharedSpawnAngle();
        DimensionTransition there = safely(overworld, Vec3.atBottomCenterOf(spawn), angle);
        if (there == null) {
            overworld.getChunk(new ChunkPos(spawn).x, new ChunkPos(spawn).z);
            BlockPos surface = overworld.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn);
            there = safely(overworld, Vec3.atBottomCenterOf(surface), angle);
        }
        return there != null ? there
                : new DimensionTransition(overworld, player, DimensionTransition.DO_NOTHING);
    }

    private static DimensionTransition safely(ServerLevel level, Vec3 wanted, float yRot) {
        Vec3 spot = SafeSpot.near(level, wanted);
        return spot == null ? null
                : new DimensionTransition(level, spot, Vec3.ZERO, yRot, 0, DimensionTransition.DO_NOTHING);
    }
}
