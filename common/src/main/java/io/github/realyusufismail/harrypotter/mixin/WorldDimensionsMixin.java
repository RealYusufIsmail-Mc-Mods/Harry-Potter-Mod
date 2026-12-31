package io.github.realyusufismail.harrypotter.mixin;

import com.mojang.serialization.Lifecycle;
import io.github.realyusufismail.harrypotter.alley.DiagonAlley;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Mixin(WorldDimensions.class)
public class WorldDimensionsMixin {
    @Unique
    private static final int VANILLA_DIMENSIONS = 3;

    @Shadow
    @Final
    private Map<ResourceKey<LevelStem>, LevelStem> dimensions;

    @ModifyVariable(method = "bake", at = @At("STORE"), ordinal = 0, require = 0)
    private Lifecycle harrypottermod$doNotCountDiagonAlley(Lifecycle lifecycle, Registry<LevelStem> datapack) {
        Set<ResourceKey<LevelStem>> all = new HashSet<>(datapack.registryKeySet());
        all.addAll(dimensions.keySet());
        boolean ours = all.removeIf(key -> key.location().equals(DiagonAlley.ID));
        return ours && all.size() == VANILLA_DIMENSIONS ? Lifecycle.stable() : lifecycle;
    }
}
