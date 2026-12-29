
package io.github.ahiltheCool.abyssmaldepths;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.phys.Vec3;

public class SwordfishEntity extends WaterAnimal {

    private int dashCooldown = 0;

    public SwordfishEntity(EntityType<? extends SwordfishEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 1.0);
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

        this.goalSelector.addGoal(
                1,
                new MeleeAttackGoal(this, 1.2, true)
        );

        this.goalSelector.addGoal(
                2,
                new RandomSwimmingGoal(this, 1.0, 40)
        );

        this.targetSelector.addGoal(
                1,
                new NearestAttackableTargetGoal<>(
                        this,
                        Player.class,
                        true
                )
        );
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!level().isClientSide() && !isInWater()) {
            if (tickCount % 20 == 0) {
                hurtServer(
                        (ServerLevel) level(),
                        damageSources().drown(),
                        2.0F
                );
            }
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (!level().isClientSide()) {

            if (dashCooldown > 0) {
                dashCooldown--;
            }

            LivingEntity target = getTarget();

            if (target != null
                    && isInWater()
                    && distanceToSqr(target) < 144
                    && distanceToSqr(target) > 9
                    && dashCooldown <= 0
                    && getRandom().nextInt(30) == 0) {

                Vec3 direction = target.position()
                        .subtract(position())
                        .normalize();

                setDeltaMovement(
                        getDeltaMovement().add(direction.scale(0.9))
                );

                dashCooldown = 60;
            }
        }
    }
}
