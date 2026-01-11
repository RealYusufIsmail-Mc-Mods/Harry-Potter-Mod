package io.github.realyusufismail.harrypotter.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.Blocks;

/**
 * Utility class to generate a simple wand shop structure programmatically.
 * This creates a basic 9x7x9 building with an enchanting table.
 */
public class WandShopStructureBuilder {

    /**
     * Creates a simple wand shop structure NBT.
     * Layout: Small 2-story shop with enchanting table on ground floor.
     */
    public static CompoundTag createWandShopNBT() {
        CompoundTag nbt = new CompoundTag();
        nbt.putInt("DataVersion", 3465); // Minecraft 1.20.x

        // Structure size
        ListTag size = new ListTag();
        size.add(createIntTag(9));  // Width (X)
        size.add(createIntTag(7));  // Height (Y)
        size.add(createIntTag(9));  // Length (Z)
        nbt.put("size", size);

        // Palette (block definitions)
        ListTag palette = new ListTag();
        palette.add(createBlockState("minecraft:air"));
        palette.add(createBlockState("minecraft:dark_oak_planks"));
        palette.add(createBlockState("minecraft:spruce_planks"));
        palette.add(createBlockState("minecraft:glass_pane"));
        palette.add(createBlockState("minecraft:oak_fence"));
        palette.add(createBlockState("minecraft:enchanting_table"));
        palette.add(createBlockState("minecraft:chest"));
        palette.add(createBlockState("minecraft:bookshelf"));
        palette.add(createBlockState("minecraft:lantern"));
        palette.add(createBlockState("minecraft:oak_door"));
        palette.add(createBlockState("minecraft:purple_carpet"));
        nbt.put("palette", palette);

        // Blocks list (actual structure)
        ListTag blocks = new ListTag();

        // Build floor (y=0)
        for (int x = 0; x < 9; x++) {
            for (int z = 0; z < 9; z++) {
                blocks.add(createBlock(x, 0, z, 1)); // Dark oak floor
            }
        }

        // Build walls (y=1-4)
        for (int y = 1; y <= 4; y++) {
            for (int x = 0; x < 9; x++) {
                for (int z = 0; z < 9; z++) {
                    boolean isWall = x == 0 || x == 8 || z == 0 || z == 8;
                    boolean isDoor = (x == 4 && z == 0 && y <= 2);
                    boolean isWindow = ((x == 2 || x == 6) && z == 0 && y == 2) ||
                                     ((x == 0 || x == 8) && (z == 2 || z == 6) && y == 2);

                    if (isDoor && y == 1) {
                        blocks.add(createBlock(x, y, z, 9)); // Door bottom
                    } else if (isDoor && y == 2) {
                        blocks.add(createBlock(x, y, z, 9)); // Door top
                    } else if (isWindow) {
                        blocks.add(createBlock(x, y, z, 3)); // Glass pane
                    } else if (isWall) {
                        blocks.add(createBlock(x, y, z, 1)); // Dark oak wall
                    } else {
                        blocks.add(createBlock(x, y, z, 0)); // Air
                    }
                }
            }
        }

        // Add enchanting table (center of room)
        blocks.add(createBlock(4, 1, 4, 5));

        // Add carpet around enchanting table
        blocks.add(createBlock(3, 1, 3, 10));
        blocks.add(createBlock(3, 1, 4, 10));
        blocks.add(createBlock(3, 1, 5, 10));
        blocks.add(createBlock(4, 1, 3, 10));
        blocks.add(createBlock(4, 1, 5, 10));
        blocks.add(createBlock(5, 1, 3, 10));
        blocks.add(createBlock(5, 1, 4, 10));
        blocks.add(createBlock(5, 1, 5, 10));

        // Add counter with fence
        for (int x = 1; x <= 7; x++) {
            blocks.add(createBlock(x, 1, 2, 4)); // Oak fence counter
        }

        // Add display chests
        blocks.add(createBlock(1, 2, 1, 6));
        blocks.add(createBlock(7, 2, 1, 6));

        // Add bookshelves along walls
        blocks.add(createBlock(1, 1, 7, 7));
        blocks.add(createBlock(2, 1, 7, 7));
        blocks.add(createBlock(6, 1, 7, 7));
        blocks.add(createBlock(7, 1, 7, 7));

        // Add lanterns for lighting
        blocks.add(createBlock(2, 3, 2, 8));
        blocks.add(createBlock(6, 3, 2, 8));
        blocks.add(createBlock(2, 3, 6, 8));
        blocks.add(createBlock(6, 3, 6, 8));

        // Build roof (y=5-6)
        for (int y = 5; y <= 6; y++) {
            for (int x = 0; x < 9; x++) {
                for (int z = 0; z < 9; z++) {
                    int distFromCenter = Math.max(Math.abs(x - 4), Math.abs(z - 4));
                    if (y == 5 || (y == 6 && distFromCenter <= 1)) {
                        blocks.add(createBlock(x, y, z, 2)); // Spruce roof
                    }
                }
            }
        }

        nbt.put("blocks", blocks);

        // Entities (empty for now, can add villager spawn)
        nbt.put("entities", new ListTag());

        return nbt;
    }

    private static CompoundTag createIntTag(int value) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("", value);
        return tag;
    }

    private static CompoundTag createBlockState(String blockId) {
        CompoundTag tag = new CompoundTag();
        tag.putString("Name", blockId);
        return tag;
    }

    private static CompoundTag createBlock(int x, int y, int z, int state) {
        CompoundTag tag = new CompoundTag();

        ListTag pos = new ListTag();
        pos.add(createIntTag(x));
        pos.add(createIntTag(y));
        pos.add(createIntTag(z));
        tag.put("pos", pos);

        tag.putInt("state", state);

        return tag;
    }
}

