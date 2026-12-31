package io.github.realyusufismail.harrypotter.mixin;

import io.github.realyusufismail.harrypotter.alley.AlleyProtection;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PistonBaseBlock.class)
public class AlleyPistonMixin {
    @Inject(method = "triggerEvent", at = @At("HEAD"), cancellable = true)
    private void harrypottermod$pistonsStayStill(BlockState state, Level level, BlockPos pos, int id, int param,
                                                 CallbackInfoReturnable<Boolean> cir) {
        if (AlleyProtection.covers(level)) {
            cir.setReturnValue(false);
        }
    }
}
