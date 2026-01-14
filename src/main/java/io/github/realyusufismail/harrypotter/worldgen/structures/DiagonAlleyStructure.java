package io.github.realyusufismail.harrypotter.worldgen.structures;

import com.mojang.serialization.MapCodec;
import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterVillagers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import org.jspecify.annotations.NonNull;

import java.util.Optional;

/**
 * Diagon Alley Structure - A magical shopping district
 * Generates as a standalone structure with multiple buildings
 */
public class DiagonAlleyStructure extends Structure {
    public static final MapCodec<DiagonAlleyStructure> CODEC = simpleCodec(DiagonAlleyStructure::new);

    public DiagonAlleyStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        // Generate at chunk center, but CHECK if terrain is flat enough
        BlockPos centerPos = context.chunkPos().getMiddleBlockPosition(0);

        // Get ground level at center
        int centerY = context.chunkGenerator().getFirstOccupiedHeight(
            centerPos.getX(), centerPos.getZ(),
            Heightmap.Types.WORLD_SURFACE_WG,
            context.heightAccessor(),
            context.randomState()
        );

        // Check if terrain is relatively flat (within 5 blocks variation)
        // Sample 4 corners of the structure area
        int check1 = context.chunkGenerator().getFirstOccupiedHeight(
            centerPos.getX() - 40, centerPos.getZ() - 40,
            Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        int check2 = context.chunkGenerator().getFirstOccupiedHeight(
            centerPos.getX() + 40, centerPos.getZ() - 40,
            Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        int check3 = context.chunkGenerator().getFirstOccupiedHeight(
            centerPos.getX() - 40, centerPos.getZ() + 40,
            Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
        int check4 = context.chunkGenerator().getFirstOccupiedHeight(
            centerPos.getX() + 40, centerPos.getZ() + 40,
            Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());

        int minHeight = Math.min(Math.min(check1, check2), Math.min(check3, check4));
        int maxHeight = Math.max(Math.max(check1, check2), Math.max(check3, check4));

        // If terrain varies more than 8 blocks, it's too hilly - skip this location
        if (maxHeight - minHeight > 8) {
            return Optional.empty(); // Too hilly, don't generate here
        }

        // Only generate if we're at a reasonable ground level (not too high in mountains)
        if (centerY < 60 || centerY > 90) {
            return Optional.empty(); // Too high or too low
        }

        return onTopOfChunkCenter(context, Heightmap.Types.WORLD_SURFACE_WG,
            builder -> {
                // Create position at ground level
                BlockPos groundPos = new BlockPos(centerPos.getX(), centerY, centerPos.getZ());

                // Add the structure piece at ground level
                builder.addPiece(new DiagonAlleyPiece(groundPos, context.random()));
            });
    }

    @Override
    public StructureType<?> type() {
        return io.github.realyusufismail.harrypotter.core.init.HarryPotterStructures.DIAGON_ALLEY_TYPE.get();
    }

    /**
     * The actual structure piece that generates the Diagon Alley
     */
    public static class DiagonAlleyPiece extends StructurePiece {
        private static final int STREET_LENGTH = 80; // Long street - 80 blocks
        private static final int STREET_WIDTH = 50; // MUCH WIDER for proper city street with space between buildings

        // Track spawned Ollivanders to prevent duplicates (static across all instances)
        private static final java.util.Set<Long> SPAWNED_OLLIVANDER_POSITIONS = java.util.Collections.synchronizedSet(new java.util.HashSet<>());

        public DiagonAlleyPiece(BlockPos pos, RandomSource random) {
            super(io.github.realyusufismail.harrypotter.core.init.HarryPotterStructurePieces.DIAGON_ALLEY_PIECE.get(), 0, makeBoundingBox(pos));
            this.setOrientation(Direction.Plane.HORIZONTAL.getRandomDirection(random));
        }

        public DiagonAlleyPiece(CompoundTag tag) {
            super(io.github.realyusufismail.harrypotter.core.init.HarryPotterStructurePieces.DIAGON_ALLEY_PIECE.get(), tag);
        }

        @Override
        protected void addAdditionalSaveData(@NonNull StructurePieceSerializationContext context, CompoundTag tag) {
            // No additional data needed
        }

        private static BoundingBox makeBoundingBox(BlockPos pos) {
            return new BoundingBox(
                pos.getX() - STREET_WIDTH / 2,
                pos.getY() - 5, // Include underground for foundations
                pos.getZ() - STREET_LENGTH / 2,
                pos.getX() + STREET_WIDTH / 2,
                pos.getY() + 15, // Taller buildings
                pos.getZ() + STREET_LENGTH / 2
            );
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager structureManager,
                               ChunkGenerator chunkGenerator, RandomSource random,
                               BoundingBox box, ChunkPos chunkPos, BlockPos pos) {

            BoundingBox bounds = this.boundingBox;
            int groundY = bounds.minY() + 5; // Ground level is 5 blocks up from min

            // Step 1: Clear area and create foundations
            clearAreaAndFoundations(level, bounds, groundY);

            // Step 2: Generate main street
            generateDiagonAlleyStreet(level, bounds, groundY, random);

            // Step 3: Generate buildings along both sides of street
            // LEFT SIDE (west) - more spaced out with wider street
            generateOllivandersShop(level, bounds.minX() + 3, groundY + 1, bounds.minZ() + 5);
            generateFlourishAndBlotts(level, bounds.minX() + 3, groundY + 1, bounds.minZ() + 23);
            generateApothecary(level, bounds.minX() + 3, groundY + 1, bounds.minZ() + 41);
            generateMagicalEmporium(level, bounds.minX() + 3, groundY + 1, bounds.minZ() + 59);

            // RIGHT SIDE (east) - more spaced out with wider street, further from left side
            generateWizardSupplies(level, bounds.maxX() - 10, groundY + 1, bounds.minZ() + 12);
            generateCauldronShop(level, bounds.maxX() - 10, groundY + 1, bounds.minZ() + 30);
            generateRobeShop(level, bounds.maxX() - 10, groundY + 1, bounds.minZ() + 48);
            generateEelylopsOwlEmporium(level, bounds.maxX() - 10, groundY + 1, bounds.minZ() + 66);

            // Step 4: Add street decorations
            generateStreetDecorations(level, bounds, groundY, random);

            // Step 5: Add entrance archway
            generateEntranceArch(level, (bounds.minX() + bounds.maxX()) / 2, groundY + 1, bounds.minZ() - 2);

            HarryPotterMod.LOGGER.info("Generated Diagon Alley mini-city at {}, ground level Y={}", bounds.getCenter(), groundY);
        }

        private void clearAreaAndFoundations(WorldGenLevel level, BoundingBox bounds, int groundY) {
            // Fill underground with stone (foundations)
            for (int x = bounds.minX(); x <= bounds.maxX(); x++) {
                for (int z = bounds.minZ(); z <= bounds.maxZ(); z++) {
                    // Fill underground with stone
                    for (int y = bounds.minY(); y < groundY; y++) {
                        level.setBlock(new BlockPos(x, y, z), Blocks.STONE.defaultBlockState(), 2);
                    }

                    // Clear air above ground
                    for (int y = groundY + 1; y <= bounds.maxY(); y++) {
                        level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }

        private void generateDiagonAlleyStreet(WorldGenLevel level, BoundingBox bounds, int groundY, RandomSource random) {
            // Main street - cobblestone with stone brick pattern
            for (int x = bounds.minX(); x <= bounds.maxX(); x++) {
                for (int z = bounds.minZ(); z <= bounds.maxZ(); z++) {
                    BlockPos floorPos = new BlockPos(x, groundY, z);

                    // Random cobblestone and stone brick pattern
                    BlockState floorBlock;
                    float rand = random.nextFloat();
                    if (rand < 0.7f) {
                        floorBlock = Blocks.COBBLESTONE.defaultBlockState();
                    } else if (rand < 0.9f) {
                        floorBlock = Blocks.STONE_BRICKS.defaultBlockState();
                    } else {
                        floorBlock = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
                    }

                    level.setBlock(floorPos, floorBlock, 2);
                }
            }
        }

        private void generateEntranceArch(WorldGenLevel level, int x, int y, int z) {
            // Simple stone brick arch at entrance
            BlockState bricks = Blocks.STONE_BRICKS.defaultBlockState();

            // Left pillar
            for (int h = 0; h < 4; h++) {
                level.setBlock(new BlockPos(x - 3, y + h, z), bricks, 2);
            }

            // Right pillar
            for (int h = 0; h < 4; h++) {
                level.setBlock(new BlockPos(x + 3, y + h, z), bricks, 2);
            }

            // Top arch
            level.setBlock(new BlockPos(x - 2, y + 4, z), bricks, 2);
            level.setBlock(new BlockPos(x - 1, y + 4, z), bricks, 2);
            level.setBlock(new BlockPos(x, y + 4, z), bricks, 2);
            level.setBlock(new BlockPos(x + 1, y + 4, z), bricks, 2);
            level.setBlock(new BlockPos(x + 2, y + 4, z), bricks, 2);

            // Lantern in center
            level.setBlock(new BlockPos(x, y + 3, z), Blocks.LANTERN.defaultBlockState(), 2);
        }

        private void generateOllivandersShop(WorldGenLevel level, int startX, int startY, int startZ) {
            // 6x8x7 building (3 stories)
            BlockState wall = Blocks.DARK_PRISMARINE.defaultBlockState();
            BlockState floor = Blocks.DARK_OAK_PLANKS.defaultBlockState();
            BlockState roof = Blocks.BLACKSTONE.defaultBlockState();

            // Build all 3 floors
            for (int story = 0; story < 3; story++) {
                int baseY = startY + (story * 3);

                // Walls and floors for this story
                for (int y = 0; y < 3; y++) {
                    for (int x = 0; x < 6; x++) {
                        for (int z = 0; z < 8; z++) {
                            BlockPos pos = new BlockPos(startX + x, baseY + y, startZ + z);

                            boolean isWall = x == 0 || x == 5 || z == 0 || z == 7;
                            boolean isDoor = (x == 2 || x == 3) && z == 0 && y <= 1 && story == 0;
                            boolean isWindow = isWall && y == 1 && !isDoor && (x == 2 || x == 3 || z == 3 || z == 4);

                            if (y == 0) {
                                // Floor
                                level.setBlock(pos, floor, 2);
                            } else if (isWindow) {
                                // Windows
                                level.setBlock(pos, Blocks.GLASS_PANE.defaultBlockState(), 2);
                            } else if (isWall && !isDoor) {
                                level.setBlock(pos, wall, 2);
                            } else if (!isWall && y > 0) {
                                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                            }
                        }
                    }
                }
            }

            // Roof
            for (int x = 0; x < 6; x++) {
                for (int z = 0; z < 8; z++) {
                    level.setBlock(new BlockPos(startX + x, startY + 9, startZ + z), roof, 2);
                }
            }

            // Ground floor interior - Wand shop
            level.setBlock(new BlockPos(startX + 2, startY + 1, startZ + 3), Blocks.ENCHANTING_TABLE.defaultBlockState(), 2);
            level.setBlock(new BlockPos(startX + 1, startY + 1, startZ + 1), Blocks.BOOKSHELF.defaultBlockState(), 2);
            level.setBlock(new BlockPos(startX + 4, startY + 1, startZ + 1), Blocks.BOOKSHELF.defaultBlockState(), 2);
            level.setBlock(new BlockPos(startX + 1, startY + 1, startZ + 6), Blocks.BOOKSHELF.defaultBlockState(), 2);
            level.setBlock(new BlockPos(startX + 4, startY + 1, startZ + 6), Blocks.BOOKSHELF.defaultBlockState(), 2);

            // Add dark oak door at entrance
            BlockPos doorBottom = new BlockPos(startX + 2, startY + 1, startZ + 0);
            BlockPos doorTop = new BlockPos(startX + 2, startY + 2, startZ + 0);
            level.setBlock(doorBottom, Blocks.DARK_OAK_DOOR.defaultBlockState()
                .setValue(net.minecraft.world.level.block.DoorBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER)
                .setValue(net.minecraft.world.level.block.DoorBlock.FACING, net.minecraft.core.Direction.SOUTH), 2);
            level.setBlock(doorTop, Blocks.DARK_OAK_DOOR.defaultBlockState()
                .setValue(net.minecraft.world.level.block.DoorBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER)
                .setValue(net.minecraft.world.level.block.DoorBlock.FACING, net.minecraft.core.Direction.SOUTH), 2);

            // Lighting per floor
            level.setBlock(new BlockPos(startX + 3, startY + 2, startZ + 4), Blocks.LANTERN.defaultBlockState(), 2);
            level.setBlock(new BlockPos(startX + 3, startY + 5, startZ + 4), Blocks.LANTERN.defaultBlockState(), 2);
            level.setBlock(new BlockPos(startX + 3, startY + 8, startZ + 4), Blocks.LANTERN.defaultBlockState(), 2);

            // Spawn Mr. Ollivander on ground floor
            spawnOllivander(level, new BlockPos(startX + 3, startY + 1, startZ + 5));
        }

        private void generateFlourishAndBlotts(WorldGenLevel level, int startX, int startY, int startZ) {
            // ...existing code...
            BlockState wall = Blocks.OAK_PLANKS.defaultBlockState();
            BlockState floor = Blocks.OAK_PLANKS.defaultBlockState();
            BlockState roof = Blocks.DARK_OAK_PLANKS.defaultBlockState();

            // Similar structure to Ollivander's but with books theme
            for (int y = 0; y < 5; y++) {
                for (int x = 0; x < 6; x++) {
                    for (int z = 0; z < 8; z++) {
                        BlockPos pos = new BlockPos(startX + x, startY + y, startZ + z);

                        boolean isWall = x == 0 || x == 5 || z == 0 || z == 7;
                        boolean isDoor = (x == 2 || x == 3) && z == 0 && y <= 1;

                        if (y == 0) {
                            level.setBlock(pos, floor, 2);
                        } else if (y == 4) {
                            level.setBlock(pos, roof, 2);
                        } else if (isWall && !isDoor) {
                            level.setBlock(pos, wall, 2);
                        } else if (!isWall) {
                            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                        }
                    }
                }
            }

            // Fill with bookshelves
            level.setBlock(new BlockPos(startX + 1, startY + 1, startZ + 1), Blocks.BOOKSHELF.defaultBlockState(), 2);
            level.setBlock(new BlockPos(startX + 1, startY + 1, startZ + 3), Blocks.BOOKSHELF.defaultBlockState(), 2);
            level.setBlock(new BlockPos(startX + 1, startY + 1, startZ + 5), Blocks.BOOKSHELF.defaultBlockState(), 2);
            level.setBlock(new BlockPos(startX + 4, startY + 1, startZ + 1), Blocks.BOOKSHELF.defaultBlockState(), 2);
            level.setBlock(new BlockPos(startX + 4, startY + 1, startZ + 3), Blocks.BOOKSHELF.defaultBlockState(), 2);
            level.setBlock(new BlockPos(startX + 4, startY + 1, startZ + 5), Blocks.BOOKSHELF.defaultBlockState(), 2);

            // Lighting
            level.setBlock(new BlockPos(startX + 3, startY + 3, startZ + 3), Blocks.LANTERN.defaultBlockState(), 2);

            // Add oak door
            addDoorToShop(level, startX + 2, startY, startZ, Blocks.OAK_DOOR);
        }

        private void generateApothecary(WorldGenLevel level, int startX, int startY, int startZ) {
            // ...existing code...
            BlockState wall = Blocks.SPRUCE_PLANKS.defaultBlockState();
            BlockState floor = Blocks.STONE_BRICKS.defaultBlockState();
            BlockState roof = Blocks.BLACKSTONE.defaultBlockState();

            for (int y = 0; y < 5; y++) {
                for (int x = 0; x < 6; x++) {
                    for (int z = 0; z < 8; z++) {
                        BlockPos pos = new BlockPos(startX + x, startY + y, startZ + z);

                        boolean isWall = x == 0 || x == 5 || z == 0 || z == 7;
                        boolean isDoor = (x == 2 || x == 3) && z == 0 && y <= 1;

                        if (y == 0) {
                            level.setBlock(pos, floor, 2);
                        } else if (y == 4) {
                            level.setBlock(pos, roof, 2);
                        } else if (isWall && !isDoor) {
                            level.setBlock(pos, wall, 2);
                        } else if (!isWall) {
                            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                        }
                    }
                }
            }

            // Brewing stands
            level.setBlock(new BlockPos(startX + 2, startY + 1, startZ + 2), Blocks.BREWING_STAND.defaultBlockState(), 2);
            level.setBlock(new BlockPos(startX + 3, startY + 1, startZ + 2), Blocks.BREWING_STAND.defaultBlockState(), 2);

            // Cauldrons
            level.setBlock(new BlockPos(startX + 2, startY + 1, startZ + 4), Blocks.CAULDRON.defaultBlockState(), 2);
            level.setBlock(new BlockPos(startX + 3, startY + 1, startZ + 4), Blocks.CAULDRON.defaultBlockState(), 2);

            // Soul lanterns for atmosphere
            level.setBlock(new BlockPos(startX + 3, startY + 3, startZ + 3), Blocks.SOUL_LANTERN.defaultBlockState(), 2);

            // Add spruce door
            addDoorToShop(level, startX + 2, startY, startZ, Blocks.SPRUCE_DOOR);
        }

        private void generateMagicalEmporium(WorldGenLevel level, int startX, int startY, int startZ) {
            // ...existing code...
            BlockState wall = Blocks.PURPLE_CONCRETE.defaultBlockState();
            BlockState floor = Blocks.QUARTZ_BLOCK.defaultBlockState();
            BlockState roof = Blocks.PURPUR_BLOCK.defaultBlockState();

            for (int y = 0; y < 5; y++) {
                for (int x = 0; x < 6; x++) {
                    for (int z = 0; z < 8; z++) {
                        BlockPos pos = new BlockPos(startX + x, startY + y, startZ + z);

                        boolean isWall = x == 0 || x == 5 || z == 0 || z == 7;
                        boolean isDoor = (x == 2 || x == 3) && z == 0 && y <= 1;

                        if (y == 0) {
                            level.setBlock(pos, floor, 2);
                        } else if (y == 4) {
                            level.setBlock(pos, roof, 2);
                        } else if (isWall && !isDoor) {
                            level.setBlock(pos, wall, 2);
                        } else if (!isWall) {
                            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                        }
                    }
                }
            }

            // Amethyst decorations
            level.setBlock(new BlockPos(startX + 2, startY + 2, startZ + 2), Blocks.AMETHYST_CLUSTER.defaultBlockState(), 2);
            level.setBlock(new BlockPos(startX + 3, startY + 2, startZ + 4), Blocks.AMETHYST_CLUSTER.defaultBlockState(), 2);

            // Glowstone lighting
            level.setBlock(new BlockPos(startX + 3, startY + 3, startZ + 3), Blocks.GLOWSTONE.defaultBlockState(), 2);

            // Add warped door (purple theme)
            addDoorToShop(level, startX + 2, startY, startZ, Blocks.WARPED_DOOR);
        }

        private void generateWizardSupplies(WorldGenLevel level, int startX, int startY, int startZ) {
            // 6x7x6 general wizard supplies shop
            BlockState wall = Blocks.BIRCH_PLANKS.defaultBlockState();
            BlockState floor = Blocks.BIRCH_PLANKS.defaultBlockState();
            BlockState roof = Blocks.DARK_OAK_PLANKS.defaultBlockState();

            for (int y = 0; y < 6; y++) {
                for (int x = 0; x < 6; x++) {
                    for (int z = 0; z < 7; z++) {
                        BlockPos pos = new BlockPos(startX + x, startY + y, startZ + z);

                        boolean isWall = x == 0 || x == 5 || z == 0 || z == 6;
                        boolean isDoor = (x == 2 || x == 3) && z == 0 && y <= 1;

                        if (y == 0) {
                            level.setBlock(pos, floor, 2);
                        } else if (y == 5) {
                            level.setBlock(pos, roof, 2);
                        } else if (isWall && !isDoor) {
                            level.setBlock(pos, wall, 2);
                        } else if (!isWall) {
                            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                        }
                    }
                }
            }

            // Barrels and chests
            level.setBlock(new BlockPos(startX + 1, startY + 1, startZ + 2), Blocks.BARREL.defaultBlockState(), 2);
            level.setBlock(new BlockPos(startX + 4, startY + 1, startZ + 2), Blocks.BARREL.defaultBlockState(), 2);
            level.setBlock(new BlockPos(startX + 1, startY + 1, startZ + 4), Blocks.CHEST.defaultBlockState(), 2);

            // Glowstone lighting
            level.setBlock(new BlockPos(startX + 3, startY + 3, startZ + 3), Blocks.GLOWSTONE.defaultBlockState(), 2);

            // Add birch door
            addDoorToShop(level, startX + 2, startY, startZ, Blocks.BIRCH_DOOR);
        }

        private void generateCauldronShop(WorldGenLevel level, int startX, int startY, int startZ) {
            // 6x7x6 cauldron and potions shop
            BlockState wall = Blocks.STONE_BRICKS.defaultBlockState();
            BlockState floor = Blocks.SMOOTH_STONE.defaultBlockState();
            BlockState roof = Blocks.STONE_BRICK_SLAB.defaultBlockState();

            for (int y = 0; y < 6; y++) {
                for (int x = 0; x < 6; x++) {
                    for (int z = 0; z < 7; z++) {
                        BlockPos pos = new BlockPos(startX + x, startY + y, startZ + z);

                        boolean isWall = x == 0 || x == 5 || z == 0 || z == 6;
                        boolean isDoor = (x == 2 || x == 3) && z == 0 && y <= 1;

                        if (y == 0) {
                            level.setBlock(pos, floor, 2);
                        } else if (y == 5) {
                            level.setBlock(pos, roof, 2);
                        } else if (isWall && !isDoor) {
                            level.setBlock(pos, wall, 2);
                        } else if (!isWall) {
                            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                        }
                    }
                }
            }

            // Cauldrons everywhere
            level.setBlock(new BlockPos(startX + 1, startY + 1, startZ + 2), Blocks.WATER_CAULDRON.defaultBlockState(), 2);
            level.setBlock(new BlockPos(startX + 4, startY + 1, startZ + 2), Blocks.CAULDRON.defaultBlockState(), 2);
            level.setBlock(new BlockPos(startX + 2, startY + 1, startZ + 4), Blocks.LAVA_CAULDRON.defaultBlockState(), 2);
            level.setBlock(new BlockPos(startX + 3, startY + 1, startZ + 4), Blocks.BREWING_STAND.defaultBlockState(), 2);

            // Lighting
            level.setBlock(new BlockPos(startX + 3, startY + 3, startZ + 3), Blocks.SOUL_LANTERN.defaultBlockState(), 2);

            // Add stone brick stairs as door (for theme)
            addDoorToShop(level, startX + 2, startY, startZ, Blocks.IRON_DOOR);
        }

        private void generateRobeShop(WorldGenLevel level, int startX, int startY, int startZ) {
            // 6x7x8 madam malkin's robes shop
            BlockState wall = Blocks.WHITE_CONCRETE.defaultBlockState();
            BlockState floor = Blocks.LIGHT_GRAY_WOOL.defaultBlockState();
            BlockState roof = Blocks.CYAN_TERRACOTTA.defaultBlockState();

            for (int y = 0; y < 7; y++) {
                for (int x = 0; x < 6; x++) {
                    for (int z = 0; z < 8; z++) {
                        BlockPos pos = new BlockPos(startX + x, startY + y, startZ + z);

                        boolean isWall = x == 0 || x == 5 || z == 0 || z == 7;
                        boolean isDoor = (x == 2 || x == 3) && z == 0 && y <= 1;

                        if (y == 0) {
                            level.setBlock(pos, floor, 2);
                        } else if (y == 6) {
                            level.setBlock(pos, roof, 2);
                        } else if (isWall && !isDoor) {
                            level.setBlock(pos, wall, 2);
                        } else if (!isWall) {
                            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                        }
                    }
                }
            }

            // Armor stands for robes display
            level.setBlock(new BlockPos(startX + 1, startY + 1, startZ + 3), Blocks.PURPLE_WOOL.defaultBlockState(), 2);
            level.setBlock(new BlockPos(startX + 4, startY + 1, startZ + 3), Blocks.BLACK_WOOL.defaultBlockState(), 2);
            level.setBlock(new BlockPos(startX + 2, startY + 1, startZ + 5), Blocks.RED_WOOL.defaultBlockState(), 2);

            // Lighting
            level.setBlock(new BlockPos(startX + 3, startY + 3, startZ + 3), Blocks.LANTERN.defaultBlockState(), 2);

            // Add birch door (light colored for robe shop)
            addDoorToShop(level, startX + 2, startY, startZ, Blocks.BIRCH_DOOR);
        }

        private void generateEelylopsOwlEmporium(WorldGenLevel level, int startX, int startY, int startZ) {
            // 6x7x7 owl and pet shop
            BlockState wall = Blocks.ACACIA_PLANKS.defaultBlockState();
            BlockState floor = Blocks.ACACIA_PLANKS.defaultBlockState();
            BlockState roof = Blocks.DARK_OAK_PLANKS.defaultBlockState();

            for (int y = 0; y < 7; y++) {
                for (int x = 0; x < 6; x++) {
                    for (int z = 0; z < 7; z++) {
                        BlockPos pos = new BlockPos(startX + x, startY + y, startZ + z);

                        boolean isWall = x == 0 || x == 5 || z == 0 || z == 6;
                        boolean isDoor = (x == 2 || x == 3) && z == 0 && y <= 1;

                        if (y == 0) {
                            level.setBlock(pos, floor, 2);
                        } else if (y == 6) {
                            level.setBlock(pos, roof, 2);
                        } else if (isWall && !isDoor) {
                            level.setBlock(pos, wall, 2);
                        } else if (!isWall) {
                            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                        }
                    }
                }
            }

            // Hay bales and cages
            level.setBlock(new BlockPos(startX + 1, startY + 1, startZ + 2), Blocks.HAY_BLOCK.defaultBlockState(), 2);
            level.setBlock(new BlockPos(startX + 4, startY + 1, startZ + 2), Blocks.HAY_BLOCK.defaultBlockState(), 2);
            level.setBlock(new BlockPos(startX + 2, startY + 2, startZ + 4), Blocks.IRON_BARS.defaultBlockState(), 2);
            level.setBlock(new BlockPos(startX + 3, startY + 2, startZ + 4), Blocks.IRON_BARS.defaultBlockState(), 2);

            // Lighting
            level.setBlock(new BlockPos(startX + 3, startY + 4, startZ + 4), Blocks.LANTERN.defaultBlockState(), 2);

            // Add jungle door (matches acacia/jungle wood theme)
            addDoorToShop(level, startX + 2, startY, startZ, Blocks.JUNGLE_DOOR);
        }

        private void generateStreetDecorations(WorldGenLevel level, BoundingBox bounds, int groundY, RandomSource random) {
            // Add lampposts along the street CENTER
            int centerX = (bounds.minX() + bounds.maxX()) / 2;

            for (int z = bounds.minZ() + 3; z < bounds.maxZ(); z += 10) {
                // Center left lamppost
                addLamppost(level, centerX - 8, groundY + 1, z);
                // Center right lamppost
                addLamppost(level, centerX + 8, groundY + 1, z);
            }
        }

        private void addLamppost(WorldGenLevel level, int x, int y, int z) {
            BlockPos base = new BlockPos(x, y, z);

            // Oak fence post
            level.setBlock(base, Blocks.OAK_FENCE.defaultBlockState(), 2);
            level.setBlock(base.above(), Blocks.OAK_FENCE.defaultBlockState(), 2);
            level.setBlock(base.above(2), Blocks.OAK_FENCE.defaultBlockState(), 2);

            // Lantern on top
            level.setBlock(base.above(3), Blocks.LANTERN.defaultBlockState(), 2);
        }

        /**
         * Helper method to add a door to a shop entrance
         */
        private void addDoorToShop(WorldGenLevel level, int x, int y, int z, net.minecraft.world.level.block.Block doorType) {
            BlockPos doorBottom = new BlockPos(x, y + 1, z);
            BlockPos doorTop = new BlockPos(x, y + 2, z);

            level.setBlock(doorBottom, doorType.defaultBlockState()
                .setValue(net.minecraft.world.level.block.DoorBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER)
                .setValue(net.minecraft.world.level.block.DoorBlock.FACING, net.minecraft.core.Direction.SOUTH), 2);
            level.setBlock(doorTop, doorType.defaultBlockState()
                .setValue(net.minecraft.world.level.block.DoorBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER)
                .setValue(net.minecraft.world.level.block.DoorBlock.FACING, net.minecraft.core.Direction.SOUTH), 2);
        }

        private void spawnOllivander(WorldGenLevel level, BlockPos pos) {
            // Create a unique key for this chunk position (rounded to chunk coords)
            int chunkX = pos.getX() >> 4;
            int chunkZ = pos.getZ() >> 4;
            long chunkKey = ((long) chunkX << 32) | (chunkZ & 0xFFFFFFFFL);

            // Check if we already spawned Ollivander for this chunk
            if (SPAWNED_OLLIVANDER_POSITIONS.contains(chunkKey)) {
                HarryPotterMod.LOGGER.debug("Ollivander already spawned for chunk [{}, {}], skipping", chunkX, chunkZ);
                return;
            }

            // Double-check: Look for any existing Ollivanders nearby
            boolean ollivanderExists = level.getEntitiesOfClass(Villager.class,
                new net.minecraft.world.phys.AABB(pos).inflate(100)) // Increased to 100 blocks
                .stream()
                .anyMatch(villager -> villager.hasCustomName() &&
                    villager.getCustomName() != null &&
                    villager.getCustomName().getString().contains("Ollivander"));

            if (ollivanderExists) {
                HarryPotterMod.LOGGER.warn("Found existing Ollivander within 100 blocks, skipping spawn at {}", pos);
                SPAWNED_OLLIVANDER_POSITIONS.add(chunkKey); // Mark as spawned anyway
                return;
            }

            // Spawn Mr. Ollivander
            Villager ollivander = EntityType.VILLAGER.create(level.getLevel());
            if (ollivander != null) {
                ollivander.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
                ollivander.setVillagerData(new VillagerData(
                    VillagerType.PLAINS,
                    HarryPotterVillagers.WANDMAKER.get(),
                    5
                ));
                ollivander.setCustomName(net.minecraft.network.chat.Component.literal("§5Mr. Ollivander §7(Wandmaker)"));
                ollivander.setCustomNameVisible(true);
                ollivander.setPersistenceRequired();

                level.addFreshEntityWithPassengers(ollivander);

                // Mark this chunk as having spawned Ollivander
                SPAWNED_OLLIVANDER_POSITIONS.add(chunkKey);

                HarryPotterMod.LOGGER.info("Successfully spawned Mr. Ollivander at {} (chunk [{}, {}])", pos, chunkX, chunkZ);
            }
        }
    }
}

