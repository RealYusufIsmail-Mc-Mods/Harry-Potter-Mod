package io.github.realyusufismail.harrypotter.mixin;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(MinecraftServer.class)
public class GameTestDimensionsMixin {
    @ModifyVariable(method = "createLevels", at = @At("STORE"), ordinal = 0, require = 0)
    private Registry<LevelStem> harrypottermod$addDatapackDimensions(Registry<LevelStem> stems) {
        MinecraftServer server = (MinecraftServer) (Object) this;
        if (!(server instanceof GameTestServer)) {
            return stems;
        }
        Registry<LevelStem> datapack = RegistryDataLoader.load(server.getResourceManager(), server.registryAccess(),
                RegistryDataLoader.DIMENSION_REGISTRIES).registryOrThrow(Registries.LEVEL_STEM);
        return new WorldDimensions(stems).bake(datapack).dimensions();
    }
}
