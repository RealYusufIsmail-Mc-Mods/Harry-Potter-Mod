package io.github.realyusufismail.harrypotter.alley;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.Objects;

final class SafeSpot {
    private static final int REACH = 5;
    private static final double STEP = 0.6;

    private SafeSpot() {
    }

    static Vec3 near(ServerLevel level, Vec3 wanted) {
        BlockPos centre = BlockPos.containing(wanted);
        ChunkPos.rangeClosed(new ChunkPos(centre), 1).forEach(chunk -> level.getChunk(chunk.x, chunk.z));
        if (isSafe(level, wanted)) {
            return wanted;
        }
        return BlockPos.betweenClosedStream(centre.offset(-REACH, -REACH, -REACH), centre.offset(REACH, REACH, REACH))
                .map(pos -> standingOn(level, pos))
                .filter(Objects::nonNull)
                .filter(spot -> isSafe(level, spot))
                .min(Comparator.comparingDouble(wanted::distanceToSqr))
                .orElse(null);
    }

    private static Vec3 standingOn(ServerLevel level, BlockPos pos) {
        double floor = level.getBlockFloorHeight(pos);
        return DismountHelper.isBlockFloorValid(floor) ? Vec3.upFromBottomCenterOf(pos, floor) : null;
    }

    private static boolean isSafe(ServerLevel level, Vec3 spot) {
        AABB body = EntityType.PLAYER.getDimensions().makeBoundingBox(spot);
        if (!level.getWorldBorder().isWithinBounds(body) || !level.noCollision(body)) {
            return false;
        }
        AABB under = new AABB(body.minX, body.minY - STEP, body.minZ, body.maxX, body.minY, body.maxZ);
        if (level.noBlockCollision(null, under)
                && !level.getFluidState(BlockPos.containing(spot)).is(FluidTags.WATER)) {
            return false;
        }
        return BlockPos.betweenClosedStream(under.minmax(body).deflate(1.0E-7))
                .noneMatch(pos -> isDangerous(level, pos));
    }

    private static boolean isDangerous(ServerLevel level, BlockPos pos) {
        return EntityType.PLAYER.isBlockDangerous(level.getBlockState(pos))
                || level.getFluidState(pos).is(FluidTags.LAVA);
    }
}
