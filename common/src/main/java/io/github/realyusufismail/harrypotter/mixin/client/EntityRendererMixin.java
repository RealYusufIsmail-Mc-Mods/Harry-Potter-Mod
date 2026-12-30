package io.github.realyusufismail.harrypotter.mixin.client;

import io.github.realyusufismail.harrypotter.client.WandLight;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin<T extends Entity> {
    @Unique
    private int harrypottermod$wandLight;

    @Inject(method = "getPackedLightCoords", at = @At("HEAD"))
    private void harrypottermod$findWandLight(T entity, float partialTick, CallbackInfoReturnable<Integer> cir) {
        harrypottermod$wandLight = WandLight.entityLight(entity, partialTick);
    }

    @ModifyArg(method = "getPackedLightCoords", index = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LightTexture;pack(II)I"))
    private int harrypottermod$addWandLight(int blockLight) {
        return Math.max(blockLight, harrypottermod$wandLight);
    }
}
