package io.github.realyusufismail.harrypotter.mixin;

import io.github.realyusufismail.harrypotter.alley.AlleyProtection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class AlleyPlayerMixin {
    @Inject(method = "blockActionRestricted", at = @At("HEAD"), cancellable = true)
    private void harrypottermod$noBreaking(Level level, BlockPos pos, GameType gameMode,
                                           CallbackInfoReturnable<Boolean> cir) {
        if (AlleyProtection.stops((Player) (Object) this)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mayUseItemAt", at = @At("HEAD"), cancellable = true)
    private void harrypottermod$noBuckets(BlockPos pos, Direction facing, ItemStack stack,
                                          CallbackInfoReturnable<Boolean> cir) {
        if (AlleyProtection.stops((Player) (Object) this)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "interactOn", at = @At("HEAD"), cancellable = true)
    private void harrypottermod$onlyTrade(Entity target, InteractionHand hand,
                                          CallbackInfoReturnable<InteractionResult> cir) {
        if (AlleyProtection.stopsInteraction((Player) (Object) this, target, hand)) {
            cir.setReturnValue(InteractionResult.PASS);
        }
    }
}
