package io.github.realyusufismail.harrypotter.core.init;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/**
 * Structure piece for the Wand Shop building.
 * Generates a small shop with an enchanting table for the Wandmaker villager.
 */
public class WandShopPiece extends StructurePiece {
    private static final int WIDTH = 9;
    private static final int HEIGHT = 7;
    private static final int DEPTH = 9;

    public WandShopPiece(BlockPos pos) {
        super(HarryPotterStructurePieces.WAND_SHOP_PIECE.get(), 0, makeBoundingBox(pos));
    }

    public WandShopPiece(CompoundTag tag) {
        super(HarryPotterStructurePieces.WAND_SHOP_PIECE.get(), tag);
    }

    private static BoundingBox makeBoundingBox(BlockPos pos) {
        return new BoundingBox(
                pos.getX(), pos.getY(), pos.getZ(),
                pos.getX() + WIDTH - 1, pos.getY() + HEIGHT - 1, pos.getZ() + DEPTH - 1
        );
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        // No additional data to save
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                           RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {

        // Build the wand shop
        generateShop(level, box);
    }

    private void generateShop(WorldGenLevel level, BoundingBox box) {
        // Floor (y=0)
        for (int x = 0; x < WIDTH; x++) {
            for (int z = 0; z < DEPTH; z++) {
                placeBlock(level, Blocks.DARK_OAK_PLANKS.defaultBlockState(), x, 0, z, box);
            }
        }

        // Walls (y=1-4)
        for (int y = 1; y <= 4; y++) {
            for (int x = 0; x < WIDTH; x++) {
                for (int z = 0; z < DEPTH; z++) {
                    boolean isWall = x == 0 || x == WIDTH - 1 || z == 0 || z == DEPTH - 1;
                    boolean isDoor = (x == WIDTH / 2 && z == 0 && y <= 2);
                    boolean isWindow = ((x == 2 || x == WIDTH - 3) && z == 0 && y == 2) ||
                                     ((x == 0 || x == WIDTH - 1) && (z == 2 || z == DEPTH - 3) && y == 2);

                    if (isDoor && y == 1) {
                        placeBlock(level, Blocks.OAK_DOOR.defaultBlockState(), x, y, z, box);
                    } else if (isWindow) {
                        placeBlock(level, Blocks.GLASS_PANE.defaultBlockState(), x, y, z, box);
                    } else if (isWall) {
                        placeBlock(level, Blocks.DARK_OAK_PLANKS.defaultBlockState(), x, y, z, box);
                    } else {
                        placeBlock(level, Blocks.AIR.defaultBlockState(), x, y, z, box);
                    }
                }
            }
        }

        // Enchanting table (center)
        placeBlock(level, Blocks.ENCHANTING_TABLE.defaultBlockState(), WIDTH / 2, 1, DEPTH / 2, box);

        // Purple carpet around enchanting table
        for (int x = WIDTH / 2 - 1; x <= WIDTH / 2 + 1; x++) {
            for (int z = DEPTH / 2 - 1; z <= DEPTH / 2 + 1; z++) {
                if (x != WIDTH / 2 || z != DEPTH / 2) {
                    placeBlock(level, Blocks.PURPLE_CARPET.defaultBlockState(), x, 1, z, box);
                }
            }
        }

        // Counter with fence
        for (int x = 1; x < WIDTH - 1; x++) {
            placeBlock(level, Blocks.OAK_FENCE.defaultBlockState(), x, 1, 2, box);
        }

        // Display chests
        placeBlock(level, Blocks.CHEST.defaultBlockState(), 1, 2, 1, box);
        placeBlock(level, Blocks.CHEST.defaultBlockState(), WIDTH - 2, 2, 1, box);

        // Bookshelves along back wall
        for (int x = 1; x < WIDTH - 1; x++) {
            placeBlock(level, Blocks.BOOKSHELF.defaultBlockState(), x, 1, DEPTH - 1, box);
        }

        // Lanterns for lighting
        placeBlock(level, Blocks.LANTERN.defaultBlockState(), 2, 3, 2, box);
        placeBlock(level, Blocks.LANTERN.defaultBlockState(), WIDTH - 3, 3, 2, box);
        placeBlock(level, Blocks.LANTERN.defaultBlockState(), 2, 3, DEPTH - 3, box);
        placeBlock(level, Blocks.LANTERN.defaultBlockState(), WIDTH - 3, 3, DEPTH - 3, box);

        // Roof (y=5-6)
        for (int y = 5; y <= 6; y++) {
            for (int x = 0; x < WIDTH; x++) {
                for (int z = 0; z < DEPTH; z++) {
                    int distFromCenter = Math.max(Math.abs(x - WIDTH / 2), Math.abs(z - DEPTH / 2));
                    if (y == 5 || (y == 6 && distFromCenter <= 1)) {
                        placeBlock(level, Blocks.SPRUCE_PLANKS.defaultBlockState(), x, y, z, box);
                    }
                }
            }
        }
    }

    protected void placeBlock(WorldGenLevel level, BlockState state, int x, int y, int z, BoundingBox box) {
        BlockPos pos = new BlockPos(
                box.minX() + x,
                box.minY() + y,
                box.minZ() + z
        );
        if (box.isInside(pos)) {
            level.setBlock(pos, state, 2);
        }
    }
}

