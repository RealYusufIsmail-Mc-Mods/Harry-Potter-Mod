package io.github.realyusufismail.harrypotter.mixin;

import io.github.realyusufismail.harrypotter.alley.AlleyProtection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.level.portal.DimensionTransition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

@Mixin(Entity.class)
public class AlleyEntityMixin {
    @Inject(method = "isInvulnerableTo", at = @At("HEAD"), cancellable = true)
    private void harrypottermod$shield(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (AlleyProtection.shields((Entity) (Object) this, source)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;Z)Z", at = @At("HEAD"), cancellable = true)
    private void harrypottermod$itsPeopleDoNotRide(Entity vehicle, boolean force,
                                                      CallbackInfoReturnable<Boolean> cir) {
        if (AlleyProtection.isPerson((Entity) (Object) this)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "changeDimension", at = @At("HEAD"), cancellable = true)
    private void harrypottermod$itsPeopleStay(DimensionTransition transition, CallbackInfoReturnable<Entity> cir) {
        if (AlleyProtection.isPerson((Entity) (Object) this)) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDLjava/util/Set;FF)Z",
            at = @At("HEAD"), cancellable = true)
    private void harrypottermod$itsPeopleAreNotSentAway(ServerLevel level, double x, double y, double z,
                                                        Set<RelativeMovement> relative, float yRot, float xRot,
                                                        CallbackInfoReturnable<Boolean> cir) {
        Entity entity = (Entity) (Object) this;
        if (level != entity.level() && AlleyProtection.isPerson(entity)) {
            cir.setReturnValue(false);
        }
    }
}
