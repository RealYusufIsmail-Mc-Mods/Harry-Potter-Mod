package io.github.realyusufismail.harrypotter.mixin;

import io.github.realyusufismail.harrypotter.alley.AlleyProtection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.ReplaceDisk;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ReplaceDisk.class)
public class AlleyFrostWalkerMixin {
    @Inject(method = "apply", at = @At("HEAD"), cancellable = true)
    private void harrypottermod$noFrostWalking(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item,
                                               Entity entity, Vec3 origin, CallbackInfo ci) {
        if (AlleyProtection.covers(level)) {
            ci.cancel();
        }
    }
}
