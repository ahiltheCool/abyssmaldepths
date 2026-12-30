package io.github.ahiltheCool.abyssmaldepths;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class PortalFrame {
    public static void initialize() {
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (player.isSpectator() || !player.getItemInHand(hand).is(ModItems.key)
                    || !isFrame(level, hit.getBlockPos())) return InteractionResult.PASS;

            BlockPos inside = hit.getBlockPos().relative(hit.getDirection());
            boolean lit = tryLight(level, inside, Direction.EAST, Direction.Axis.X)
                    || tryLight(level, inside, Direction.SOUTH, Direction.Axis.Z);
            if (!lit) return InteractionResult.PASS;

            // use up 1 of the key's 3 uses
            if (!level.isClientSide()) {
                player.getItemInHand(hand).hurtAndBreak(1, player, hand);
            }
            return InteractionResult.SUCCESS;
        });
    }

    private static boolean isFrame(Level level, BlockPos pos) {
        return level.getBlockState(pos).is(Blocks.PRISMARINE);
    }

    private static boolean isEmpty(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.is(Blocks.WATER);
    }

    private static boolean tryLight(Level level, BlockPos start, Direction right, Direction.Axis axis) {
        if (!isEmpty(level, start)) return false;

        // find the bottom corner of the inside
        BlockPos corner = start;
        for (int i = 0; i < 21 && isEmpty(level, corner.below()); i++) corner = corner.below();
        for (int i = 0; i < 21 && isEmpty(level, corner.relative(right.getOpposite())); i++) {
            corner = corner.relative(right.getOpposite());
        }

        int width = 0;
        while (width < 21 && isEmpty(level, corner.relative(right, width))
                && isFrame(level, corner.relative(right, width).below())) width++;
        if (width < 2) return false;

        int height = 0;
        while (height < 21) {
            BlockPos row = corner.above(height);
            boolean ok = isFrame(level, row.relative(right, -1)) && isFrame(level, row.relative(right, width));
            for (int x = 0; x < width; x++) ok &= isEmpty(level, row.relative(right, x));
            if (!ok) break;
            height++;
        }
        if (height < 3) return false;

        for (int x = 0; x < width; x++) {
            if (!isFrame(level, corner.above(height).relative(right, x))) return false;
        }

        if (!level.isClientSide()) {
            BlockState portal = ModPortal.PORTAL.defaultBlockState()
                    .setValue(BlockStateProperties.HORIZONTAL_AXIS, axis);
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    level.setBlock(corner.relative(right, x).above(y), portal, 18);
                }
            }
        }
        return true;
    }
}