package io.github.realyusufismail.harrypotter.mixin;

import io.github.realyusufismail.harrypotter.alley.AlleyProtection;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FarmBlock.class)
public class AlleyFarmBlockMixin {
    @Inject(method = "turnToDirt", at = @At("HEAD"), cancellable = true)
    private static void harrypottermod$noTrampling(Entity entity, BlockState state, Level level, BlockPos pos,
                                                   CallbackInfo ci) {
        if (AlleyProtection.covers(level)) {
            ci.cancel();
        }
    }
}
