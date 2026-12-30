package io.github.realyusufismail.harrypotter.blocks;

import io.github.realyusufismail.harrypotter.core.init.HarryPotterParticles;
import io.github.realyusufismail.harrypotter.capabilities.ManaHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Mana Crystal Block - A magical crystal that restores mana when right-clicked.
 *
 * Features:
 * - Restores 10 mana per use
 * - Has 5 charges, then needs to recharge over time
 * - Glows and particles when fully charged
 * - Recharges 1 charge every 30 seconds (600 ticks)
 *
 * Intended as a permanent mana source in player bases.
 */
public class ManaCrystalBlock extends Block {

    public static final IntegerProperty CHARGES = IntegerProperty.create("charges", 0, 5);
    private static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 12, 12);
    private static final int MANA_PER_USE = 10;
    private static final int RECHARGE_TICKS = 600; // 30 seconds

    public ManaCrystalBlock(Properties properties) {
        super(properties
                .lightLevel(state -> state.getValue(CHARGES) * 3) // Glow when charged
                .noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(CHARGES, 5));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CHARGES);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                Player player, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        int charges = state.getValue(CHARGES);

        // Check if crystal has charges
        if (charges <= 0) {
            player.displayClientMessage(
                Component.literal("§7The crystal is depleted. It needs time to recharge..."),
                true
            );
            return InteractionResult.FAIL;
        }

        // Check if player needs mana
        int currentMana = ManaHelper.getMana(player);
        int maxMana = ManaHelper.getMaxMana(player);

        if (currentMana >= maxMana) {
            player.displayClientMessage(
                Component.literal("§eYour mana is already full!"),
                true
            );
            return InteractionResult.FAIL;
        }

        // Restore mana
        int before = currentMana;
        ManaHelper.addMana(player, MANA_PER_USE);
        int after = ManaHelper.getMana(player);
        int actualRestored = after - before;

        // Consume charge
        level.setBlock(pos, state.setValue(CHARGES, charges - 1), 3);

        // Feedback
        player.displayClientMessage(
            Component.literal(String.format("§d✦ Crystal restored §e%d§d mana! §7(%d charges left)",
                actualRestored, charges - 1)),
            true
        );

        // Effects
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0f, 1.5f);

        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                HarryPotterParticles.RUNE.get(),
                pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5,
                20, 0.3, 0.3, 0.3, 0.1
            );
        }

        // Schedule recharge
        level.scheduleTick(pos, this, RECHARGE_TICKS);

        return InteractionResult.SUCCESS;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // Recharge one charge
        int charges = state.getValue(CHARGES);
        if (charges < 5) {
            level.setBlock(pos, state.setValue(CHARGES, charges + 1), 3);

            // Visual feedback when recharged
            level.sendParticles(
                HarryPotterParticles.SPARK.get(),
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                10, 0.2, 0.2, 0.2, 0.05
            );

            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 0.5f, 2.0f);

            // Schedule next recharge if not full
            if (charges + 1 < 5) {
                level.scheduleTick(pos, this, RECHARGE_TICKS);
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        // Sparkle particles when fully charged
        if (state.getValue(CHARGES) >= 4) {
            if (random.nextInt(5) == 0) {
                double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.4;
                double y = pos.getY() + 0.5 + (random.nextDouble() - 0.5) * 0.4;
                double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.4;
                level.addParticle(HarryPotterParticles.SPARK.get(), x, y, z, 0, 0.02, 0);
            }
        }
    }
}

