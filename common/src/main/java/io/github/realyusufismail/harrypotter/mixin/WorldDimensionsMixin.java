package io.github.realyusufismail.harrypotter.mixin;

import io.github.realyusufismail.harrypotter.alley.DiagonAlley;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;
import java.util.Map;

@Mixin(WorldDimensions.class)
public class WorldDimensionsMixin {
    @Shadow
    @Final
    private Map<ResourceKey<LevelStem>, LevelStem> dimensions;

    @Redirect(method = "bake", at = @At(value = "INVOKE", target = "Ljava/util/List;size()I"))
    private int harrypottermod$doNotCountDiagonAlley(List<?> all, Registry<LevelStem> datapack) {
        boolean ours = datapack.containsKey(DiagonAlley.ID)
                || dimensions.keySet().stream().anyMatch(key -> key.location().equals(DiagonAlley.ID));
        return ours ? all.size() - 1 : all.size();
    }
}
