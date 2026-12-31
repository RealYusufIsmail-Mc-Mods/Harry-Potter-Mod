package io.github.realyusufismail.harrypotter.mixin;

import io.github.realyusufismail.harrypotter.alley.AlleyProtection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public class AlleyServerLevelMixin {
    @Inject(method = "addEntity", at = @At("HEAD"), cancellable = true)
    private void harrypottermod$noMonstersOrLightning(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (AlleyProtection.refusesEntity((ServerLevel) (Object) this, entity)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "tickNonPassenger", at = @At("HEAD"))
    private void harrypottermod$startTicking(Entity entity, CallbackInfo ci) {
        AlleyProtection.setTicking(entity);
    }

    @Inject(method = "tickNonPassenger", at = @At("RETURN"))
    private void harrypottermod$stopTicking(Entity entity, CallbackInfo ci) {
        AlleyProtection.setTicking(null);
    }
}
