package io.github.realyusufismail.harrypotter.mixin;

import io.github.realyusufismail.harrypotter.alley.DiagonAlley;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public class LevelWeatherMixin {
    @Inject(method = {"getRainLevel", "getThunderLevel"}, at = @At("HEAD"), cancellable = true)
    private void harrypottermod$noWeatherInDiagonAlley(float partialTick, CallbackInfoReturnable<Float> cir) {
        if (((Level) (Object) this).dimension() == DiagonAlley.LEVEL) {
            cir.setReturnValue(0.0F);
        }
    }
}
