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

        // Spawn Mr. Ollivander the Wandmaker
        spawnOllivander(level, box);
    }

    private void generateShop(WorldGenLevel level, BoundingBox box) {
        // Magical purple/dark floor (checkered pattern)
        for (int x = 0; x < WIDTH; x++) {
            for (int z = 0; z < DEPTH; z++) {
                boolean isDarkTile = (x + z) % 2 == 0;
                BlockState floorBlock = isDarkTile ? Blocks.PURPLE_TERRACOTTA.defaultBlockState() : Blocks.BLACKSTONE.defaultBlockState();
                placeBlock(level, floorBlock, x, 0, z, box);
            }
        }

        // Walls (y=1-4) - Purple/Dark wood mystical theme
        for (int y = 1; y <= 4; y++) {
            for (int x = 0; x < WIDTH; x++) {
                for (int z = 0; z < DEPTH; z++) {
                    boolean isWall = x == 0 || x == WIDTH - 1 || z == 0 || z == DEPTH - 1;
                    boolean isDoorLocation = (x == WIDTH / 2 && z == 0);
                    boolean isWindow = ((x == 2 || x == WIDTH - 3) && z == 0 && y == 2) ||
                                     ((x == 0 || x == WIDTH - 1) && (z == 2 || z == DEPTH - 3) && y == 2);

                    if (isDoorLocation && (y == 1 || y == 2)) {
                        // Place door with both halves
                        if (y == 1) {
                            // Bottom half of door
                            placeBlock(level, Blocks.DARK_OAK_DOOR.defaultBlockState()
                                    .setValue(net.minecraft.world.level.block.DoorBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER)
                                    .setValue(net.minecraft.world.level.block.DoorBlock.FACING, net.minecraft.core.Direction.SOUTH),
                                    x, y, z, box);
                        } else {
                            // Top half of door
                            placeBlock(level, Blocks.DARK_OAK_DOOR.defaultBlockState()
                                    .setValue(net.minecraft.world.level.block.DoorBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER)
                                    .setValue(net.minecraft.world.level.block.DoorBlock.FACING, net.minecraft.core.Direction.SOUTH),
                                    x, y, z, box);
                        }
                    } else if (isWindow) {
                        // Purple stained glass for magical look
                        placeBlock(level, Blocks.PURPLE_STAINED_GLASS_PANE.defaultBlockState(), x, y, z, box);
                    } else if (isWall) {
                        // Alternate between dark prismarine and purple concrete for mystical walls
                        BlockState wallBlock = (x + z + y) % 3 == 0 ? Blocks.DARK_PRISMARINE.defaultBlockState() : Blocks.PURPLE_CONCRETE.defaultBlockState();
                        placeBlock(level, wallBlock, x, y, z, box);
                    } else {
                        placeBlock(level, Blocks.AIR.defaultBlockState(), x, y, z, box);
                    }
                }
            }
        }

        // Enchanting table (center) - THE focal point
        placeBlock(level, Blocks.ENCHANTING_TABLE.defaultBlockState(), WIDTH / 2, 1, DEPTH / 2, box);

        // Mystical purple carpet around enchanting table (larger area)
        for (int x = WIDTH / 2 - 2; x <= WIDTH / 2 + 2; x++) {
            for (int z = DEPTH / 2 - 2; z <= DEPTH / 2 + 2; z++) {
                if (x >= 0 && x < WIDTH && z >= 0 && z < DEPTH) {
                    if (x != WIDTH / 2 || z != DEPTH / 2) {
                        placeBlock(level, Blocks.PURPLE_CARPET.defaultBlockState(), x, 1, z, box);
                    }
                }
            }
        }

        // Bookshelves around enchanting table for magical power
        placeBlock(level, Blocks.BOOKSHELF.defaultBlockState(), WIDTH / 2 - 2, 1, DEPTH / 2 - 2, box);
        placeBlock(level, Blocks.BOOKSHELF.defaultBlockState(), WIDTH / 2 + 2, 1, DEPTH / 2 - 2, box);
        placeBlock(level, Blocks.BOOKSHELF.defaultBlockState(), WIDTH / 2 - 2, 1, DEPTH / 2 + 2, box);
        placeBlock(level, Blocks.BOOKSHELF.defaultBlockState(), WIDTH / 2 + 2, 1, DEPTH / 2 + 2, box);

        // Glowstone lighting (magical ambient light)
        placeBlock(level, Blocks.GLOWSTONE.defaultBlockState(), 2, 4, 2, box);
        placeBlock(level, Blocks.GLOWSTONE.defaultBlockState(), WIDTH - 3, 4, 2, box);
        placeBlock(level, Blocks.GLOWSTONE.defaultBlockState(), 2, 4, DEPTH - 3, box);
        placeBlock(level, Blocks.GLOWSTONE.defaultBlockState(), WIDTH - 3, 4, DEPTH - 3, box);

        // Counter with dark oak fence (wand display area)
        for (int x = 1; x < WIDTH - 1; x++) {
            placeBlock(level, Blocks.DARK_OAK_FENCE.defaultBlockState(), x, 1, 2, box);
        }

        // Display chests for wands and spell books (dark oak for mystical look)
        placeBlock(level, Blocks.CHEST.defaultBlockState(), 1, 2, 1, box);
        placeBlock(level, Blocks.CHEST.defaultBlockState(), WIDTH - 2, 2, 1, box);

        // Bookshelves along back wall (library of magical knowledge)
        for (int x = 1; x < WIDTH - 1; x++) {
            placeBlock(level, Blocks.BOOKSHELF.defaultBlockState(), x, 1, DEPTH - 1, box);
            // Add second layer of bookshelves for more impressive look
            placeBlock(level, Blocks.BOOKSHELF.defaultBlockState(), x, 2, DEPTH - 1, box);
        }

        // Cauldron in corner (potion brewing area)
        placeBlock(level, Blocks.CAULDRON.defaultBlockState(), 1, 1, DEPTH - 2, box);

        // Brewing stand (for magical ambiance)
        placeBlock(level, Blocks.BREWING_STAND.defaultBlockState(), WIDTH - 2, 1, DEPTH - 2, box);

        // Purple candles for mystical atmosphere
        placeBlock(level, Blocks.PURPLE_CANDLE.defaultBlockState(), 1, 2, 2, box);
        placeBlock(level, Blocks.PURPLE_CANDLE.defaultBlockState(), WIDTH - 2, 2, 2, box);

        // Amethyst clusters on walls for magical crystals
        placeBlock(level, Blocks.AMETHYST_CLUSTER.defaultBlockState(), 1, 2, DEPTH / 2, box);
        placeBlock(level, Blocks.AMETHYST_CLUSTER.defaultBlockState(), WIDTH - 2, 2, DEPTH / 2, box);

        // Soul lanterns for eerie magical lighting
        placeBlock(level, Blocks.SOUL_LANTERN.defaultBlockState(), 2, 3, 2, box);
        placeBlock(level, Blocks.SOUL_LANTERN.defaultBlockState(), WIDTH - 3, 3, 2, box);
        placeBlock(level, Blocks.SOUL_LANTERN.defaultBlockState(), 2, 3, DEPTH - 3, box);
        placeBlock(level, Blocks.SOUL_LANTERN.defaultBlockState(), WIDTH - 3, 3, DEPTH - 3, box);

        // Lectern with book (spell catalog)
        placeBlock(level, Blocks.LECTERN.defaultBlockState(), WIDTH - 2, 1, 3, box);

        // Roof (y=5-6) - Purple/Dark magical roof
        for (int y = 5; y <= 6; y++) {
            for (int x = 0; x < WIDTH; x++) {
                for (int z = 0; z < DEPTH; z++) {
                    int distFromCenter = Math.max(Math.abs(x - WIDTH / 2), Math.abs(z - DEPTH / 2));
                    if (y == 5 || (y == 6 && distFromCenter <= 1)) {
                        // Dark prismarine roof for mystical look
                        placeBlock(level, Blocks.DARK_PRISMARINE.defaultBlockState(), x, y, z, box);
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

    /**
     * Spawn Mr. Ollivander the Wandmaker inside the wand shop
     */
    private void spawnOllivander(WorldGenLevel level, BoundingBox box) {
        // Only spawn on server side
        if (level.getLevel().isClientSide()) {
            return;
        }

        // Spawn position: center of shop, on the floor
        BlockPos spawnPos = new BlockPos(
                box.minX() + WIDTH / 2,
                box.minY() + 1,
                box.minZ() + DEPTH / 2 + 1
        );

        // Create wandmaker villager
        net.minecraft.world.entity.npc.Villager villager = new net.minecraft.world.entity.npc.Villager(
                net.minecraft.world.entity.EntityType.VILLAGER,
                level.getLevel()
        );

        // Set position precisely on the ground
        villager.moveTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, 0.0F, 0.0F);

        // Stop all motion
        villager.setDeltaMovement(0, 0, 0);
        villager.setOnGround(true);
        villager.setNoGravity(false); // Normal gravity

        // Set as Wandmaker profession at MASTER level (5)
        net.minecraft.world.entity.npc.VillagerData data = new net.minecraft.world.entity.npc.VillagerData(
                net.minecraft.world.entity.npc.VillagerType.PLAINS,
                HarryPotterVillagers.WANDMAKER.get(),
                5 // Level 5 (Master) - has all trades unlocked
        );
        villager.setVillagerData(data);

        // Set custom name: "Mr. Ollivander"
        villager.setCustomName(net.minecraft.network.chat.Component.literal("§5Mr. Ollivander §7(Wandmaker)"));
        villager.setCustomNameVisible(true);

        // Make persistent (won't despawn) and invulnerable to prevent accidents
        villager.setPersistenceRequired();
        villager.setInvulnerable(false); // Can be damaged normally

        // Add to world
        level.addFreshEntity(villager);
    }
}

