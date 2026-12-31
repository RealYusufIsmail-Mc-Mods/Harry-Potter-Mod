package io.github.realyusufismail.harrypotter.mixin;

import io.github.realyusufismail.harrypotter.alley.AlleyProtection;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FireBlock.class)
public class AlleyFireMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void harrypottermod$fireDoesNotSpread(BlockState state, ServerLevel level, BlockPos pos,
                                                  RandomSource random, CallbackInfo ci) {
        if (AlleyProtection.covers(level)) {
            ci.cancel();
        }
    }
}
