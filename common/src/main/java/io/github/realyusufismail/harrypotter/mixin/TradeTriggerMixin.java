package io.github.realyusufismail.harrypotter.mixin;

import io.github.realyusufismail.harrypotter.advancements.WizardProgress;
import net.minecraft.advancements.critereon.TradeTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TradeTrigger.class)
public class TradeTriggerMixin {
    @Inject(method = "trigger", at = @At("HEAD"))
    private void harrypottermod$countThePurchase(ServerPlayer player, AbstractVillager seller, ItemStack bought,
                                                 CallbackInfo ci) {
        WizardProgress.boughtFrom(player, seller);
    }
}
