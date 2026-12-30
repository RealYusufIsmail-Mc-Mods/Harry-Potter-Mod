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
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Command to locate and teleport to naturally generated Diagon Alley mini-city.
 */
public class DiagonAlleyCommand {
    public static final int SEARCH_RADIUS = 100;


    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("diagonalley")
                .requires(source -> source.hasPermission(0)) // Available to all players
                .executes(DiagonAlleyCommand::teleportToDiagonAlley) // Default: find and teleport
        );
    }

    private static int teleportToDiagonAlley(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();

        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("Only players can use this command!"));
            return 0;
        }

        ServerLevel level = player.serverLevel();
        BlockPos playerPos = player.blockPosition();

        source.sendSuccess(() -> Component.literal("§d✦ Searching for Diagon Alley mini-city... ✦"), false);

        // Get the Diagon Alley structure from registry
        net.minecraft.resources.ResourceKey<net.minecraft.world.level.levelgen.structure.Structure> structureKey =
            net.minecraft.resources.ResourceKey.create(
                net.minecraft.core.registries.Registries.STRUCTURE,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("harrypottermod", "diagon_alley")
            );

        var structureHolder = level.registryAccess()
            .registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE)
            .getHolder(structureKey);

        if (structureHolder.isPresent()) {
            net.minecraft.core.HolderSet<net.minecraft.world.level.levelgen.structure.Structure> structures =
                net.minecraft.core.HolderSet.direct(structureHolder.get());

            var pair = level.getChunkSource().getGenerator().findNearestMapStructure(
                level, structures, playerPos, SEARCH_RADIUS, false
            );

            if (pair != null) {
                BlockPos structurePos = pair.getFirst();
                BlockPos landing = landingSpot(level, structurePos);
                int distance = (int) Math.sqrt(playerPos.distSqr(landing));

                // Teleport player to the structure
                player.teleportTo(level,
                    landing.getX() + 0.5,
                    landing.getY(),
                    landing.getZ() + 0.5,
                    0, 0);

                player.displayClientMessage(
                    Component.literal(String.format("§d✦ Welcome to Diagon Alley! ✦\n§7The magical shopping district with 8 unique shops!\n§7You were %d blocks away.", distance)),
                    false
                );

                HarryPotterMod.LOGGER.info("Player {} teleported to Diagon Alley at {}",
                    player.getName().getString(), landing);

                return 1;
            }
        }

        // No structure found nearby
        source.sendFailure(Component.literal("§c✗ No Diagon Alley found near you!"));
        source.sendFailure(Component.literal("§e§lDid you create a NEW world?"));
        source.sendFailure(Component.literal("§7Structures only generate in newly-explored chunks."));
        source.sendFailure(Component.literal("§7Try exploring plains biomes, or create a fresh world!"));

        return 0;
    }

    public static BlockPos landingSpot(ServerLevel level, BlockPos structurePos) {
        BlockPos street = structurePos.offset(8, 0, 8);
        level.getChunkAt(street);
        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, street);
    }
}

