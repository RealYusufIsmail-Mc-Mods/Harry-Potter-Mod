package io.github.realyusufismail.harrypotter.alley;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.capabilities.AlleyVisit;
import io.github.realyusufismail.harrypotter.capabilities.WizardDataTypes;
import io.github.realyusufismail.harrypotter.capabilities.WizardPlayer;
import io.github.realyusufismail.harrypotter.entities.Wizard;
import io.github.realyusufismail.harrypotter.worldgen.structures.DiagonAlleyStructure.DiagonAlleyPiece;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class DiagonAlley {
    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "diagon_alley");
    public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, ID);
    public static final int BUILD_VERSION = 2;
    public static final UUID OLLIVANDER =
            UUID.nameUUIDFromBytes((ID + "/ollivander").getBytes(StandardCharsets.UTF_8));
    private static final int FALL_DEPTH = 8;
    private static final TicketType<ChunkPos> STREET =
            TicketType.create(ID.toString(), Comparator.comparingLong(ChunkPos::toLong), 100);

    private DiagonAlley() {
    }

    public static boolean isInside(Entity entity) {
        return entity.level().dimension() == LEVEL;
    }

    public static boolean enter(ServerPlayer player, WayBack comeBackTo) {
        ServerLevel alley = player.server.getLevel(LEVEL);
        if (alley == null || !player.isAlive()) {
            return false;
        }
        build(alley);
        expectOllivander(alley);
        if (!isInside(player)) {
            WizardDataTypes.ALLEY.update(player,
                    visit -> new AlleyVisit(Optional.of(comeBackTo), visit.streetVersion()));
        }
        AlleyLayout layout = AlleyLayout.of(player.server);
        boolean moved = travel(player, new DimensionTransition(alley, layout.arrivalSpot(), Vec3.ZERO,
                layout.arrivalYaw(), 0, DimensionTransition.DO_NOTHING));
        if (moved) {
            rememberStreet(player);
        }
        return moved;
    }

    public static boolean leave(ServerPlayer player) {
        return isInside(player) && player.isAlive() && travel(player, wayOut(player));
    }

    public static void build(ServerLevel alley) {
        build(alley, () -> alley.save(null, true, false));
    }

    public static void build(ServerLevel alley, Runnable saveStreet) {
        DiagonAlleySite site = DiagonAlleySite.of(alley);
        if (site.builtVersion() >= BUILD_VERSION) {
            return;
        }
        long started = Util.getMillis();
        AlleyLayout layout = AlleyLayout.of(alley.getServer());
        Entity ticking = AlleyProtection.setTicking(null);
        try {
            DiagonAlleyStreet.build(alley, layout);
        } finally {
            AlleyProtection.setTicking(ticking);
        }
        saveStreet.run();
        site.setBuiltVersion(BUILD_VERSION);
        site.setSortingStrays(true);
        alley.getDataStorage().save();
        HarryPotterMod.LOGGER.info("Built Diagon Alley in {} ms", Util.getMillis() - started);
        List.copyOf(alley.players()).forEach(player -> sendToArrival(player, layout));
        expectOllivander(alley);
        settle(alley, layout);
    }

    public static void replaceOldStreet(MinecraftServer server) {
        ServerLevel alley = server.getLevel(LEVEL);
        if (alley != null && DiagonAlleySite.of(alley).builtVersion() > 0) {
            build(alley);
        }
    }

    public static void comeBack(ServerPlayer player) {
        if (!isInside(player)) {
            return;
        }
        ServerLevel alley = player.serverLevel();
        build(alley);
        expectOllivander(alley);
        if (WizardDataTypes.ALLEY.get(player).streetVersion() != BUILD_VERSION) {
            sendToArrival(player, AlleyLayout.of(player.server));
            ((WizardPlayer) player).harrypottermod$setBackInOldStreet(true);
        }
    }

    public static void settleIn(ServerPlayer player) {
        WizardPlayer wizard = (WizardPlayer) player;
        if (wizard.harrypottermod$isBackInOldStreet()) {
            wizard.harrypottermod$setBackInOldStreet(false);
            if (isInside(player)) {
                sendToArrival(player, AlleyLayout.of(player.server));
            }
        }
    }

    public static void rememberStreet(ServerPlayer player) {
        if (isInside(player) && WizardDataTypes.ALLEY.get(player).streetVersion() != BUILD_VERSION) {
            WizardDataTypes.ALLEY.update(player, visit -> new AlleyVisit(visit.wayBack(), BUILD_VERSION));
        }
    }

    public static ChunkPos middleChunk(MinecraftServer server) {
        return new ChunkPos(DiagonAlleyStreet.area(AlleyLayout.of(server)).getCenter());
    }

    public static int chunkRadius(MinecraftServer server) {
        ChunkPos middle = middleChunk(server);
        return DiagonAlleyStreet.chunks(DiagonAlleyStreet.area(AlleyLayout.of(server)))
                .mapToInt(middle::getChessboardDistance)
                .max()
                .orElseThrow();
    }

    public static void expectOllivander(ServerLevel alley) {
        DiagonAlleySite.of(alley).setLookingForOllivander(true);
    }

    public static void tick(MinecraftServer server) {
        ServerLevel alley = server.getLevel(LEVEL);
        if (alley == null) {
            return;
        }
        DiagonAlleySite site = DiagonAlleySite.of(alley);
        if (site.isSortingStrays() || site.isLookingForOllivander()) {
            ChunkPos middle = middleChunk(server);
            alley.getChunkSource().addRegionTicket(STREET, middle, chunkRadius(server), middle);
            settle(alley, AlleyLayout.of(server));
        }
        if (site.builtVersion() >= BUILD_VERSION) {
            peopleTheStreet(alley, server.getTickCount());
        }
        if (alley.getEntity(OLLIVANDER) instanceof Villager ollivander && ollivander.isAlive()) {
            keepInShop(ollivander, AlleyLayout.of(server));
            if (ollivander.getTradingPlayer() == null && ollivander.shouldRestock()) {
                ollivander.restock();
            }
        }
    }

    private static void peopleTheStreet(ServerLevel alley, int tick) {
        if (tick % 10 == 0) {
            AlleyCrowd.tick(alley);
        }
        if (tick % 20 == 0) {
            Shopkeepers.tick(alley);
            AlleyCrowd.sendOneMore(alley);
        }
    }

    public static void catchFall(ServerPlayer player) {
        if (!isInside(player) || player.isSpectator() || player.getAbilities().flying) {
            return;
        }
        AlleyLayout layout = AlleyLayout.of(player.server);
        if (player.getY() >= layout.bounds().minY() - FALL_DEPTH) {
            return;
        }
        build(player.serverLevel());
        Vec3 spot = SafeSpot.near(player.serverLevel(), layout.arrivalSpot());
        if (spot == null) {
            leave(player);
            return;
        }
        player.teleportTo(player.serverLevel(), spot.x, spot.y, spot.z, layout.arrivalYaw(), 0);
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();
    }

    private static void sendToArrival(ServerPlayer player, AlleyLayout layout) {
        if (player.isSleeping()) {
            player.stopSleepInBed(true, true);
        }
        Entity mount = player.getRootVehicle();
        player.stopRiding();
        Vec3 arrival = layout.arrivalSpot();
        if (mount != player) {
            mount.teleportTo(arrival.x, arrival.y, arrival.z);
        }
        player.teleportTo(player.serverLevel(), arrival.x, arrival.y, arrival.z, layout.arrivalYaw(), 0);
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();
        rememberStreet(player);
    }

    private static void keepInShop(Villager ollivander, AlleyLayout layout) {
        AABB shop = AABB.of(layout.ollivander().box());
        ollivander.getBrain().getMemory(MemoryModuleType.WALK_TARGET)
                .filter(walk -> !shop.contains(walk.getTarget().currentPosition()))
                .ifPresent(walk -> {
                    ollivander.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
                    ollivander.getNavigation().stop();
                });
        if (!shop.contains(ollivander.position())) {
            sendHome(ollivander, layout);
        }
    }

    private static void sendHome(Villager ollivander, AlleyLayout layout) {
        Vec3 home = Vec3.atBottomCenterOf(layout.ollivander().cell());
        float yaw = layout.ollivander().facing().toYRot();
        ollivander.getNavigation().stop();
        ollivander.teleportTo(home.x, home.y, home.z);
        ollivander.setDeltaMovement(Vec3.ZERO);
        ollivander.resetFallDistance();
        ollivander.setYRot(yaw);
        ollivander.setYHeadRot(yaw);
        ollivander.setYBodyRot(yaw);
    }

    private static void settle(ServerLevel alley, AlleyLayout layout) {
        DiagonAlleySite site = DiagonAlleySite.of(alley);
        boolean loaded = DiagonAlleyStreet.chunks(DiagonAlleyStreet.area(layout))
                .allMatch(chunk -> alley.areEntitiesLoaded(chunk.toLong()));
        if (loaded && site.isSortingStrays()) {
            sortStrays(alley, layout);
            alley.save(null, true, false);
            site.setSortingStrays(false);
        }
        if (site.isLookingForOllivander()) {
            lookForOllivander(alley, layout, loaded);
        }
    }

    private static void sortStrays(ServerLevel alley, AlleyLayout layout) {
        Vec3 arrival = layout.arrivalSpot();
        AABB street = AABB.of(DiagonAlleyStreet.area(layout))
                .setMinY(alley.getMinBuildHeight())
                .setMaxY(alley.getMaxBuildHeight());
        alley.getEntities((Entity) null, street, entity -> !(entity instanceof Player) && !entity.isPassenger()
                        && !(entity instanceof Wizard) && !OLLIVANDER.equals(entity.getUUID()))
                .forEach(entity -> {
                    entity.teleportTo(arrival.x, arrival.y, arrival.z);
                    entity.setDeltaMovement(Vec3.ZERO);
                    entity.resetFallDistance();
                });
    }

    private static void lookForOllivander(ServerLevel alley, AlleyLayout layout, boolean loaded) {
        DiagonAlleySite site = DiagonAlleySite.of(alley);
        Entity found = alley.getEntity(OLLIVANDER);
        if (found instanceof Villager ollivander && ollivander.isAlive()) {
            keepInShop(ollivander, layout);
            site.setLookingForOllivander(false);
            return;
        }
        if (loaded && DiagonAlleyPiece.addOllivander(alley, layout.ollivander().cell(), OLLIVANDER)) {
            if (alley.getEntity(OLLIVANDER) instanceof Villager ollivander) {
                sendHome(ollivander, layout);
            }
            site.setLookingForOllivander(false);
        }
    }

    private static boolean travel(ServerPlayer player, DimensionTransition transition) {
        if (player.isSleeping()) {
            player.stopSleepInBed(true, true);
        }
        player.stopRiding();
        boolean moved = player.changeDimension(transition) != null;
        player.resetFallDistance();
        return moved;
    }

    private static DimensionTransition wayOut(ServerPlayer player) {
        WayBack back = WizardDataTypes.ALLEY.get(player).wayBack().orElse(null);
        if (back != null && back.dimension() != LEVEL) {
            ServerLevel level = player.server.getLevel(back.dimension());
            DimensionTransition there = level == null ? null : safely(level, back.pos(), back.yRot());
            if (there != null) {
                return there;
            }
        }
        if (player.getRespawnPosition() != null) {
            DimensionTransition bed =
                    player.findRespawnPositionAndUseSpawnBlock(true, DimensionTransition.DO_NOTHING);
            if (!bed.missingRespawnBlock() && bed.newLevel().dimension() != LEVEL) {
                DimensionTransition there = safely(bed.newLevel(), bed.pos(), bed.yRot());
                if (there != null) {
                    return there;
                }
            }
        }
        return worldSpawn(player);
    }

    private static DimensionTransition worldSpawn(ServerPlayer player) {
        ServerLevel overworld = player.server.overworld();
        BlockPos spawn = overworld.getSharedSpawnPos();
        float angle = overworld.getSharedSpawnAngle();
        DimensionTransition there = safely(overworld, Vec3.atBottomCenterOf(spawn), angle);
        if (there == null) {
            overworld.getChunk(new ChunkPos(spawn).x, new ChunkPos(spawn).z);
            BlockPos surface = overworld.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn);
            there = safely(overworld, Vec3.atBottomCenterOf(surface), angle);
        }
        return there != null ? there
                : new DimensionTransition(overworld, player, DimensionTransition.DO_NOTHING);
    }

    private static DimensionTransition safely(ServerLevel level, Vec3 wanted, float yRot) {
        Vec3 spot = SafeSpot.near(level, wanted);
        return spot == null ? null
                : new DimensionTransition(level, spot, Vec3.ZERO, yRot, 0, DimensionTransition.DO_NOTHING);
    }
}
