package io.github.realyusufismail.harrypotter.alley;

import net.minecraft.world.entity.Entity;
import io.github.realyusufismail.harrypotter.blocks.ShopName;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterEntities;
import io.github.realyusufismail.harrypotter.entities.Wizard;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

public final class Shopkeepers {
    private static final int STEPS = 1;

    private Shopkeepers() {
    }

    public static UUID uuid(ShopName shop) {
        return UUID.nameUUIDFromBytes((DiagonAlley.ID + "/shopkeeper/" + shop.getSerializedName())
                .getBytes(StandardCharsets.UTF_8));
    }

    public static List<AlleyLayout.Shop> shops(AlleyLayout layout) {
        return layout.shops().stream().filter(shop -> shop.id() != ShopName.OLLIVANDERS).toList();
    }

    public static @Nullable ShopName shopSelling(Entity seller) {
        if (seller instanceof Wizard keeper && keeper.isShopkeeper()) {
            return keeper.getShop();
        }
        return DiagonAlley.OLLIVANDER.equals(seller.getUUID()) ? ShopName.OLLIVANDERS : null;
    }

    public static AABB counter(AlleyLayout.Shop shop) {
        BlockPos cell = shop.counter().cell();
        Direction along = shop.counter().facing().getClockWise();
        return new AABB(cell.relative(along, -STEPS)).minmax(new AABB(cell.relative(along, STEPS)));
    }

    public static void tick(ServerLevel alley) {
        for (AlleyLayout.Shop shop : shops(AlleyLayout.of(alley.getServer()))) {
            Entity there = alley.getEntity(uuid(shop.id()));
            if (there == null && isReady(alley, shop)) {
                comeBack(alley, shop);
            } else if (there instanceof Wizard keeper && (!keeper.isShopkeeper() || keeper.getShop() != shop.id())) {
                keeper.keepShop(shop.id());
            }
        }
    }

    public static void keepBehindCounter(ServerLevel level, Wizard keeper) {
        AlleyLayout.Shop shop = shopOf(level, keeper);
        if (shop != null && !counter(shop).contains(keeper.position())) {
            Vec3 home = Vec3.atBottomCenterOf(shop.counter().cell());
            keeper.getNavigation().stop();
            keeper.teleportTo(home.x, home.y, home.z);
            keeper.setDeltaMovement(Vec3.ZERO);
            keeper.resetFallDistance();
            keeper.faceTheCustomers(shop.counter().facing().toYRot());
        }
    }

    public static @Nullable Vec3 stepSpot(ServerLevel level, Wizard keeper, int steps) {
        AlleyLayout.Shop shop = shopOf(level, keeper);
        if (shop == null) {
            return null;
        }
        BlockPos cell = shop.counter().cell().relative(shop.counter().facing().getClockWise(), steps * STEPS);
        Vec3 spot = Vec3.atBottomCenterOf(cell);
        boolean room = level.getBlockState(cell.below()).isFaceSturdy(level, cell.below(), Direction.UP)
                && level.noCollision(keeper, keeper.getDimensions(keeper.getPose()).makeBoundingBox(spot));
        return room ? spot : null;
    }

    public static void faceOut(ServerLevel level, Wizard keeper) {
        AlleyLayout.Shop shop = shopOf(level, keeper);
        if (shop != null) {
            keeper.faceTheCustomers(shop.counter().facing().toYRot());
        }
    }

    public static int look(ShopName shop) {
        return switch (shop) {
            case MADAM_MALKINS -> 11;
            case FORTESCUES_ICES, MAGICAL_MENAGERIE -> 10;
            case POTAGES_CAULDRONS -> 6;
            case APOTHECARY, OBSCURUS_BOOKS -> 2;
            case EEYLOPS_OWLS -> 7;
            case FLOURISH_AND_BLOTTS -> 3;
            case GAMBOL_AND_JAPES -> 8;
            case QUALITY_QUIDDITCH -> 5;
            case SLUG_AND_JIGGERS -> 9;
            case SCRIBBULUS -> 0;
            case OWL_POST -> 8;
            case TWILFITTS -> 1;
            case WISEACRES -> 4;
            case OLLIVANDERS, GRINGOTTS_TOP, GRINGOTTS_MIDDLE, GRINGOTTS_BOTTOM -> 0;
        };
    }

    private static @Nullable AlleyLayout.Shop shopOf(ServerLevel level, Wizard keeper) {
        if (!AlleyProtection.covers(level)) {
            return null;
        }
        return AlleyLayout.of(level.getServer()).shops().stream()
                .filter(shop -> shop.id() == keeper.getShop())
                .findFirst()
                .orElse(null);
    }

    private static boolean isReady(ServerLevel alley, AlleyLayout.Shop shop) {
        AABB counter = counter(shop);
        return List.of(BlockPos.containing(counter.minX, counter.minY, counter.minZ),
                        BlockPos.containing(counter.maxX - 1, counter.minY, counter.maxZ - 1))
                .stream()
                .allMatch(end -> alley.areEntitiesLoaded(ChunkPos.asLong(end)) && alley.isPositionEntityTicking(end));
    }

    private static void comeBack(ServerLevel alley, AlleyLayout.Shop shop) {
        Wizard keeper = HarryPotterEntities.WIZARD.get().create(alley);
        if (keeper == null) {
            return;
        }
        ShopName name = shop.id();
        Vec3 home = Vec3.atBottomCenterOf(shop.counter().cell());
        keeper.setUUID(uuid(name));
        keeper.keepShop(name);
        keeper.moveTo(home.x, home.y, home.z, shop.counter().facing().toYRot(), 0);
        keeper.faceTheCustomers(shop.counter().facing().toYRot());
        alley.addFreshEntity(keeper);
    }
}
