package io.github.ahiltheCool.abyssmaldepths;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

public class AnglerfishEntity extends WaterAnimal {

    @Nullable
    private BlockPos lastLightPos = null;

    public AnglerfishEntity(EntityType<? extends AnglerfishEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 1.0);
    }

    private void clearOldLight(Level level) {
        if (this.lastLightPos != null) {
            BlockState oldState = level.getBlockState(this.lastLightPos);
            if (oldState.is(Blocks.LIGHT)) {
                if (oldState.getValue(BlockStateProperties.WATERLOGGED)) {
                    level.setBlock(this.lastLightPos, Blocks.WATER.defaultBlockState(), 3);
                } else {
                    level.setBlock(this.lastLightPos, Blocks.AIR.defaultBlockState(), 3);
                }
            }
            this.lastLightPos = null;
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide()) {
            BlockPos currentPos = this.blockPosition();
            if (!currentPos.equals(this.lastLightPos)) {
                this.clearOldLight(this.level());
                BlockState stateAtPos = this.level().getBlockState(currentPos);
                if (stateAtPos.is(Blocks.WATER) && stateAtPos.getFluidState().isSource()) {
                    this.level().setBlock(
                            currentPos,
                            Blocks.LIGHT.defaultBlockState()
                                    .setValue(LightBlock.LEVEL, 12)
                                    .setValue(BlockStateProperties.WATERLOGGED, true),
                            3
                    );
                    this.lastLightPos = currentPos;
                } else if (stateAtPos.isAir()) {
                    this.level().setBlock(
                            currentPos,
                            Blocks.LIGHT.defaultBlockState()
                                    .setValue(LightBlock.LEVEL, 12)
                                    .setValue(BlockStateProperties.WATERLOGGED, false),
                            3
                    );
                    this.lastLightPos = currentPos;
                }
            }

            if (!this.isInWater() && this.tickCount % 20 == 0) {
                this.hurtServer(
                        (ServerLevel) this.level(),
                        this.damageSources().drown(),
                        2.0F
                );
            }
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide()) {
            this.clearOldLight(this.level());
        }
        super.remove(reason);
    }

    @Override
    public void die(DamageSource source) {
        if (!this.level().isClientSide()) {
            this.clearOldLight(this.level());
        }
        super.die(source);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        WaterBoundPathNavigation navigation = new WaterBoundPathNavigation(this, level);
        navigation.setCanFloat(true);
        return navigation;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new RandomSwimmingGoal(this, 1.0, 40));
    }
}
