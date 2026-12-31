package io.github.realyusufismail.harrypotter.alley;

import io.github.realyusufismail.harrypotter.core.init.HarryPotterEntities;
import io.github.realyusufismail.harrypotter.entities.ShoppingGoal;
import io.github.realyusufismail.harrypotter.entities.Wizard;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public final class AlleyCrowd {
    public static final int LIMIT = 10;
    private static final int NEAR = 40;
    private static final int STROLL = 30;
    private static final double TOO_CLOSE = 3;

    private AlleyCrowd() {
    }

    public static void tick(ServerLevel alley) {
        AlleyLayout layout = AlleyLayout.of(alley.getServer());
        Set<Wizard> crowd = DiagonAlleySite.of(alley).crowd();
        crowd.addAll(alley.getEntities(HarryPotterEntities.WIZARD.get(), wizard -> !wizard.isShopkeeper()));
        List<ServerPlayer> players = alley.players();
        for (Wizard shopper : List.copyOf(crowd)) {
            if (players.isEmpty() || !alley.isPositionEntityTicking(shopper.blockPosition())
                    || !layout.bounds().isInside(shopper.blockPosition())) {
                shopper.discard();
            }
        }
        crowd.removeIf(Wizard::isRemoved);
    }

    public static void sendOneMore(ServerLevel alley) {
        AlleyLayout layout = AlleyLayout.of(alley.getServer());
        Set<Wizard> crowd = DiagonAlleySite.of(alley).crowd();
        List<ServerPlayer> players = alley.players();
        if (players.isEmpty() || crowd.size() >= LIMIT) {
            return;
        }
        RandomSource random = alley.getRandom();
        ServerPlayer near = players.get(random.nextInt(players.size()));
        List<AlleyLayout.Shop> shops = shopsNear(layout, near.getZ(), NEAR);
        AlleyLayout.Shop from = random.nextInt(5) == 0 ? null : shops.get(random.nextInt(shops.size()));
        List<ShoppingGoal.Stop> route = route(layout, random, from);
        BlockPos start = from == null
                ? layout.entrances().get(random.nextInt(layout.entrances().size()))
                : from.door();
        Vec3 spot = Vec3.atBottomCenterOf(start);
        if (!alley.isPositionEntityTicking(start) || !alley.areEntitiesLoaded(ChunkPos.asLong(start))
                || alley.hasNearbyAlivePlayer(spot.x, spot.y, spot.z, TOO_CLOSE)) {
            return;
        }
        Wizard shopper = HarryPotterEntities.WIZARD.get().create(alley);
        if (shopper == null) {
            return;
        }
        shopper.setLook(random.nextInt(Wizard.LOOKS));
        float yaw = from == null ? layout.arrivalYaw() : from.counter().facing().toYRot();
        shopper.moveTo(spot.x, spot.y, spot.z, yaw, 0);
        shopper.faceTheCustomers(yaw);
        shopper.route().addAll(route);
        if (alley.addFreshEntity(shopper)) {
            crowd.add(shopper);
        }
    }

    public static List<ShoppingGoal.Stop> route(AlleyLayout layout, RandomSource random, AlleyLayout.Shop from) {
        List<ShoppingGoal.Stop> route = new ArrayList<>();
        int z;
        if (from == null) {
            z = layout.entrances().get(0).getZ();
        } else {
            route.add(stop(from.doorstep(), ShoppingGoal.Kind.OUT, from.door(), 0));
            z = from.doorstep().getZ();
        }
        AlleyLayout.Shop last = from;
        for (int window = random.nextInt(2); window >= 0; window--) {
            AlleyLayout.Shop next = another(shopsNear(layout, z, STROLL), random, last);
            walk(route, layout, z, next.window().getZ());
            route.add(stop(next.window(), ShoppingGoal.Kind.WINDOW, null,
                    next.counter().facing().getOpposite().toYRot()));
            z = next.window().getZ();
            last = next;
        }
        AlleyLayout.Shop to = another(shopsNear(layout, z, STROLL), random, from);
        walk(route, layout, z, to.doorstep().getZ());
        route.add(stop(to.doorstep(), ShoppingGoal.Kind.WALK, null, 0));
        route.add(stop(to.door(), ShoppingGoal.Kind.IN, to.door(), 0));
        return route;
    }

    private static void walk(List<ShoppingGoal.Stop> route, AlleyLayout layout, int from, int to) {
        layout.lane().stream()
                .filter(point -> point.getZ() > Math.min(from, to) + 1 && point.getZ() < Math.max(from, to) - 1)
                .sorted(Comparator.comparingInt(point -> Math.abs(point.getZ() - from)))
                .forEach(point -> route.add(stop(point, ShoppingGoal.Kind.WALK, null, 0)));
    }

    private static ShoppingGoal.Stop stop(BlockPos pos, ShoppingGoal.Kind kind, BlockPos door, float yaw) {
        return new ShoppingGoal.Stop(Vec3.atBottomCenterOf(pos), kind, door, yaw);
    }

    private static List<AlleyLayout.Shop> shopsNear(AlleyLayout layout, double z, int reach) {
        List<AlleyLayout.Shop> near = layout.shops().stream()
                .filter(shop -> Math.abs(shop.door().getZ() - z) <= reach)
                .toList();
        return near.isEmpty() ? layout.shops() : near;
    }

    private static AlleyLayout.Shop another(List<AlleyLayout.Shop> shops, RandomSource random,
                                            AlleyLayout.Shop not) {
        List<AlleyLayout.Shop> others = shops.stream().filter(shop -> shop != not).toList();
        List<AlleyLayout.Shop> choice = others.isEmpty() ? shops : others;
        return choice.get(random.nextInt(choice.size()));
    }
}
