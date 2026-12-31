package io.github.realyusufismail.harrypotter.entities;

import io.github.realyusufismail.harrypotter.advancements.WizardProgress;
import io.github.realyusufismail.harrypotter.blocks.ArchBricksBlock;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterBlocksInit;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterEntities;
import io.github.realyusufismail.harrypotter.dialogue.DialogueManager;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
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
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class Tom extends AbstractVillager {
    public static final int FAR_FROM_HOME = 24;
    private static final int BAR_RADIUS = 3;
    private static final int SAME_PUB = 8;
    public static final BlockPos KEY_FROM_BAR = new BlockPos(1, 3, 10);
    private static final int ERRAND_TICKS = 200;
    private static final double WALK = 0.5;

    private @Nullable GlobalPos home;
    private boolean extra;
    private @Nullable BlockPos wallToOpen;
    private boolean goingBack;
    private long errandEnds;
    private final Set<UUID> waiting = new HashSet<>();

    public Tom(EntityType<? extends Tom> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.5)
                .add(Attributes.FOLLOW_RANGE, 32);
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
        goalSelector.addGoal(1, new OpenTheWallGoal());
        goalSelector.addGoal(1, new OpenDoorGoal(this, true));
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

    public @Nullable BlockPos yardWall() {
        if (home == null || !home.dimension().equals(level().dimension())) {
            return null;
        }
        ArchBricksBlock bricks = HarryPotterBlocksInit.ARCH_BRICKS.get();
        for (Mirror mirror : Mirror.values()) {
            for (Rotation rotation : Rotation.values()) {
                BlockPos key = home.pos().offset(StructureTemplate.transform(KEY_FROM_BAR, mirror, rotation,
                        BlockPos.ZERO));
                BlockState state = level().getBlockState(key);
                if (state.is(bricks) && state.getValue(ArchBricksBlock.FACING)
                        == rotation.rotate(mirror.mirror(Direction.NORTH)) && bricks.isWhole(level(), key)) {
                    return key;
                }
            }
        }
        return null;
    }

    private void openTheWall() {
        if (level() instanceof ServerLevel level) {
            if (HarryPotterBlocksInit.ARCH_BRICKS.get().open(level, wallToOpen)) {
                waiting.stream().map(level.getServer().getPlayerList()::getPlayer).filter(Objects::nonNull)
                        .forEach(player -> WizardProgress.moment(player, WizardProgress.OPENED_WALL));
            }
        }
        waiting.clear();
        wallToOpen = null;
        goingBack = true;
        errandEnds = level().getGameTime() + ERRAND_TICKS;
        getNavigation().stop();
    }

    @Override
    public void jumpFromGround() {
        if (home == null || getBlockY() < home.pos().getY()) {
            super.jumpFromGround();
        }
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return home != null && pos.getY() > home.pos().getY() ? -1.0F : 0.0F;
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
            WizardProgress.moment(serverPlayer, WizardProgress.MET_TOM);
            BlockPos wall = yardWall();
            if (DialogueManager.talkToTom(serverPlayer, wall != null) && wall != null
                    && !DialogueManager.hasWand(serverPlayer)) {
                waiting.add(serverPlayer.getUUID());
                if (wallToOpen == null) {
                    wallToOpen = wall;
                    goingBack = false;
                    errandEnds = level().getGameTime() + ERRAND_TICKS;
                }
            }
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
        if (wallToOpen != null || goingBack) {
            tag.putBoolean("OnErrand", true);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Home")) {
            GlobalPos.CODEC.parse(NbtOps.INSTANCE, tag.get("Home")).result().ifPresent(this::setHome);
        }
        wallToOpen = null;
        goingBack = tag.getBoolean("OnErrand");
        errandEnds = 0;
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

    private class OpenTheWallGoal extends Goal {
        private OpenTheWallGoal() {
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return home != null && (wallToOpen != null || goingBack);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            ((GroundPathNavigation) getNavigation()).setCanOpenDoors(true);
        }

        @Override
        public void stop() {
            ((GroundPathNavigation) getNavigation()).setCanOpenDoors(false);
            getNavigation().stop();
        }

        @Override
        public void tick() {
            BlockState key = wallToOpen == null ? null : level().getBlockState(wallToOpen);
            if (wallToOpen != null && !key.is(HarryPotterBlocksInit.ARCH_BRICKS.get())) {
                waiting.clear();
                wallToOpen = null;
                goingBack = true;
                errandEnds = level().getGameTime() + ERRAND_TICKS;
                return;
            }
            Vec3 goal = key == null ? Vec3.atBottomCenterOf(home.pos())
                    : ArchBricksBlock.inFront(ArchBricksBlock.origin(wallToOpen, key),
                    key.getValue(ArchBricksBlock.FACING));
            boolean there = position().closerThan(goal, 1.5);
            boolean late = level().getGameTime() >= errandEnds
                    && (wallToOpen != null || ((ServerLevel) level()).isPositionEntityTicking(home.pos()));
            if (there || late) {
                if (wallToOpen != null) {
                    openTheWall();
                } else {
                    goingBack = false;
                    if (!there && level() instanceof ServerLevel level) {
                        goHome(level);
                    }
                }
            } else if (getNavigation().isDone()) {
                getNavigation().moveTo(goal.x, goal.y, goal.z, WALK);
            }
        }
    }
}
