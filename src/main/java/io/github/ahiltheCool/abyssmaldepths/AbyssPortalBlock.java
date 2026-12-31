package io.github.ahiltheCool.abyssmaldepths;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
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
    private static final int DELAY_TICKS = 80; // 4 seconds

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
    public int getPortalTransitionTime(ServerLevel level, Entity entity) {
        return DELAY_TICKS;
    }

    // the screen wobble, like a nether portal
    @Override
    public Portal.Transition getLocalTransition() {
        return Portal.Transition.CONFUSION;
    }

    @Override
    public TeleportTransition getPortalDestination(ServerLevel level, Entity entity, BlockPos pos) {
        boolean leaving = level.dimension() == ABYSS;
        ServerLevel target = level.getServer().getLevel(leaving ? Level.OVERWORLD : ABYSS);
        if (target == null) return null;

        target.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
        int surface = target.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ());

        BlockPos portal = findPortal(target, pos);
        Vec3 destination;
        if (portal != null) {
            destination = Vec3.atBottomCenterOf(portal);
        } else if (leaving) {
            destination = new Vec3(pos.getX() + 0.5, surface, pos.getZ() + 0.5);
        } else {
            // floor of the frame rests right on top of the water
            portal = new BlockPos(pos.getX(), surface + 1, pos.getZ());
            buildPortal(target, portal);
            destination = Vec3.atBottomCenterOf(portal);
        }

        return new TeleportTransition(target, destination, Vec3.ZERO,
                entity.getYRot(), entity.getXRot(), TeleportTransition.PLAY_PORTAL_SOUND);
    }

    // looks for an existing portal within 8 blocks sideways
    private BlockPos findPortal(ServerLevel level, BlockPos near) {
        for (int y = level.getMinY(); y <= level.getMaxY(); y++) {
            for (int x = -8; x <= 8; x++) {
                for (int z = -8; z <= 8; z++) {
                    BlockPos check = new BlockPos(near.getX() + x, y, near.getZ() + z);
                    if (level.getBlockState(check).is(this)) return check;
                }
            }
        }
        return null;
    }

    private void buildPortal(ServerLevel level, BlockPos base) {
        BlockState frame = Blocks.PRISMARINE.defaultBlockState();
        BlockState portal = this.defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_AXIS, Direction.Axis.X);

        for (int x = -1; x <= 2; x++) {
            for (int y = -1; y <= 3; y++) {
                boolean edge = x == -1 || x == 2 || y == -1 || y == 3;
                level.setBlock(base.offset(x, y, 0), edge ? frame : portal, 18);
            }
            // a ledge on both sides
            for (int z = -1; z <= 1; z += 2) {
                level.setBlock(base.offset(x, -1, z), frame, 18);
                for (int y = 0; y <= 2; y++) {
                    level.setBlock(base.offset(x, y, z), Blocks.AIR.defaultBlockState(), 18);
                }
            }
        }
    }
}