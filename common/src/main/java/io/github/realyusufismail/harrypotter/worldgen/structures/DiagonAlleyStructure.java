package io.github.realyusufismail.harrypotter.worldgen.structures;

import com.mojang.serialization.MapCodec;
import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterVillagers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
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

import java.util.Optional;
import java.util.UUID;

/**
 * Diagon Alley Structure - A magical shopping district
 * Generates as a standalone structure with multiple buildings
 */
public class DiagonAlleyStructure extends Structure {
    public static final int OLLIVANDER_LEVEL = 5;
    public static final MapCodec<DiagonAlleyStructure> CODEC = simpleCodec(DiagonAlleyStructure::new);

    public static final int MAX_HEIGHT_DIFFERENCE = 8;
    public static final int MIN_GROUND_HEIGHT = 60;
    public static final int MAX_GROUND_HEIGHT = 90;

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
        if (maxHeight - minHeight > MAX_HEIGHT_DIFFERENCE) {
            return Optional.empty(); // Too hilly, don't generate here
        }

        // Only generate if we're at a reasonable ground level (not too high in mountains)
        if (centerY < MIN_GROUND_HEIGHT || centerY > MAX_GROUND_HEIGHT) {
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
        public static final int STREET_LENGTH = 80; // Long street - 80 blocks
        public static final int STREET_WIDTH = 50; // MUCH WIDER for proper city street with space between buildings

        private UUID ollivanderId;

        public static DiagonAlleyPiece hidden(BlockPos pos, UUID ollivanderId) {
            DiagonAlleyPiece piece = new DiagonAlleyPiece(pos, RandomSource.create(0));
            piece.ollivanderId = ollivanderId;
            return piece;
        }

        public DiagonAlleyPiece(BlockPos pos, RandomSource random) {
            super(io.github.realyusufismail.harrypotter.core.init.HarryPotterStructurePieces.DIAGON_ALLEY_PIECE.get(), 0, makeBoundingBox(pos));
            this.setOrientation(Direction.Plane.HORIZONTAL.getRandomDirection(random));
        }

        public DiagonAlleyPiece(CompoundTag tag) {
            super(io.github.realyusufismail.harrypotter.core.init.HarryPotterStructurePieces.DIAGON_ALLEY_PIECE.get(), tag);
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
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
            Area area = new Area(level, box);
            int groundY = bounds.minY() + 5; // Ground level is 5 blocks up from min

            // Step 1: Clear area and create foundations
            clearAreaAndFoundations(area, bounds, groundY);

            // Step 2: Generate main street
            generateDiagonAlleyStreet(area, bounds, groundY);

            // Step 3: Generate buildings along both sides of street
            // LEFT SIDE (west) - more spaced out with wider street
            generateOllivandersShop(area, bounds.minX() + 3, groundY + 1, bounds.minZ() + 5);
            generateFlourishAndBlotts(area, bounds.minX() + 3, groundY + 1, bounds.minZ() + 23);
            generateApothecary(area, bounds.minX() + 3, groundY + 1, bounds.minZ() + 41);
            generateMagicalMenagerie(area, bounds.minX() + 3, groundY + 1, bounds.minZ() + 59);

            // RIGHT SIDE (east) - more spaced out with wider street, further from left side
            generateQualityQuidditchSupplies(area, bounds.maxX() - 10, groundY + 1, bounds.minZ() + 12);
            generatePotagesCauldronShop(area, bounds.maxX() - 10, groundY + 1, bounds.minZ() + 30);
            generateMadamMalkins(area, bounds.maxX() - 10, groundY + 1, bounds.minZ() + 48);
            generateEeylopsOwlEmporium(area, bounds.maxX() - 10, groundY + 1, bounds.minZ() + 66);

            // Step 4: Add street decorations
            generateStreetDecorations(area, bounds, groundY);

            // Step 5: Add entrance archway
            generateEntranceArch(area, (bounds.minX() + bounds.maxX()) / 2, groundY + 1, bounds.minZ());

            HarryPotterMod.LOGGER.debug("Placed Diagon Alley at {} in chunk {}", bounds.getCenter(), chunkPos);
        }

        private void clearAreaAndFoundations(Area area, BoundingBox bounds, int groundY) {
            // Fill underground with stone (foundations)
            for (int x = area.minX(bounds); x <= area.maxX(bounds); x++) {
                for (int z = area.minZ(bounds); z <= area.maxZ(bounds); z++) {
                    // Fill underground with stone
                    for (int y = bounds.minY(); y < groundY; y++) {
                        area.setBlock(new BlockPos(x, y, z), Blocks.STONE.defaultBlockState());
                    }

                    // Clear air above ground
                    for (int y = groundY + 1; y <= bounds.maxY(); y++) {
                        area.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }

        private void generateDiagonAlleyStreet(Area area, BoundingBox bounds, int groundY) {
            // Main street - cobblestone with stone brick pattern
            for (int x = area.minX(bounds); x <= area.maxX(bounds); x++) {
                for (int z = area.minZ(bounds); z <= area.maxZ(bounds); z++) {
                    BlockPos floorPos = new BlockPos(x, groundY, z);

                    // Random cobblestone and stone brick pattern
                    BlockState floorBlock;
                    float rand = RandomSource.create(Mth.getSeed(floorPos)).nextFloat();
                    if (rand < 0.7f) {
                        floorBlock = Blocks.COBBLESTONE.defaultBlockState();
                    } else if (rand < 0.9f) {
                        floorBlock = Blocks.STONE_BRICKS.defaultBlockState();
                    } else {
                        floorBlock = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
                    }

                    area.setBlock(floorPos, floorBlock);
                }
            }
        }

        private void generateEntranceArch(Area area, int x, int y, int z) {
            // Simple stone brick arch at entrance
            BlockState bricks = Blocks.STONE_BRICKS.defaultBlockState();

            // Left pillar
            for (int h = 0; h < 4; h++) {
                area.setBlock(new BlockPos(x - 3, y + h, z), bricks);
            }

            // Right pillar
            for (int h = 0; h < 4; h++) {
                area.setBlock(new BlockPos(x + 3, y + h, z), bricks);
            }

            // Top arch
            area.setBlock(new BlockPos(x - 2, y + 4, z), bricks);
            area.setBlock(new BlockPos(x - 1, y + 4, z), bricks);
            area.setBlock(new BlockPos(x, y + 4, z), bricks);
            area.setBlock(new BlockPos(x + 1, y + 4, z), bricks);
            area.setBlock(new BlockPos(x + 2, y + 4, z), bricks);

            // Lantern in center
            area.setBlock(new BlockPos(x, y + 3, z), Blocks.LANTERN.defaultBlockState());
        }

        private void generateOllivandersShop(Area area, int startX, int startY, int startZ) {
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
                                area.setBlock(pos, floor);
                            } else if (isWindow) {
                                // Windows
                                area.setBlock(pos, Blocks.GLASS_PANE.defaultBlockState());
                            } else if (isWall && !isDoor) {
                                area.setBlock(pos, wall);
                            } else if (!isWall && y > 0) {
                                area.setBlock(pos, Blocks.AIR.defaultBlockState());
                            }
                        }
                    }
                }
            }

            // Roof
            for (int x = 0; x < 6; x++) {
                for (int z = 0; z < 8; z++) {
                    area.setBlock(new BlockPos(startX + x, startY + 9, startZ + z), roof);
                }
            }

            // Ground floor interior - Wand shop
            area.setBlock(new BlockPos(startX + 2, startY + 1, startZ + 3), Blocks.ENCHANTING_TABLE.defaultBlockState());
            area.setBlock(new BlockPos(startX + 1, startY + 1, startZ + 1), Blocks.BOOKSHELF.defaultBlockState());
            area.setBlock(new BlockPos(startX + 4, startY + 1, startZ + 1), Blocks.BOOKSHELF.defaultBlockState());
            area.setBlock(new BlockPos(startX + 1, startY + 1, startZ + 6), Blocks.BOOKSHELF.defaultBlockState());
            area.setBlock(new BlockPos(startX + 4, startY + 1, startZ + 6), Blocks.BOOKSHELF.defaultBlockState());

            // Add dark oak door at entrance
            BlockPos doorBottom = new BlockPos(startX + 2, startY + 1, startZ + 0);
            BlockPos doorTop = new BlockPos(startX + 2, startY + 2, startZ + 0);
            area.setBlock(doorBottom, Blocks.DARK_OAK_DOOR.defaultBlockState()
                .setValue(net.minecraft.world.level.block.DoorBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER)
                .setValue(net.minecraft.world.level.block.DoorBlock.FACING, net.minecraft.core.Direction.SOUTH));
            area.setBlock(doorTop, Blocks.DARK_OAK_DOOR.defaultBlockState()
                .setValue(net.minecraft.world.level.block.DoorBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER)
                .setValue(net.minecraft.world.level.block.DoorBlock.FACING, net.minecraft.core.Direction.SOUTH));

            // Lighting per floor
            area.setBlock(new BlockPos(startX + 3, startY + 2, startZ + 4), Blocks.LANTERN.defaultBlockState());
            area.setBlock(new BlockPos(startX + 3, startY + 5, startZ + 4), Blocks.LANTERN.defaultBlockState());
            area.setBlock(new BlockPos(startX + 3, startY + 8, startZ + 4), Blocks.LANTERN.defaultBlockState());

            // Spawn Mr. Ollivander on ground floor
            spawnOllivander(area, ollivanderPos());
        }

        private void generateFlourishAndBlotts(Area area, int startX, int startY, int startZ) {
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
                            area.setBlock(pos, floor);
                        } else if (y == 4) {
                            area.setBlock(pos, roof);
                        } else if (isWall && !isDoor) {
                            area.setBlock(pos, wall);
                        } else if (!isWall) {
                            area.setBlock(pos, Blocks.AIR.defaultBlockState());
                        }
                    }
                }
            }

            // Fill with bookshelves
            area.setBlock(new BlockPos(startX + 1, startY + 1, startZ + 1), Blocks.BOOKSHELF.defaultBlockState());
            area.setBlock(new BlockPos(startX + 1, startY + 1, startZ + 3), Blocks.BOOKSHELF.defaultBlockState());
            area.setBlock(new BlockPos(startX + 1, startY + 1, startZ + 5), Blocks.BOOKSHELF.defaultBlockState());
            area.setBlock(new BlockPos(startX + 4, startY + 1, startZ + 1), Blocks.BOOKSHELF.defaultBlockState());
            area.setBlock(new BlockPos(startX + 4, startY + 1, startZ + 3), Blocks.BOOKSHELF.defaultBlockState());
            area.setBlock(new BlockPos(startX + 4, startY + 1, startZ + 5), Blocks.BOOKSHELF.defaultBlockState());

            // Lighting
            area.setBlock(new BlockPos(startX + 3, startY + 3, startZ + 3), Blocks.LANTERN.defaultBlockState());

            // Add oak door
            addDoorToShop(area, startX + 2, startY, startZ, Blocks.OAK_DOOR);
        }

        private void generateApothecary(Area area, int startX, int startY, int startZ) {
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
                            area.setBlock(pos, floor);
                        } else if (y == 4) {
                            area.setBlock(pos, roof);
                        } else if (isWall && !isDoor) {
                            area.setBlock(pos, wall);
                        } else if (!isWall) {
                            area.setBlock(pos, Blocks.AIR.defaultBlockState());
                        }
                    }
                }
            }

            // Brewing stands
            area.setBlock(new BlockPos(startX + 2, startY + 1, startZ + 2), Blocks.BREWING_STAND.defaultBlockState());
            area.setBlock(new BlockPos(startX + 3, startY + 1, startZ + 2), Blocks.BREWING_STAND.defaultBlockState());

            // Cauldrons
            area.setBlock(new BlockPos(startX + 2, startY + 1, startZ + 4), Blocks.CAULDRON.defaultBlockState());
            area.setBlock(new BlockPos(startX + 3, startY + 1, startZ + 4), Blocks.CAULDRON.defaultBlockState());

            // Soul lanterns for atmosphere
            area.setBlock(new BlockPos(startX + 3, startY + 3, startZ + 3), Blocks.SOUL_LANTERN.defaultBlockState());

            // Add spruce door
            addDoorToShop(area, startX + 2, startY, startZ, Blocks.SPRUCE_DOOR);
        }

        private void generateMagicalMenagerie(Area area, int startX, int startY, int startZ) {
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
                            area.setBlock(pos, floor);
                        } else if (y == 4) {
                            area.setBlock(pos, roof);
                        } else if (isWall && !isDoor) {
                            area.setBlock(pos, wall);
                        } else if (!isWall) {
                            area.setBlock(pos, Blocks.AIR.defaultBlockState());
                        }
                    }
                }
            }

            // Amethyst decorations
            area.setBlock(new BlockPos(startX + 2, startY + 2, startZ + 2), Blocks.AMETHYST_CLUSTER.defaultBlockState());
            area.setBlock(new BlockPos(startX + 3, startY + 2, startZ + 4), Blocks.AMETHYST_CLUSTER.defaultBlockState());

            // Glowstone lighting
            area.setBlock(new BlockPos(startX + 3, startY + 3, startZ + 3), Blocks.GLOWSTONE.defaultBlockState());

            // Add warped door (purple theme)
            addDoorToShop(area, startX + 2, startY, startZ, Blocks.WARPED_DOOR);
        }

        private void generateQualityQuidditchSupplies(Area area, int startX, int startY, int startZ) {
            // 6x7x6 broom shop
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
                            area.setBlock(pos, floor);
                        } else if (y == 5) {
                            area.setBlock(pos, roof);
                        } else if (isWall && !isDoor) {
                            area.setBlock(pos, wall);
                        } else if (!isWall) {
                            area.setBlock(pos, Blocks.AIR.defaultBlockState());
                        }
                    }
                }
            }

            // Barrels and chests
            area.setBlock(new BlockPos(startX + 1, startY + 1, startZ + 2), Blocks.BARREL.defaultBlockState());
            area.setBlock(new BlockPos(startX + 4, startY + 1, startZ + 2), Blocks.BARREL.defaultBlockState());
            area.setBlock(new BlockPos(startX + 1, startY + 1, startZ + 4), Blocks.CHEST.defaultBlockState());

            // Glowstone lighting
            area.setBlock(new BlockPos(startX + 3, startY + 3, startZ + 3), Blocks.GLOWSTONE.defaultBlockState());

            // Add birch door
            addDoorToShop(area, startX + 2, startY, startZ, Blocks.BIRCH_DOOR);
        }

        private void generatePotagesCauldronShop(Area area, int startX, int startY, int startZ) {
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
                            area.setBlock(pos, floor);
                        } else if (y == 5) {
                            area.setBlock(pos, roof);
                        } else if (isWall && !isDoor) {
                            area.setBlock(pos, wall);
                        } else if (!isWall) {
                            area.setBlock(pos, Blocks.AIR.defaultBlockState());
                        }
                    }
                }
            }

            // Cauldrons everywhere
            area.setBlock(new BlockPos(startX + 1, startY + 1, startZ + 2), Blocks.WATER_CAULDRON.defaultBlockState());
            area.setBlock(new BlockPos(startX + 4, startY + 1, startZ + 2), Blocks.CAULDRON.defaultBlockState());
            area.setBlock(new BlockPos(startX + 2, startY + 1, startZ + 4), Blocks.LAVA_CAULDRON.defaultBlockState());
            area.setBlock(new BlockPos(startX + 3, startY + 1, startZ + 4), Blocks.BREWING_STAND.defaultBlockState());

            // Lighting
            area.setBlock(new BlockPos(startX + 3, startY + 3, startZ + 3), Blocks.SOUL_LANTERN.defaultBlockState());

            // Add stone brick stairs as door (for theme)
            addDoorToShop(area, startX + 2, startY, startZ, Blocks.IRON_DOOR);
        }

        private void generateMadamMalkins(Area area, int startX, int startY, int startZ) {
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
                            area.setBlock(pos, floor);
                        } else if (y == 6) {
                            area.setBlock(pos, roof);
                        } else if (isWall && !isDoor) {
                            area.setBlock(pos, wall);
                        } else if (!isWall) {
                            area.setBlock(pos, Blocks.AIR.defaultBlockState());
                        }
                    }
                }
            }

            // Armor stands for robes display
            area.setBlock(new BlockPos(startX + 1, startY + 1, startZ + 3), Blocks.PURPLE_WOOL.defaultBlockState());
            area.setBlock(new BlockPos(startX + 4, startY + 1, startZ + 3), Blocks.BLACK_WOOL.defaultBlockState());
            area.setBlock(new BlockPos(startX + 2, startY + 1, startZ + 5), Blocks.RED_WOOL.defaultBlockState());

            // Lighting
            area.setBlock(new BlockPos(startX + 3, startY + 3, startZ + 3), Blocks.LANTERN.defaultBlockState());

            // Add birch door (light colored for robe shop)
            addDoorToShop(area, startX + 2, startY, startZ, Blocks.BIRCH_DOOR);
        }

        private void generateEeylopsOwlEmporium(Area area, int startX, int startY, int startZ) {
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
                            area.setBlock(pos, floor);
                        } else if (y == 6) {
                            area.setBlock(pos, roof);
                        } else if (isWall && !isDoor) {
                            area.setBlock(pos, wall);
                        } else if (!isWall) {
                            area.setBlock(pos, Blocks.AIR.defaultBlockState());
                        }
                    }
                }
            }

            // Hay bales and cages
            area.setBlock(new BlockPos(startX + 1, startY + 1, startZ + 2), Blocks.HAY_BLOCK.defaultBlockState());
            area.setBlock(new BlockPos(startX + 4, startY + 1, startZ + 2), Blocks.HAY_BLOCK.defaultBlockState());
            area.setBlock(new BlockPos(startX + 2, startY + 2, startZ + 4), Blocks.IRON_BARS.defaultBlockState());
            area.setBlock(new BlockPos(startX + 3, startY + 2, startZ + 4), Blocks.IRON_BARS.defaultBlockState());

            // Lighting
            area.setBlock(new BlockPos(startX + 3, startY + 4, startZ + 4), Blocks.LANTERN.defaultBlockState());

            // Add jungle door (matches acacia/jungle wood theme)
            addDoorToShop(area, startX + 2, startY, startZ, Blocks.JUNGLE_DOOR);
        }

        private void generateStreetDecorations(Area area, BoundingBox bounds, int groundY) {
            // Add lampposts along the street CENTER
            int centerX = (bounds.minX() + bounds.maxX()) / 2;

            for (int z = bounds.minZ() + 3; z < bounds.maxZ(); z += 10) {
                // Center left lamppost
                addLamppost(area, centerX - 8, groundY + 1, z);
                // Center right lamppost
                addLamppost(area, centerX + 8, groundY + 1, z);
            }
        }

        private void addLamppost(Area area, int x, int y, int z) {
            BlockPos base = new BlockPos(x, y, z);

            // Oak fence post
            area.setBlock(base, Blocks.OAK_FENCE.defaultBlockState());
            area.setBlock(base.above(), Blocks.OAK_FENCE.defaultBlockState());
            area.setBlock(base.above(2), Blocks.OAK_FENCE.defaultBlockState());

            // Lantern on top
            area.setBlock(base.above(3), Blocks.LANTERN.defaultBlockState());
        }

        /**
         * Helper method to add a door to a shop entrance
         */
        private void addDoorToShop(Area area, int x, int y, int z, net.minecraft.world.level.block.Block doorType) {
            BlockPos doorBottom = new BlockPos(x, y + 1, z);
            BlockPos doorTop = new BlockPos(x, y + 2, z);

            area.setBlock(doorBottom, doorType.defaultBlockState()
                .setValue(net.minecraft.world.level.block.DoorBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER)
                .setValue(net.minecraft.world.level.block.DoorBlock.FACING, net.minecraft.core.Direction.SOUTH));
            area.setBlock(doorTop, doorType.defaultBlockState()
                .setValue(net.minecraft.world.level.block.DoorBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER)
                .setValue(net.minecraft.world.level.block.DoorBlock.FACING, net.minecraft.core.Direction.SOUTH));
        }

        public BlockPos ollivanderPos() {
            return new BlockPos(boundingBox.minX() + 6, boundingBox.minY() + 7, boundingBox.minZ() + 10);
        }

        private void spawnOllivander(Area area, BlockPos pos) {
            if (area.box().isInside(pos)) {
                addOllivander(area.level(), pos, ollivanderId);
            }
        }

        public static boolean addOllivander(ServerLevelAccessor level, BlockPos pos, UUID ollivanderId) {
            Villager ollivander = EntityType.VILLAGER.create(level.getLevel());
            if (ollivander != null) {
                if (ollivanderId != null) {
                    ollivander.setUUID(ollivanderId);
                }
                ollivander.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
                ollivander.setVillagerData(new VillagerData(
                    VillagerType.PLAINS,
                    HarryPotterVillagers.WANDMAKER.get(),
                    OLLIVANDER_LEVEL
                ));
                ollivander.setCustomName(net.minecraft.network.chat.Component.literal("§5Mr. Ollivander §7(Wandmaker)"));
                ollivander.setCustomNameVisible(true);
                ollivander.setPersistenceRequired();

                return level.addFreshEntity(ollivander);
            }
            return false;
        }

        private record Area(WorldGenLevel level, BoundingBox box) {
            private void setBlock(BlockPos pos, BlockState state) {
                if (box.isInside(pos)) {
                    level.setBlock(pos, state, 2);
                }
            }

            private int minX(BoundingBox bounds) {
                return Math.max(box.minX(), bounds.minX());
            }

            private int maxX(BoundingBox bounds) {
                return Math.min(box.maxX(), bounds.maxX());
            }

            private int minZ(BoundingBox bounds) {
                return Math.max(box.minZ(), bounds.minZ());
            }

            private int maxZ(BoundingBox bounds) {
                return Math.min(box.maxZ(), bounds.maxZ());
            }
        }
    }
}
