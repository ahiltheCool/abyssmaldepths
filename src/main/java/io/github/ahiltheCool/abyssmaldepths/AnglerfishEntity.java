
package io.github.ahiltheCool.abyssmaldepths;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.Mob;
import net.minecraft.server.level.ServerLevel;
public class AnglerfishEntity extends WaterAnimal {

    public AnglerfishEntity(EntityType<? extends AnglerfishEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 1.0);
    }
    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide()
                && !this.isInWater()
                && this.tickCount % 20 == 0) {

            this.hurtServer(
                    (ServerLevel) this.level(),
                    this.damageSources().drown(),
                    2.0F
            );
        }
    }
    @Override
    protected PathNavigation createNavigation(Level level) {
        WaterBoundPathNavigation navigation =
                new WaterBoundPathNavigation(this, level);
        navigation.setCanFloat(true);
        return navigation;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        // Swim around randomly without attacking anything.
        this.goalSelector.addGoal(
                1,
                new RandomSwimmingGoal(this, 1.0, 40)
        );
    }
}
