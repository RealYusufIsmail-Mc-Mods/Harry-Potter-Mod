package io.github.realyusufismail.harrypotter.alley;

import io.github.realyusufismail.harrypotter.blocks.ArchBricksBlock;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterBlocksInit;
import io.github.realyusufismail.harrypotter.worldgen.structures.DiagonAlleyStructure.DiagonAlleyPiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.Containers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

final class DiagonAlleyStreet {
    private static final BlockPos OLD_CENTRE = new BlockPos(0, 64, 0);
    private static final int OLD_BARRIER_HEIGHT = 20;
    private static final int OVER_THE_ROOFS = 4;
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

    private DiagonAlleyStreet() {
    }

    static void build(ServerLevel level, AlleyLayout layout) {
        List<StructureTemplate> templates = layout.templates().stream().map(template -> level.getStructureManager()
                        .get(template.id())
                        .orElseThrow(() -> new IllegalStateException(
                                "Diagon Alley is missing the structure " + template.id())))
                .toList();
        BoundingBox all = area(layout);
        chunks(all).forEach(chunk -> level.getChunk(chunk.x, chunk.z));
        clear(level, all);
        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setKnownShape(true)
                .setIgnoreEntities(true)
                .setLiquidSettings(LiquidSettings.IGNORE_WATERLOGGING);
        for (int i = 0; i < templates.size(); i++) {
            BlockPos pos = layout.templates().get(i).pos();
            templates.get(i).placeInWorld(level, pos, pos, settings, RandomSource.create(0), FLAGS);
        }
        openTheArch(level, layout.arch());
        closeTheEdges(level, layout.bounds());
    }

    static BoundingBox area(AlleyLayout layout) {
        BoundingBox old = DiagonAlleyPiece.hidden(OLD_CENTRE, DiagonAlley.OLLIVANDER).getBoundingBox();
        BoundingBox oldWithWalls = new BoundingBox(old.minX(), old.minY(), old.minZ() - 1,
                old.maxX(), OLD_CENTRE.getY() + OLD_BARRIER_HEIGHT, old.maxZ());
        return BoundingBox.encapsulatingBoxes(List.of(oldWithWalls, edges(layout.bounds()))).orElseThrow();
    }

    static Stream<ChunkPos> chunks(BoundingBox box) {
        return ChunkPos.rangeClosed(new ChunkPos(box.minX() >> 4, box.minZ() >> 4),
                new ChunkPos(box.maxX() >> 4, box.maxZ() >> 4));
    }

    private static BoundingBox edges(BoundingBox bounds) {
        return new BoundingBox(bounds.minX() - 1, bounds.minY(), bounds.minZ() - 1,
                bounds.maxX() + 1, bounds.maxY() + OVER_THE_ROOFS, bounds.maxZ() + 1);
    }

    private static void clear(ServerLevel level, BoundingBox box) {
        chunks(box).forEach(at -> {
            LevelChunk chunk = level.getChunk(at.x, at.z);
            for (int section = SectionPos.blockToSectionCoord(box.minY());
                 section <= SectionPos.blockToSectionCoord(box.maxY()); section++) {
                if (chunk.getSection(chunk.getSectionIndexFromSectionY(section)).hasOnlyAir()) {
                    continue;
                }
                int bottom = SectionPos.sectionToBlockCoord(section);
                BlockPos.betweenClosed(Math.max(box.minX(), at.getMinBlockX()), Math.max(box.minY(), bottom),
                                Math.max(box.minZ(), at.getMinBlockZ()), Math.min(box.maxX(), at.getMaxBlockX()),
                                Math.min(box.maxY(), bottom + 15), Math.min(box.maxZ(), at.getMaxBlockZ()))
                        .forEach(pos -> {
                            BlockState state = level.getBlockState(pos);
                            if (state.getBlock() instanceof ShulkerBoxBlock) {
                                Block.getDrops(state, level, pos, level.getBlockEntity(pos)).forEach(drop ->
                                        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), drop));
                            }
                            if (!state.isAir()) {
                                level.setBlock(pos, Blocks.AIR.defaultBlockState(), FLAGS);
                            }
                        });
            }
        });
    }

    private static void openTheArch(ServerLevel level, AlleyLayout.Arch arch) {
        ArchBricksBlock bricks = HarryPotterBlocksInit.ARCH_BRICKS.get();
        Arrays.stream(ArchBricksBlock.Cell.values()).filter(cell -> !cell.isKey())
                .forEach(cell -> level.setBlock(ArchBricksBlock.cellPos(arch.cell(), arch.facing(), cell),
                        bricks.defaultBlockState()
                                .setValue(ArchBricksBlock.FACING, arch.facing())
                                .setValue(ArchBricksBlock.CELL, cell)
                                .setValue(ArchBricksBlock.FOLDED, ArchBricksBlock.OPEN), FLAGS));
    }

    private static void closeTheEdges(ServerLevel level, BoundingBox bounds) {
        BoundingBox edges = edges(bounds);
        BlockPos.betweenClosed(edges.minX(), edges.minY(), edges.minZ(), edges.maxX(), edges.maxY(), edges.maxZ())
                .forEach(pos -> {
                    if (pos.getX() == edges.minX() || pos.getX() == edges.maxX()
                            || pos.getZ() == edges.minZ() || pos.getZ() == edges.maxZ()) {
                        level.setBlock(pos, Blocks.BARRIER.defaultBlockState(), FLAGS);
                    }
                });
    }
}
