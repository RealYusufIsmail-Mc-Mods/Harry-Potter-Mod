package io.github.realyusufismail.harrypotter.blocks;

import io.github.realyusufismail.harrypotter.advancements.WizardProgress;
import io.github.realyusufismail.harrypotter.alley.DiagonAlley;
import io.github.realyusufismail.harrypotter.alley.WayBack;
import io.github.realyusufismail.harrypotter.items.WandItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ArchBricksBlock extends Block implements Portal {
    public static final int OPEN = 3;
    public static final int STEP_TICKS = 2;
    public static final int OPEN_TICKS = 200;
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<Cell> CELL = EnumProperty.create("cell", Cell.class);
    public static final IntegerProperty FOLDED = IntegerProperty.create("folded", 0, OPEN);
    private static final Map<Direction, VoxelShape> BACKS = Map.of(
            Direction.NORTH, Block.box(0, 0, 14, 16, 16, 16),
            Direction.SOUTH, Block.box(0, 0, 0, 16, 16, 2),
            Direction.WEST, Block.box(14, 0, 0, 16, 16, 16),
            Direction.EAST, Block.box(0, 0, 0, 2, 16, 16));
    private static final int SHUT = 0;
    private static final int TIMING = 1;
    private static final int TAPPED_AGAIN = 2;

    public ArchBricksBlock() {
        super(Properties.ofFullCopy(Blocks.BRICKS)
                .dropsLike(Blocks.BRICKS)
                .pushReaction(PushReaction.BLOCK)
                .lightLevel(state -> isFolded(state) ? 10 : 0)
                .isSuffocating((state, level, pos) -> !isFolded(state))
                .isViewBlocking((state, level, pos) -> !isFolded(state)));
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(CELL, Cell.BOTTOM_MIDDLE)
                .setValue(FOLDED, SHUT));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CELL, FOLDED);
    }

    public static boolean isOpen(BlockState state) {
        return isFolded(state) && state.getValue(FOLDED) == OPEN;
    }

    private static boolean isFolded(BlockState state) {
        return !state.getValue(CELL).isKey() && state.getValue(FOLDED) > SHUT;
    }

    public static BlockPos origin(BlockPos pos, BlockState state) {
        Cell cell = state.getValue(CELL);
        return pos.relative(state.getValue(FACING).getClockWise(), -cell.across).below(cell.up);
    }

    public static BlockPos cellPos(BlockPos origin, Direction facing, Cell cell) {
        return origin.relative(facing.getClockWise(), cell.across).above(cell.up);
    }

    public static Vec3 inFront(BlockPos origin, Direction facing) {
        return Vec3.atBottomCenterOf(origin.relative(facing, 2));
    }

    private boolean isAt(BlockState state, Direction facing, Cell cell) {
        return state.is(this) && state.getValue(FACING) == facing && state.getValue(CELL) == cell;
    }

    private BlockPos key(Level level, BlockPos origin, Direction facing) {
        return Arrays.stream(Cell.values())
                .filter(cell -> cell.isKey() && isAt(level.getBlockState(cellPos(origin, facing, cell)), facing, cell))
                .map(cell -> cellPos(origin, facing, cell))
                .findFirst()
                .orElse(null);
    }

    public boolean isWhole(Level level, BlockPos keyPos) {
        BlockState key = level.getBlockState(keyPos);
        if (!key.is(this) || !key.getValue(CELL).isKey()) {
            return false;
        }
        Direction facing = key.getValue(FACING);
        BlockPos origin = origin(keyPos, key);
        return Arrays.stream(Cell.values()).filter(cell -> !cell.isKey())
                .allMatch(cell -> isAt(level.getBlockState(cellPos(origin, facing, cell)), facing, cell));
    }

    public boolean open(ServerLevel level, BlockPos keyPos) {
        if (!isWhole(level, keyPos)) {
            return false;
        }
        BlockState key = level.getBlockState(keyPos);
        boolean shut = key.getValue(FOLDED) == SHUT;
        List<BlockPos> cells = cells(level, keyPos, key);
        int next = !shut || allAt(level, cells, OPEN) ? TAPPED_AGAIN : TIMING;
        level.setBlock(keyPos, key.setValue(FOLDED, next), Block.UPDATE_CLIENTS);
        level.scheduleTick(keyPos, this, shut ? 1 : OPEN_TICKS);
        return true;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        boolean wand = player.getMainHandItem().getItem() instanceof WandItem
                || player.getOffhandItem().getItem() instanceof WandItem;
        if (!wand || !state.getValue(CELL).isKey()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level instanceof ServerLevel server && open(server, pos)) {
            WizardProgress.moment(player, WizardProgress.OPENED_WALL);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(CELL).isKey()) {
            move(level, pos, state);
        } else {
            shutWithoutKey(level, pos, state);
        }
    }

    private void move(ServerLevel level, BlockPos keyPos, BlockState key) {
        boolean opening = key.getValue(FOLDED) != SHUT;
        int target = opening ? OPEN : SHUT;
        List<BlockPos> cells = cells(level, keyPos, key);
        if (!opening && cells.stream().anyMatch(cell -> hasPlayer(level, cell))) {
            level.scheduleTick(keyPos, this, STEP_TICKS);
            return;
        }
        if (allAt(level, cells, target)) {
            if (opening) {
                boolean again = key.getValue(FOLDED) == TAPPED_AGAIN;
                level.setBlock(keyPos, key.setValue(FOLDED, again ? TIMING : SHUT), Block.UPDATE_CLIENTS);
                level.scheduleTick(keyPos, this, again ? OPEN_TICKS : STEP_TICKS);
            }
            return;
        }
        step(level, cells, target);
        if (!allAt(level, cells, target)) {
            level.scheduleTick(keyPos, this, STEP_TICKS);
        } else if (opening) {
            level.scheduleTick(keyPos, this, OPEN_TICKS);
        }
    }

    private List<BlockPos> cells(Level level, BlockPos keyPos, BlockState key) {
        Direction facing = key.getValue(FACING);
        BlockPos origin = origin(keyPos, key);
        return Arrays.stream(Cell.values())
                .filter(cell -> !cell.isKey() && isAt(level.getBlockState(cellPos(origin, facing, cell)), facing, cell))
                .map(cell -> cellPos(origin, facing, cell))
                .sorted(Comparator.comparingDouble(keyPos::distSqr))
                .toList();
    }

    private static boolean allAt(Level level, List<BlockPos> cells, int folded) {
        return cells.stream().allMatch(cell -> level.getBlockState(cell).getValue(FOLDED) == folded);
    }

    private static void step(ServerLevel level, List<BlockPos> cells, int target) {
        int start = OPEN - target;
        int[] before = cells.stream().mapToInt(cell -> level.getBlockState(cell).getValue(FOLDED)).toArray();
        for (int i = 0; i < before.length; i++) {
            if (before[i] != target && (i == 0 || before[i - 1] != start)) {
                BlockPos cell = cells.get(i);
                level.setBlock(cell, level.getBlockState(cell)
                        .setValue(FOLDED, before[i] + Integer.signum(target - before[i])), Block.UPDATE_CLIENTS);
                if (before[i] == start) {
                    dust(level, cell);
                }
            }
        }
    }

    private static void dust(ServerLevel level, BlockPos pos) {
        level.levelEvent(2001, pos, Block.getId(Blocks.BRICKS.defaultBlockState()));
    }

    private static boolean hasPlayer(Level level, BlockPos pos) {
        return !level.getEntitiesOfClass(Player.class, new AABB(pos), player -> !player.isSpectator()).isEmpty();
    }

    private void shutWithoutKey(ServerLevel level, BlockPos pos, BlockState state) {
        if (!isFolded(state) || level.dimension() == DiagonAlley.LEVEL
                || key(level, origin(pos, state), state.getValue(FACING)) != null) {
            return;
        }
        if (hasPlayer(level, pos)) {
            level.scheduleTick(pos, this, STEP_TICKS);
            return;
        }
        level.setBlock(pos, state.setValue(FOLDED, SHUT), Block.UPDATE_CLIENTS);
        dust(level, pos);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        super.onRemove(state, level, pos, newState, movedByPiston);
        if (newState.is(this) || !state.getValue(CELL).isKey()) {
            return;
        }
        Direction facing = state.getValue(FACING);
        BlockPos origin = origin(pos, state);
        Arrays.stream(Cell.values()).filter(cell -> !cell.isKey()).forEach(cell -> {
            BlockPos at = cellPos(origin, facing, cell);
            if (isAt(level.getBlockState(at), facing, cell)) {
                level.scheduleTick(at, this, 1);
            }
        });
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (isOpen(state) && entity instanceof Player player && !player.isSpectator() && player.canUsePortal(false)) {
            player.setPortalCooldown(0);
            player.setAsInsidePortal(this, pos);
        }
    }

    @Override
    public DimensionTransition getPortalDestination(ServerLevel level, Entity entity, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (entity instanceof ServerPlayer player && state.is(this) && isOpen(state)) {
            if (level.dimension() == DiagonAlley.LEVEL) {
                DiagonAlley.leave(player);
            } else {
                Direction facing = state.getValue(FACING);
                DiagonAlley.enter(player,
                        new WayBack(level.dimension(), inFront(origin(pos, state), facing), facing.toYRot()));
            }
        }
        return null;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                           CollisionContext context) {
        boolean passes = isOpen(state) && context instanceof EntityCollisionContext entity
                && entity.getEntity() instanceof Player;
        return passes ? BACKS.get(state.getValue(FACING)) : Shapes.block();
    }

    @Override
    protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return isFolded(state) ? Shapes.empty() : Shapes.block();
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return isFolded(state) ? 1.0F : super.getShadeBrightness(state, level, pos);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(Items.BRICKS);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        if (mirror == Mirror.NONE) {
            return state;
        }
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)))
                .setValue(CELL, state.getValue(CELL).mirrored());
    }

    public enum Cell implements StringRepresentable {
        BOTTOM_LEFT(1, 0),
        BOTTOM_MIDDLE(0, 0),
        BOTTOM_RIGHT(-1, 0),
        MIDDLE_LEFT(1, 1),
        CENTRE(0, 1),
        MIDDLE_RIGHT(-1, 1),
        TOP_LEFT(1, 2),
        TOP_MIDDLE(0, 2),
        TOP_RIGHT(-1, 2),
        KEY_LEFT(2, 3),
        KEY_RIGHT(-2, 3);

        public final int across;
        public final int up;

        Cell(int across, int up) {
            this.across = across;
            this.up = up;
        }

        public boolean isKey() {
            return this == KEY_LEFT || this == KEY_RIGHT;
        }

        public Cell mirrored() {
            return Arrays.stream(values()).filter(cell -> cell.across == -across && cell.up == up)
                    .findFirst().orElseThrow();
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }
}
