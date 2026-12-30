package io.github.realyusufismail.harrypotter.mixin.client;

import io.github.realyusufismail.harrypotter.client.WandLight;
import io.github.realyusufismail.harrypotter.light.LitPlayers;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
    @Shadow
    private ClientLevel level;

    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void harrypottermod$moveWandLights(DeltaTracker deltaTracker, boolean renderBlockOutline, Camera camera,
                                               GameRenderer gameRenderer, LightTexture lightTexture,
                                               Matrix4f frustumMatrix, Matrix4f projectionMatrix, CallbackInfo ci) {
        WandLight.frame((LevelRenderer) (Object) this, deltaTracker, camera);
    }

    // every loader draws this layer once a frame, after the solid blocks and entities
    @Inject(method = "renderSectionLayer", at = @At("HEAD"))
    private void harrypottermod$colourWandLights(RenderType type, double x, double y, double z,
                                                 Matrix4f frustumMatrix, Matrix4f projectionMatrix, CallbackInfo ci) {
        if (type == RenderType.translucent()) {
            WandLight.tint(x, y, z, frustumMatrix, projectionMatrix);
        }
    }

    @ModifyVariable(method = "getLightColor(Lnet/minecraft/world/level/BlockAndTintGetter;"
            + "Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)I",
            at = @At("STORE"), ordinal = 1)
    private static int harrypottermod$addWandLight(int blockLight, BlockAndTintGetter level, BlockState state,
                                                   BlockPos pos) {
        return WandLight.blockLight(blockLight, pos);
    }

    @Inject(method = "blockChanged", at = @At("HEAD"))
    private void harrypottermod$spreadLightAgain(BlockGetter changed, BlockPos pos, BlockState oldState,
                                                 BlockState newState, int flags, CallbackInfo ci) {
        WandLight.blockChanged(changed, pos);
    }

    @Inject(method = "onChunkLoaded", at = @At("HEAD"))
    private void harrypottermod$spreadLightIntoChunk(ChunkPos pos, CallbackInfo ci) {
        WandLight.chunkChanged(level, pos);
    }

    @Inject(method = "allChanged", at = @At("HEAD"))
    private void harrypottermod$dropWandLights(CallbackInfo ci) {
        WandLight.reset();
    }

    @Inject(method = "setLevel", at = @At("HEAD"))
    private void harrypottermod$leaveLevel(ClientLevel newLevel, CallbackInfo ci) {
        WandLight.reset();
        if (newLevel == null) {
            LitPlayers.clear();
        }
    }
}
