package io.github.realyusufismail.harrypotter.alley;

import io.github.realyusufismail.harrypotter.entities.Wizard;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PlaceOnWaterBlockItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class AlleyProtection {
    public static final String STOPPED = "message.harrypottermod.diagonalley.protected";
    private static Entity ticking;

    private AlleyProtection() {
    }

    public static boolean covers(Level level) {
        return level.dimension() == DiagonAlley.LEVEL;
    }

    public static boolean isBuilder(Entity entity) {
        return entity instanceof Player player && player.isCreative() && player.hasPermissions(2);
    }

    public static boolean stops(Player player) {
        return covers(player.level()) && !player.isSpectator() && !isBuilder(player);
    }

    public static boolean stopsSpell(Player player) {
        if (!stops(player)) {
            return false;
        }
        player.displayClientMessage(Component.translatable(STOPPED), true);
        return true;
    }

    public static boolean isUsable(BlockState state) {
        return state.getBlock() instanceof DoorBlock || state.getBlock() instanceof TrapDoorBlock
                || state.getBlock() instanceof FenceGateBlock || state.getBlock() instanceof ButtonBlock;
    }

    public static InteractionResult useBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
        BlockState state = level.getBlockState(hit.getBlockPos());
        boolean placing = player.isSecondaryUseActive()
                && !(player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty());
        if (hand == InteractionHand.MAIN_HAND && !placing && isUsable(state)) {
            InteractionResult result = state.useWithoutItem(level, player, hit);
            if (result.consumesAction()) {
                return result;
            }
        }
        player.inventoryMenu.sendAllDataToRemote();
        return InteractionResult.PASS;
    }

    public static boolean stopsUse(Player player, ItemStack stack) {
        return stops(player) && (stack.getItem() instanceof BoatItem || stack.getItem() instanceof FishingRodItem
                || stack.getItem() instanceof PlaceOnWaterBlockItem);
    }

    public static boolean stopsInteraction(Player player, Entity target, InteractionHand hand) {
        if (!stops(player)) {
            return false;
        }
        ItemStack held = player.getItemInHand(hand);
        return !(target instanceof AbstractVillager) || held.is(Items.NAME_TAG)
                || held.getItem() instanceof SpawnEggItem;
    }

    public static boolean isOllivander(Entity entity) {
        return covers(entity.level()) && DiagonAlley.OLLIVANDER.equals(entity.getUUID());
    }

    public static boolean isPerson(Entity entity) {
        return isOllivander(entity) || covers(entity.level()) && entity instanceof Wizard;
    }

    public static boolean isFixture(Entity entity) {
        return covers(entity.level()) && (entity instanceof ArmorStand || entity instanceof BlockAttachedEntity
                || entity instanceof VehicleEntity || entity instanceof EndCrystal);
    }

    public static boolean shields(Entity entity, DamageSource source) {
        if (!covers(entity.level()) || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        return isPerson(entity) || isFixture(entity) && !isBuilder(source.getEntity());
    }

    public static boolean refusesEntity(Level level, Entity entity) {
        return covers(level) && (entity instanceof Enemy || entity instanceof LightningBolt);
    }

    public static Entity setTicking(Entity entity) {
        Entity before = ticking;
        ticking = entity;
        return before;
    }

    public static boolean refusesChange(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide || !covers(level) || ticking == null || ticking instanceof Player
                || ticking instanceof FallingBlockEntity
                || ticking instanceof Projectile projectile && isBuilder(projectile.getOwner())) {
            return false;
        }
        BlockState old = level.getBlockState(pos);
        return !(old.is(state.getBlock()) && isUsable(old));
    }
}
