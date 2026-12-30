package io.github.ahiltheCool.abyssmaldepths;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

public class AbyssPortalBlock extends Block implements Portal {
    private static final ResourceKey<Level> ABYSS = ResourceKey.create(
            Registries.DIMENSION, Identifier.fromNamespaceAndPath("abyssmaldepths", "abyss_ocean"));

    public AbyssPortalBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.HORIZONTAL_AXIS);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
                                InsideBlockEffectApplier effects, boolean isPrecise) {
        if (entity.canUsePortal(false)) {
            entity.setAsInsidePortal(this, pos);
        }
    }

    @Override
    public TeleportTransition getPortalDestination(ServerLevel level, Entity entity, BlockPos pos) {
        boolean leaving = level.dimension() == ABYSS;
        ServerLevel target = level.getServer().getLevel(leaving ? Level.OVERWORLD : ABYSS);
        if (target == null) return null;

        Vec3 destination;
        if (leaving) {
            target.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
            int y = target.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ());
            destination = new Vec3(pos.getX() + 0.5, y, pos.getZ() + 0.5);
        } else {
            destination = new Vec3(0.5, 205, 0.5);
        }

        return new TeleportTransition(target, destination, Vec3.ZERO,
                entity.getYRot(), entity.getXRot(), TeleportTransition.PLAY_PORTAL_SOUND);
    }
}