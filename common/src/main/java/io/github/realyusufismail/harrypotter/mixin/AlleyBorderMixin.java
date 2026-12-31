package io.github.realyusufismail.harrypotter.mixin;

import io.github.realyusufismail.harrypotter.alley.AlleyBorder;
import io.github.realyusufismail.harrypotter.alley.DiagonAlley;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.border.WorldBorder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Level.class)
public class AlleyBorderMixin {
    @Shadow @Final @Mutable private WorldBorder worldBorder;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void harrypottermod$ownBorder(CallbackInfo ci) {
        if (((Level) (Object) this).dimension() == DiagonAlley.LEVEL) {
            worldBorder = new AlleyBorder();
        }
    }
}
