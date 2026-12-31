package io.github.realyusufismail.harrypotter.fabric.mixin.client;

import io.github.realyusufismail.harrypotter.client.WandLight;
import net.fabricmc.fabric.impl.client.indigo.renderer.aocalc.AoCalculator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(AoCalculator.class)
public class AoCalculatorMixin {
    @ModifyVariable(method = "getLightmapCoordinates", at = @At("STORE"), ordinal = 1, remap = false)
    private static int harrypottermod$addWandLight(int blockLight, BlockAndTintGetter level, BlockState state,
                                                   BlockPos pos) {
        return WandLight.blockLight(blockLight, pos);
    }
}
