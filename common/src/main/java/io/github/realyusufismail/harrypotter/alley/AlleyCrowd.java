package io.github.realyusufismail.harrypotter.alley;

import net.minecraft.Util;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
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
import java.util.stream.IntStream;

public final class AlleyCrowd {
    public static final int LIMIT = 18;
    private static final int STROLL = 30;
    private static final double IN_SIGHT = 12;

    private AlleyCrowd() {
    }

    public static void tick(ServerLevel alley) {
        AlleyLayout layout = AlleyLayout.of(alley.getServer());
        Set<Wizard> crowd = DiagonAlleySite.of(alley).crowd();
        crowd.addAll(alley.getEntities(HarryPotterEntities.WIZARD.get(), wizard -> !wizard.isShopkeeper()));
        List<ServerPlayer> players = alley.players();
        if (players.isEmpty()) {
            DiagonAlleySite.of(alley).setPeopled(false);
            DiagonAlleySite.of(alley).setDoorsShut(false);
        }
        for (Wizard shopper : List.copyOf(crowd)) {
            if (players.isEmpty() || !alley.isPositionEntityTicking(shopper.blockPosition())
                    || !layout.bounds().isInside(shopper.blockPosition())) {
                shopper.discard();
            }
        }
        crowd.removeIf(wizard -> wizard.isRemoved() || wizard.isShopkeeper());
    }

    public static void sendOneMore(ServerLevel alley) {
        if (alley.players().isEmpty()) {
            return;
        }
        AlleyLayout layout = AlleyLayout.of(alley.getServer());
        DiagonAlleySite site = DiagonAlleySite.of(alley);
        if (site.isPeopled()) {
            sendOut(alley, layout, site.crowd());
            return;
        }
        if (!site.areDoorsShut()) {
            shutDoors(alley, layout);
            site.setDoorsShut(true);
        }
        boolean sent = false;
        while (sendOut(alley, layout, site.crowd())) {
            sent = true;
        }
        site.setPeopled(sent);
    }

    private static boolean sendOut(ServerLevel alley, AlleyLayout layout, Set<Wizard> crowd) {
        if (crowd.size() >= LIMIT) {
            return false;
        }
        RandomSource random = alley.getRandom();
        AlleyLayout.Shop from = null;
        BlockPos start = layout.entrances().get(random.nextInt(layout.entrances().size()));
        if (random.nextInt(5) != 0 || !isFree(alley, crowd, start)) {
            List<AlleyLayout.Shop> free = new ArrayList<>(layout.shops().stream()
                    .filter(shop -> isFree(alley, crowd, shop.door()))
                    .toList());
            Util.shuffle(free, random);
            from = free.stream()
                    .max(Comparator.comparingDouble(shop -> roomAt(crowd, shop.door())))
                    .orElse(null);
            if (from == null) {
                return false;
            }
            start = from.door();
        }
        Wizard shopper = HarryPotterEntities.WIZARD.get().create(alley);
        if (shopper == null) {
            return false;
        }
        Vec3 spot = Vec3.atBottomCenterOf(start);
        shopper.setLook(rarestLook(crowd, random));
        float yaw = from == null ? layout.arrivalYaw() : from.counter().facing().toYRot();
        shopper.moveTo(spot.x, spot.y, spot.z, yaw, 0);
        shopper.faceTheCustomers(yaw);
        shopper.route().addAll(route(layout, random, from));
        return alley.addFreshEntity(shopper) && crowd.add(shopper);
    }

    private static int rarestLook(Set<Wizard> crowd, RandomSource random) {
        List<Integer> looks = new ArrayList<>(IntStream.range(0, Wizard.LOOKS).boxed().toList());
        Util.shuffle(looks, random);
        return looks.stream()
                .min(Comparator.comparingLong(look -> crowd.stream().filter(shopper -> shopper.getLook() == look).count()))
                .orElseThrow();
    }

    private static boolean isFree(ServerLevel alley, Set<Wizard> crowd, BlockPos start) {
        Vec3 spot = Vec3.atBottomCenterOf(start);
        return alley.isPositionEntityTicking(start) && alley.areEntitiesLoaded(ChunkPos.asLong(start))
                && !alley.hasNearbyAlivePlayer(spot.x, spot.y, spot.z, IN_SIGHT) && roomAt(crowd, start) > 1.5;
    }

    private static double roomAt(Set<Wizard> crowd, BlockPos pos) {
        return crowd.stream()
                .mapToDouble(shopper -> shopper.position().distanceTo(Vec3.atBottomCenterOf(pos)))
                .min()
                .orElse(Double.MAX_VALUE);
    }

    private static void shutDoors(ServerLevel alley, AlleyLayout layout) {
        for (AlleyLayout.Shop shop : layout.shops()) {
            if (alley.isLoaded(shop.door())) {
                BlockState state = alley.getBlockState(shop.door());
                if (state.getBlock() instanceof DoorBlock door) {
                    door.setOpen(null, alley, state, shop.door(), false);
                }
            }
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
