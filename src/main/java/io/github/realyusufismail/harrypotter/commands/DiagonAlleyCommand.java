package io.github.realyusufismail.harrypotter.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import io.github.realyusufismail.harrypotter.HarryPotterMod;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.level.block.Blocks;

/**
 * Command to teleport player to Diagon Alley and set up Ollivander's Wand Shop.
 * Creates a simple platform with Ollivander NPC if not already present.
 */
public class DiagonAlleyCommand {

    // Fixed location for Diagon Alley (far from spawn to avoid conflicts)
    private static final BlockPos DIAGON_ALLEY_POS = new BlockPos(10000, 100, 10000);
    private static final BlockPos OLLIVANDER_SHOP_POS = DIAGON_ALLEY_POS.offset(5, 1, 5);

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("diagonalley")
                .requires(source -> source.hasPermission(0)) // Available to all players
                .executes(DiagonAlleyCommand::teleportToDiagonAlley)
        );
    }

    private static int teleportToDiagonAlley(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();

        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("Only players can use this command!"));
            return 0;
        }

        ServerLevel level = player.serverLevel();

        // Create the platform if it doesn't exist
        createDiagonAlleyPlatform(level);

        // Create Ollivander if not present
        createOllivanderNPC(level);

        // Teleport player
        BlockPos teleportPos = DIAGON_ALLEY_POS.offset(0, 2, 0);
        player.teleportTo(level, teleportPos.getX() + 0.5, teleportPos.getY(), teleportPos.getZ() + 0.5, 0, 0);

        player.displayClientMessage(
            Component.literal("§5✦ Welcome to Diagon Alley! ✦\n§7Visit Ollivander's Wand Shop ahead!"),
            false
        );

        HarryPotterMod.LOGGER.info("Player {} teleported to Diagon Alley", player.getName().getString());

        return 1;
    }

    private static void createDiagonAlleyPlatform(ServerLevel level) {
        // Check if platform already exists
        if (level.getBlockState(DIAGON_ALLEY_POS).getBlock() != Blocks.AIR) {
            return; // Already created
        }

        // Create a magical platform (15x15 area)
        for (int x = -7; x <= 7; x++) {
            for (int z = -7; z <= 7; z++) {
                BlockPos floorPos = DIAGON_ALLEY_POS.offset(x, 0, z);

                // Checkerboard pattern with purple and dark blocks
                boolean isEven = (x + z) % 2 == 0;
                if (isEven) {
                    level.setBlock(floorPos, Blocks.PURPLE_CONCRETE.defaultBlockState(), 3);
                } else {
                    level.setBlock(floorPos, Blocks.BLACKSTONE.defaultBlockState(), 3);
                }

                // Clear area above
                for (int y = 1; y <= 5; y++) {
                    level.setBlock(floorPos.offset(0, y, 0), Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }

        // Create Ollivander's shop building (simple 7x7x5 structure)
        BlockPos shopBase = OLLIVANDER_SHOP_POS.offset(-3, 0, -3);

        // Walls
        for (int y = 0; y < 4; y++) {
            for (int x = 0; x < 7; x++) {
                for (int z = 0; z < 7; z++) {
                    BlockPos pos = shopBase.offset(x, y, z);

                    // Walls only (hollow inside)
                    boolean isWall = x == 0 || x == 6 || z == 0 || z == 6;
                    boolean isDoor = y <= 2 && x == 3 && z == 0;

                    if (isWall && !isDoor) {
                        level.setBlock(pos, Blocks.DARK_PRISMARINE.defaultBlockState(), 3);
                    } else if (!isWall) {
                        // Floor
                        if (y == 0) {
                            level.setBlock(pos, Blocks.PURPLE_CARPET.defaultBlockState(), 3);
                        }
                    }
                }
            }
        }

        // Roof
        for (int x = 0; x < 7; x++) {
            for (int z = 0; z < 7; z++) {
                level.setBlock(shopBase.offset(x, 4, z), Blocks.BLACKSTONE.defaultBlockState(), 3);
            }
        }

        // Add some lights inside
        level.setBlock(shopBase.offset(2, 2, 2), Blocks.GLOWSTONE.defaultBlockState(), 3);
        level.setBlock(shopBase.offset(4, 2, 2), Blocks.GLOWSTONE.defaultBlockState(), 3);
        level.setBlock(shopBase.offset(2, 2, 4), Blocks.GLOWSTONE.defaultBlockState(), 3);
        level.setBlock(shopBase.offset(4, 2, 4), Blocks.GLOWSTONE.defaultBlockState(), 3);

        // Sign above door
        level.setBlock(shopBase.offset(3, 3, 0), Blocks.PURPLE_CONCRETE.defaultBlockState(), 3);

        HarryPotterMod.LOGGER.info("Created Diagon Alley platform and Ollivander's Wand Shop");
    }

    private static void createOllivanderNPC(ServerLevel level) {
        BlockPos npcPos = OLLIVANDER_SHOP_POS;

        // Check if Ollivander already exists nearby
        boolean ollivanderExists = level.getEntitiesOfClass(Villager.class,
            new net.minecraft.world.phys.AABB(npcPos).inflate(20))
            .stream()
            .anyMatch(villager -> villager.hasCustomName() &&
                villager.getCustomName() != null &&
                villager.getCustomName().getString().contains("Ollivander"));

        if (ollivanderExists) {
            return; // Already exists
        }

        // Get wandmaker profession from registry
        VillagerProfession wandmakerProfession = io.github.realyusufismail.harrypotter.core.init.HarryPotterVillagers.WANDMAKER.get();
        if (wandmakerProfession == null) {
            wandmakerProfession = VillagerProfession.LIBRARIAN; // Fallback
        }

        // Create Ollivander
        Villager ollivander = EntityType.VILLAGER.create(level);
        if (ollivander != null) {
            ollivander.setPos(npcPos.getX() + 0.5, npcPos.getY() + 1, npcPos.getZ() + 0.5);
            ollivander.setVillagerData(new VillagerData(
                VillagerType.PLAINS,
                wandmakerProfession,
                5 // Max level
            ));
            ollivander.setCustomName(Component.literal("§5Mr. Ollivander §7(Wandmaker)"));
            ollivander.setCustomNameVisible(true);
            ollivander.setPersistenceRequired();

            level.addFreshEntity(ollivander);

            HarryPotterMod.LOGGER.info("Created Mr. Ollivander NPC in Diagon Alley");
        }
    }
}

