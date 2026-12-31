package io.github.ahiltheCool.abyssmaldepths;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import java.util.Optional;

public class PoseidonColosseumStructure extends Structure {

    public static final MapCodec<PoseidonColosseumStructure> CODEC = simpleCodec(PoseidonColosseumStructure::new);

    private record PieceOffset(String name, int dx, int dy, int dz) {}

    private static final PieceOffset[] PIECES = new PieceOffset[]{
            new PieceOffset("col9", 0, 0, 0),
            new PieceOffset("col8", 0, 0, 16),
            new PieceOffset("col7", 0, 0, 52),
            new PieceOffset("col6", 28, 0, 0),
            new PieceOffset("col5", 28, 0, 16),
            new PieceOffset("col4", 28, 0, 52),
            new PieceOffset("col3", 76, 0, -4),
            new PieceOffset("col2", 76, 0, 16),
            new PieceOffset("col1", 76, 0, 52)
    };

    public PoseidonColosseumStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int blockX = context.chunkPos().getMinBlockX();
        int blockZ = context.chunkPos().getMinBlockZ();
        int seabedY = context.chunkGenerator().getFirstOccupiedHeight(
                blockX + 45,
                blockZ + 35,
                Heightmap.Types.OCEAN_FLOOR_WG,
                context.heightAccessor(),
                context.randomState()
        );
        BlockPos origin = new BlockPos(blockX, seabedY, blockZ);

        return Optional.of(new GenerationStub(origin, builder -> {
            for (PieceOffset piece : PIECES) {
                Identifier templateId = Identifier.fromNamespaceAndPath(Main.MOD_ID, piece.name());
                BlockPos piecePos = origin.offset(piece.dx(), piece.dy(), piece.dz());
                builder.addPiece(new Piece(context.structureTemplateManager(), templateId, piecePos));
            }
        }));
    }

    @Override
    public StructureType<?> type() {
        return Main.POSEIDON_COLOSSEUM_STRUCTURE_TYPE;
    }

    public static class Piece extends TemplateStructurePiece {

        public Piece(StructureTemplateManager manager, Identifier templateId, BlockPos pos) {
            super(Main.POSEIDON_COLOSSEUM_PIECE_TYPE, 0, manager, templateId, templateId.toString(), makeSettings(), pos);
        }

        public Piece(StructurePieceSerializationContext context, CompoundTag tag) {
            super(Main.POSEIDON_COLOSSEUM_PIECE_TYPE, tag, context.structureTemplateManager(), id -> makeSettings());
        }

        private static StructurePlaceSettings makeSettings() {
            return new StructurePlaceSettings()
                    .setRotation(Rotation.NONE)
                    .setMirror(Mirror.NONE)
                    .setIgnoreEntities(false);
        }

        @Override
        protected void handleDataMarker(String name, BlockPos pos, ServerLevelAccessor level, RandomSource random, BoundingBox box) {
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator, RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pivot) {
            super.postProcess(level, structureManager, generator, random, box, chunkPos, pivot);
        }
    }
}
