package io.github.realyusufismail.harrypotter.mixin.client;

import io.github.realyusufismail.harrypotter.client.WandLight;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public class ClientLevelMixin {
    @Inject(method = "unload", at = @At("TAIL"))
    private void harrypottermod$takeLightOutOfChunk(LevelChunk chunk, CallbackInfo ci) {
        WandLight.chunkChanged((ClientLevel) (Object) this, chunk.getPos());
    }
}
