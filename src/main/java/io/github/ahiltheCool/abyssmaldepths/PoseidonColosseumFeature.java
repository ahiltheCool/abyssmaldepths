package io.github.ahiltheCool.abyssmaldepths;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class PoseidonColosseumFeature extends Feature<NoneFeatureConfiguration> {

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

    public PoseidonColosseumFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel worldGenLevel = context.level();
        ServerLevel serverLevel = worldGenLevel.getLevel();
        StructureTemplateManager manager = serverLevel.getStructureManager();
        BlockPos rawOrigin = context.origin();
        int seabedY = worldGenLevel.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, rawOrigin.getX(), rawOrigin.getZ());
        BlockPos origin = new BlockPos(rawOrigin.getX(), seabedY, rawOrigin.getZ());

        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setRotation(Rotation.NONE)
                .setMirror(Mirror.NONE)
                .setIgnoreEntities(false);

        boolean placedAny = false;
        for (PieceOffset piece : PIECES) {
            Identifier id = Identifier.fromNamespaceAndPath(Main.MOD_ID, piece.name());
            StructureTemplate template = manager.getOrCreate(id);
            BlockPos targetPos = origin.offset(piece.dx(), piece.dy(), piece.dz());
            if (template.placeInWorld(worldGenLevel, targetPos, targetPos, settings, context.random(), 2)) {
                placedAny = true;
            }
        }
        return placedAny;
    }
}
