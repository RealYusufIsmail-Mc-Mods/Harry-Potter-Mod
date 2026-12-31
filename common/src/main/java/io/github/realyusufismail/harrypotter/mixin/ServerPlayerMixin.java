package io.github.realyusufismail.harrypotter.mixin;

import io.github.realyusufismail.harrypotter.capabilities.ManaHelper;
import io.github.realyusufismail.harrypotter.capabilities.WizardPlayer;
import io.github.realyusufismail.harrypotter.commands.DuelCommand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {
    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void harrypottermod$restoreWizard(ServerPlayer original, boolean keepEverything, CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        ((WizardPlayer) player).harrypottermod$keepUnconvertedSave(
                ((WizardPlayer) original).harrypottermod$unconvertedSave().copy());
        if (!keepEverything) {
            ManaHelper.setMana(player, ManaHelper.getMaxMana(player));
        }
    }

    @Inject(method = "die", at = @At("TAIL"))
    private void harrypottermod$loseDuel(DamageSource source, CallbackInfo ci) {
        DuelCommand.onPlayerDeath((ServerPlayer) (Object) this);
    }
}
