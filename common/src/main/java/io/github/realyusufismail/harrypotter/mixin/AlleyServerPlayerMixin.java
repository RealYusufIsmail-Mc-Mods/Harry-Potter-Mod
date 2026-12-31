package io.github.realyusufismail.harrypotter.mixin;

import io.github.realyusufismail.harrypotter.alley.AlleyProtection;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public class AlleyServerPlayerMixin {
    @Inject(method = "mayInteract", at = @At("HEAD"), cancellable = true)
    private void harrypottermod$noChangesByProjectiles(Level level, BlockPos pos,
                                                       CallbackInfoReturnable<Boolean> cir) {
        if (AlleyProtection.stops((ServerPlayer) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
