package io.github.realyusufismail.harrypotter.mixin;

import io.github.realyusufismail.harrypotter.alley.AlleyProtection;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ArmorStand.class)
public class AlleyArmorStandMixin {
    @Inject(method = "interactAt", at = @At("HEAD"), cancellable = true)
    private void harrypottermod$keepWhatTheStandHolds(Player player, Vec3 at, InteractionHand hand,
                                                      CallbackInfoReturnable<InteractionResult> cir) {
        if (AlleyProtection.stops(player)) {
            cir.setReturnValue(InteractionResult.PASS);
        }
    }
}
