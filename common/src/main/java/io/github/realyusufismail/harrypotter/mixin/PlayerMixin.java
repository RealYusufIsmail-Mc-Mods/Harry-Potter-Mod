package io.github.realyusufismail.harrypotter.mixin;

import io.github.realyusufismail.harrypotter.capabilities.WizardData;
import io.github.realyusufismail.harrypotter.capabilities.WizardDataHolder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class PlayerMixin implements WizardDataHolder {
    @Unique
    private final WizardData harrypottermod$wizardData = new WizardData();

    @Override
    public WizardData harrypottermod$getWizardData() {
        return harrypottermod$wizardData;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void harrypottermod$saveWizardData(CompoundTag tag, CallbackInfo ci) {
        harrypottermod$wizardData.saveToPlayerTag(tag, ((Player) (Object) this).registryAccess());
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void harrypottermod$loadWizardData(CompoundTag tag, CallbackInfo ci) {
        harrypottermod$wizardData.loadFromPlayerTag(tag, ((Player) (Object) this).registryAccess());
    }
}
