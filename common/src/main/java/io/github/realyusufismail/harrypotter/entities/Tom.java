package io.github.realyusufismail.harrypotter.entities;

import io.github.realyusufismail.harrypotter.core.init.HarryPotterEntities;
import io.github.realyusufismail.harrypotter.dialogue.DialogueManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class Tom extends AbstractVillager {
    public static final int FAR_FROM_HOME = 24;
    private static final int BAR_RADIUS = 3;
    private static final int SAME_PUB = 8;

    private @Nullable GlobalPos home;
    private boolean extra;

    public Tom(EntityType<? extends Tom> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.5);
    }

    public @Nullable GlobalPos getHome() {
        return home;
    }

    public void setHome(GlobalPos pos) {
        home = pos;
        restrictTo(pos.pos(), BAR_RADIUS);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8.0F, 1.0F));
        goalSelector.addGoal(2, new MoveTowardsRestrictionGoal(this, 0.35));
        goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.35));
        goalSelector.addGoal(4, new RandomLookAroundGoal(this));
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData data) {
        setHome(GlobalPos.of(level.getLevel().dimension(), blockPosition()));
        return super.finalizeSpawn(level, difficulty, spawnType, data);
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel level && isAlive() && tickCount % 20 == 1) {
            stayHome(level);
        }
    }

    private void stayHome(ServerLevel level) {
        if (home == null) {
            setHome(GlobalPos.of(level.dimension(), blockPosition()));
        }
        boolean away = !level.dimension().equals(home.dimension())
                || !position().closerThan(Vec3.atBottomCenterOf(home.pos()), FAR_FROM_HOME);
        if (away) {
            goHome(level);
        } else if (level.getEntities(HarryPotterEntities.TOM.get(), this::comesFirst).size() > 0) {
            extra = true;
            discard();
        }
    }

    private void goHome(ServerLevel level) {
        if (level.dimension().equals(home.dimension()) && level.isPositionEntityTicking(home.pos())) {
            BlockPos spot = freeSpot(level, home.pos());
            if (spot != null) {
                stopRiding();
                getNavigation().stop();
                teleportTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5);
                return;
            }
        }
        discard();
    }

    private boolean comesFirst(Tom other) {
        return other != this && other.isAlive() && other.livesNear(home.pos())
                && other.getUUID().compareTo(getUUID()) < 0;
    }

    private boolean livesNear(BlockPos pos) {
        return home != null && home.dimension().equals(level().dimension()) && home.pos().closerThan(pos, SAME_PUB);
    }

    static boolean isAt(ServerLevel level, BlockPos home) {
        return !level.getEntities(HarryPotterEntities.TOM.get(), tom -> tom.isAlive() && tom.livesNear(home)).isEmpty();
    }

    static boolean comeBack(ServerLevel level, BlockPos home) {
        BlockPos spot = freeSpot(level, home);
        Tom tom = spot == null ? null : HarryPotterEntities.TOM.get().create(level);
        if (tom == null) {
            return false;
        }
        tom.moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 0.0F, 0.0F);
        tom.setHome(GlobalPos.of(level.dimension(), home));
        return level.addFreshEntity(tom);
    }

    private static @Nullable BlockPos freeSpot(ServerLevel level, BlockPos home) {
        EntityDimensions size = HarryPotterEntities.TOM.get().getDimensions();
        return BlockPos.findClosestMatch(home, 8, 8, pos -> {
            BlockPos below = pos.below();
            AABB box = size.makeBoundingBox(Vec3.atBottomCenterOf(pos));
            return level.isPositionEntityTicking(pos)
                    && level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)
                    && level.noCollision(box)
                    && !level.containsAnyLiquid(box)
                    && level.getBlockStates(box).noneMatch(state -> state.getBlock() instanceof BaseFireBlock);
        }).orElse(null);
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        if (reason.shouldDestroy() && !isRemoved() && !extra && home != null && level() instanceof ServerLevel level) {
            ServerLevel homeLevel = level.getServer().getLevel(home.dimension());
            if (homeLevel != null) {
                TomReturns.of(homeLevel).schedule(home.pos(), homeLevel.getGameTime() + TomReturns.DELAY);
                homeLevel.getDataStorage().save();
            }
        }
        super.remove(reason);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || !isAlive()) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            DialogueManager.talkToTom(serverPlayer);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    protected boolean canRide(Entity vehicle) {
        return false;
    }

    @Override
    public boolean canUsePortal(boolean allowPassengers) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (home != null) {
            GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, home).result().ifPresent(value -> tag.put("Home", value));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Home")) {
            GlobalPos.CODEC.parse(NbtOps.INSTANCE, tag.get("Home")).result().ifPresent(this::setHome);
        }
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
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return null;
    }

    @Override
    public boolean showProgressBar() {
        return false;
    }

    @Override
    protected void updateTrades() {
    }

    @Override
    protected void rewardTradeXp(MerchantOffer offer) {
    }
}
