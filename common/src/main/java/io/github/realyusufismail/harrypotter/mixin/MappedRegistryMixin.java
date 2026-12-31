package io.github.realyusufismail.harrypotter.mixin;

import com.mojang.serialization.Lifecycle;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(MappedRegistry.class)
public class MappedRegistryMixin {
    @ModifyVariable(method = "register(Lnet/minecraft/resources/ResourceKey;Ljava/lang/Object;Lnet/minecraft/core/RegistrationInfo;)Lnet/minecraft/core/Holder$Reference;",
            at = @At("HEAD"), argsOnly = true, require = 0)
    private RegistrationInfo harrypottermod$diagonAlleyIsNotExperimental(RegistrationInfo info, ResourceKey<?> key) {
        boolean ours = key.location().getNamespace().equals("harrypottermod")
                && key.location().getPath().equals("diagon_alley");
        return ours && info.lifecycle() != Lifecycle.stable()
                ? new RegistrationInfo(info.knownPackInfo(), Lifecycle.stable())
                : info;
    }
}
