package io.github.realyusufismail.harrypotter.mixin;

import io.github.realyusufismail.harrypotter.worldgen.VillagePubs;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

@Mixin(targets = "net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement$Placer")
public class JigsawPlacerMixin {
    @Shadow
    @Final
    private List<? super PoolElementStructurePiece> pieces;

    @ModifyVariable(method = "tryPlacingChildren",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/CompoundTag;getInt(Ljava/lang/String;)I"),
            ordinal = 0, require = 0)
    private List<StructurePoolElement> harrypottermod$keepOnePub(List<StructurePoolElement> candidates) {
        VillagePubs.keepOne(candidates, pieces);
        return candidates;
    }
}
