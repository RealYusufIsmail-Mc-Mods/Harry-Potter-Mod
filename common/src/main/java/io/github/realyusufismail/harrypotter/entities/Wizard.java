package io.github.realyusufismail.harrypotter.entities;

import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.network.chat.Component;
import io.github.realyusufismail.harrypotter.alley.AlleyProtection;
import io.github.realyusufismail.harrypotter.alley.Shopkeepers;
import io.github.realyusufismail.harrypotter.blocks.ShopName;
import io.github.realyusufismail.harrypotter.villager.ShopTrades;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;
import java.util.Set;

public class Wizard extends AbstractVillager {
    public static final int LOOKS = 12;
    public static final int RESTOCKS_A_DAY = 2;
    public static final int RESTOCK_GAP = 2400;
    private static final int DAY = 24000;
    private static final EntityDataAccessor<Boolean> KEEPER =
            SynchedEntityData.defineId(Wizard.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> LOOK =
            SynchedEntityData.defineId(Wizard.class, EntityDataSerializers.INT);

    private final Deque<ShoppingGoal.Stop> route = new ArrayDeque<>();
    private @Nullable ShopName shop;
    private @Nullable BlockPos openedDoor;
    private int restocks;
    private long restockDay;
    private long lastRestock;
    private CompoundTag uses = new CompoundTag();

    public Wizard(EntityType<? extends Wizard> type, Level level) {
        super(type, level);
        setPathfindingMalus(PathType.WATER, -1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.5)
                .add(Attributes.FOLLOW_RANGE, 32);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(KEEPER, false);
        builder.define(LOOK, 0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
        goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
        goalSelector.addGoal(2, new ShoppingGoal(this));
        goalSelector.addGoal(2, new StepAlongCounterGoal(this));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 6.0F));
        goalSelector.addGoal(4, new RandomLookAroundGoal(this));
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new GroundPathNavigation(this, level) {
            @Override
            protected PathFinder createPathFinder(int maxVisitedNodes) {
                nodeEvaluator = new StreetNodes();
                nodeEvaluator.setCanPassDoors(true);
                return new PathFinder(nodeEvaluator, maxVisitedNodes);
            }
        };
    }

    public boolean isShopkeeper() {
        return entityData.get(KEEPER);
    }

    public @Nullable ShopName getShop() {
        return shop;
    }

    public void keepShop(ShopName shop) {
        this.shop = shop;
        entityData.set(KEEPER, true);
        offers = null;
        setPersistenceRequired();
        dressFor(shop);
    }

    private void dressFor(ShopName shop) {
        setLook(Shopkeepers.look(shop));
        setCustomName(Component.translatable("entity.harrypottermod.wizard." + shop.getSerializedName()));
    }

    public int getLook() {
        return entityData.get(LOOK);
    }

    public void setLook(int look) {
        entityData.set(LOOK, Math.floorMod(look, LOOKS));
    }

    public Deque<ShoppingGoal.Stop> route() {
        return route;
    }

    void openDoor(BlockPos pos) {
        openedDoor = pos;
        swingDoor(pos, true);
    }

    void closeDoor() {
        BlockPos door = openedDoor;
        openedDoor = null;
        if (door != null && level().getEntitiesOfClass(Wizard.class, new AABB(door).inflate(2),
                other -> other != this && door.equals(other.openedDoor)).isEmpty()) {
            swingDoor(door, false);
        }
    }

    private void swingDoor(BlockPos pos, boolean open) {
        BlockState state = level().getBlockState(pos);
        if (state.getBlock() instanceof DoorBlock door) {
            door.setOpen(this, level(), state, pos, open);
        }
    }

    public void faceTheCustomers(float yaw) {
        setYRot(yaw);
        setYBodyRot(yaw);
        setYHeadRot(yaw);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level() instanceof ServerLevel level && isShopkeeper() && isAlive()) {
            if (tickCount % 10 == 0) {
                Shopkeepers.keepBehindCounter(level, this);
            }
            if (tickCount % 40 == 0 && !isTrading()) {
                restockIfDue(level.getGameTime(), level.getDayTime() / DAY);
            }
        }
    }

    public boolean restockIfDue(long gameTime, long day) {
        if (day > restockDay || gameTime >= lastRestock + DAY) {
            restocks = 0;
        }
        if (restocks >= RESTOCKS_A_DAY || restocks > 0 && gameTime < lastRestock + RESTOCK_GAP
                || getOffers().stream().noneMatch(MerchantOffer::needsRestock)) {
            return false;
        }
        getOffers().forEach(MerchantOffer::resetUses);
        restocks++;
        restockDay = day;
        lastRestock = gameTime;
        return true;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!isShopkeeper() || !isAlive() || player.isSecondaryUseActive()
                || player.getItemInHand(hand).getItem() instanceof SpawnEggItem) {
            return super.mobInteract(player, hand);
        }
        if (!level().isClientSide) {
            if (isTrading() || getOffers().isEmpty()) {
                return InteractionResult.CONSUME;
            }
            if (hand == InteractionHand.MAIN_HAND) {
                player.awardStat(Stats.TALKED_TO_VILLAGER);
            }
            setTradingPlayer(player);
            openTradingScreen(player, getDisplayName(), 1);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    protected void updateTrades() {
        if (shop != null) {
            for (ShopTrades.Goods goods : ShopTrades.of(shop)) {
                MerchantOffer offer = goods.offer();
                for (int sold = uses.getInt(goods.key()); sold > 0 && !offer.isOutOfStock(); sold--) {
                    offer.increaseUses();
                }
                getOffers().add(offer);
            }
        }
    }

    @Override
    protected void rewardTradeXp(MerchantOffer offer) {
    }

    @Override
    public boolean showProgressBar() {
        return false;
    }

    @Override
    public boolean canRestock() {
        return true;
    }

    @Override
    public boolean shouldBeSaved() {
        return isShopkeeper() && super.shouldBeSaved();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        if (reason.shouldDestroy() && openedDoor != null && !level().isClientSide && level().isLoaded(openedDoor)) {
            closeDoor();
        }
        super.remove(reason);
    }

    @Override
    public boolean isPushable() {
        return !isShopkeeper() && super.isPushable();
    }

    @Override
    public boolean canUsePortal(boolean allowPassengers) {
        return false;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return null;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.VILLAGER_AMBIENT;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 600;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VILLAGER_DEATH;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.remove("Offers");
        tag.put("Uses", soldSoFar());
        tag.putString("Role", isShopkeeper() ? "shopkeeper" : "shopper");
        tag.putInt("Look", getLook());
        if (shop != null) {
            tag.putString("Shop", shop.getSerializedName());
        }
        tag.putInt("Restocks", restocks);
        tag.putLong("RestockDay", restockDay);
        tag.putLong("LastRestock", lastRestock);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setLook(tag.getInt("Look"));
        shop = null;
        for (ShopName name : ShopName.values()) {
            if (name.getSerializedName().equals(tag.getString("Shop").toLowerCase(Locale.ROOT))) {
                shop = name;
            }
        }
        entityData.set(KEEPER, "shopkeeper".equals(tag.getString("Role")));
        uses = tag.getCompound("Uses");
        offers = null;
        if (shop != null && isShopkeeper()) {
            dressFor(shop);
        }
        restocks = tag.getInt("Restocks");
        restockDay = tag.getLong("RestockDay");
        lastRestock = tag.getLong("LastRestock");
    }

    private CompoundTag soldSoFar() {
        if (shop == null) {
            return uses;
        }
        CompoundTag sold = new CompoundTag();
        List<ShopTrades.Goods> goods = ShopTrades.of(shop);
        for (int i = 0; i < Math.min(goods.size(), getOffers().size()); i++) {
            sold.putInt(goods.get(i).key(), getOffers().get(i).getUses());
        }
        return sold;
    }

    private static final class StreetNodes extends WalkNodeEvaluator {
        @Override
        public int getNeighbors(Node[] neighbors, Node node) {
            int found = super.getNeighbors(neighbors, node);
            int kept = 0;
            for (int i = 0; i < found; i++) {
                if (neighbors[i].y <= node.y) {
                    neighbors[kept++] = neighbors[i];
                }
            }
            return kept;
        }
    }
}
