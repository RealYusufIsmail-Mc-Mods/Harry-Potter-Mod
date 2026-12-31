package io.github.realyusufismail.harrypotter.alley;

import io.github.realyusufismail.harrypotter.blocks.ArchBricksBlock;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterBlocksInit;
import io.github.realyusufismail.harrypotter.worldgen.structures.DiagonAlleyStructure.DiagonAlleyPiece;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

import java.util.Arrays;

final class DiagonAlleyStreet {
    private static final int WALL_HEIGHT = 6;
    static final int BARRIER_HEIGHT = 20;
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

    private DiagonAlleyStreet() {
    }

    static void build(ServerLevel level) {
        DiagonAlleyPiece piece = DiagonAlleyPiece.hidden(DiagonAlley.CENTRE, DiagonAlley.OLLIVANDER);
        BoundingBox street = piece.getBoundingBox();
        BoundingBox all = new BoundingBox(street.minX(), street.minY(), DiagonAlley.ARCH.getZ() - 1,
                street.maxX(), DiagonAlley.CENTRE.getY() + BARRIER_HEIGHT, street.maxZ());
        ChunkPos.rangeClosed(new ChunkPos(all.minX() >> 4, all.minZ() >> 4),
                        new ChunkPos(all.maxX() >> 4, all.maxZ() >> 4))
                .forEach(chunk -> level.getChunk(chunk.x, chunk.z));
        clear(level, all);
        piece.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(),
                RandomSource.create(0), street, new ChunkPos(DiagonAlley.CENTRE), DiagonAlley.CENTRE);
        closeTheEdges(level, street);
        openTheArch(level);
    }

    private static void clear(ServerLevel level, BoundingBox box) {
        BlockPos.betweenClosedStream(box).filter(pos -> !level.getBlockState(pos).isAir())
                .forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), FLAGS));
        level.getEntities((Entity) null, AABB.of(box), entity -> !(entity instanceof Player))
                .forEach(Entity::discard);
    }

    private static void closeTheEdges(ServerLevel level, BoundingBox street) {
        int floor = DiagonAlley.CENTRE.getY();
        BlockPos.betweenClosed(street.minX(), floor + 1, street.minZ(), street.maxX(), floor + BARRIER_HEIGHT,
                street.maxZ()).forEach(pos -> {
            if (pos.getX() == street.minX() || pos.getX() == street.maxX()
                    || pos.getZ() == street.minZ() || pos.getZ() == street.maxZ()) {
                BlockState state = pos.getY() <= floor + WALL_HEIGHT
                        ? Blocks.BRICKS.defaultBlockState()
                        : Blocks.BARRIER.defaultBlockState();
                level.setBlock(pos, state, FLAGS);
            }
        });
    }

    private static void openTheArch(ServerLevel level) {
        BlockPos arch = DiagonAlley.ARCH;
        int half = DiagonAlley.ARCH_WIDTH / 2;
        BlockPos.betweenClosed(arch.offset(-half - 1, -1, -1), arch.offset(half + 1, DiagonAlley.ARCH_HEIGHT, -1))
                .forEach(pos -> level.setBlock(pos, Blocks.BRICKS.defaultBlockState(), FLAGS));
        ArchBricksBlock bricks = HarryPotterBlocksInit.ARCH_BRICKS.get();
        Arrays.stream(ArchBricksBlock.Cell.values()).filter(cell -> !cell.isKey())
                .forEach(cell -> level.setBlock(ArchBricksBlock.cellPos(arch, DiagonAlley.ARCH_FACING, cell),
                        bricks.defaultBlockState()
                                .setValue(ArchBricksBlock.FACING, DiagonAlley.ARCH_FACING)
                                .setValue(ArchBricksBlock.CELL, cell)
                                .setValue(ArchBricksBlock.FOLDED, ArchBricksBlock.OPEN), FLAGS));
    }
}
