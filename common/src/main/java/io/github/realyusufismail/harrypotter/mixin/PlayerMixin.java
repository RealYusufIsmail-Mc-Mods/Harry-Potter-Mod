package io.github.realyusufismail.harrypotter.mixin;

import io.github.realyusufismail.harrypotter.capabilities.OldSaves;
import io.github.realyusufismail.harrypotter.capabilities.WizardPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class PlayerMixin implements WizardPlayer {
    @Unique
    private CompoundTag harrypottermod$unconvertedSave = new CompoundTag();
    @Unique
    private boolean harrypottermod$backInOldStreet;

    @Override
    public CompoundTag harrypottermod$unconvertedSave() {
        return harrypottermod$unconvertedSave;
    }

    @Override
    public void harrypottermod$keepUnconvertedSave(CompoundTag tag) {
        harrypottermod$unconvertedSave = tag;
    }

    @Override
    public boolean harrypottermod$isBackInOldStreet() {
        return harrypottermod$backInOldStreet;
    }

    @Override
    public void harrypottermod$setBackInOldStreet(boolean backInOldStreet) {
        harrypottermod$backInOldStreet = backInOldStreet;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void harrypottermod$saveUnconverted(CompoundTag tag, CallbackInfo ci) {
        harrypottermod$unconvertedSave.getAllKeys()
                .forEach(key -> tag.put(key, harrypottermod$unconvertedSave.get(key).copy()));
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void harrypottermod$convertOldSave(CompoundTag tag, CallbackInfo ci) {
        Player player = (Player) (Object) this;
        if (!player.level().isClientSide) {
            harrypottermod$unconvertedSave = OldSaves.convert(tag, player);
        }
    }
}
