package io.github.realyusufismail.harrypotter.core.init;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

import java.util.Optional;

/**
 * Wand Shop structure that generates in villages.
 * Simplified single-piece structure.
 */
public class WandShopStructure extends Structure {
    public static final MapCodec<WandShopStructure> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    settingsCodec(instance)
            ).apply(instance, WandShopStructure::new)
    );

    public WandShopStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        // Find a suitable position on the ground
        BlockPos pos = context.chunkPos().getWorldPosition();
        int y = context.chunkGenerator().getFirstOccupiedHeight(
                pos.getX(),
                pos.getZ(),
                Heightmap.Types.WORLD_SURFACE_WG,
                context.heightAccessor(),
                context.randomState()
        );

        BlockPos structurePos = new BlockPos(pos.getX(), y, pos.getZ());

        return Optional.of(new GenerationStub(structurePos, (builder) -> {
            generatePieces(builder, context, structurePos);
        }));
    }

    private void generatePieces(StructurePiecesBuilder builder, GenerationContext context, BlockPos pos) {
        // Add the wand shop piece
        builder.addPiece(new WandShopPiece(pos));
    }

    @Override
    public StructureType<?> type() {
        return HarryPotterStructures.WAND_SHOP.get();
    }
}

