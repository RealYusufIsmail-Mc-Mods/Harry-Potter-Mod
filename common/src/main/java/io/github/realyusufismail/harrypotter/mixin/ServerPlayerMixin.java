package io.github.realyusufismail.harrypotter.mixin;

import io.github.realyusufismail.harrypotter.capabilities.WizardData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {
    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void harrypottermod$copyWizardData(ServerPlayer original, boolean keepEverything, CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        WizardData.get(player).copyFrom(WizardData.get(original), keepEverything, player.registryAccess());
    }

    @Inject(method = "setServerLevel", at = @At("TAIL"))
    private void harrypottermod$resendWizardData(ServerLevel level, CallbackInfo ci) {
        WizardData.get((ServerPlayer) (Object) this).getSync().resendEverything();
    }
}
